package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.local.dao.*
import com.example.data.local.entity.*

@Database(
    entities = [
        UserProfileEntity::class,
        LanguageEntity::class,
        CourseEntity::class,
        UnitEntity::class,
        LessonEntity::class,
        ExerciseEntity::class,
        ExerciseOptionEntity::class,
        UserProgressEntity::class,
        VocabularyEntity::class,
        ReviewScheduleEntity::class,
        AchievementEntity::class,
        UserAchievementEntity::class,
        DailyActivityEntity::class,
        LeaderboardEntity::class,
        ShopItemEntity::class,
        UserInventoryEntity::class,
        NotificationEntity::class,
        MistakeEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class JoghdDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun curriculumDao(): CurriculumDao
    abstract fun progressDao(): ProgressDao
    abstract fun vocabularySrsDao(): VocabularySrsDao
    abstract fun gamificationDao(): GamificationDao

    companion object {
        @Volatile
        private var INSTANCE: JoghdDatabase? = null

        fun getInstance(context: Context): JoghdDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    JoghdDatabase::class.java,
                    "joghd_language_db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
