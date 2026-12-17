package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ai.AiTutorReply
import com.example.data.local.entity.MistakeEntity
import com.example.data.local.entity.ReviewScheduleEntity
import com.example.data.local.entity.VocabularyEntity
import com.example.ui.components.JoghdElevatedCard
import com.example.ui.components.JoghdPrimaryButton
import com.example.ui.components.JojoMascotBadge
import com.example.ui.components.LtrTargetText
import com.example.ui.theme.*

@Composable
fun SmartReviewScreen(
    vocabulary: List<VocabularyEntity>,
    reviews: List<ReviewScheduleEntity>,
    mistakes: List<MistakeEntity>,
    equippedSkinId: String,
    aiReply: AiTutorReply?,
    initialTab: Int = 0,
    onSpeak: (String) -> Unit,
    onSubmitSrsReview: (vocabId: Long, quality: Int) -> Unit,
    onResolveMistake: (Long) -> Unit,
    onSendConversation: (message: String, topic: String) -> Unit
) {
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab) }

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 12.dp)) {
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = CardWhite,
            contentColor = ForestGreen
        ) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("مرور لغات") })
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("اشتباهات (${mistakes.size})") })
            Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("مکالمه آزاد") })
        }

        Spacer(Modifier.height(14.dp))

        when (selectedTab) {
            0 -> SrsFlashcardTab(
                vocabulary = vocabulary,
                reviews = reviews,
                onSpeak = onSpeak,
                onSubmitSrsReview = onSubmitSrsReview
            )
            1 -> MistakesTab(
                mistakes = mistakes,
                onResolveMistake = onResolveMistake
            )
            2 -> FreeConversationTab(
                equippedSkinId = equippedSkinId,
                aiReply = aiReply,
                onSpeak = onSpeak,
                onSend = onSendConversation
            )
        }
    }
}

@Composable
private fun SrsFlashcardTab(
    vocabulary: List<VocabularyEntity>,
    reviews: List<ReviewScheduleEntity>,
    onSpeak: (String) -> Unit,
    onSubmitSrsReview: (Long, Int) -> Unit
) {
    val reviewMap = remember(reviews) { reviews.associateBy { it.vocabularyId } }
    val now = System.currentTimeMillis()
    val orderedCards = remember(vocabulary, reviewMap) {
        vocabulary.sortedBy { vocab ->
            val r = reviewMap[vocab.id]
            if (r == null) 0L else r.nextReviewAt
        }
    }
    var cardIndex by remember { mutableIntStateOf(0) }
    var revealed by remember(cardIndex, orderedCards) { mutableStateOf(false) }

    if (orderedCards.isEmpty()) {
        JoghdElevatedCard {
            Text("لغتی برای این زبان ثبت نشده است.", style = MaterialTheme.typography.bodyMedium)
        }
        return
    }

    val currentCard = orderedCards[cardIndex % orderedCards.size]
    val schedule = reviewMap[currentCard.id]
    val isDue = schedule == null || schedule.nextReviewAt <= now

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        JoghdElevatedCard(containerColor = if (isDue) MintSoft else CardWhite) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isDue) "🕒 آماده مرور (تکرار فاصله‌دار)" else "✅ مرور شده (تکرار بعدی: ${schedule?.intervalDays ?: 1} روز)",
                    style = MaterialTheme.typography.labelMedium,
                    color = ForestGreen
                )
                Text(
                    text = currentCard.category,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }
            Spacer(Modifier.height(16.dp))
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(currentCard.imageEmoji, fontSize = 46.sp)
                Spacer(Modifier.height(8.dp))
                LtrTargetText(
                    text = currentCard.word,
                    style = MaterialTheme.typography.displayLarge,
                    color = ForestGreen
                )
                LtrTargetText(
                    text = currentCard.phonetic,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMuted
                )
                Spacer(Modifier.height(10.dp))
                FilledTonalButton(
                    onClick = { onSpeak(currentCard.word) },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "شنیدن تلفظ")
                    Spacer(Modifier.width(6.dp))
                    Text("شنیدن تلفظ")
                }
            }

            if (revealed) {
                HorizontalDivider(modifier = Modifier.padding(vertical = 14.dp))
                Text(
                    text = "معنی: ${currentCard.translationFa}",
                    style = MaterialTheme.typography.headlineMedium,
                    color = PrimaryGreenPressed
                )
                Spacer(Modifier.height(8.dp))
                LtrTargetText(
                    text = currentCard.exampleSentence,
                    style = MaterialTheme.typography.titleMedium,
                    color = ForestGreen
                )
                Text(
                    text = currentCard.exampleTranslationFa,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }

        if (!revealed) {
            JoghdPrimaryButton(
                text = "نمایش معنی و مثال",
                onClick = { revealed = true },
                modifier = Modifier.fillMaxWidth(),
                testTag = "srs_reveal_button"
            )
        } else {
            Text(
                text = "چقدر این لغت را به خاطر داشتی؟",
                style = MaterialTheme.typography.labelLarge,
                color = ForestGreen
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        onSubmitSrsReview(currentCard.id, 1)
                        cardIndex = (cardIndex + 1) % orderedCards.size
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = HeartCoral),
                    modifier = Modifier.weight(1f).heightIn(min = 52.dp)
                ) { Text("سخت بود") }

                Button(
                    onClick = {
                        onSubmitSrsReview(currentCard.id, 3)
                        cardIndex = (cardIndex + 1) % orderedCards.size
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StreakAmber),
                    modifier = Modifier.weight(1f).heightIn(min = 52.dp)
                ) { Text("خوب بود") }

                Button(
                    onClick = {
                        onSubmitSrsReview(currentCard.id, 5)
                        cardIndex = (cardIndex + 1) % orderedCards.size
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                    modifier = Modifier.weight(1f).heightIn(min = 52.dp)
                ) { Text("آسان (+۱۰ XP)") }
            }
        }
    }
}

