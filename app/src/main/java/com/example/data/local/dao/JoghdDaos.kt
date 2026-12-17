package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.local.entity.*
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM profiles WHERE id = :id LIMIT 1")
    fun observeUser(id: Long): Flow<UserProfileEntity?>

    @Query("SELECT * FROM profiles WHERE id = :id LIMIT 1")
    suspend fun getUserById(id: Long): UserProfileEntity?

    @Query("SELECT * FROM profiles WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): UserProfileEntity?

    @Query("SELECT * FROM profiles ORDER BY xp DESC")
    fun observeAllUsers(): Flow<List<UserProfileEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserProfileEntity): Long

    @Update
    suspend fun updateUser(user: UserProfileEntity)

    @Query("UPDATE profiles SET passwordHash = :newHash WHERE email = :email")
    suspend fun updatePasswordByEmail(email: String, newHash: String): Int

    @Query("DELETE FROM profiles WHERE id = :id")
    suspend fun deleteUserById(id: Long)
}

@Dao
interface CurriculumDao {
    @Query("SELECT * FROM languages ORDER BY id ASC")
    fun observeLanguages(): Flow<List<LanguageEntity>>

    @Query("SELECT * FROM languages WHERE id = :id LIMIT 1")
    suspend fun getLanguageById(id: Long): LanguageEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLanguage(language: LanguageEntity): Long

    @Update
    suspend fun updateLanguage(language: LanguageEntity)

    @Delete
    suspend fun deleteLanguage(language: LanguageEntity)

    @Query("SELECT * FROM courses WHERE languageId = :languageId ORDER BY orderIndex ASC")
    fun observeCoursesForLanguage(languageId: Long): Flow<List<CourseEntity>>

    @Query("SELECT * FROM courses ORDER BY languageId ASC, orderIndex ASC")
    fun observeAllCourses(): Flow<List<CourseEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCourse(course: CourseEntity): Long

    @Update
    suspend fun updateCourse(course: CourseEntity)

    @Delete
    suspend fun deleteCourse(course: CourseEntity)

    @Query("SELECT * FROM units WHERE courseId = :courseId ORDER BY orderIndex ASC")
    fun observeUnitsForCourse(courseId: Long): Flow<List<UnitEntity>>

    @Query("SELECT * FROM units ORDER BY courseId ASC, orderIndex ASC")
    fun observeAllUnits(): Flow<List<UnitEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUnit(unit: UnitEntity): Long

    @Update
    suspend fun updateUnit(unit: UnitEntity)

    @Delete
    suspend fun deleteUnit(unit: UnitEntity)

    @Query("SELECT * FROM lessons WHERE unitId = :unitId ORDER BY orderIndex ASC")
    fun observeLessonsForUnit(unitId: Long): Flow<List<LessonEntity>>

    @Query("SELECT * FROM lessons ORDER BY unitId ASC, orderIndex ASC")
    fun observeAllLessons(): Flow<List<LessonEntity>>

    @Query("SELECT * FROM lessons WHERE id = :lessonId LIMIT 1")
    suspend fun getLessonById(lessonId: Long): LessonEntity?

    @Query("SELECT l.* FROM lessons l INNER JOIN units u ON l.unitId = u.id INNER JOIN courses c ON u.courseId = c.id WHERE c.languageId = :languageId ORDER BY c.orderIndex ASC, u.orderIndex ASC, l.orderIndex ASC")
    suspend fun getOrderedLessonsForLanguage(languageId: Long): List<LessonEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLesson(lesson: LessonEntity): Long

    @Update
    suspend fun updateLesson(lesson: LessonEntity)

    @Delete
    suspend fun deleteLesson(lesson: LessonEntity)

    @Query("SELECT * FROM exercises WHERE lessonId = :lessonId ORDER BY orderIndex ASC")
    fun observeExercisesForLesson(lessonId: Long): Flow<List<ExerciseEntity>>

    @Query("SELECT * FROM exercises WHERE lessonId = :lessonId ORDER BY orderIndex ASC")
    suspend fun getExercisesForLesson(lessonId: Long): List<ExerciseEntity>

    @Query("SELECT * FROM exercises ORDER BY lessonId ASC, orderIndex ASC")
    fun observeAllExercises(): Flow<List<ExerciseEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExercise(exercise: ExerciseEntity): Long

    @Update
    suspend fun updateExercise(exercise: ExerciseEntity)

    @Delete
    suspend fun deleteExercise(exercise: ExerciseEntity)

    @Query("SELECT * FROM exercise_options WHERE exerciseId = :exerciseId ORDER BY orderIndex ASC")
    suspend fun getOptionsForExercise(exerciseId: Long): List<ExerciseOptionEntity>

    @Query("SELECT * FROM exercise_options WHERE exerciseId IN (:exerciseIds) ORDER BY orderIndex ASC")
    suspend fun getOptionsForExercises(exerciseIds: List<Long>): List<ExerciseOptionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOptions(options: List<ExerciseOptionEntity>)

