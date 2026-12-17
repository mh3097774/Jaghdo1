package com.example.data.local

import androidx.room.withTransaction
import com.example.data.local.dao.CurriculumDao
import com.example.data.local.entity.*
import kotlinx.coroutines.flow.first

object CurriculumSeed {

    suspend fun ensureSeeded(db: JoghdDatabase) {
        val curriculumDao = db.curriculumDao()
        val existingLanguages = curriculumDao.observeLanguages().first()
        if (existingLanguages.isNotEmpty()) return

        db.withTransaction {
            val vocabDao = db.vocabularySrsDao()
            val gamificationDao = db.gamificationDao()

            // 1. Languages
            val enId = curriculumDao.insertLanguage(
                LanguageEntity(
                    code = "en",
                    persianName = "انگلیسی",
                    nativeName = "English",
                    flagEmoji = "🇬🇧",
                    learnerCountLabel = "۴۸۰ هزار یادگیرنده"
                )
            )
            val deId = curriculumDao.insertLanguage(
                LanguageEntity(
                    code = "de",
                    persianName = "آلمانی",
                    nativeName = "Deutsch",
                    flagEmoji = "🇩🇪",
                    learnerCountLabel = "۱۴۵ هزار یادگیرنده"
                )
            )
            val frId = curriculumDao.insertLanguage(
                LanguageEntity(
                    code = "fr",
                    persianName = "فرانسوی",
                    nativeName = "Français",
                    flagEmoji = "🇫🇷",
                    learnerCountLabel = "۱۱۰ هزار یادگیرنده"
                )
            )
            val esId = curriculumDao.insertLanguage(
                LanguageEntity(
                    code = "es",
                    persianName = "اسپانیایی",
                    nativeName = "Español",
                    flagEmoji = "🇪🇸",
                    learnerCountLabel = "۹۵ هزار یادگیرنده"
                )
            )

            // 2. English Course -> Units -> Lessons -> All 10 Exercise Types
            val enCourseId = curriculumDao.insertCourse(
                CourseEntity(
                    languageId = enId,
                    title = "مسیر جامع انگلیسی جغد",
                    description = "از اولین سلام تا مکالمه روان در سفر، کافه و محیط کار",
                    difficultyLevel = "A1 - B1",
                    orderIndex = 1
                )
            )

            val enUnit1 = curriculumDao.insertUnit(
                UnitEntity(
                    courseId = enCourseId,
                    title = "فصل ۱: سلام و آشنایی",
                    subtitle = "شروع مکالمات روزمره، معرفی خود و واژگان پایه",
                    orderIndex = 1,
                    badgeIcon = "🌱",
                    hasExam = true
                )
            )
            val enUnit2 = curriculumDao.insertUnit(
                UnitEntity(
                    courseId = enCourseId,
                    title = "فصل ۲: کافه و سفر",
                    subtitle = "سفارش نوشیدنی، پرسیدن آدرس و اصطلاحات کاربردی",
                    orderIndex = 2,
                    badgeIcon = "☕",
                    hasExam = true
                )
            )
            val enUnit3 = curriculumDao.insertUnit(
                UnitEntity(
                    courseId = enCourseId,
                    title = "فصل ۳: گرامر و زندگی روزمره",
                    subtitle = "زمان حال ساده، بیان عادت‌ها و مکالمه واقعی",
                    orderIndex = 3,
                    badgeIcon = "🌟",
                    hasExam = true
                )
            )

            // English Unit 1 Lessons
            val enL1 = curriculumDao.insertLesson(
                LessonEntity(
                    unitId = enUnit1,
                    title = "اولین سلام با جوجو",
                    description = "آموزش سلام، خداحافظی و پاسخ مودبانه",
                    orderIndex = 1,
                    xpReward = 25,
                    estimatedMinutes = 4
                )
            )
            seedEnLesson1Exercises(curriculumDao, enL1)

            val enL2 = curriculumDao.insertLesson(
                LessonEntity(
                    unitId = enUnit1,
                    title = "معرفی خود و شنیدار",
                    description = "گفتن نام، تمرین شنیداری و تلفظ جملات ساده",
                    orderIndex = 2,
                    xpReward = 30,
                    estimatedMinutes = 5
                )
            )
            seedEnLesson2Exercises(curriculumDao, enL2)

            val enL3 = curriculumDao.insertLesson(
                LessonEntity(
                    unitId = enUnit1,
                    title = "گرامر و مکالمه اول",
                    description = "ساختار فعل to be و گفت‌وگو در موقعیت واقعی",
                    orderIndex = 3,
                    xpReward = 35,
                    estimatedMinutes = 5
                )
            )
            seedEnLesson3Exercises(curriculumDao, enL3)

            val enExam1 = curriculumDao.insertLesson(
                LessonEntity(
                    unitId = enUnit1,
                    title = "آزمون پایان فصل ۱",
                    description = "ارزیابی کامل مهارت‌های سلام، لغات و گرامر پایه",
                    orderIndex = 4,
                    xpReward = 60,
                    estimatedMinutes = 6,
                    isExam = true
                )
            )
            seedEnExam1Exercises(curriculumDao, enExam1)

            // English Unit 2 Lessons
            val enL4 = curriculumDao.insertLesson(
                LessonEntity(
                    unitId = enUnit2,
                    title = "سفارش در کافه",
                    description = "قهوه، چای، آب و عبارت‌های مودبانه سفارش",
                    orderIndex = 1,
                    xpReward = 30,
                    estimatedMinutes = 4
                )
            )
            seedEnCafeExercises(curriculumDao, enL4)

            val enL5 = curriculumDao.insertLesson(
                LessonEntity(
                    unitId = enUnit2,
                    title = "مسیرها و فرودگاه",
                    description = "پرسیدن آدرس، بلیت و حرکت در شهر",
                    orderIndex = 2,
                    xpReward = 35,
                    estimatedMinutes = 5
                )
            )
            seedEnTravelExercises(curriculumDao, enL5)

            val enExam2 = curriculumDao.insertLesson(
                LessonEntity(
                    unitId = enUnit2,
                    title = "آزمون پایان فصل ۲",
                    description = "سنجش آمادگی سفر و مکالمه کافه",
                    orderIndex = 3,
                    xpReward = 65,
                    estimatedMinutes = 6,
                    isExam = true
                )
            )
            seedEnCafeExercises(curriculumDao, enExam2)

            // English Unit 3 Lessons
            val enL6 = curriculumDao.insertLesson(
                LessonEntity(
                    unitId = enUnit3,
                    title = "برنامه روزانه و زمان",
                    description = "بیان عادت‌های هر روز با زمان حال ساده",
                    orderIndex = 1,
                    xpReward = 40,
                    estimatedMinutes = 5
                )
            )
            seedEnDailyExercises(curriculumDao, enL6)

            // 3. German Course -> Units -> Lessons
            val deCourseId = curriculumDao.insertCourse(
                CourseEntity(
                    languageId = deId,
                    title = "مسیر آلمانی از صفر",
                    description = "احوال‌پرسی، کلمات کلیدی و جمله‌سازی استاندارد آلمانی",
                    difficultyLevel = "A1",
                    orderIndex = 1
                )
            )
            val deUnit1 = curriculumDao.insertUnit(
                UnitEntity(
                    courseId = deCourseId,
                    title = "فصل ۱: سلام به سبک برلین",
                    subtitle = "آشنایی با واژگان پایه و معرفی خود",
                    orderIndex = 1,
                    badgeIcon = "🥨",
                    hasExam = true
                )
            )
            val deL1 = curriculumDao.insertLesson(
                LessonEntity(
                    unitId = deUnit1,
                    title = "سلام و خداحافظی",
                    description = "Hallo، Guten Morgen و عبارات مودبانه",
                    orderIndex = 1,
                    xpReward = 25,
                    estimatedMinutes = 4
                )
            )
            seedGermanLesson1(curriculumDao, deL1)

            val deL2 = curriculumDao.insertLesson(
                LessonEntity(
                    unitId = deUnit1,
                    title = "نوشیدنی و کافه آلمانی",
                    description = "سفارش قهوه و آب با جمله صحیح",
                    orderIndex = 2,
                    xpReward = 35,
                    estimatedMinutes = 5
                )
            )
            seedGermanLesson2(curriculumDao, deL2)

            // 4. French Course
            val frCourseId = curriculumDao.insertCourse(
                CourseEntity(
                    languageId = frId,
                    title = "مسیر فرانسوی شیرین",
                    description = "آشنایی با تلفظ، احوال‌پرسی و مکالمه در پاریس",
                    difficultyLevel = "A1",
                    orderIndex = 1
                )
            )
            val frUnit1 = curriculumDao.insertUnit(
                UnitEntity(
                    courseId = frCourseId,
                    title = "فصل ۱: بونژور پاریس",
                    subtitle = "عبارات پایه و احترام در زبان فرانسوی",
                    orderIndex = 1,
                    badgeIcon = "🥐",
                    hasExam = true
                )
            )
            val frL1 = curriculumDao.insertLesson(
                LessonEntity(
                    unitId = frUnit1,
                    title = "شروع مکالمه فرانسوی",
                    description = "Bonjour، Merci و معرفی خود",
                    orderIndex = 1,
                    xpReward = 25,
                    estimatedMinutes = 4
                )
            )
            seedFrenchLesson1(curriculumDao, frL1)

            // 5. Spanish Course
            val esCourseId = curriculumDao.insertCourse(
                CourseEntity(
                    languageId = esId,
                    title = "مسیر پرانرژی اسپانیایی",
                    description = "احوال‌پرسی، کلمات پرکاربرد و مکالمات سفر",
                    difficultyLevel = "A1",
                    orderIndex = 1
                )
            )
            val esUnit1 = curriculumDao.insertUnit(
                UnitEntity(
                    courseId = esCourseId,
                    title = "فصل ۱: اولا مادرید",
                    subtitle = "سلام، تشکر و آشنایی اولیه",
                    orderIndex = 1,
                    badgeIcon = "☀️",
                    hasExam = true
                )
            )
            val esL1 = curriculumDao.insertLesson(
                LessonEntity(
                    unitId = esUnit1,
                    title = "اولین جملات اسپانیایی",
                    description = "Hola، Gracias و کلمات روزمره",
                    orderIndex = 1,
                    xpReward = 25,
                    estimatedMinutes = 4
                )
            )
            seedSpanishLesson1(curriculumDao, esL1)

            // 6. Vocabulary Bank (for Smart Spaced Repetition Review)
            val vocabSeed = listOf(
                VocabularyEntity(languageId = enId, word = "Hello", phonetic = "/həˈloʊ/", translationFa = "سلام", exampleSentence = "Hello, nice to meet you!", exampleTranslationFa = "سلام، از آشنایی با شما خوشوقتم!", category = "احوال‌پرسی", imageEmoji = "👋"),
                VocabularyEntity(languageId = enId, word = "Thank you", phonetic = "/θæŋk juː/", translationFa = "متشکرم", exampleSentence = "Thank you for your help.", exampleTranslationFa = "بابت کمکتان متشکرم.", category = "ادب", imageEmoji = "🙏"),
                VocabularyEntity(languageId = enId, word = "Coffee", phonetic = "/ˈkɔːfi/", translationFa = "قهوه", exampleSentence = "I would like a hot coffee.", exampleTranslationFa = "یک قهوه داغ می‌خواهم.", category = "کافه", imageEmoji = "☕"),
                VocabularyEntity(languageId = enId, word = "Book", phonetic = "/bʊk/", translationFa = "کتاب", exampleSentence = "Jojo is reading a green book.", exampleTranslationFa = "جوجو در حال خواندن یک کتاب سبز است.", category = "آموزش", imageEmoji = "📘"),
                VocabularyEntity(languageId = enId, word = "Water", phonetic = "/ˈwɔːtər/", translationFa = "آب", exampleSentence = "Can I have some water, please?", exampleTranslationFa = "لطفاً کمی آب می‌دهید؟", category = "کافه", imageEmoji = "💧"),
                VocabularyEntity(languageId = enId, word = "Airport", phonetic = "/ˈerpɔːrt/", translationFa = "فرودگاه", exampleSentence = "Where is the nearest airport?", exampleTranslationFa = "نزدیک‌ترین فرودگاه کجاست؟", category = "سفر", imageEmoji = "✈️"),
                VocabularyEntity(languageId = enId, word = "Morning", phonetic = "/ˈmɔːrnɪŋ/", translationFa = "صبح", exampleSentence = "Good morning, my friend!", exampleTranslationFa = "صبح بخیر، دوست من!", category = "زمان", imageEmoji = "🌅"),
                VocabularyEntity(languageId = enId, word = "Friend", phonetic = "/frend/", translationFa = "دوست", exampleSentence = "You are a great friend.", exampleTranslationFa = "تو دوست فوق‌العاده‌ای هستی.", category = "روابط", imageEmoji = "🤝"),
                VocabularyEntity(languageId = deId, word = "Hallo", phonetic = "/ˈhalo/", translationFa = "سلام", exampleSentence = "Hallo, wie geht es dir?", exampleTranslationFa = "سلام، حالت چطوره؟", category = "احوال‌پرسی", imageEmoji = "👋"),
                VocabularyEntity(languageId = deId, word = "Danke", phonetic = "/ˈdaŋkə/", translationFa = "ممنون", exampleSentence = "Danke schön für alles!", exampleTranslationFa = "بابت همه‌چیز بسیار ممنون!", category = "ادب", imageEmoji = "🙏"),
                VocabularyEntity(languageId = deId, word = "Kaffee", phonetic = "/kaˈfeː/", translationFa = "قهوه", exampleSentence = "Ich möchte einen Kaffee.", exampleTranslationFa = "من یک قهوه می‌خواهم.", category = "کافه", imageEmoji = "☕"),
                VocabularyEntity(languageId = frId, word = "Bonjour", phonetic = "/bɔ̃.ʒuʁ/", translationFa = "سلام / روز بخیر", exampleSentence = "Bonjour, comment ça va ?", exampleTranslationFa = "سلام، حال شما چطور است؟", category = "احوال‌پرسی", imageEmoji = "👋"),
                VocabularyEntity(languageId = frId, word = "Merci", phonetic = "/mɛʁ.si/", translationFa = "متشکرم", exampleSentence = "Merci beaucoup!", exampleTranslationFa = "خیلی متشکرم!", category = "ادب", imageEmoji = "💐"),
                VocabularyEntity(languageId = esId, word = "Hola", phonetic = "/ˈo.la/", translationFa = "سلام", exampleSentence = "¡Hola! ¿Cómo estás?", exampleTranslationFa = "سلام! چطوری؟", category = "احوال‌پرسی", imageEmoji = "👋"),
                VocabularyEntity(languageId = esId, word = "Gracias", phonetic = "/ˈɡɾa.sjas/", translationFa = "ممنون", exampleSentence = "Muchas gracias, amigo.", exampleTranslationFa = "خیلی ممنون، دوست من.", category = "ادب", imageEmoji = "🌟")
            )
            vocabSeed.forEach { vocabDao.insertVocabulary(it) }

            // 7. Achievements
            val achievements = listOf(
                AchievementEntity(code = "FIRST_STEP", titleFa = "اولین پرواز", descriptionFa = "اولین درس خود را با موفقیت کامل کن", iconEmoji = "🦉", xpBonus = 25, requirementType = "LESSONS", requirementTarget = 1),
                AchievementEntity(code = "STREAK_3", titleFa = "شعله پایدار", descriptionFa = "۳ روز متوالی تمرین روزانه داشته باش", iconEmoji = "🔥", xpBonus = 40, requirementType = "STREAK", requirementTarget = 3),
                AchievementEntity(code = "XP_250", titleFa = "شکارچی دانش", descriptionFa = "۲۵۰ امتیاز XP به دست بیاور", iconEmoji = "⚡", xpBonus = 50, requirementType = "XP", requirementTarget = 250),
                AchievementEntity(code = "XP_500", titleFa = "استاد جنگل", descriptionFa = "۵۰۰ امتیاز XP به دست بیاور", iconEmoji = "👑", xpBonus = 100, requirementType = "XP", requirementTarget = 500),
                AchievementEntity(code = "VOCAB_5", titleFa = "حافظه طلایی", descriptionFa = "۵ لغت را در مرور هوشمند تثبیت کن", iconEmoji = "🧠", xpBonus = 45, requirementType = "REVIEWS", requirementTarget = 5)
            )
            achievements.forEach { gamificationDao.insertAchievement(it) }

            // 8. Shop Items (Jojo Skins & Power-ups)
            val shopItems = listOf(
                ShopItemEntity(code = "skin_classic", titleFa = "جوجو کلاسیک", descriptionFa = "ظاهر اصلی جوجو با عینک طلایی و شال‌گردن نعنایی", category = "SKIN", priceCoins = 0, iconEmoji = "🦉"),
                ShopItemEntity(code = "skin_scholar", titleFa = "جوجو دانشمند", descriptionFa = "کلاه فارغ‌التحصیلی و کتاب طلایی جادویی", category = "SKIN", priceCoins = 120, iconEmoji = "🎓"),
                ShopItemEntity(code = "skin_explorer", titleFa = "جوجو جهانگرد", descriptionFa = "کلاه کاوشگری و کوله‌پشتی سفر به دور دنیا", category = "SKIN", priceCoins = 180, iconEmoji = "🧭"),
                ShopItemEntity(code = "skin_royal", titleFa = "جوجو طلایی", descriptionFa = "تاج زرین قهرمان لیگ زمردی جغد", category = "SKIN", priceCoins = 300, iconEmoji = "👑"),
                ShopItemEntity(code = "power_heart_refill", titleFa = "معجون قلب کامل", descriptionFa = "پر کردن فوری تمام ۵ قلب برای ادامه بدون توقف", category = "POWERUP", priceCoins = 60, iconEmoji = "❤️"),
                ShopItemEntity(code = "power_streak_freeze", titleFa = "سپر محافظ زنجیره", descriptionFa = "افزایش +۱ روز به زنجیره تمرین با انرژی جوجو", category = "POWERUP", priceCoins = 90, iconEmoji = "🛡️")
            )
            shopItems.forEach { gamificationDao.insertShopItem(it) }

            // 9. Leaderboard Peers (Weekly Emerald League)
            val peers = listOf(
                LeaderboardEntity(userId = 1001L, displayName = "سارا محمدی", avatarEmoji = "🦊", leagueName = "لیگ زمردی", weeklyXp = 640, streakDays = 14, isFriend = true, isCurrentUser = false),
                LeaderboardEntity(userId = 1002L, displayName = "امیرحسین رضایی", avatarEmoji = "🦁", leagueName = "لیگ زمردی", weeklyXp = 520, streakDays = 9, isFriend = true, isCurrentUser = false),
                LeaderboardEntity(userId = 1003L, displayName = "مهسا کریمی", avatarEmoji = "🐼", leagueName = "لیگ زمردی", weeklyXp = 415, streakDays = 7, isFriend = false, isCurrentUser = false),
                LeaderboardEntity(userId = 1004L, displayName = "آرش نادری", avatarEmoji = "🦅", leagueName = "لیگ زمردی", weeklyXp = 290, streakDays = 5, isFriend = false, isCurrentUser = false),
                LeaderboardEntity(userId = 1005L, displayName = "نیلوفر شریفی", avatarEmoji = "🦋", leagueName = "لیگ زمردی", weeklyXp = 185, streakDays = 3, isFriend = true, isCurrentUser = false)
            )
            peers.forEach { gamificationDao.upsertLeaderboardEntry(it) }

            // 10. Welcome Notification
            gamificationDao.insertNotification(
                NotificationEntity(
                    userId = null,
                    titleFa = "به خانواده جغد خوش آمدید!",
                    bodyFa = "جوجو آماده است تا هر روز یک قدم جلوتر بروی. اولین درس را همین امروز شروع کن!",
                    type = "WELCOME"
                )
            )
        }
    }

