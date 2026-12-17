package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.*
import com.example.ui.components.JoghdElevatedCard
import com.example.ui.components.JoghdPrimaryButton
import com.example.ui.components.JojoMascotBadge
import com.example.ui.theme.*

@Composable
fun HomeDashboardScreen(
    user: UserProfileEntity,
    selectedLanguage: LanguageEntity?,
    nextLesson: LessonEntity?,
    completedLessonsCount: Int,
    totalLessonsCount: Int,
    dueReviewsCount: Int,
    activeMistakesCount: Int,
    todayActivity: DailyActivityEntity?,
    recentActivities: List<DailyActivityEntity>,
    onStartNextLesson: (Long) -> Unit,
    onOpenPath: () -> Unit,
    onOpenSmartReview: () -> Unit,
    onOpenConversation: () -> Unit,
    onOpenShop: () -> Unit
) {
    val todayLessons = todayActivity?.lessonsCompleted ?: 0
    val missionDone = todayActivity?.dailyMissionClaimed == true || todayLessons >= 1

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Personal Greeting + Jojo Hero Banner
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = ForestGreen,
            shadowElevation = 4.dp
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            listOf(ForestGreenDark, ForestGreen, Color(0xFF1F634A))
                        )
                    )
                    .padding(18.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    JojoMascotBadge(
                        equippedSkinId = user.equippedSkinId,
                        size = 80.dp
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "سلام ${user.fullName}!",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Cream
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "جوجو کنارت است • سطح ${user.levelLabel}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Mint
                        )
                        Spacer(Modifier.height(10.dp))
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = ForestGreenDark.copy(alpha = 0.65f)
                        ) {
                            Text(
                                text = "«هر روز، یک قدم جلوتر» • هدف روزانه: ${user.dailyGoalMinutes} دقیقه",
                                style = MaterialTheme.typography.labelSmall,
                                color = Gold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }

        // Continue Last Lesson Hero Card
        JoghdElevatedCard(
            containerColor = CardWhite,
            borderColor = PrimaryGreen.copy(alpha = 0.5f)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "ادامه مسیر ${selectedLanguage?.persianName ?: "انگلیسی"} ${selectedLanguage?.flagEmoji ?: "🇬🇧"}",
                        style = MaterialTheme.typography.labelMedium,
                        color = PrimaryGreenPressed
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = nextLesson?.title ?: "همه درس‌های فعلی کامل شد!",
                        style = MaterialTheme.typography.titleLarge,
                        color = ForestGreen
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = nextLesson?.description ?: "می‌توانی درس‌ها را مرور کنی یا زبان جدیدی انتخاب کنی.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
                Spacer(Modifier.width(10.dp))
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MintSoft,
                    modifier = Modifier.size(56.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(if (nextLesson?.isExam == true) "🏆" else "📘", fontSize = 26.sp)
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            val progressFraction = if (totalLessonsCount == 0) 0f else completedLessonsCount.toFloat() / totalLessonsCount
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LinearProgressIndicator(
                    progress = { progressFraction },
                    modifier = Modifier
                        .weight(1f)
                        .height(10.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    color = PrimaryGreen,
                    trackColor = MintSoft
                )
                Text(
                    text = "$completedLessonsCount / $totalLessonsCount درس",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }
            Spacer(Modifier.height(14.dp))
            JoghdPrimaryButton(
                text = if (nextLesson != null) "شروع درس (+${nextLesson.xpReward} XP)" else "مشاهده مسیر یادگیری",
                onClick = {
                    if (nextLesson != null) onStartNextLesson(nextLesson.id) else onOpenPath()
                },
                modifier = Modifier.fillMaxWidth(),
                testTag = "continue_lesson_button"
            )
        }

        // Daily Mission & Reward Chest
        JoghdElevatedCard(
            containerColor = if (missionDone) GoldSoft.copy(alpha = 0.65f) else CardWhite,
            borderColor = Gold.copy(alpha = 0.7f)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Gold.copy(alpha = 0.25f),
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(if (missionDone) "🎁" else "🎯", fontSize = 24.sp)
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "مأموریت روزانه",
                        style = MaterialTheme.typography.titleMedium,
                        color = ForestGreen
                    )
                    Text(
                        text = if (missionDone) {
                            "آفرین! مأموریت امروز تکمیل شد و ۲۵ سکه پاداش گرفتی."
                        } else {
                            "امروز ۱ درس را به پایان برسان تا صندوق پاداش ۲۵ سکه‌ای باز شود."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (missionDone) PrimaryGreen else GoldSoft
                ) {
                    Text(
                        text = if (missionDone) "تکمیل ✓" else "$todayLessons / 1",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (missionDone) Color.White else ForestGreenDark,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }

        // Quick Actions Grid: Smart SRS Review, Interactive Conversation, Shop
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            JoghdElevatedCard(
                onClick = onOpenSmartReview,
                modifier = Modifier
                    .weight(1f)
                    .testTag("smart_review_card"),
                containerColor = MintSoft
            ) {
                Text("🧠", fontSize = 24.sp)
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "مرور هوشمند",
                    style = MaterialTheme.typography.titleMedium,
                    color = ForestGreen
                )
                Text(
                    text = "$dueReviewsCount لغت آماده مرور • $activeMistakesCount اشتباه",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }

            JoghdElevatedCard(
                onClick = onOpenConversation,
                modifier = Modifier
                    .weight(1f)
                    .testTag("conversation_tutor_card"),
                containerColor = SkyInfoSoft
            ) {
                Text("💬", fontSize = 24.sp)
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "مکالمه با جوجو",
                    style = MaterialTheme.typography.titleMedium,
                    color = ForestGreen
                )
                Text(
                    text = "تمرین گفت‌وگوی تعاملی و گرامر",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }

        // Stats Snapshot + Weekly Activity Canvas
        JoghdElevatedCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "عملکرد هفته اخیر",
                    style = MaterialTheme.typography.titleMedium,
                    color = ForestGreen
                )
                TextButton(onClick = onOpenShop) {
                    Text("فروشگاه جوجو (${user.coins} 🪙)")
                }
            }
            Spacer(Modifier.height(8.dp))
            WeeklyXpBarChart(
                activities = recentActivities,
                todayXp = user.xp
            )
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                MiniMetric("زنجیره فعلی", "${user.streakDays} روز 🔥")
                MiniMetric("رکورد زنجیره", "${user.longestStreak} روز 🏅")
                MiniMetric("کل XP", "${user.xp} ⚡")
            }
        }
    }
}

