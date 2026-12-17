package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.ai.AiTutorReply
import com.example.data.local.LessonCompletionResult
import com.example.data.local.entity.ExerciseEntity
import com.example.data.local.entity.ExerciseOptionEntity
import com.example.data.local.entity.ExerciseType
import com.example.ui.LessonSessionUiState
import com.example.ui.components.JoghdElevatedCard
import com.example.ui.components.JoghdPrimaryButton
import com.example.ui.components.JojoMascotBadge
import com.example.ui.components.LtrTargetText
import com.example.ui.theme.*

@Composable
fun LessonEngineScreen(
    session: LessonSessionUiState,
    hearts: Int,
    equippedSkinId: String,
    languageCode: String,
    aiReply: AiTutorReply?,
    onSpeak: (String, Boolean) -> Unit,
    onAskConversationReply: (userMessage: String, topic: String) -> Unit,
    onCheckOutcome: (ExerciseEntity, Boolean, String) -> Unit,
    onAdvance: () -> Unit,
    onRefillHeart: () -> Unit,
    onClose: () -> Unit
) {
    BackHandler { onClose() }

    val bundle = session.bundle
    val completion = session.completionResult

    if (session.isLoading) {
        Box(modifier = Modifier.fillMaxSize().background(Cream), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = PrimaryGreen)
        }
        return
    }

    if (completion != null) {
        LessonRewardCelebration(
            lessonTitle = bundle?.lesson?.title.orEmpty(),
            result = completion,
            equippedSkinId = equippedSkinId,
            onDone = onClose
        )
        return
    }

    if (bundle == null || bundle.exercises.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Cream)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            JoghdElevatedCard {
                Text("تمرینی برای این درس یافت نشد.", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(12.dp))
                JoghdPrimaryButton(text = "بازگشت", onClick = onClose, modifier = Modifier.fillMaxWidth())
            }
        }
        return
    }

    val currentItem = bundle.exercises.getOrNull(session.currentIndex) ?: return
    val exercise = currentItem.exercise
    val options = currentItem.options
    val exType = remember(exercise.type) {
        ExerciseType.entries.firstOrNull { it.name == exercise.type } ?: ExerciseType.MULTIPLE_CHOICE
    }

    var selectedOption by remember(exercise.id) { mutableStateOf<String?>(null) }
    var typedAnswer by remember(exercise.id) { mutableStateOf("") }
    var orderedTokens by remember(exercise.id) { mutableStateOf<List<Int>>(emptyList()) }
    var pronunciationVerified by remember(exercise.id) { mutableStateOf(false) }
    var checkedState by remember(exercise.id) { mutableStateOf<Pair<Boolean, String>?>(null) } // isCorrect to feedback

    val wordBankTokens = remember(exercise.id, exercise.wordBankPipe) {
        if (exercise.wordBankPipe.isBlank()) {
            exercise.correctAnswer.split(" ").shuffled()
        } else {
            exercise.wordBankPipe.split("|")
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        // Top Lesson Progress Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            IconButton(
                onClick = onClose,
                modifier = Modifier.testTag("lesson_close_button")
            ) {
                Icon(Icons.Default.Close, contentDescription = "بستن درس", tint = ForestGreen)
            }
            LinearProgressIndicator(
                progress = { (session.currentIndex + 1).toFloat() / bundle.exercises.size },
                modifier = Modifier
                    .weight(1f)
                    .height(12.dp)
                    .clip(RoundedCornerShape(8.dp)),
                color = PrimaryGreen,
                trackColor = MintSoft
            )
            Surface(
                onClick = { if (hearts == 0) onRefillHeart() },
                shape = RoundedCornerShape(12.dp),
                color = HeartCoralSoft
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("❤️ $hearts", color = HeartCoral, style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        if (hearts == 0 && checkedState == null) {
            Surface(
                color = GoldSoft,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "قلب‌هایت تمام شده! با تمرین رایگان جوجو یک قلب بگیر:",
                        style = MaterialTheme.typography.bodySmall,
                        color = ForestGreenDark,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = onRefillHeart) {
                        Text("دریافت ❤️")
                    }
                }
            }
        }

        // Exercise Body
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Exercise Type Pill
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MintSoft
            ) {
                Text(
                    text = "${exType.iconEmoji} ${exType.persianLabel}",
                    style = MaterialTheme.typography.labelMedium,
                    color = ForestGreen,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }

            Text(
                text = exercise.promptFa,
                style = MaterialTheme.typography.headlineMedium,
                color = ForestGreen
            )

            // Exercise-specific Content
            when (exType) {
                ExerciseType.VOCAB_INTRO -> {
                    JoghdElevatedCard(containerColor = CardWhite, borderColor = Mint) {
                        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(exercise.imageEmoji.ifBlank { "📘" }, fontSize = 54.sp)
                                Spacer(Modifier.height(10.dp))
                                LtrTargetText(
                                    text = exercise.targetText,
                                    style = MaterialTheme.typography.displayLarge,
                                    color = ForestGreen
                                )
                                if (exercise.phoneticHint.isNotBlank()) {
                                    LtrTargetText(
                                        text = exercise.phoneticHint,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextMuted
                                    )
                                }
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = exercise.translationFa,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = PrimaryGreenPressed
                                )
                                Spacer(Modifier.height(14.dp))
                                AudioPlayControls(
                                    onNormal = { onSpeak(exercise.targetText, false) },
                                    onSlow = { onSpeak(exercise.targetText, true) }
                                )
                            }
                        }
                    }
                    if (exercise.grammarTipFa.isNotBlank()) {
                        JojoTipBox(exercise.grammarTipFa, equippedSkinId)
                    }
                }

                ExerciseType.LISTENING -> {
                    JoghdElevatedCard(containerColor = MintSoft) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("روی دکمه صدا بزن و جمله درست را بشنو:", style = MaterialTheme.typography.bodyMedium, color = ForestGreenDark)
                            Spacer(Modifier.height(12.dp))
                            AudioPlayControls(
                                onNormal = { onSpeak(exercise.targetText, false) },
                                onSlow = { onSpeak(exercise.targetText, true) }
                            )
                        }
                    }
                    OptionsSelectorList(
                        options = options,
                        selectedOption = selectedOption,
                        locked = checkedState != null,
                        onSelect = { selectedOption = it }
                    )
                }

                ExerciseType.IMAGE_MATCH -> {
                    Text(
                        text = exercise.targetText,
                        style = MaterialTheme.typography.headlineLarge,
                        color = PrimaryGreenPressed
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        options.chunked(2).forEach { rowOpts ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                rowOpts.forEach { opt ->
                                    val chosen = selectedOption == opt.text
                                    Surface(
                                        onClick = { if (checkedState == null) selectedOption = opt.text },
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 112.dp),
                                        shape = RoundedCornerShape(18.dp),
                                        color = if (chosen) MintSoft else CardWhite,
                                        border = BorderStroke(if (chosen) 2.5.dp else 1.dp, if (chosen) PrimaryGreen else BorderSoft)
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(12.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center
                                        ) {
                                            Text(opt.imageEmoji.ifBlank { "✨" }, fontSize = 36.sp)
                                            Spacer(Modifier.height(8.dp))
                                            LtrTargetText(
                                                text = opt.text,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = ForestGreen,
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                ExerciseType.WORD_ORDER -> {
                    JoghdElevatedCard {
                        Text(
                            text = exercise.targetText,
                            style = MaterialTheme.typography.titleLarge,
                            color = ForestGreen
                        )
                        Spacer(Modifier.height(12.dp))
                        // Assembled sentence area (LTR)
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = CreamWarm,
                            border = BorderStroke(1.dp, BorderSoft),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 68.dp)
                        ) {
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                FlowWordChips(
                                    tokens = orderedTokens.map { idx -> idx to wordBankTokens[idx] },
                                    isSelectedArea = true,
                                    enabled = checkedState == null,
                                    onTokenClick = { tokenIdx ->
                                        orderedTokens = orderedTokens - tokenIdx
                                    }
                                )
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                        Text("بانک کلمات:", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                        Spacer(Modifier.height(8.dp))
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            val remaining = wordBankTokens.indices
                                .filterNot { it in orderedTokens }
                                .map { it to wordBankTokens[it] }
                            FlowWordChips(
                                tokens = remaining,
                                isSelectedArea = false,
                                enabled = checkedState == null,
                                onTokenClick = { tokenIdx ->
                                    orderedTokens = orderedTokens + tokenIdx
                                }
                            )
                        }
                    }
                }

                ExerciseType.TRANSLATE -> {
                    JoghdElevatedCard {
                        Text(
                            text = exercise.targetText,
                            style = MaterialTheme.typography.headlineMedium,
                            color = ForestGreen
                        )
                        Spacer(Modifier.height(12.dp))
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            OutlinedTextField(
                                value = typedAnswer,
                                onValueChange = { if (checkedState == null) typedAnswer = it },
                                placeholder = { Text("Type your answer here...") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("translate_answer_input"),
                                shape = RoundedCornerShape(14.dp),
                                singleLine = true
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        TextButton(
                            onClick = { typedAnswer = exercise.correctAnswer }
                        ) {
                            Text("نمایش راهنما از جوجو")
                        }
                    }
                }

                ExerciseType.PRONUNCIATION -> {
                    PronunciationExerciseCard(
                        exercise = exercise,
                        languageCode = languageCode,
                        onSpeak = onSpeak,
                        onVerified = { recognizedText ->
                            typedAnswer = recognizedText
                            pronunciationVerified = true
                        }
                    )
                }

                ExerciseType.CONVERSATION -> {
                    JoghdElevatedCard(containerColor = MintSoft) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            JojoMascotBadge(equippedSkinId = equippedSkinId, size = 56.dp)
                            Column {
                                Text("جوجو گفت:", style = MaterialTheme.typography.labelSmall, color = ForestGreenDark)
                                LtrTargetText(
                                    text = exercise.targetText,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = ForestGreen
                                )
                                Text(exercise.translationFa, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        AudioPlayControls(
                            onNormal = { onSpeak(exercise.targetText, false) },
                            onSlow = { onSpeak(exercise.targetText, true) }
                        )
                    }

                    // Placeholder Offline AI Notice per policy
                    Surface(
                        color = GoldSoft,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Gold)
                    ) {
                        Text(
                            text = "نکته: مکالمه هوشمند زنده نیازمند اتصال Firebase AI Logic است؛ اکنون پاسخ‌های نمونه آفلاین فعال است.",
                            style = MaterialTheme.typography.labelSmall,
                            color = ForestGreenDark,
                            modifier = Modifier.padding(10.dp)
                        )
                    }

                    if (options.isNotEmpty()) {
                        Text("پاسخ پیشنهادی یا جمله دلخواهت را بنویس:", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                        options.forEach { opt ->
                            val chosen = typedAnswer == opt.text
                            Surface(
                                onClick = {
                                    typedAnswer = opt.text
                                    onAskConversationReply(opt.text, exercise.targetText)
                                },
                                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                                shape = RoundedCornerShape(12.dp),
                                color = if (chosen) MintSoft else CardWhite,
                                border = BorderStroke(1.dp, if (chosen) PrimaryGreen else BorderSoft)
                            ) {
                                Box(modifier = Modifier.padding(12.dp)) {
                                    LtrTargetText(text = opt.text, style = MaterialTheme.typography.bodyMedium, color = ForestGreen)
                                }
                            }
                        }
                    }

                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        OutlinedTextField(
                            value = typedAnswer,
                            onValueChange = { typedAnswer = it },
                            placeholder = { Text("Write a reply to Jojo...") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp)
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            if (typedAnswer.isNotBlank()) {
                                onAskConversationReply(typedAnswer, exercise.targetText)
                            }
                        },
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text("ارسال و دریافت بازخورد جوجو")
                    }

                    if (aiReply != null) {
                        JoghdElevatedCard(containerColor = SkyInfoSoft) {
                            Text("پاسخ جوجو (نمونه آفلاین):", style = MaterialTheme.typography.labelMedium, color = SkyInfo)
                            Spacer(Modifier.height(4.dp))
                            LtrTargetText(text = aiReply.targetLanguageReply, style = MaterialTheme.typography.titleMedium, color = ForestGreen)
                            Text(aiReply.persianTranslation, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            Spacer(Modifier.height(6.dp))
                            Text(aiReply.coachingTipFa, style = MaterialTheme.typography.labelSmall, color = ForestGreenDark)
                        }
                    }
                }

                ExerciseType.GRAMMAR -> {
                    if (exercise.grammarTipFa.isNotBlank()) {
                        JojoTipBox(exercise.grammarTipFa, equippedSkinId)
                    }
                    JoghdElevatedCard {
                        LtrTargetText(
                            text = exercise.targetText,
                            style = MaterialTheme.typography.headlineMedium,
                            color = ForestGreen
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(exercise.translationFa, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                    OptionsSelectorList(
                        options = options,
                        selectedOption = selectedOption,
                        locked = checkedState != null,
                        onSelect = { selectedOption = it }
                    )
                }

                ExerciseType.MULTIPLE_CHOICE, ExerciseType.FILL_BLANK -> {
                    JoghdElevatedCard {
                        LtrTargetText(
                            text = exercise.targetText,
                            style = MaterialTheme.typography.headlineMedium,
                            color = ForestGreen
                        )
                        if (exType == ExerciseType.FILL_BLANK && exercise.translationFa.isNotBlank()) {
                            Spacer(Modifier.height(6.dp))
                            Text(exercise.translationFa, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                        Spacer(Modifier.height(8.dp))
                        AudioPlayControls(
                            onNormal = { onSpeak(exercise.targetText.replace("___", exercise.correctAnswer), false) },
                            onSlow = { onSpeak(exercise.targetText.replace("___", exercise.correctAnswer), true) }
                        )
                    }
                    OptionsSelectorList(
                        options = options,
                        selectedOption = selectedOption,
                        locked = checkedState != null,
                        onSelect = { selectedOption = it }
                    )
                }
            }
        }

        // Immediate Feedback + Check/Continue Footer
        AnimatedVisibility(visible = checkedState != null) {
            val (isCorrect, msg) = checkedState ?: (true to "")
            Surface(
                color = if (isCorrect) MintSoft else HeartCoralSoft,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(if (isCorrect) "🎉" else "💡", fontSize = 24.sp)
                    Text(
                        text = msg,
                        style = MaterialTheme.typography.titleSmall,
                        color = if (isCorrect) ForestGreenDark else HeartCoral,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        Surface(
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 6.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp)) {
                val canCheck = when (exType) {
                    ExerciseType.VOCAB_INTRO -> true
                    ExerciseType.WORD_ORDER -> orderedTokens.isNotEmpty()
                    ExerciseType.TRANSLATE -> typedAnswer.isNotBlank()
                    ExerciseType.PRONUNCIATION -> pronunciationVerified
                    ExerciseType.CONVERSATION -> typedAnswer.isNotBlank() || aiReply != null
                    else -> selectedOption != null
                }

                if (checkedState == null) {
                    JoghdPrimaryButton(
                        text = if (exType == ExerciseType.VOCAB_INTRO) "یاد گرفتم، ادامه" else "بررسی پاسخ",
                        enabled = canCheck,
                        onClick = {
                            val userAns: String
                            val isCorrect: Boolean
                            when (exType) {
                                ExerciseType.VOCAB_INTRO, ExerciseType.PRONUNCIATION, ExerciseType.CONVERSATION -> {
                                    userAns = typedAnswer.ifBlank { exercise.correctAnswer }
                                    isCorrect = true
                                }
                                ExerciseType.WORD_ORDER -> {
                                    userAns = orderedTokens.joinToString(" ") { wordBankTokens[it] }
                                    isCorrect = normalizeAnswer(userAns) == normalizeAnswer(exercise.correctAnswer)
                                }
                                ExerciseType.TRANSLATE -> {
                                    userAns = typedAnswer
                                    isCorrect = normalizeAnswer(userAns) == normalizeAnswer(exercise.correctAnswer)
                                }
                                else -> {
                                    userAns = selectedOption.orEmpty()
                                    isCorrect = normalizeAnswer(userAns) == normalizeAnswer(exercise.correctAnswer)
                                }
                            }
                            onCheckOutcome(exercise, isCorrect, userAns)
                            checkedState = if (isCorrect) {
                                true to "فوق‌العاده! پاسخ کاملاً درست بود."
                            } else {
                                false to "پاسخ صحیح: ${exercise.correctAnswer}"
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "lesson_check_button"
                    )
                } else {
                    val isCorrect = checkedState?.first == true
                    JoghdPrimaryButton(
                        text = "ادامه",
                        containerColor = if (isCorrect) PrimaryGreen else HeartCoral,
                        onClick = onAdvance,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "lesson_continue_button"
                    )
                }
            }
        }
    }
}

@Composable
private fun AudioPlayControls(onNormal: () -> Unit, onSlow: () -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
        FilledTonalButton(
            onClick = onNormal,
            modifier = Modifier.heightIn(min = 48.dp)
        ) {
            Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "پخش صدا")
            Spacer(Modifier.width(6.dp))
            Text("پخش تلفظ")
        }
        OutlinedButton(
            onClick = onSlow,
            modifier = Modifier.heightIn(min = 48.dp)
        ) {
            Text("🐢 آهسته")
        }
    }
}

@Composable
private fun JojoTipBox(tip: String, equippedSkinId: String) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = GoldSoft.copy(alpha = 0.7f),
        border = BorderStroke(1.dp, Gold)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            JojoMascotBadge(equippedSkinId = equippedSkinId, size = 48.dp)
            Text(
                text = tip,
                style = MaterialTheme.typography.bodySmall,
                color = ForestGreenDark,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun OptionsSelectorList(
    options: List<ExerciseOptionEntity>,
    selectedOption: String?,
    locked: Boolean,
    onSelect: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        options.forEach { opt ->
            val chosen = selectedOption == opt.text
            Surface(
                onClick = { if (!locked) onSelect(opt.text) },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp),
                shape = RoundedCornerShape(16.dp),
                color = if (chosen) MintSoft else CardWhite,
                border = BorderStroke(if (chosen) 2.dp else 1.dp, if (chosen) PrimaryGreen else BorderSoft)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = opt.text,
                        style = MaterialTheme.typography.titleMedium,
                        color = ForestGreen,
                        fontWeight = if (chosen) FontWeight.Bold else FontWeight.Medium
                    )
                    RadioButton(selected = chosen, onClick = null)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FlowWordChips(
    tokens: List<Pair<Int, String>>,
    isSelectedArea: Boolean,
    enabled: Boolean,
    onTokenClick: (Int) -> Unit
) {
    FlowRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (tokens.isEmpty() && isSelectedArea) {
            Text(
                text = "Tap words below in order...",
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted,
                modifier = Modifier.padding(6.dp)
            )
        }
        tokens.forEach { (idx, word) ->
            Surface(
                onClick = { if (enabled) onTokenClick(idx) },
                modifier = Modifier.heightIn(min = 48.dp),
                shape = RoundedCornerShape(12.dp),
                color = if (isSelectedArea) PrimaryGreen else CardWhite,
                border = BorderStroke(1.dp, if (isSelectedArea) PrimaryGreen else BorderSoft)
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)) {
                    Text(
                        text = word,
                        style = MaterialTheme.typography.titleSmall,
                        color = if (isSelectedArea) Color.White else ForestGreen
                    )
                }
            }
        }
    }
}

@Composable
private fun PronunciationExerciseCard(
    exercise: ExerciseEntity,
    languageCode: String,
    onSpeak: (String, Boolean) -> Unit,
    onVerified: (String) -> Unit
) {
    val context = LocalContext.current
    var micStatus by remember { mutableStateOf("روی میکروفون بزن و جمله بالا را با صدای بلند بخوان") }
    var isListening by remember { mutableStateOf(false) }

    val speechAvailable = remember { SpeechRecognizer.isRecognitionAvailable(context) }

    val startRecognition = {
        if (!speechAvailable) {
            micStatus = "سرویس تشخیص گفتار گوگل روی این دستگاه در دسترس نیست؛ تلفظ را بشنو و با دکمه تأیید ادامه بده."
        } else {
            val recognizer = SpeechRecognizer.createSpeechRecognizer(context)
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, if (languageCode == "en") "en-US" else languageCode)
            }
            recognizer.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) { isListening = true; micStatus = "در حال گوش دادن..." }
                override fun onBeginningOfSpeech() {}
                override fun onRmsChanged(rmsdB: Float) {}
                override fun onBufferReceived(buffer: ByteArray?) {}
                override fun onEndOfSpeech() { isListening = false }
                override fun onError(error: Int) {
                    isListening = false
                    micStatus = "صدایی دریافت نشد یا سرویس گفتار در دسترس نبود. می‌توانی دوباره تلاش کنی."
                    recognizer.destroy()
                }
                override fun onResults(results: Bundle?) {
                    isListening = false
                    val spoken = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty()
                    micStatus = "تشخیص داده‌شده: «$spoken»"
                    if (spoken.isNotBlank()) onVerified(spoken)
                    recognizer.destroy()
                }
                override fun onPartialResults(partialResults: Bundle?) {}
                override fun onEvent(eventType: Int, params: Bundle?) {}
            })
            recognizer.startListening(intent)
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) startRecognition()
        else micStatus = "دسترسی میکروفون داده نشد؛ می‌توانی با گوش دادن تلفظ و تأیید ادامه دهی."
    }

    JoghdElevatedCard {
        LtrTargetText(
            text = exercise.targetText,
            style = MaterialTheme.typography.headlineMedium,
            color = ForestGreen
        )
        if (exercise.phoneticHint.isNotBlank()) {
            Spacer(Modifier.height(4.dp))
            Text("راهنمای تلفظ: ${exercise.phoneticHint}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }
        Spacer(Modifier.height(10.dp))
        AudioPlayControls(
            onNormal = { onSpeak(exercise.targetText, false) },
            onSlow = { onSpeak(exercise.targetText, true) }
        )
        Spacer(Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = {
                    val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
                    if (granted) startRecognition() else micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                },
                modifier = Modifier.heightIn(min = 52.dp).weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = if (isListening) HeartCoral else ForestGreen)
            ) {
                Icon(Icons.Default.Mic, contentDescription = "شروع ضبط صدا")
                Spacer(Modifier.width(6.dp))
                Text(if (isListening) "در حال شنیدن..." else "تلفظ با میکروفون")
            }
            OutlinedButton(
                onClick = {
                    micStatus = "تلفظ با تمرین خودارزیابی تأیید شد ✓"
                    onVerified(exercise.targetText)
                },
                modifier = Modifier.heightIn(min = 52.dp)
            ) {
                Text("تلفظ کردم ✓")
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(micStatus, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
    }
}

@Composable
private fun LessonRewardCelebration(
    lessonTitle: String,
    result: LessonCompletionResult,
    equippedSkinId: String,
    onDone: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        JojoMascotBadge(equippedSkinId = equippedSkinId, size = 112.dp)
        Spacer(Modifier.height(16.dp))
        Text(
            text = "آفرین! درس تکمیل شد",
            style = MaterialTheme.typography.headlineLarge,
            color = ForestGreen
        )
        Text(
            text = lessonTitle,
            style = MaterialTheme.typography.titleMedium,
            color = TextSecondary
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = "⭐".repeat(result.stars.coerceIn(1, 3)),
            fontSize = 36.sp
        )
        Spacer(Modifier.height(20.dp))

        JoghdElevatedCard(containerColor = MintSoft) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("+${result.xpEarned} ⚡", style = MaterialTheme.typography.headlineMedium, color = GoldDark)
                    Text("امتیاز XP", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("+${result.coinsEarned} 🪙", style = MaterialTheme.typography.headlineMedium, color = ForestGreen)
                    Text("سکه جغد", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
            }
            if (result.dailyMissionNewlyCompleted) {
                Spacer(Modifier.height(10.dp))
                Surface(shape = RoundedCornerShape(10.dp), color = GoldSoft) {
                    Text(
                        text = "🎁 صندوق مأموریت روزانه باز شد!",
                        style = MaterialTheme.typography.labelMedium,
                        color = ForestGreenDark,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
            if (result.unlockedAchievements.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                result.unlockedAchievements.forEach { ach ->
                    Text(
                        text = "${ach.iconEmoji} مدال جدید باز شد: ${ach.titleFa}",
                        style = MaterialTheme.typography.labelLarge,
                        color = PrimaryGreenPressed
                    )
                }
            }
        }

        Spacer(Modifier.height(24.dp))
        JoghdPrimaryButton(
            text = "بازگشت به مسیر یادگیری",
            onClick = onDone,
            modifier = Modifier.fillMaxWidth(),
            testTag = "lesson_celebration_done"
        )
    }
}

private fun normalizeAnswer(input: String): String =
    input.trim().lowercase().replace(Regex("[.!?,،؟]"), "").replace(Regex("\\s+"), " ")