    private suspend fun addExerciseWithOptions(
        dao: CurriculumDao,
        exercise: ExerciseEntity,
        options: List<Triple<String, String, Boolean>> // text, emoji, isCorrect
    ) {
        val exId = dao.insertExercise(exercise)
        if (options.isNotEmpty()) {
            dao.insertOptions(
                options.mapIndexed { index, (text, emoji, correct) ->
                    ExerciseOptionEntity(
                        exerciseId = exId,
                        text = text,
                        imageEmoji = emoji,
                        isCorrect = correct,
                        orderIndex = index
                    )
                }
            )
        }
    }

    private suspend fun seedEnLesson1Exercises(dao: CurriculumDao, lessonId: Long) {
        addExerciseWithOptions(
            dao,
            ExerciseEntity(
                lessonId = lessonId,
                type = ExerciseType.VOCAB_INTRO.name,
                promptFa = "با اولین واژه آشنا شو و تلفظش را بشنو:",
                targetText = "Hello",
                translationFa = "سلام",
                phoneticHint = "/həˈloʊ/",
                grammarTipFa = "در هر ساعتی از روز می‌توانی با لبخند از «Hello» استفاده کنی.",
                imageEmoji = "👋",
                correctAnswer = "Hello",
                orderIndex = 1
            ),
            emptyList()
        )
        addExerciseWithOptions(
            dao,
            ExerciseEntity(
                lessonId = lessonId,
                type = ExerciseType.IMAGE_MATCH.name,
                promptFa = "کدام تصویر و عبارت معادل «صبح بخیر» است؟",
                targetText = "صبح بخیر",
                translationFa = "Good morning",
                imageEmoji = "🌅",
                correctAnswer = "Good morning",
                orderIndex = 2
            ),
            listOf(
                Triple("Good morning", "🌅", true),
                Triple("Good night", "🌙", false),
                Triple("Coffee", "☕", false),
                Triple("Book", "📘", false)
            )
        )
        addExerciseWithOptions(
            dao,
            ExerciseEntity(
                lessonId = lessonId,
                type = ExerciseType.MULTIPLE_CHOICE.name,
                promptFa = "معنی عبارت زیر را انتخاب کن:",
                targetText = "Thank you",
                translationFa = "متشکرم",
                correctAnswer = "متشکرم",
                orderIndex = 3
            ),
            listOf(
                Triple("متشکرم", "", true),
                Triple("خداحافظ", "", false),
                Triple("ببخشید", "", false),
                Triple("صبح بخیر", "", false)
            )
        )
        addExerciseWithOptions(
            dao,
            ExerciseEntity(
                lessonId = lessonId,
                type = ExerciseType.WORD_ORDER.name,
                promptFa = "کلمات را به ترتیب درست بچین تا معنی «سلام دوست من» بسازی:",
                targetText = "سلام، دوست من",
                translationFa = "Hello, my friend",
                correctAnswer = "Hello my friend",
                wordBankPipe = "friend|Hello|my|good",
                orderIndex = 4
            ),
            emptyList()
        )
        addExerciseWithOptions(
            dao,
            ExerciseEntity(
                lessonId = lessonId,
                type = ExerciseType.TRANSLATE.name,
                promptFa = "این جمله را به انگلیسی بنویس (یا از حروف/کلمات کمک بگیر):",
                targetText = "متشکرم",
                translationFa = "Thank you",
                correctAnswer = "Thank you",
                orderIndex = 5
            ),
            emptyList()
        )
    }

