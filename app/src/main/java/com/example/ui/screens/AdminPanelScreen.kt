package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.entity.*
import com.example.ui.components.JoghdElevatedCard
import com.example.ui.components.JoghdPrimaryButton
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminPanelScreen(
    languages: List<LanguageEntity>,
    courses: List<CourseEntity>,
    units: List<UnitEntity>,
    lessons: List<LessonEntity>,
    exercises: List<ExerciseEntity>,
    vocabulary: List<VocabularyEntity>,
    users: List<UserProfileEntity>,
    notifications: List<NotificationEntity>,
    onAddLanguage: (code: String, faName: String, nativeName: String, flag: String) -> Unit,
    onDeleteLanguage: (LanguageEntity) -> Unit,
    onAddCourse: (langId: Long, title: String, desc: String, level: String) -> Unit,
    onDeleteCourse: (CourseEntity) -> Unit,
    onAddUnit: (courseId: Long, title: String, subtitle: String, badge: String) -> Unit,
    onDeleteUnit: (UnitEntity) -> Unit,
    onAddLesson: (unitId: Long, title: String, desc: String, xp: Int, isExam: Boolean) -> Unit,
    onDeleteLesson: (LessonEntity) -> Unit,
    onAddExercise: (
        lessonId: Long,
        type: ExerciseType,
        promptFa: String,
        targetText: String,
        translationFa: String,
        correctAnswer: String,
        wrong1: String,
        wrong2: String,
        tipFa: String
    ) -> Unit,
    onDeleteExercise: (ExerciseEntity) -> Unit,
    onAddVocabulary: (langId: Long, word: String, phonetic: String, fa: String, example: String, exampleFa: String, cat: String) -> Unit,
    onDeleteVocabulary: (VocabularyEntity) -> Unit,
    onSendNotification: (title: String, body: String) -> Unit,
    onAdjustUserXp: (UserProfileEntity, Int) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    var activeTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("زبان و دوره", "فصل و درس", "تمرین و لغت", "کاربران و اعلان")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("پنل مدیریت محتوا جغد") },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("admin_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "بازگشت")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = ForestGreen, titleContentColor = Cream, navigationIconContentColor = Cream)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding)
        ) {
            ScrollableTabRow(
                selectedTabIndex = activeTab,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = ForestGreen
            ) {
                tabs.forEachIndexed { idx, title ->
                    Tab(selected = activeTab == idx, onClick = { activeTab = idx }, text = { Text(title) })
                }
            }

            when (activeTab) {
                0 -> AdminLanguagesCoursesTab(
                    languages = languages,
                    courses = courses,
                    onAddLanguage = onAddLanguage,
                    onDeleteLanguage = onDeleteLanguage,
                    onAddCourse = onAddCourse,
                    onDeleteCourse = onDeleteCourse
                )
                1 -> AdminUnitsLessonsTab(
                    courses = courses,
                    units = units,
                    lessons = lessons,
                    onAddUnit = onAddUnit,
                    onDeleteUnit = onDeleteUnit,
                    onAddLesson = onAddLesson,
                    onDeleteLesson = onDeleteLesson
                )
                2 -> AdminExercisesVocabTab(
                    languages = languages,
                    lessons = lessons,
                    exercises = exercises,
                    vocabulary = vocabulary,
                    onAddExercise = onAddExercise,
                    onDeleteExercise = onDeleteExercise,
                    onAddVocabulary = onAddVocabulary,
                    onDeleteVocabulary = onDeleteVocabulary
                )
                3 -> AdminUsersNotificationsTab(
                    users = users,
                    notifications = notifications,
                    onAdjustUserXp = onAdjustUserXp,
                    onSendNotification = onSendNotification
                )
            }
        }
    }
}

