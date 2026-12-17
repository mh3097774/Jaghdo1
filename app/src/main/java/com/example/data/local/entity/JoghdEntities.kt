package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class ExerciseType(val persianLabel: String, val iconEmoji: String) {
    VOCAB_INTRO("آموزش لغت", "📖"),
    TRANSLATE("ترجمه", "🔄"),
    MULTIPLE_CHOICE("انتخاب گزینه صحیح", "✅"),
    FILL_BLANK("تکمیل جمله", "✍️"),
    WORD_ORDER("مرتب‌سازی کلمات", "🧩"),
    IMAGE_MATCH("تطبیق کلمه و تصویر", "🖼️"),
    LISTENING("تمرین شنیداری", "🎧"),
    PRONUNCIATION("تمرین تلفظ", "🎙️"),
    CONVERSATION("مکالمه تعاملی", "💬"),
    GRAMMAR("نکته و تمرین گرامر", "📐")
}

@Entity(tableName = "profiles")
data class UserProfileEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fullName: String,
    val email: String,
    val passwordHash: String,
    val role: String = "USER", // "USER" or "ADMIN"
    val selectedLanguageId: Long = 1L,
    val dailyGoalMinutes: Int = 15,
    val levelLabel: String = "مبتدی (A1)",
    val xp: Int = 120,
    val coins: Int = 150,
    val streakDays: Int = 1,
    val longestStreak: Int = 1,
    val hearts: Int = 5,
    val maxHearts: Int = 5,
    val equippedSkinId: String = "skin_classic",
    val avatarEmoji: String = "🦉",
    val notificationsEnabled: Boolean = true,
    val soundEnabled: Boolean = true,
    val uiLanguage: String = "fa",
    val isPrivateProfile: Boolean = false,
    val lastActiveEpochDay: Long = 0L,
    val onboardingCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "languages")
data class LanguageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val code: String,
    val persianName: String,
    val nativeName: String,
    val flagEmoji: String,
    val learnerCountLabel: String,
    val isActive: Boolean = true
)

@Entity(tableName = "courses")
data class CourseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val languageId: Long,
    val title: String,
    val description: String,
    val difficultyLevel: String,
    val orderIndex: Int,
    val isPublished: Boolean = true
)

@Entity(tableName = "units")
data class UnitEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val courseId: Long,
    val title: String,
    val subtitle: String,
    val orderIndex: Int,
    val badgeIcon: String = "🌿",
    val hasExam: Boolean = true
)

@Entity(tableName = "lessons")
data class LessonEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val unitId: Long,
    val title: String,
    val description: String,
    val orderIndex: Int,
    val xpReward: Int = 25,
    val estimatedMinutes: Int = 4,
    val isExam: Boolean = false
)

@Entity(tableName = "exercises")
data class ExerciseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val lessonId: Long,
    val type: String, // ExerciseType.name
    val promptFa: String,
    val targetText: String,
    val translationFa: String,
    val phoneticHint: String = "",
    val grammarTipFa: String = "",
    val imageEmoji: String = "🦉",
    val correctAnswer: String,
    val wordBankPipe: String = "", // Pipe-delimited tokens for WORD_ORDER
    val orderIndex: Int
)

@Entity(tableName = "exercise_options")
data class ExerciseOptionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val exerciseId: Long,
    val text: String,
    val translationFa: String = "",
    val imageEmoji: String = "",
    val isCorrect: Boolean = false,
    val orderIndex: Int = 0
)

@Entity(tableName = "user_progress")
data class UserProgressEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val lessonId: Long,
    val status: String, // LOCKED, UNLOCKED, COMPLETED
    val stars: Int = 0,
    val bestScorePercent: Int = 0,
    val attempts: Int = 0,
    val lastCompletedAt: Long = 0L
)

@Entity(tableName = "vocabulary")
data class VocabularyEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val languageId: Long,
    val word: String,
    val phonetic: String,
    val translationFa: String,
    val exampleSentence: String,
    val exampleTranslationFa: String,
    val category: String,
    val imageEmoji: String = "📘"
)

@Entity(tableName = "review_schedule")
data class ReviewScheduleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val vocabularyId: Long,
    val intervalDays: Int = 1,
    val easeFactor: Float = 2.5f,
    val repetitions: Int = 0,
    val nextReviewAt: Long = System.currentTimeMillis(),
    val lastReviewedAt: Long = 0L,
    val wrongCount: Int = 0
)

@Entity(tableName = "achievements")
data class AchievementEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val code: String,
    val titleFa: String,
    val descriptionFa: String,
    val iconEmoji: String,
    val xpBonus: Int,
    val requirementType: String, // XP, STREAK, LESSONS, REVIEWS
    val requirementTarget: Int
)

@Entity(tableName = "user_achievements")
data class UserAchievementEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val achievementId: Long,
    val unlockedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "daily_activity")
data class DailyActivityEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val dateEpochDay: Long,
    val xpEarned: Int = 0,
    val lessonsCompleted: Int = 0,
    val minutesPracticed: Int = 0,
    val dailyMissionClaimed: Boolean = false
)

@Entity(tableName = "leaderboard")
data class LeaderboardEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val displayName: String,
    val avatarEmoji: String,
    val leagueName: String,
    val weeklyXp: Int,
    val streakDays: Int,
    val isFriend: Boolean = false,
    val isCurrentUser: Boolean = false
)

@Entity(tableName = "shop_items")
data class ShopItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val code: String,
    val titleFa: String,
    val descriptionFa: String,
    val category: String, // SKIN, POWERUP
    val priceCoins: Int,
    val iconEmoji: String
)

@Entity(tableName = "user_inventory")
data class UserInventoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val shopItemCode: String,
    val purchasedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long? = null,
    val titleFa: String,
    val bodyFa: String,
    val type: String = "SYSTEM",
    val isRead: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "mistakes")
data class MistakeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val exerciseId: Long,
    val promptFa: String,
    val targetText: String,
    val correctAnswer: String,
    val userAnswer: String,
    val timestamp: Long = System.currentTimeMillis(),
    val resolved: Boolean = false
)