    private suspend fun seedEnLesson2Exercises(dao: CurriculumDao, lessonId: Long) {
        addExerciseWithOptions(
            dao,
            ExerciseEntity(
                lessonId = lessonId,
                type = ExerciseType.LISTENING.name,
                promptFa = "به صدای جوجو گوش بده و جمله درست را انتخاب کن:",
                targetText = "Nice to meet you",
                translationFa = "از آشنایی با شما خوشوقتم",
                phoneticHint = "/naɪs tuː miːt juː/",
                correctAnswer = "Nice to meet you",
                orderIndex = 1
            ),
            listOf(
                Triple("Nice to meet you", "", true),
                Triple("See you tomorrow", "", false),
                Triple("Good afternoon", "", false)
            )
        )
        addExerciseWithOptions(
            dao,
            ExerciseEntity(
                lessonId = lessonId,
                type = ExerciseType.FILL_BLANK.name,
                promptFa = "جای خالی را با کلمه مناسب کامل کن:",
                targetText = "My ___ is Sara.",
                translationFa = "نام من سارا است.",
                correctAnswer = "name",
                orderIndex = 2
            ),
            listOf(
                Triple("name", "", true),
                Triple("book", "", false),
                Triple("water", "", false),
                Triple("morning", "", false)
            )
        )
        addExerciseWithOptions(
            dao,
            ExerciseEntity(
                lessonId = lessonId,
                type = ExerciseType.PRONUNCIATION.name,
                promptFa = "حالا نوبت توست! این جمله را با صدای بلند تلفظ کن:",
                targetText = "Hello my friend",
                translationFa = "سلام دوست من",
                phoneticHint = "هـِـلو مای فرِند",
                correctAnswer = "Hello my friend",
                orderIndex = 3
            ),
            emptyList()
        )
        addExerciseWithOptions(
            dao,
            ExerciseEntity(
                lessonId = lessonId,
                type = ExerciseType.WORD_ORDER.name,
                promptFa = "جمله «من از ایران هستم» را مرتب کن:",
                targetText = "من اهل ایران هستم",
                translationFa = "I am from Iran",
                correctAnswer = "I am from Iran",
                wordBankPipe = "Iran|am|from|I|is",
                orderIndex = 4
            ),
            emptyList()
        )
    }