    @Query("DELETE FROM exercise_options WHERE exerciseId = :exerciseId")
    suspend fun deleteOptionsForExercise(exerciseId: Long)
}

@Dao
interface ProgressDao {
    @Query("SELECT * FROM user_progress WHERE userId = :userId")
    fun observeProgressForUser(userId: Long): Flow<List<UserProgressEntity>>

    @Query("SELECT * FROM user_progress WHERE userId = :userId AND lessonId = :lessonId LIMIT 1")
    suspend fun getLessonProgress(userId: Long, lessonId: Long): UserProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProgress(progress: UserProgressEntity)

    @Query("SELECT * FROM daily_activity WHERE userId = :userId ORDER BY dateEpochDay DESC")
    fun observeDailyActivity(userId: Long): Flow<List<DailyActivityEntity>>

    @Query("SELECT * FROM daily_activity WHERE userId = :userId AND dateEpochDay = :epochDay LIMIT 1")
    suspend fun getDailyActivityForDay(userId: Long, epochDay: Long): DailyActivityEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyActivity(activity: DailyActivityEntity)

    @Query("SELECT * FROM mistakes WHERE userId = :userId AND resolved = 0 ORDER BY timestamp DESC")
    fun observeActiveMistakes(userId: Long): Flow<List<MistakeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMistake(mistake: MistakeEntity)

    @Query("UPDATE mistakes SET resolved = 1 WHERE id = :mistakeId")
    suspend fun resolveMistake(mistakeId: Long)
}

@Dao
interface VocabularySrsDao {
    @Query("SELECT * FROM vocabulary WHERE languageId = :languageId ORDER BY id ASC")
    fun observeVocabulary(languageId: Long): Flow<List<VocabularyEntity>>

    @Query("SELECT * FROM vocabulary ORDER BY id ASC")
    fun observeAllVocabulary(): Flow<List<VocabularyEntity>>

    @Query("SELECT * FROM vocabulary WHERE languageId = :languageId")
    suspend fun getVocabularyByLanguage(languageId: Long): List<VocabularyEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVocabulary(vocab: VocabularyEntity): Long

    @Delete
    suspend fun deleteVocabulary(vocab: VocabularyEntity)

    @Query("SELECT * FROM review_schedule WHERE userId = :userId")
    fun observeReviewsForUser(userId: Long): Flow<List<ReviewScheduleEntity>>

    @Query("SELECT * FROM review_schedule WHERE userId = :userId AND vocabularyId = :vocabId LIMIT 1")
    suspend fun getReview(userId: Long, vocabId: Long): ReviewScheduleEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertReview(review: ReviewScheduleEntity)
}

@Dao
interface GamificationDao {
    @Query("SELECT * FROM achievements ORDER BY id ASC")
    fun observeAchievements(): Flow<List<AchievementEntity>>

    @Query("SELECT * FROM achievements")
    suspend fun getAllAchievements(): List<AchievementEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAchievement(achievement: AchievementEntity): Long

    @Query("SELECT * FROM user_achievements WHERE userId = :userId")
    fun observeUserAchievements(userId: Long): Flow<List<UserAchievementEntity>>

    @Query("SELECT * FROM user_achievements WHERE userId = :userId AND achievementId = :achievementId LIMIT 1")
    suspend fun getUserAchievement(userId: Long, achievementId: Long): UserAchievementEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserAchievement(ua: UserAchievementEntity)

    @Query("SELECT * FROM leaderboard ORDER BY weeklyXp DESC")
    fun observeLeaderboard(): Flow<List<LeaderboardEntity>>

    @Query("SELECT * FROM leaderboard WHERE userId = :userId AND isCurrentUser = 1 LIMIT 1")
    suspend fun getCurrentUserLeaderboardEntry(userId: Long): LeaderboardEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLeaderboardEntry(entry: LeaderboardEntity)

    @Query("UPDATE leaderboard SET isFriend = :isFriend WHERE id = :entryId")
    suspend fun toggleFriend(entryId: Long, isFriend: Boolean)

    @Query("SELECT * FROM shop_items ORDER BY priceCoins ASC")
    fun observeShopItems(): Flow<List<ShopItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertShopItem(item: ShopItemEntity): Long

    @Query("SELECT * FROM user_inventory WHERE userId = :userId")
    fun observeUserInventory(userId: Long): Flow<List<UserInventoryEntity>>

    @Query("SELECT * FROM user_inventory WHERE userId = :userId AND shopItemCode = :code LIMIT 1")
    suspend fun getInventoryItem(userId: Long, code: String): UserInventoryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInventoryItem(item: UserInventoryEntity)

    @Query("SELECT * FROM notifications WHERE userId IS NULL OR userId = :userId ORDER BY createdAt DESC")
    fun observeNotifications(userId: Long): Flow<List<NotificationEntity>>

    @Query("SELECT * FROM notifications ORDER BY createdAt DESC")
    fun observeAllNotifications(): Flow<List<NotificationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: NotificationEntity): Long

    @Query("UPDATE notifications SET isRead = 1 WHERE id = :id")
    suspend fun markNotificationRead(id: Long)
}
