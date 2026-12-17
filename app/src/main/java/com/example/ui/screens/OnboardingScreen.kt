package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.entity.LanguageEntity
import com.example.ui.components.JoghdElevatedCard
import com.example.ui.components.JoghdPrimaryButton
import com.example.ui.components.JojoMascotBadge
import com.example.ui.components.LtrTargetText
import com.example.ui.theme.*

private data class PlacementQuestion(
    val promptFa: String,
    val sampleText: String,
    val options: List<String>,
    val correctIndex: Int
)

@Composable
fun OnboardingScreen(
    userName: String,
    languages: List<LanguageEntity>,
    onFinishOnboarding: (languageId: Long, dailyGoalMinutes: Int, placementCorrectCount: Int) -> Unit
) {
    var step by remember { mutableIntStateOf(0) } // 0: Welcome, 1: Language, 2: Goal, 3: Placement Quiz
    var selectedLanguageId by remember(languages) { mutableLongStateOf(languages.firstOrNull()?.id ?: 1L) }
    var selectedGoalMinutes by remember { mutableIntStateOf(15) }

    val selectedLangCode = languages.firstOrNull { it.id == selectedLanguageId }?.code ?: "en"
    val placementQuestions = remember(selectedLangCode) { buildPlacementQuestions(selectedLangCode) }
    var quizAnswers by remember(selectedLangCode) { mutableStateOf<Map<Int, Int>>(emptyMap()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        // Progress Indicator
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            LinearProgressIndicator(
                progress = { (step + 1) / 4f },
                modifier = Modifier
                    .weight(1f)
                    .height(10.dp)
                    .clip(RoundedCornerShape(8.dp)),
                color = PrimaryGreen,
                trackColor = MintSoft
            )
            Text(
                text = "${step + 1} از ۴",
                style = MaterialTheme.typography.labelMedium,
                color = ForestGreen
            )
        }

        Spacer(Modifier.height(16.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            when (step) {
                0 -> {
                    Image(
                        painter = painterResource(id = R.drawable.img_onboarding_banner),
                        contentDescription = "تصویر خوشامدگویی جوجو",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(190.dp)
                            .clip(RoundedCornerShape(24.dp)),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(Modifier.height(20.dp))
                    Text(
                        text = "سلام $userName عزیز!",
                        style = MaterialTheme.typography.headlineLarge,
                        color = ForestGreen
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "من جوجو هستم! با هم مسیر یادگیری زبان را به یک ماجراجویی جذاب تبدیل می‌کنیم.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(20.dp))
                    FeatureIntroRow("🎯", "مسیر مرحله‌ای و علمی", "از واژگان پایه تا مکالمه و گرامر با آزمون پایان فصل")
                    Spacer(Modifier.height(10.dp))
                    FeatureIntroRow("🧠", "مرور هوشمند با تکرار فاصله‌دار", "لغات دقیقاً پیش از فراموشی برای مرور ظاهر می‌شوند")
                    Spacer(Modifier.height(10.dp))
                    FeatureIntroRow("🏆", "امتیاز، زنجیره و جوایز", "با جمع‌آوری سکه، ظاهر جوجو را شخصی‌سازی کن")
                }

                1 -> {
                    JojoMascotBadge(equippedSkinId = "skin_classic", size = 76.dp)
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "کدام زبان را می‌خواهی یاد بگیری؟",
                        style = MaterialTheme.typography.headlineMedium,
                        color = ForestGreen,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(16.dp))
                    languages.forEach { lang ->
                        val selected = lang.id == selectedLanguageId
                        JoghdElevatedCard(
                            onClick = { selectedLanguageId = lang.id },
                            containerColor = if (selected) MintSoft else CardWhite,
                            borderColor = if (selected) PrimaryGreen else BorderSoft,
                            modifier = Modifier
                                .padding(vertical = 6.dp)
                                .testTag("onboarding_lang_${lang.code}")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(lang.flagEmoji, fontSize = 30.sp)
                                    Spacer(Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = lang.persianName,
                                            style = MaterialTheme.typography.titleLarge,
                                            color = ForestGreen
                                        )
                                        LtrTargetText(
                                            text = lang.nativeName,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary
                                        )
                                    }
                                }
                                Text(
                                    text = if (selected) "انتخاب شد ✓" else lang.learnerCountLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) PrimaryGreenPressed else TextMuted
                                )
                            }
                        }
                    }
                }

                2 -> {
                    JojoMascotBadge(equippedSkinId = "skin_classic", size = 76.dp)
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "هدف یادگیری روزانه‌ات چقدر باشد؟",
                        style = MaterialTheme.typography.headlineMedium,
                        color = ForestGreen,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "استمرار روزانه کلید موفقیت است: هر روز، یک قدم جلوتر!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                    Spacer(Modifier.height(16.dp))
                    val goals = listOf(
                        Triple(5, "آرام و پیوسته", "۵ دقیقه در روز • مناسب شروع سبک"),
                        Triple(15, "استاندارد جغد (پیشنهادی)", "۱۵ دقیقه در روز • پیشرفت پایدار"),
                        Triple(30, "جدی و پرانرژی", "۳۰ دقیقه در روز • تسلط سریع‌تر"),
                        Triple(45, "حرفه‌ای و فشرده", "۴۵ دقیقه در روز • قهرمان لیگ")
                    )
                    goals.forEach { (minutes, title, desc) ->
                        val selected = selectedGoalMinutes == minutes
                        JoghdElevatedCard(
                            onClick = { selectedGoalMinutes = minutes },
                            containerColor = if (selected) MintSoft else CardWhite,
                            borderColor = if (selected) PrimaryGreen else BorderSoft,
                            modifier = Modifier
                                .padding(vertical = 6.dp)
                                .testTag("goal_$minutes")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(title, style = MaterialTheme.typography.titleMedium, color = ForestGreen)
                                    Text(desc, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                }
                                RadioButton(selected = selected, onClick = null)
                            }
                        }
                    }
                }

                3 -> {
                    JojoMascotBadge(equippedSkinId = "skin_scholar", size = 72.dp)
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "تعیین سطح سریع",
                        style = MaterialTheme.typography.headlineMedium,
                        color = ForestGreen
                    )
                    Text(
                        text = "با پاسخ به این ۳ پرسش کوتاه، سطح شروعت را تنظیم می‌کنیم:",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(14.dp))
                    placementQuestions.forEachIndexed { qIdx, q ->
                        JoghdElevatedCard(modifier = Modifier.padding(vertical = 6.dp)) {
                            Text(
                                text = "${qIdx + 1}. ${q.promptFa}",
                                style = MaterialTheme.typography.titleSmall,
                                color = ForestGreen
                            )
                            if (q.sampleText.isNotBlank()) {
                                Spacer(Modifier.height(4.dp))
                                LtrTargetText(
                                    text = q.sampleText,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = PrimaryGreenPressed
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                            q.options.forEachIndexed { optIdx, opt ->
                                val isChosen = quizAnswers[qIdx] == optIdx
                                Surface(
                                    onClick = { quizAnswers = quizAnswers + (qIdx to optIdx) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 3.dp)
                                        .heightIn(min = 48.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isChosen) MintSoft else CreamWarm,
                                    border = BorderStroke(1.dp, if (isChosen) PrimaryGreen else BorderSoft)
                                ) {
                                    Box(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        contentAlignment = Alignment.CenterStart
                                    ) {
                                        Text(
                                            text = opt,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = ForestGreenDark,
                                            fontWeight = if (isChosen) FontWeight.Bold else FontWeight.Normal
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (step > 0) {
                OutlinedButton(
                    onClick = { step -= 1 },
                    modifier = Modifier
                        .heightIn(min = 52.dp)
                        .weight(0.35f),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("قبلی")
                }
            }
            JoghdPrimaryButton(
                text = if (step < 3) "ادامه" else "شروع مسیر یادگیری",
                onClick = {
                    if (step < 3) {
                        step += 1
                    } else {
                        val correctCount = placementQuestions.indices.count { idx ->
                            quizAnswers[idx] == placementQuestions[idx].correctIndex
                        }
                        onFinishOnboarding(selectedLanguageId, selectedGoalMinutes, correctCount)
                    }
                },
                modifier = Modifier.weight(if (step > 0) 0.65f else 1f),
                testTag = "onboarding_next_button"
            )
        }
    }
}

@Composable
private fun FeatureIntroRow(emoji: String, title: String, desc: String) {
    JoghdElevatedCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MintSoft,
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(emoji, fontSize = 24.sp)
                }
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleMedium, color = ForestGreen)
                Text(desc, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
        }
    }
}

private fun buildPlacementQuestions(langCode: String): List<PlacementQuestion> = when (langCode.lowercase()) {
    "de" -> listOf(
        PlacementQuestion("معنی «Hallo» چیست؟", "Hallo", listOf("سلام", "خداحافظ", "قهوه"), 0),
        PlacementQuestion("کدام گزینه به معنی «متشکرم» است؟", "", listOf("Wasser", "Danke", "Morgen"), 1),
        PlacementQuestion("جمله «Wie geht es dir?» چه زمانی به کار می‌رود؟", "Wie geht es dir?", listOf("احوال‌پرسی", "پرسیدن ساعت", "سفارش غذا"), 0)
    )
    "fr" -> listOf(
        PlacementQuestion("معنی «Bonjour» چیست؟", "Bonjour", listOf("روز بخیر / سلام", "شب بخیر", "آب"), 0),
        PlacementQuestion("برای تشکر در فرانسوی چه می‌گوییم؟", "", listOf("Livre", "Merci", "Café"), 1),
        PlacementQuestion("عبارت «Comment ça va ?» یعنی چه؟", "Comment ça va ?", listOf("حالت چطور است؟", "اسم من چیست؟", "فرودگاه کجاست؟"), 0)
    )
    "es" -> listOf(
        PlacementQuestion("معنی «Hola» چیست؟", "Hola", listOf("سلام", "ببخشید", "کتاب"), 0),
        PlacementQuestion("کدام واژه به معنی «ممنون» است؟", "", listOf("Gracias", "Agua", "Mañana"), 0),
        PlacementQuestion("عبارت «¿Cómo estás?» چه مفهومی دارد؟", "¿Cómo estás?", listOf("حالت چطور است؟", "من اهل ایران هستم", "خداحافظ"), 0)
    )
    else -> listOf(
        PlacementQuestion("معنی عبارت «Good morning» چیست؟", "Good morning", listOf("صبح بخیر", "شب بخیر", "خداحافظ"), 0),
        PlacementQuestion("جای خالی را کامل کن: She ___ happy.", "She ___ happy.", listOf("am", "is", "are"), 1),
        PlacementQuestion("کدام جمله برای سفارش مودبانه در کافه درست‌تر است؟", "", listOf("I would like a coffee, please.", "Where airport is?", "Thank morning you."), 0)
    )
}