@Composable
private fun AdminLanguagesCoursesTab(
    languages: List<LanguageEntity>,
    courses: List<CourseEntity>,
    onAddLanguage: (String, String, String, String) -> Unit,
    onDeleteLanguage: (LanguageEntity) -> Unit,
    onAddCourse: (Long, String, String, String) -> Unit,
    onDeleteCourse: (CourseEntity) -> Unit
) {
    var code by remember { mutableStateOf("") }
    var faName by remember { mutableStateOf("") }
    var nativeName by remember { mutableStateOf("") }
    var flag by remember { mutableStateOf("🇮🇹") }

    var selectedLangId by remember(languages) { mutableLongStateOf(languages.firstOrNull()?.id ?: 1L) }
    var courseTitle by remember { mutableStateOf("") }
    var courseDesc by remember { mutableStateOf("") }
    var courseLevel by remember { mutableStateOf("A1") }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            JoghdElevatedCard {
                Text("افزودن زبان جدید", style = MaterialTheme.typography.titleMedium, color = ForestGreen)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = code, onValueChange = { code = it }, label = { Text("کد (it)") }, modifier = Modifier.weight(0.3f), singleLine = true)
                    OutlinedTextField(value = faName, onValueChange = { faName = it }, label = { Text("نام فارسی") }, modifier = Modifier.weight(0.7f), singleLine = true)
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = nativeName, onValueChange = { nativeName = it }, label = { Text("نام بومی") }, modifier = Modifier.weight(0.7f), singleLine = true)
                    OutlinedTextField(value = flag, onValueChange = { flag = it }, label = { Text("پرچم") }, modifier = Modifier.weight(0.3f), singleLine = true)
                }
                Spacer(Modifier.height(10.dp))
                JoghdPrimaryButton(
                    text = "ثبت زبان",
                    onClick = {
                        onAddLanguage(code, faName, nativeName, flag)
                        code = ""; faName = ""; nativeName = ""
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        items(languages, key = { it.id }) { lang ->
            JoghdElevatedCard {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("${lang.flagEmoji} ${lang.persianName} (${lang.code})", style = MaterialTheme.typography.titleSmall, color = ForestGreen)
                    IconButton(onClick = { onDeleteLanguage(lang) }) {
                        Icon(Icons.Outlined.Delete, contentDescription = "حذف زبان", tint = HeartCoral)
                    }
                }
            }
        }

        item {
            JoghdElevatedCard {
                Text("افزودن دوره به زبان", style = MaterialTheme.typography.titleMedium, color = ForestGreen)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    languages.forEach { lang ->
                        FilterChip(
                            selected = selectedLangId == lang.id,
                            onClick = { selectedLangId = lang.id },
                            label = { Text("${lang.flagEmoji} ${lang.persianName}") },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = courseTitle, onValueChange = { courseTitle = it }, label = { Text("عنوان دوره") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = courseDesc, onValueChange = { courseDesc = it }, label = { Text("توضیحات دوره") }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = courseLevel, onValueChange = { courseLevel = it }, label = { Text("سطح (A1 - B2)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                Spacer(Modifier.height(10.dp))
                JoghdPrimaryButton(
                    text = "ثبت دوره",
                    onClick = {
                        onAddCourse(selectedLangId, courseTitle, courseDesc, courseLevel)
                        courseTitle = ""; courseDesc = ""
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        items(courses, key = { "c_${it.id}" }) { c ->
            JoghdElevatedCard {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(c.title, style = MaterialTheme.typography.titleSmall, color = ForestGreen)
                        Text("${c.difficultyLevel} • ${c.description}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                    IconButton(onClick = { onDeleteCourse(c) }) {
                        Icon(Icons.Outlined.Delete, contentDescription = "حذف دوره", tint = HeartCoral)
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminUnitsLessonsTab(
    courses: List<CourseEntity>,
    units: List<UnitEntity>,
    lessons: List<LessonEntity>,
    onAddUnit: (Long, String, String, String) -> Unit,
    onDeleteUnit: (UnitEntity) -> Unit,
    onAddLesson: (Long, String, String, Int, Boolean) -> Unit,
    onDeleteLesson: (LessonEntity) -> Unit
) {
    var selectedCourseId by remember(courses) { mutableLongStateOf(courses.firstOrNull()?.id ?: 1L) }
    var unitTitle by remember { mutableStateOf("") }
    var unitSub by remember { mutableStateOf("") }

    var selectedUnitId by remember(units) { mutableLongStateOf(units.firstOrNull()?.id ?: 1L) }
    var lessonTitle by remember { mutableStateOf("") }
    var lessonDesc by remember { mutableStateOf("") }
    var isExam by remember { mutableStateOf(false) }

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            JoghdElevatedCard {
                Text("افزودن فصل (Unit)", style = MaterialTheme.typography.titleMedium, color = ForestGreen)
                Spacer(Modifier.height(6.dp))
                courses.take(4).forEach { c ->
                    FilterChip(
                        selected = selectedCourseId == c.id,
                        onClick = { selectedCourseId = c.id },
                        label = { Text(c.title) },
                        modifier = Modifier.padding(vertical = 2.dp).heightIn(min = 48.dp)
                    )
                }
                OutlinedTextField(value = unitTitle, onValueChange = { unitTitle = it }, label = { Text("عنوان فصل") }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(value = unitSub, onValueChange = { unitSub = it }, label = { Text("زیرعنوان فصل") }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                JoghdPrimaryButton(
                    text = "ایجاد فصل",
                    onClick = { onAddUnit(selectedCourseId, unitTitle, unitSub, "📚"); unitTitle = ""; unitSub = "" },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        item {
            JoghdElevatedCard {
                Text("افزودن درس (Lesson)", style = MaterialTheme.typography.titleMedium, color = ForestGreen)
                Spacer(Modifier.height(6.dp))
                units.take(5).forEach { u ->
                    FilterChip(
                        selected = selectedUnitId == u.id,
                        onClick = { selectedUnitId = u.id },
                        label = { Text(u.title) },
                        modifier = Modifier.padding(vertical = 2.dp).heightIn(min = 48.dp)
                    )
                }
                OutlinedTextField(value = lessonTitle, onValueChange = { lessonTitle = it }, label = { Text("عنوان درس") }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(value = lessonDesc, onValueChange = { lessonDesc = it }, label = { Text("توضیح کوتاه") }, modifier = Modifier.fillMaxWidth())
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = isExam, onCheckedChange = { isExam = it })
                    Text("آزمون پایان فصل باشد")
                }
                JoghdPrimaryButton(
                    text = "ایجاد درس",
                    onClick = {
                        onAddLesson(selectedUnitId, lessonTitle, lessonDesc, if (isExam) 60 else 30, isExam)
                        lessonTitle = ""; lessonDesc = ""
                    },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "admin_add_lesson_button"
                )
            }
        }

        items(lessons, key = { "l_${it.id}" }) { lesson ->
            JoghdElevatedCard {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(lesson.title, style = MaterialTheme.typography.titleSmall, color = ForestGreen)
                        Text("${lesson.xpReward} XP • ${lesson.description}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                    IconButton(onClick = { onDeleteLesson(lesson) }) {
                        Icon(Icons.Outlined.Delete, contentDescription = "حذف درس", tint = HeartCoral)
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminExercisesVocabTab(
    languages: List<LanguageEntity>,
    lessons: List<LessonEntity>,
    exercises: List<ExerciseEntity>,
    vocabulary: List<VocabularyEntity>,
    onAddExercise: (Long, ExerciseType, String, String, String, String, String, String, String) -> Unit,
    onDeleteExercise: (ExerciseEntity) -> Unit,
    onAddVocabulary: (Long, String, String, String, String, String, String) -> Unit,
    onDeleteVocabulary: (VocabularyEntity) -> Unit
) {
    var selectedLessonId by remember(lessons) { mutableLongStateOf(lessons.firstOrNull()?.id ?: 1L) }
    var selectedType by remember { mutableStateOf(ExerciseType.MULTIPLE_CHOICE) }
    var promptFa by remember { mutableStateOf("") }
    var targetText by remember { mutableStateOf("") }
    var translationFa by remember { mutableStateOf("") }
    var correctAnswer by remember { mutableStateOf("") }
    var wrong1 by remember { mutableStateOf("") }
    var wrong2 by remember { mutableStateOf("") }

    var selectedLangId by remember(languages) { mutableLongStateOf(languages.firstOrNull()?.id ?: 1L) }
    var word by remember { mutableStateOf("") }
    var wordFa by remember { mutableStateOf("") }
    var example by remember { mutableStateOf("") }

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            JoghdElevatedCard {
                Text("افزودن تمرین به درس", style = MaterialTheme.typography.titleMedium, color = ForestGreen)
                Spacer(Modifier.height(6.dp))
                lessons.take(5).forEach { l ->
                    FilterChip(
                        selected = selectedLessonId == l.id,
                        onClick = { selectedLessonId = l.id },
                        label = { Text(l.title) },
                        modifier = Modifier.padding(vertical = 2.dp).heightIn(min = 48.dp)
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text("نوع تمرین:", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(ExerciseType.MULTIPLE_CHOICE, ExerciseType.TRANSLATE, ExerciseType.WORD_ORDER, ExerciseType.VOCAB_INTRO).forEach { t ->
                        FilterChip(
                            selected = selectedType == t,
                            onClick = { selectedType = t },
                            label = { Text(t.persianLabel) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }
                OutlinedTextField(value = promptFa, onValueChange = { promptFa = it }, label = { Text("صورت سوال (فارسی)") }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(value = targetText, onValueChange = { targetText = it }, label = { Text("متن زبان مقصد") }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(value = translationFa, onValueChange = { translationFa = it }, label = { Text("ترجمه فارسی") }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(value = correctAnswer, onValueChange = { correctAnswer = it }, label = { Text("پاسخ صحیح") }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = wrong1, onValueChange = { wrong1 = it }, label = { Text("گزینه غلط ۱") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = wrong2, onValueChange = { wrong2 = it }, label = { Text("گزینه غلط ۲") }, modifier = Modifier.weight(1f))
                }
                Spacer(Modifier.height(8.dp))
                JoghdPrimaryButton(
                    text = "افزودن تمرین",
                    onClick = {
                        onAddExercise(selectedLessonId, selectedType, promptFa, targetText, translationFa, correctAnswer, wrong1, wrong2, "")
                        promptFa = ""; targetText = ""; translationFa = ""; correctAnswer = ""; wrong1 = ""; wrong2 = ""
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        item {
            JoghdElevatedCard {
                Text("افزودن لغت به مرور هوشمند (${vocabulary.size} لغت)", style = MaterialTheme.typography.titleMedium, color = ForestGreen)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    languages.take(4).forEach { lang ->
                        FilterChip(
                            selected = selectedLangId == lang.id,
                            onClick = { selectedLangId = lang.id },
                            label = { Text(lang.persianName) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }
                OutlinedTextField(value = word, onValueChange = { word = it }, label = { Text("واژه") }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(value = wordFa, onValueChange = { wordFa = it }, label = { Text("معنی فارسی") }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(value = example, onValueChange = { example = it }, label = { Text("جمله مثال") }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                JoghdPrimaryButton(
                    text = "ثبت لغت",
                    onClick = {
                        onAddVocabulary(selectedLangId, word, "", wordFa, example, "", "مدیریتی")
                        word = ""; wordFa = ""; example = ""
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        items(exercises.take(15), key = { "ex_${it.id}" }) { ex ->
            JoghdElevatedCard {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(ex.promptFa, style = MaterialTheme.typography.titleSmall, color = ForestGreen)
                        Text("${ex.type} • ${ex.correctAnswer}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                    IconButton(onClick = { onDeleteExercise(ex) }) {
                        Icon(Icons.Outlined.Delete, contentDescription = "حذف تمرین", tint = HeartCoral)
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminUsersNotificationsTab(
    users: List<UserProfileEntity>,
    notifications: List<NotificationEntity>,
    onAdjustUserXp: (UserProfileEntity, Int) -> Unit,
    onSendNotification: (String, String) -> Unit
) {
    var notifTitle by remember { mutableStateOf("") }
    var notifBody by remember { mutableStateOf("") }

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            JoghdElevatedCard {
                Text("ارسال اعلان عمومی به زبان‌آموزان", style = MaterialTheme.typography.titleMedium, color = ForestGreen)
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(value = notifTitle, onValueChange = { notifTitle = it }, label = { Text("عنوان اعلان") }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(value = notifBody, onValueChange = { notifBody = it }, label = { Text("متن پیام") }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                JoghdPrimaryButton(
                    text = "ارسال اعلان",
                    onClick = {
                        onSendNotification(notifTitle, notifBody)
                        notifTitle = ""; notifBody = ""
                    },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "admin_send_notification_button"
                )
            }
        }

        item {
            Text("گزارش کاربران (${users.size} کاربر)", style = MaterialTheme.typography.titleMedium, color = ForestGreen)
        }
        items(users, key = { "u_${it.id}" }) { u ->
            JoghdElevatedCard {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${u.avatarEmoji} ${u.fullName} (${u.role})", style = MaterialTheme.typography.titleSmall, color = ForestGreen)
                        Text("${u.email} • ${u.xp} XP • ${u.streakDays} روز", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                    OutlinedButton(onClick = { onAdjustUserXp(u, 50) }, modifier = Modifier.heightIn(min = 48.dp)) {
                        Text("+۵۰ XP")
                    }
                }
            }
        }

        item {
            Text("اعلان‌های ارسال‌شده (${notifications.size})", style = MaterialTheme.typography.titleMedium, color = ForestGreen)
        }
        items(notifications.take(10), key = { "n_${it.id}" }) { n ->
            JoghdElevatedCard(containerColor = MintSoft) {
                Text(n.titleFa, style = MaterialTheme.typography.titleSmall, color = ForestGreen)
                Text(n.bodyFa, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
        }
    }
}