    private suspend fun seedEnLesson3Exercises(dao: CurriculumDao, lessonId: Long) {
        addExerciseWithOptions(
            dao,
            ExerciseEntity(
                lessonId = lessonId,
                type = ExerciseType.GRAMMAR.name,
                promptFa = "نکته گرامری فعل «to be» را بخوان و گزینه درست را انتخاب کن:",
                targetText = "She ___ a clever student.",
                translationFa = "او یک دانش‌آموز باهوش است.",
                grammarTipFa = "برای ضمایر مفرد (He / She / It) از «is»، برای «I» از «am» و برای جمع (You / We / They) از «are» استفاده می‌کنیم.",
                correctAnswer = "is",
                orderIndex = 1
            ),
            listOf(
                Triple("is", "", true),
                Triple("am", "", false),
                Triple("are", "", false)
            )
        )
        addExerciseWithOptions(
            dao,
            ExerciseEntity(
                lessonId = lessonId,
                type = ExerciseType.CONVERSATION.name,
                promptFa = "مکالمه تعاملی با جوجو در کافه: پاسخ مناسب بده یا با جوجو گفت‌وگو کن!",
                targetText = "Hi! How are you today?",
                translationFa = "سلام! امروز حالت چطور است؟",
                grammarTipFa = "می‌توانی بگویی «I am great, thank you!» یا هر جمله دیگری بنویسی.",
                correctAnswer = "I am great, thank you!",
                orderIndex = 2
            ),
            listOf(
                Triple("I am great, thank you!", "", true),
                Triple("Good morning, how are you?", "", true)
            )
        )
        addExerciseWithOptions(
            dao,
            ExerciseEntity(
                lessonId = lessonId,
                type = ExerciseType.MULTIPLE_CHOICE.name,
                promptFa = "کدام گزینه از نظر گرامری صحیح است؟",
                targetText = "They ___ happy.",
                translationFa = "آن‌ها خوشحال هستند.",
                correctAnswer = "are",
                orderIndex = 3
            ),
            listOf(
                Triple("are", "", true),
                Triple("is", "", false),
                Triple("am", "", false)
            )
        )
    }

