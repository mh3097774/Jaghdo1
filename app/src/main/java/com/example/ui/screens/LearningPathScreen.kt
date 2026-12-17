package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.*
import com.example.ui.components.JoghdElevatedCard
import com.example.ui.theme.*

@Composable
fun LearningPathScreen(
    selectedLanguage: LanguageEntity?,
    courses: List<CourseEntity>,
    units: List<UnitEntity>,
    lessons: List<LessonEntity>,
    progressMap: Map<Long, UserProgressEntity>,
    onStartLesson: (Long) -> Unit,
    onLockedLessonClick: () -> Unit
) {
    val langCourses = remember(courses, selectedLanguage) {
        courses.filter { it.languageId == selectedLanguage?.id }
    }
    val activeCourse = langCourses.firstOrNull()
    val courseUnits = remember(units, activeCourse) {
        units.filter { it.courseId == activeCourse?.id }.sortedBy { it.orderIndex }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            JoghdElevatedCard(containerColor = ForestGreen) {
                Text(
                    text = "${selectedLanguage?.flagEmoji ?: "🇬🇧"} ${activeCourse?.title ?: "مسیر یادگیری"}",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Cream
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = activeCourse?.description ?: "فصل‌ها و درس‌ها را به ترتیب کامل کن",
                    style = MaterialTheme.typography.bodySmall,
                    color = Mint
                )
                Spacer(Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = ForestGreenDark
                ) {
                    Text(
                        text = "سطح دوره: ${activeCourse?.difficultyLevel ?: "A1"}",
                        style = MaterialTheme.typography.labelMedium,
                        color = Gold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
        }

        if (courseUnits.isEmpty()) {
            item {
                JoghdElevatedCard {
                    Text(
                        text = "هنوز فصلی برای این زبان تعریف نشده است. از پنل مدیریت می‌توانید فصل و درس اضافه کنید.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }
        }

        items(courseUnits, key = { it.id }) { unit ->
            val unitLessons = lessons.filter { it.unitId == unit.id }.sortedBy { it.orderIndex }
            val completedInUnit = unitLessons.count { progressMap[it.id]?.status == "COMPLETED" }
            val unitRatio = if (unitLessons.isEmpty()) 0f else completedInUnit.toFloat() / unitLessons.size

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                // Unit Banner
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MintSoft,
                    border = BorderStroke(1.5.dp, Mint),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Text(unit.badgeIcon, fontSize = 28.sp)
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text(unit.title, style = MaterialTheme.typography.titleLarge, color = ForestGreen)
                                    Text(unit.subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                }
                            }
                            Text(
                                text = "${(unitRatio * 100).toInt()}%",
                                style = MaterialTheme.typography.titleMedium,
                                color = PrimaryGreenPressed,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        LinearProgressIndicator(
                            progress = { unitRatio },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(8.dp)),
                            color = PrimaryGreen,
                            trackColor = CardWhite
                        )
                    }
                }

                // Stepped Lesson Nodes
                unitLessons.forEachIndexed { idx, lesson ->
                    val status = progressMap[lesson.id]?.status ?: if (idx == 0 && unit.orderIndex == 1) "UNLOCKED" else "LOCKED"
                    val stars = progressMap[lesson.id]?.stars ?: 0
                    val isCompleted = status == "COMPLETED"
                    val isUnlocked = status == "UNLOCKED" || isCompleted
                    val horizontalBias = when (idx % 3) {
                        0 -> 0.dp
                        1 -> 20.dp
                        else -> (-20).dp
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp)
                    ) {
                        Surface(
                            onClick = {
                                if (isUnlocked) onStartLesson(lesson.id) else onLockedLessonClick()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .offset(x = horizontalBias)
                                .testTag("lesson_node_${lesson.id}"),
                            shape = RoundedCornerShape(18.dp),
                            color = when {
                                lesson.isExam && isUnlocked -> GoldSoft
                                isCompleted -> CardWhite
                                isUnlocked -> CardWhite
                                else -> CreamWarm
                            },
                            border = BorderStroke(
                                width = if (isUnlocked) 2.dp else 1.dp,
                                color = when {
                                    lesson.isExam && isUnlocked -> Gold
                                    isCompleted -> PrimaryGreen
                                    isUnlocked -> ForestGreen
                                    else -> BorderSoft
                                }
                            ),
                            shadowElevation = if (isUnlocked) 3.dp else 0.dp
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = when {
                                        isCompleted -> PrimaryGreen
                                        lesson.isExam && isUnlocked -> Gold
                                        isUnlocked -> ForestGreen
                                        else -> BorderSoft
                                    },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = when {
                                                !isUnlocked -> "🔒"
                                                lesson.isExam -> "🏆"
                                                isCompleted -> "✓"
                                                else -> "▶"
                                            },
                                            color = if (isUnlocked) Color.White else TextMuted,
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(
                                            text = lesson.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = if (isUnlocked) ForestGreen else TextMuted
                                        )
                                        if (lesson.isExam) {
                                            Surface(shape = RoundedCornerShape(6.dp), color = Gold) {
                                                Text(
                                                    "آزمون",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = ForestGreenDark,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        text = lesson.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (isUnlocked) TextSecondary else TextMuted
                                    )
                                }

                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "+${lesson.xpReward} XP",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (isUnlocked) GoldDark else TextMuted
                                    )
                                    if (isCompleted) {
                                        Text(
                                            text = "⭐".repeat(stars.coerceIn(1, 3)),
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
