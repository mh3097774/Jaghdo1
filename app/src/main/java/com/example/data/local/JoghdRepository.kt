package com.example.data.local

import com.example.data.local.entity.*
import com.example.util.PasswordHasher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlin.math.max
import kotlin.math.roundToInt

data class LessonBundle(
    val lesson: LessonEntity,
    val exercises: List<ExerciseWithOptions>
)

data class ExerciseWithOptions(
    val exercise: ExerciseEntity,
    val options: List<ExerciseOptionEntity>
)

data class LessonCompletionResult(
    val xpEarned: Int,
    val coinsEarned: Int,
    val stars: Int,
    val unlockedAchievements: List<AchievementEntity>,
    val dailyMissionNewlyCompleted: Boolean
)

class JoghdRepository(
    private val db: JoghdDatabase,
    private val sessionPrefs: SessionPreferences
) {
    private val userDao = db.userDao()
    private val curriculumDao = db.curriculumDao()
    private val progressDao = db.progressDao()
    private val vocabDao = db.vocabularySrsDao()
    private val gamificationDao = db.gamificationDao()

    val loggedInUserIdFlow: Flow<Long?> = sessionPrefs.loggedInUserId
    val darkModeFlow: Flow<Boolean> = sessionPrefs.darkModeEnabled

    suspend fun initializeDatabase() {
        CurriculumSeed.ensureSeeded(db)
    }

    suspend fun setDarkMode(enabled: Boolean) {
        sessionPrefs.setDarkModeEnabled(enabled)
    }

    // --- Authentication ---
    suspend fun registerUser(
        fullName: String,
        email: String,
        password: String,
        role: String = "USER"
    ): Result<UserProfileEntity> {
        val normalizedEmail = email.trim().lowercase()
        if (fullName.isBlank()) return Result.failure(IllegalArgumentException("نام و نام خانوادگی را وارد کنید"))
        if (!normalizedEmail.contains("@")) return Result.failure(IllegalArgumentException("ایمیل معتبر وارد کنید"))
        if (password.length < 6) return Result.failure(IllegalArgumentException("رمز عبور باید حداقل ۶ کاراکتر باشد"))

        val existing = userDao.getUserByEmail(normalizedEmail)
        if (existing != null) {
            return Result.failure(IllegalStateException("این ایمیل قبلاً ثبت شده است"))
        }

        val todayEpoch = currentEpochDay()
        val newUser = UserProfileEntity(
            fullName = fullName.trim(),
            email = normalizedEmail,
            passwordHash = PasswordHasher.hash(password, normalizedEmail),
            role = role,
            selectedLanguageId = 1L,
            dailyGoalMinutes = 15,
            levelLabel = "مبتدی (A1)",
            xp = 50,
            coins = 150,
            streakDays = 1,
            longestStreak = 1,
            hearts = 5,
            maxHearts = 5,
            lastActiveEpochDay = todayEpoch,
            onboardingCompleted = false
        )
        val userId = userDao.insertUser(newUser)
        val created = newUser.copy(id = userId)

        // Give default skin in inventory & unlock first lessons across languages
        gamificationDao.insertInventoryItem(UserInventoryEntity(userId = userId, shopItemCode = "skin_classic"))
        ensureInitialLessonsUnlocked(userId)
        syncLeaderboardForUser(created)
        sessionPrefs.setLoggedInUserId(userId)
        return Result.success(created)
    }

    suspend fun loginUser(email: String, password: String): Result<UserProfileEntity> {
        val normalizedEmail = email.trim().lowercase()
        val user = userDao.getUserByEmail(normalizedEmail)
            ?: return Result.failure(IllegalStateException("حسابی با این ایمیل پیدا نشد"))
        if (!PasswordHasher.verify(password, normalizedEmail, user.passwordHash)) {
            return Result.failure(IllegalArgumentException("رمز عبور نادرست است"))
        }
        ensureInitialLessonsUnlocked(user.id)
        syncLeaderboardForUser(user)
        sessionPrefs.setLoggedInUserId(user.id)
        return Result.success(user)
    }

    suspend fun resetPassword(email: String, newPassword: String): Result<Unit> {
        val normalizedEmail = email.trim().lowercase()
        if (newPassword.length < 6) {
            return Result.failure(IllegalArgumentException("رمز جدید باید حداقل ۶ کاراکتر باشد"))
        }
        val user = userDao.getUserByEmail(normalizedEmail)
            ?: return Result.failure(IllegalStateException("کاربری با این ایمیل یافت نشد"))
        userDao.updatePasswordByEmail(normalizedEmail, PasswordHasher.hash(newPassword, normalizedEmail))
        return Result.success(Unit)
    }

    suspend fun logout() {
        sessionPrefs.setLoggedInUserId(null)
    }

    private suspend fun ensureInitialLessonsUnlocked(userId: Long) {
        val langs = curriculumDao.observeLanguages().firstOrNull() ?: return

        langs.forEach { lang ->
            val lessons = curriculumDao.getOrderedLessonsForLanguage(lang.id)
            lessons.forEachIndexed { index, lesson ->
                val existing = progressDao.getLessonProgress(userId, lesson.id)
                if (existing == null) {
                    progressDao.upsertProgress(
                        UserProgressEntity(
                            userId = userId,
                            lessonId = lesson.id,
                            status = if (index == 0) "UNLOCKED" else "LOCKED"
                        )
                    )
                }
            }
        }
    }

    // --- Onboarding & Placement ---
    suspend fun completeOnboarding(
        userId: Long,
        languageId: Long,
        dailyGoalMinutes: Int,
        placementCorrectCount: Int
    ) {
        val user = userDao.getUserById(userId) ?: return
        val levelLabel = when {
            placementCorrectCount >= 3 -> "متوسط (B1)"
            placementCorrectCount == 2 -> "پایه رو به جلو (A2)"
            else -> "مبتدی (A1)"
        }
        val bonusXp = placementCorrectCount * 20
        val updated = user.copy(
            selectedLanguageId = languageId,
            dailyGoalMinutes = dailyGoalMinutes,
            levelLabel = levelLabel,
            xp = user.xp + bonusXp,
            onboardingCompleted = true
        )
        userDao.updateUser(updated)

        // Unlock lessons up to placement level
        val lessons = curriculumDao.getOrderedLessonsForLanguage(languageId)
        val unlockCount = when {
            placementCorrectCount >= 3 -> 3
            placementCorrectCount == 2 -> 2
            else -> 1
        }
        lessons.forEachIndexed { idx, lesson ->
            val existing = progressDao.getLessonProgress(userId, lesson.id)
            val status = when {
                idx < unlockCount - 1 -> "COMPLETED"
                idx == unlockCount - 1 -> "UNLOCKED"
                else -> existing?.status ?: "LOCKED"
            }
            progressDao.upsertProgress(
                UserProgressEntity(
                    id = existing?.id ?: 0L,
                    userId = userId,
                    lessonId = lesson.id,
                    status = status,
                    stars = if (status == "COMPLETED") 3 else (existing?.stars ?: 0),
                    bestScorePercent = if (status == "COMPLETED") 90 else (existing?.bestScorePercent ?: 0)
                )
            )
        }
        syncLeaderboardForUser(updated)
    }

    // --- Observation Streams ---
    fun observeUser(userId: Long): Flow<UserProfileEntity?> = userDao.observeUser(userId)
    fun observeAllUsers(): Flow<List<UserProfileEntity>> = userDao.observeAllUsers()
    fun observeLanguages(): Flow<List<LanguageEntity>> = curriculumDao.observeLanguages()
    fun observeCoursesForLanguage(languageId: Long): Flow<List<CourseEntity>> = curriculumDao.observeCoursesForLanguage(languageId)
    fun observeAllCourses(): Flow<List<CourseEntity>> = curriculumDao.observeAllCourses()
    fun observeAllUnits(): Flow<List<UnitEntity>> = curriculumDao.observeAllUnits()
    fun observeAllLessons(): Flow<List<LessonEntity>> = curriculumDao.observeAllLessons()
    fun observeAllExercises(): Flow<List<ExerciseEntity>> = curriculumDao.observeAllExercises()
    fun observeProgress(userId: Long): Flow<List<UserProgressEntity>> = progressDao.observeProgressForUser(userId)
    fun observeDailyActivity(userId: Long): Flow<List<DailyActivityEntity>> = progressDao.observeDailyActivity(userId)
    fun observeActiveMistakes(userId: Long): Flow<List<MistakeEntity>> = progressDao.observeActiveMistakes(userId)
    fun observeVocabulary(languageId: Long): Flow<List<VocabularyEntity>> = vocabDao.observeVocabulary(languageId)
    fun observeAllVocabulary(): Flow<List<VocabularyEntity>> = vocabDao.observeAllVocabulary()
    fun observeReviewSchedule(userId: Long): Flow<List<ReviewScheduleEntity>> = vocabDao.observeReviewsForUser(userId)
    fun observeAchievements(): Flow<List<AchievementEntity>> = gamificationDao.observeAchievements()
    fun observeUserAchievements(userId: Long): Flow<List<UserAchievementEntity>> = gamificationDao.observeUserAchievements(userId)
    fun observeLeaderboard(): Flow<List<LeaderboardEntity>> = gamificationDao.observeLeaderboard()
    fun observeShopItems(): Flow<List<ShopItemEntity>> = gamificationDao.observeShopItems()
    fun observeInventory(userId: Long): Flow<List<UserInventoryEntity>> = gamificationDao.observeUserInventory(userId)
    fun observeNotifications(userId: Long): Flow<List<NotificationEntity>> = gamificationDao.observeNotifications(userId)
    fun observeAllNotifications(): Flow<List<NotificationEntity>> = gamificationDao.observeAllNotifications()

    // --- Lesson Engine ---
    suspend fun loadLessonBundle(lessonId: Long): LessonBundle? {
        val lesson = curriculumDao.getLessonById(lessonId) ?: return null
        val exercises = curriculumDao.getExercisesForLesson(lessonId)
        val ids = exercises.map { it.id }
        val options = if (ids.isEmpty()) emptyList() else curriculumDao.getOptionsForExercises(ids)
        val grouped = options.groupBy { it.exerciseId }
        return LessonBundle(
            lesson = lesson,
            exercises = exercises.map { ex ->
                ExerciseWithOptions(ex, grouped[ex.id].orEmpty())
            }
        )
    }

    suspend fun recordMistake(
        userId: Long,
        exercise: ExerciseEntity,
        userAnswer: String
    ) {
        progressDao.insertMistake(
            MistakeEntity(
                userId = userId,
                exerciseId = exercise.id,
                promptFa = exercise.promptFa,
                targetText = exercise.targetText,
                correctAnswer = exercise.correctAnswer,
                userAnswer = userAnswer
            )
        )
        val user = userDao.getUserById(userId) ?: return
        if (user.hearts > 0) {
            userDao.updateUser(user.copy(hearts = max(0, user.hearts - 1)))
        }
    }

    suspend fun resolveMistake(mistakeId: Long) {
        progressDao.resolveMistake(mistakeId)
    }

    suspend fun refillHeartFreePractice(userId: Long) {
        val user = userDao.getUserById(userId) ?: return
        if (user.hearts < user.maxHearts) {
            userDao.updateUser(user.copy(hearts = user.hearts + 1))
        }
    }

    suspend fun completeLesson(
        userId: Long,
        lessonId: Long,
        correctCount: Int,
        totalCount: Int
    ): LessonCompletionResult {
        val user = userDao.getUserById(userId) ?: return LessonCompletionResult(0, 0, 1, emptyList(), false)
        val lesson = curriculumDao.getLessonById(lessonId) ?: return LessonCompletionResult(0, 0, 1, emptyList(), false)
        val percent = if (totalCount == 0) 100 else ((correctCount.toFloat() / totalCount) * 100f).roundToInt()
        val stars = when {
            percent >= 90 -> 3
            percent >= 70 -> 2
            else -> 1
        }
        val xpEarned = lesson.xpReward + (stars * 5)
        val coinsEarned = 15 + (stars * 5)

        // Update lesson progress
        val existing = progressDao.getLessonProgress(userId, lessonId)
        progressDao.upsertProgress(
            UserProgressEntity(
                id = existing?.id ?: 0L,
                userId = userId,
                lessonId = lessonId,
                status = "COMPLETED",
                stars = max(existing?.stars ?: 0, stars),
                bestScorePercent = max(existing?.bestScorePercent ?: 0, percent),
                attempts = (existing?.attempts ?: 0) + 1,
                lastCompletedAt = System.currentTimeMillis()
            )
        )

        // Unlock next lesson in selected language
        val ordered = curriculumDao.getOrderedLessonsForLanguage(user.selectedLanguageId)
        val currentIdx = ordered.indexOfFirst { it.id == lessonId }
        if (currentIdx != -1 && currentIdx + 1 < ordered.size) {
            val nextLesson = ordered[currentIdx + 1]
            val nextProgress = progressDao.getLessonProgress(userId, nextLesson.id)
            if (nextProgress == null || nextProgress.status == "LOCKED") {
                progressDao.upsertProgress(
                    UserProgressEntity(
                        id = nextProgress?.id ?: 0L,
                        userId = userId,
                        lessonId = nextLesson.id,
                        status = "UNLOCKED"
                    )
                )
            }
        }

        // Update streak & daily activity
        val today = currentEpochDay()
        val newStreak = when {
            user.lastActiveEpochDay == today -> user.streakDays
            user.lastActiveEpochDay == today - 1 -> user.streakDays + 1
            else -> 1
        }
        val todayActivity = progressDao.getDailyActivityForDay(userId, today)
        val newLessonsToday = (todayActivity?.lessonsCompleted ?: 0) + 1
        val newXpToday = (todayActivity?.xpEarned ?: 0) + xpEarned
        val missionNewlyDone = !(todayActivity?.dailyMissionClaimed ?: false) && newLessonsToday >= 1
        val missionBonusCoins = if (missionNewlyDone) 25 else 0

        progressDao.upsertDailyActivity(
            DailyActivityEntity(
                id = todayActivity?.id ?: 0L,
                userId = userId,
                dateEpochDay = today,
                xpEarned = newXpToday,
                lessonsCompleted = newLessonsToday,
                minutesPracticed = (todayActivity?.minutesPracticed ?: 0) + lesson.estimatedMinutes,
                dailyMissionClaimed = (todayActivity?.dailyMissionClaimed ?: false) || missionNewlyDone
            )
        )

        val updatedUser = user.copy(
            xp = user.xp + xpEarned,
            coins = user.coins + coinsEarned + missionBonusCoins,
            streakDays = newStreak,
            longestStreak = max(user.longestStreak, newStreak),
            lastActiveEpochDay = today
        )
        userDao.updateUser(updatedUser)
        syncLeaderboardForUser(updatedUser)

        val unlocked = evaluateAndUnlockAchievements(updatedUser)
        return LessonCompletionResult(
            xpEarned = xpEarned,
            coinsEarned = coinsEarned + missionBonusCoins,
            stars = stars,
            unlockedAchievements = unlocked,
            dailyMissionNewlyCompleted = missionNewlyDone
        )
    }

    // --- Spaced Repetition (SM-2) ---
    suspend fun submitVocabReview(userId: Long, vocabularyId: Long, quality: Int) {
        // quality: 1 = Hard/Forgot, 3 = Good, 5 = Easy
        val existing = vocabDao.getReview(userId, vocabularyId)
        val prevEase = existing?.easeFactor ?: 2.5f
        val prevReps = existing?.repetitions ?: 0
        val prevInterval = existing?.intervalDays ?: 1

        val newReps: Int
        val newInterval: Int
        val wrongInc: Int
        if (quality < 3) {
            newReps = 0
            newInterval = 1
            wrongInc = 1
        } else {
            newReps = prevReps + 1
            newInterval = when (newReps) {
                1 -> 1
                2 -> 3
                else -> (prevInterval * prevEase).roundToInt().coerceAtLeast(4)
            }
            wrongInc = 0
        }
        val qDiff = 5 - quality
        val newEase = (prevEase + (0.1f - qDiff * (0.08f + qDiff * 0.02f))).coerceAtLeast(1.3f)
        val nextReview = System.currentTimeMillis() + newInterval * 24L * 60L * 60L * 1000L

        vocabDao.upsertReview(
            ReviewScheduleEntity(
                id = existing?.id ?: 0L,
                userId = userId,
                vocabularyId = vocabularyId,
                intervalDays = newInterval,
                easeFactor = newEase,
                repetitions = newReps,
                nextReviewAt = nextReview,
                lastReviewedAt = System.currentTimeMillis(),
                wrongCount = (existing?.wrongCount ?: 0) + wrongInc
            )
        )

        val user = userDao.getUserById(userId) ?: return
        val updated = user.copy(xp = user.xp + 10, coins = user.coins + 5)
        userDao.updateUser(updated)
        syncLeaderboardForUser(updated)
        evaluateAndUnlockAchievements(updated)
    }

    // --- Shop & Skins ---
    suspend fun purchaseOrEquipShopItem(userId: Long, item: ShopItemEntity): Result<String> {
        val user = userDao.getUserById(userId) ?: return Result.failure(IllegalStateException("کاربر یافت نشد"))
        val owned = gamificationDao.getInventoryItem(userId, item.code) != null

        if (item.category == "SKIN" && owned) {
            userDao.updateUser(user.copy(equippedSkinId = item.code))
            return Result.success("ظاهر «${item.titleFa}» برای جوجو فعال شد!")
        }

        if (user.coins < item.priceCoins) {
            return Result.failure(IllegalStateException("سکه کافی ندارید! با تکمیل درس‌ها سکه جمع‌آوری کنید."))
        }

        var updated = user.copy(coins = user.coins - item.priceCoins)
        when (item.code) {
            "power_heart_refill" -> {
                updated = updated.copy(hearts = updated.maxHearts)
                userDao.updateUser(updated)
                return Result.success("تمام قلب‌های شما پر شد! ❤️")
            }
            "power_streak_freeze" -> {
                updated = updated.copy(streakDays = updated.streakDays + 1, longestStreak = max(updated.longestStreak, updated.streakDays + 1))
                userDao.updateUser(updated)
                return Result.success("سپر محافظ فعال شد و زنجیره شما تقویت شد! 🛡️")
            }
            else -> {
                gamificationDao.insertInventoryItem(UserInventoryEntity(userId = userId, shopItemCode = item.code))
                updated = updated.copy(equippedSkinId = item.code)
                userDao.updateUser(updated)
                return Result.success("«${item.titleFa}» خریداری و فعال شد!")
            }
        }
    }

    // --- Profile, Settings, Leaderboard ---
    suspend fun switchTargetLanguage(userId: Long, languageId: Long) {
        val user = userDao.getUserById(userId) ?: return
        userDao.updateUser(user.copy(selectedLanguageId = languageId))
        ensureInitialLessonsUnlocked(userId)
    }

    suspend fun updateSettings(
        userId: Long,
        fullName: String? = null,
        dailyGoalMinutes: Int? = null,
        notificationsEnabled: Boolean? = null,
        soundEnabled: Boolean? = null,
        uiLanguage: String? = null,
        isPrivateProfile: Boolean? = null,
        avatarEmoji: String? = null
    ) {
        val user = userDao.getUserById(userId) ?: return
        val updated = user.copy(
            fullName = fullName ?: user.fullName,
            dailyGoalMinutes = dailyGoalMinutes ?: user.dailyGoalMinutes,
            notificationsEnabled = notificationsEnabled ?: user.notificationsEnabled,
            soundEnabled = soundEnabled ?: user.soundEnabled,
            uiLanguage = uiLanguage ?: user.uiLanguage,
            isPrivateProfile = isPrivateProfile ?: user.isPrivateProfile,
            avatarEmoji = avatarEmoji ?: user.avatarEmoji
        )
        userDao.updateUser(updated)
        syncLeaderboardForUser(updated)
    }

    suspend fun toggleFriend(entryId: Long, isFriend: Boolean) {
        gamificationDao.toggleFriend(entryId, isFriend)
    }

    suspend fun markNotificationRead(id: Long) {
        gamificationDao.markNotificationRead(id)
    }

    private suspend fun syncLeaderboardForUser(user: UserProfileEntity) {
        val existing = gamificationDao.getCurrentUserLeaderboardEntry(user.id)
        gamificationDao.upsertLeaderboardEntry(
            LeaderboardEntity(
                id = existing?.id ?: 0L,
                userId = user.id,
                displayName = user.fullName,
                avatarEmoji = user.avatarEmoji,
                leagueName = "لیگ زمردی",
                weeklyXp = user.xp,
                streakDays = user.streakDays,
                isFriend = true,
                isCurrentUser = true
            )
        )
    }

    private suspend fun evaluateAndUnlockAchievements(user: UserProfileEntity): List<AchievementEntity> {
        val all = gamificationDao.getAllAchievements()
        val progress = progressDao.observeProgressForUser(user.id).firstOrNull().orEmpty()
        val completedCount = progress.count { it.status == "COMPLETED" }
        val reviewsCount = vocabDao.observeReviewsForUser(user.id).firstOrNull().orEmpty().size

        val newlyUnlocked = mutableListOf<AchievementEntity>()
        for (ach in all) {
            val already = gamificationDao.getUserAchievement(user.id, ach.id) != null
            if (already) continue
            val met = when (ach.requirementType) {
                "LESSONS" -> completedCount >= ach.requirementTarget
                "STREAK" -> user.streakDays >= ach.requirementTarget
                "XP" -> user.xp >= ach.requirementTarget
                "REVIEWS" -> reviewsCount >= ach.requirementTarget
                else -> false
            }
            if (met) {
                gamificationDao.insertUserAchievement(UserAchievementEntity(userId = user.id, achievementId = ach.id))
                newlyUnlocked.add(ach)
            }
        }
        return newlyUnlocked
    }

    // --- Admin Content Management CRUD ---
    suspend fun adminAddLanguage(code: String, persianName: String, nativeName: String, flag: String): Long {
        return curriculumDao.insertLanguage(
            LanguageEntity(
                code = code.trim(),
                persianName = persianName.trim(),
                nativeName = nativeName.trim(),
                flagEmoji = flag.ifBlank { "🌐" },
                learnerCountLabel = "دوره جدید"
            )
        )
    }

    suspend fun adminDeleteLanguage(language: LanguageEntity) = curriculumDao.deleteLanguage(language)

    suspend fun adminAddCourse(languageId: Long, title: String, description: String, level: String): Long {
        return curriculumDao.insertCourse(
            CourseEntity(
                languageId = languageId,
                title = title.trim(),
                description = description.trim(),
                difficultyLevel = level.ifBlank { "A1" },
                orderIndex = 99
            )
        )
    }

    suspend fun adminDeleteCourse(course: CourseEntity) = curriculumDao.deleteCourse(course)

    suspend fun adminAddUnit(courseId: Long, title: String, subtitle: String, badge: String): Long {
        return curriculumDao.insertUnit(
            UnitEntity(
                courseId = courseId,
                title = title.trim(),
                subtitle = subtitle.trim(),
                orderIndex = 99,
                badgeIcon = badge.ifBlank { "📚" }
            )
        )
    }

    suspend fun adminDeleteUnit(unit: UnitEntity) = curriculumDao.deleteUnit(unit)

    suspend fun adminAddLesson(unitId: Long, title: String, description: String, xp: Int, isExam: Boolean): Long {
        val lessonId = curriculumDao.insertLesson(
            LessonEntity(
                unitId = unitId,
                title = title.trim(),
                description = description.trim(),
                orderIndex = 99,
                xpReward = xp.coerceIn(10, 200),
                estimatedMinutes = 4,
                isExam = isExam
            )
        )
        // Unlock for existing users if needed
        val users = userDao.observeAllUsers().firstOrNull().orEmpty()
        users.forEach { u ->
            progressDao.upsertProgress(
                UserProgressEntity(userId = u.id, lessonId = lessonId, status = "UNLOCKED")
            )
        }
        return lessonId
    }

    suspend fun adminDeleteLesson(lesson: LessonEntity) = curriculumDao.deleteLesson(lesson)

    suspend fun adminAddExercise(
        lessonId: Long,
        type: ExerciseType,
        promptFa: String,
        targetText: String,
        translationFa: String,
        correctAnswer: String,
        wrongOption1: String,
        wrongOption2: String,
        grammarTipFa: String
    ): Long {
        val exId = curriculumDao.insertExercise(
            ExerciseEntity(
                lessonId = lessonId,
                type = type.name,
                promptFa = promptFa.trim(),
                targetText = targetText.trim(),
                translationFa = translationFa.trim(),
                grammarTipFa = grammarTipFa.trim(),
                correctAnswer = correctAnswer.trim(),
                wordBankPipe = if (type == ExerciseType.WORD_ORDER) {
                    correctAnswer.trim().split(" ").reversed().joinToString("|")
                } else "",
                orderIndex = 99
            )
        )
        if (type in listOf(
                ExerciseType.MULTIPLE_CHOICE,
                ExerciseType.FILL_BLANK,
                ExerciseType.IMAGE_MATCH,
                ExerciseType.LISTENING,
                ExerciseType.GRAMMAR,
                ExerciseType.CONVERSATION
            )
        ) {
            val opts = mutableListOf(
                ExerciseOptionEntity(exerciseId = exId, text = correctAnswer.trim(), isCorrect = true, orderIndex = 0)
            )
            if (wrongOption1.isNotBlank()) {
                opts.add(ExerciseOptionEntity(exerciseId = exId, text = wrongOption1.trim(), isCorrect = false, orderIndex = 1))
            }
            if (wrongOption2.isNotBlank()) {
                opts.add(ExerciseOptionEntity(exerciseId = exId, text = wrongOption2.trim(), isCorrect = false, orderIndex = 2))
            }
            curriculumDao.insertOptions(opts)
        }
        return exId
    }

    suspend fun adminDeleteExercise(exercise: ExerciseEntity) = curriculumDao.deleteExercise(exercise)

    suspend fun adminAddVocabulary(
        languageId: Long,
        word: String,
        phonetic: String,
        translationFa: String,
        example: String,
        exampleFa: String,
        category: String
    ) {
        vocabDao.insertVocabulary(
            VocabularyEntity(
                languageId = languageId,
                word = word.trim(),
                phonetic = phonetic.trim(),
                translationFa = translationFa.trim(),
                exampleSentence = example.trim(),
                exampleTranslationFa = exampleFa.trim(),
                category = category.ifBlank { "عمومی" }
            )
        )
    }

    suspend fun adminDeleteVocabulary(vocab: VocabularyEntity) = vocabDao.deleteVocabulary(vocab)

    suspend fun adminSendNotification(titleFa: String, bodyFa: String) {
        gamificationDao.insertNotification(
            NotificationEntity(
                userId = null,
                titleFa = titleFa.trim(),
                bodyFa = bodyFa.trim(),
                type = "ADMIN_BROADCAST"
            )
        )
    }

    suspend fun adminAdjustUserXp(user: UserProfileEntity, deltaXp: Int) {
        val updated = user.copy(xp = (user.xp + deltaXp).coerceAtLeast(0))
        userDao.updateUser(updated)
        syncLeaderboardForUser(updated)
    }

    private fun currentEpochDay(): Long = System.currentTimeMillis() / (24L * 60L * 60L * 1000L)
}