    private suspend fun seedEnExam1Exercises(dao: CurriculumDao, lessonId: Long) {
        addExerciseWithOptions(
            dao,
            ExerciseEntity(
                lessonId = lessonId,
                type = ExerciseType.MULTIPLE_CHOICE.name,
                promptFa = "سوال آزمون: معادل انگلیسی «از آشنایی با شما خوشوقتم» کدام است؟",
                targetText = "از آشنایی با شما خوشوقتم",
                translationFa = "Nice to meet you",
                correctAnswer = "Nice to meet you",
                orderIndex = 1
            ),
            listOf(
                Triple("Nice to meet you", "", true),
                Triple("Good night", "", false),
                Triple("Where is the coffee?", "", false)
            )
        )
        addExerciseWithOptions(
            dao,
            ExerciseEntity(
                lessonId = lessonId,
                type = ExerciseType.FILL_BLANK.name,
                promptFa = "جمله را کامل کن:",
                targetText = "We ___ learning English.",
                translationFa = "ما در حال یادگیری انگلیسی هستیم.",
                correctAnswer = "are",
                orderIndex = 2
            ),
            listOf(
                Triple("are", "", true),
                Triple("is", "", false),
                Triple("am", "", false)
            )
        )
        addExerciseWithOptions(
            dao,
            ExerciseEntity(
                lessonId = lessonId,
                type = ExerciseType.WORD_ORDER.name,
                promptFa = "کلمات را مرتب کن:",
                targetText = "نام من جوجو است",
                translationFa = "My name is Jojo",
                correctAnswer = "My name is Jojo",
                wordBankPipe = "Jojo|name|My|is",
                orderIndex = 3
            ),
            emptyList()
        )
        addExerciseWithOptions(
            dao,
            ExerciseEntity(
                lessonId = lessonId,
                type = ExerciseType.LISTENING.name,
                promptFa = "بشنو و جمله صحیح را انتخاب کن:",
                targetText = "Good morning my friend",
                translationFa = "صبح بخیر دوست من",
                correctAnswer = "Good morning my friend",
                orderIndex = 4
            ),
            listOf(
                Triple("Good morning my friend", "", true),
                Triple("Good evening everyone", "", false),
                Triple("Thank you very much", "", false)
            )
        )
    }