@Composable
private fun MiniMetric(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleSmall, color = ForestGreen, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
    }
}

@Composable
private fun WeeklyXpBarChart(
    activities: List<DailyActivityEntity>,
    todayXp: Int
) {
    val barValues = List(7) { idx ->
        activities.getOrNull(idx)?.xpEarned?.coerceAtLeast(10)
            ?: if (idx == 0) todayXp.coerceAtMost(120).coerceAtLeast(25) else (15 + idx * 7)
    }.reversed()
    val maxVal = (barValues.maxOrNull() ?: 100).coerceAtLeast(40)

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(92.dp)
            .padding(horizontal = 8.dp)
    ) {
        val count = barValues.size
        val slotWidth = size.width / count
        val barWidth = slotWidth * 0.45f
        barValues.forEachIndexed { idx, value ->
            val ratio = (value.toFloat() / maxVal).coerceIn(0.12f, 1f)
            val barHeight = size.height * 0.8f * ratio
            val x = idx * slotWidth + (slotWidth - barWidth) / 2f
            val y = size.height - barHeight
            drawRoundRect(
                color = if (idx == count - 1) PrimaryGreen else Mint,
                topLeft = Offset(x, y),
                size = Size(barWidth, barHeight),
                cornerRadius = CornerRadius(12f, 12f)
            )
        }
    }
}