@Composable
private fun MistakesTab(
    mistakes: List<MistakeEntity>,
    onResolveMistake: (Long) -> Unit
) {
    if (mistakes.isEmpty()) {
        JoghdElevatedCard(containerColor = MintSoft) {
            Text("آفرین! هیچ اشتباه ثبت‌شده بدون مروری نداری 🎉", style = MaterialTheme.typography.titleMedium, color = ForestGreen)
            Spacer(Modifier.height(4.dp))
            Text("هر زمان در درس‌ها اشتباهی رخ دهد، اینجا برای تمرین مجدد ذخیره می‌شود.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }
        return
    }

    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items(mistakes, key = { it.id }) { m ->
            JoghdElevatedCard {
                Text(m.promptFa, style = MaterialTheme.typography.titleSmall, color = ForestGreen)
                Spacer(Modifier.height(4.dp))
                Text("پاسخ شما: ${m.userAnswer}", style = MaterialTheme.typography.bodySmall, color = HeartCoral)
                Text("پاسخ صحیح: ${m.correctAnswer}", style = MaterialTheme.typography.bodyMedium, color = PrimaryGreenPressed)
                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = { onResolveMistake(m.id) },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("تمرین کردم و یاد گرفتم ✓")
                }
            }
        }
    }
}

@Composable
private fun FreeConversationTab(
    equippedSkinId: String,
    aiReply: AiTutorReply?,
    onSpeak: (String) -> Unit,
    onSend: (String, String) -> Unit
) {
    var message by remember { mutableStateOf("") }
    var selectedTopic by remember { mutableStateOf("کافه و سفارش") }
    val topics = listOf("کافه و سفارش", "سفر و فرودگاه", "احوال‌پرسی روزمره")

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = GoldSoft,
            border = BorderStroke(1.dp, Gold)
        ) {
            Text(
                text = "حالت معلم هوشمند آفلاین: پاسخ‌های نمونه ارائه می‌شوند. برای گفت‌وگوی زنده هوش مصنوعی، Firebase AI Logic را فعال کنید.",
                style = MaterialTheme.typography.bodySmall,
                color = ForestGreenDark,
                modifier = Modifier.padding(12.dp)
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            topics.forEach { topic ->
                FilterChip(
                    selected = selectedTopic == topic,
                    onClick = { selectedTopic = topic },
                    label = { Text(topic) },
                    modifier = Modifier.heightIn(min = 48.dp)
                )
            }
        }

        JoghdElevatedCard(containerColor = MintSoft) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                JojoMascotBadge(equippedSkinId = equippedSkinId, size = 56.dp)
                Column {
                    Text("موضوع: $selectedTopic", style = MaterialTheme.typography.titleSmall, color = ForestGreen)
                    Text("یک جمله به زبان مقصد بنویس تا جوجو پاسخت را بدهد.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
            }
        }

        if (aiReply != null) {
            JoghdElevatedCard {
                LtrTargetText(text = aiReply.targetLanguageReply, style = MaterialTheme.typography.titleLarge, color = ForestGreen)
                Spacer(Modifier.height(4.dp))
                Text(aiReply.persianTranslation, style = MaterialTheme.typography.bodyMedium, color = PrimaryGreenPressed)
                Spacer(Modifier.height(6.dp))
                Text(aiReply.coachingTipFa, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                Spacer(Modifier.height(8.dp))
                TextButton(onClick = { onSpeak(aiReply.targetLanguageReply) }) {
                    Text("🔊 شنیدن پاسخ جوجو")
                }
            }
        }

        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            OutlinedTextField(
                value = message,
                onValueChange = { message = it },
                placeholder = { Text("Hello Jojo, I would like a coffee...") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            )
        }
        JoghdPrimaryButton(
            text = "ارسال به جوجو",
            enabled = message.isNotBlank(),
            onClick = {
                onSend(message, selectedTopic)
                message = ""
            },
            modifier = Modifier.fillMaxWidth()
        )
    }
}