    private suspend fun seedEnCafeExercises(dao: CurriculumDao, lessonId: Long) {
        addExerciseWithOptions(
            dao,
            ExerciseEntity(
                lessonId = lessonId,
                type = ExerciseType.VOCAB_INTRO.name,
                promptFa = "واژه جدید برای سفارش در کافه:",
                targetText = "Coffee",
                translationFa = "قهوه",
                phoneticHint = "/ˈkɔːfi/",
                grammarTipFa = "برای سفارش مودبانه بگو: «A coffee, please.»",
                imageEmoji = "☕",
                correctAnswer = "Coffee",
                orderIndex = 1
            ),
            emptyList()
        )
        addExerciseWithOptions(
            dao,
            ExerciseEntity(
                lessonId = lessonId,
                type = ExerciseType.IMAGE_MATCH.name,
                promptFa = "کدام گزینه به معنی «آب» است؟",
                targetText = "آب",
                translationFa = "Water",
                correctAnswer = "Water",
                orderIndex = 2
            ),
            listOf(
                Triple("Water", "💧", true),
                Triple("Coffee", "☕", false),
                Triple("Bread", "🥐", false),
                Triple("Tea", "🍵", false)
            )
        )
        addExerciseWithOptions(
            dao,
            ExerciseEntity(
                lessonId = lessonId,
                type = ExerciseType.WORD_ORDER.name,
                promptFa = "جمله «لطفاً یک فنجان چای» را بساز:",
                targetText = "لطفاً یک چای",
                translationFa = "A tea please",
                correctAnswer = "A tea please",
                wordBankPipe = "please|tea|A|water",
                orderIndex = 3
            ),
            emptyList()
        )
        addExerciseWithOptions(
            dao,
            ExerciseEntity(
                lessonId = lessonId,
                type = ExerciseType.CONVERSATION.name,
                promptFa = "سفارش در کافه جغد: به باریستا پاسخ بده!",
                targetText = "Welcome! Would you like coffee or tea?",
                translationFa = "خوش آمدید! قهوه میل دارید یا چای؟",
                grammarTipFa = "پاسخ پیشنهادی: «I would like a coffee, please.»",
                correctAnswer = "I would like a coffee, please.",
                orderIndex = 4
            ),
            listOf(
                Triple("I would like a coffee, please.", "", true),
                Triple("A cup of tea, please.", "", true)
            )
        )
    }

    private suspend fun seedEnTravelExercises(dao: CurriculumDao, lessonId: Long) {
        addExerciseWithOptions(
            dao,
            ExerciseEntity(
                lessonId = lessonId,
                type = ExerciseType.VOCAB_INTRO.name,
                promptFa = "لغت کلیدی سفر:",
                targetText = "Airport",
                translationFa = "فرودگاه",
                phoneticHint = "/ˈerpɔːrt/",
                grammarTipFa = "برای پرسیدن مسیر از «Where is the...» استفاده کن.",
                imageEmoji = "✈️",
                correctAnswer = "Airport",
                orderIndex = 1
            ),
            emptyList()
        )
        addExerciseWithOptions(
            dao,
            ExerciseEntity(
                lessonId = lessonId,
                type = ExerciseType.FILL_BLANK.name,
                promptFa = "سوال پرسیدن آدرس را کامل کن:",
                targetText = "___ is the train station?",
                translationFa = "ایستگاه قطار کجاست؟",
                correctAnswer = "Where",
                orderIndex = 2
            ),
            listOf(
                Triple("Where", "", true),
                Triple("Who", "", false),
                Triple("When", "", false),
                Triple("Why", "", false)
            )
        )
        addExerciseWithOptions(
            dao,
            ExerciseEntity(
                lessonId = lessonId,
                type = ExerciseType.TRANSLATE.name,
                promptFa = "عبارت «ببخشید» را به انگلیسی بنویس:",
                targetText = "ببخشید",
                translationFa = "Excuse me",
                correctAnswer = "Excuse me",
                orderIndex = 3
            ),
            emptyList()
        )
    }

    private suspend fun seedEnDailyExercises(dao: CurriculumDao, lessonId: Long) {
        addExerciseWithOptions(
            dao,
            ExerciseEntity(
                lessonId = lessonId,
                type = ExerciseType.GRAMMAR.name,
                promptFa = "در زمان حال ساده، برای سوم شخص مفرد به فعل s اضافه می‌کنیم:",
                targetText = "He ___ English every day.",
                translationFa = "او هر روز انگلیسی مطالعه می‌کند.",
                grammarTipFa = "برای He/She/It فعل s یا es می‌گیرد: studies / reads.",
                correctAnswer = "studies",
                orderIndex = 1
            ),
            listOf(
                Triple("studies", "", true),
                Triple("study", "", false),
                Triple("studying", "", false)
            )
        )
        addExerciseWithOptions(
            dao,
            ExerciseEntity(
                lessonId = lessonId,
                type = ExerciseType.WORD_ORDER.name,
                promptFa = "جمله «من هر روز مطالعه می‌کنم» را بساز:",
                targetText = "من هر روز مطالعه می‌کنم",
                translationFa = "I study every day",
                correctAnswer = "I study every day",
                wordBankPipe = "every|I|day|study",
                orderIndex = 2
            ),
            emptyList()
        )
    }

    private suspend fun seedGermanLesson1(dao: CurriculumDao, lessonId: Long) {
        addExerciseWithOptions(
            dao,
            ExerciseEntity(
                lessonId = lessonId,
                type = ExerciseType.VOCAB_INTRO.name,
                promptFa = "اولین کلمه آلمانی را بشنو:",
                targetText = "Hallo",
                translationFa = "سلام",
                phoneticHint = "/ˈhalo/",
                grammarTipFa = "کلمه «Hallo» پرکاربردترین سلام دوستانه در آلمان است.",
                imageEmoji = "👋",
                correctAnswer = "Hallo",
                orderIndex = 1
            ),
            emptyList()
        )
        addExerciseWithOptions(
            dao,
            ExerciseEntity(
                lessonId = lessonId,
                type = ExerciseType.MULTIPLE_CHOICE.name,
                promptFa = "معنی «Guten Morgen» چیست؟",
                targetText = "Guten Morgen",
                translationFa = "صبح بخیر",
                correctAnswer = "صبح بخیر",
                orderIndex = 2
            ),
            listOf(
                Triple("صبح بخیر", "", true),
                Triple("شب بخیر", "", false),
                Triple("متشکرم", "", false)
            )
        )
        addExerciseWithOptions(
            dao,
            ExerciseEntity(
                lessonId = lessonId,
                type = ExerciseType.WORD_ORDER.name,
                promptFa = "جمله «حالت چطور است؟» را بساز:",
                targetText = "حالت چطور است؟",
                translationFa = "Wie geht es dir",
                correctAnswer = "Wie geht es dir",
                wordBankPipe = "dir|Wie|es|geht",
                orderIndex = 3
            ),
            emptyList()
        )
    }

    private suspend fun seedGermanLesson2(dao: CurriculumDao, lessonId: Long) {
        addExerciseWithOptions(
            dao,
            ExerciseEntity(
                lessonId = lessonId,
                type = ExerciseType.IMAGE_MATCH.name,
                promptFa = "معادل آلمانی «قهوه» را انتخاب کن:",
                targetText = "قهوه",
                translationFa = "Kaffee",
                correctAnswer = "Kaffee",
                orderIndex = 1
            ),
            listOf(
                Triple("Kaffee", "☕", true),
                Triple("Wasser", "💧", false),
                Triple("Buch", "📘", false)
            )
        )
        addExerciseWithOptions(
            dao,
            ExerciseEntity(
                lessonId = lessonId,
                type = ExerciseType.TRANSLATE.name,
                promptFa = "کلمه «ممنون» به آلمانی چیست؟",
                targetText = "ممنون",
                translationFa = "Danke",
                correctAnswer = "Danke",
                orderIndex = 2
            ),
            emptyList()
        )
    }

    private suspend fun seedFrenchLesson1(dao: CurriculumDao, lessonId: Long) {
        addExerciseWithOptions(
            dao,
            ExerciseEntity(
                lessonId = lessonId,
                type = ExerciseType.VOCAB_INTRO.name,
                promptFa = "اولین واژه فرانسوی:",
                targetText = "Bonjour",
                translationFa = "سلام / روز بخیر",
                phoneticHint = "/bɔ̃.ʒuʁ/",
                grammarTipFa = "در فرانسه همیشه هنگام ورود به مغازه یا کافه «Bonjour» می‌گوییم.",
                imageEmoji = "🥐",
                correctAnswer = "Bonjour",
                orderIndex = 1
            ),
            emptyList()
        )
        addExerciseWithOptions(
            dao,
            ExerciseEntity(
                lessonId = lessonId,
                type = ExerciseType.MULTIPLE_CHOICE.name,
                promptFa = "معنی «Merci beaucoup» چیست؟",
                targetText = "Merci beaucoup",
                translationFa = "خیلی متشکرم",
                correctAnswer = "خیلی متشکرم",
                orderIndex = 2
            ),
            listOf(
                Triple("خیلی متشکرم", "", true),
                Triple("خوش آمدید", "", false),
                Triple("خداحافظ", "", false)
            )
        )
    }

    private suspend fun seedSpanishLesson1(dao: CurriculumDao, lessonId: Long) {
        addExerciseWithOptions(
            dao,
            ExerciseEntity(
                lessonId = lessonId,
                type = ExerciseType.VOCAB_INTRO.name,
                promptFa = "اولین واژه اسپانیایی:",
                targetText = "Hola",
                translationFa = "سلام",
                phoneticHint = "/ˈo.la/",
                grammarTipFa = "حرف H در زبان اسپانیایی تلفظ نمی‌شود؛ بنابراین «اولا» خوانده می‌شود.",
                imageEmoji = "☀️",
                correctAnswer = "Hola",
                orderIndex = 1
            ),
            emptyList()
        )
        addExerciseWithOptions(
            dao,
            ExerciseEntity(
                lessonId = lessonId,
                type = ExerciseType.MULTIPLE_CHOICE.name,
                promptFa = "معنی «Muchas gracias» کدام است؟",
                targetText = "Muchas gracias",
                translationFa = "خیلی ممنون",
                correctAnswer = "خیلی ممنون",
                orderIndex = 2
            ),
            listOf(
                Triple("خیلی ممنون", "", true),
                Triple("اسم من چیست؟", "", false),
                Triple("صبح بخیر", "", false)
            )
        )
    }
}
