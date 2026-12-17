package com.example.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.ai.AiTutorReply
import com.example.data.ai.AiTutorRepository
import com.example.data.ai.PlaceholderAiTutorRepository
import com.example.data.local.*
import com.example.data.local.entity.*
import com.example.util.AudioCoach
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

sealed interface AppEntryState {
    data object Loading : AppEntryState
    data object Unauthenticated : AppEntryState
    data class NeedsOnboarding(val user: UserProfileEntity) : AppEntryState
    data class Ready(val user: UserProfileEntity) : AppEntryState
}

data class LessonSessionUiState(
    val bundle: LessonBundle? = null,
    val currentIndex: Int = 0,
    val correctCount: Int = 0,
    val isLoading: Boolean = false,
    val completionResult: LessonCompletionResult? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class JoghdViewModel(
    private val repository: JoghdRepository,
    val aiTutorRepository: AiTutorRepository,
    val audioCoach: AudioCoach
) : ViewModel() {

    private val _isSeeded = MutableStateFlow(false)
    private val _authBusy = MutableStateFlow(false)
    val authBusy: StateFlow<Boolean> = _authBusy.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    val darkModeEnabled: StateFlow<Boolean> = repository.darkModeFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val loggedInUserId: StateFlow<Long?> = repository.loggedInUserIdFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val currentUser: StateFlow<UserProfileEntity?> = loggedInUserId
        .flatMapLatest { uid ->
            if (uid == null) flowOf(null) else repository.observeUser(uid)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val entryState: StateFlow<AppEntryState> = combine(
        _isSeeded,
        loggedInUserId,
        currentUser
    ) { seeded, uid, user ->
        when {
            !seeded -> AppEntryState.Loading
            uid == null -> AppEntryState.Unauthenticated
            user == null -> AppEntryState.Loading
            !user.onboardingCompleted -> AppEntryState.NeedsOnboarding(user)
            else -> AppEntryState.Ready(user)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppEntryState.Loading)

    // Curriculum & User Data
    val languages: StateFlow<List<LanguageEntity>> = repository.observeLanguages()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val selectedLanguage: StateFlow<LanguageEntity?> = combine(currentUser, languages) { user, langs ->
        langs.firstOrNull { it.id == user?.selectedLanguageId } ?: langs.firstOrNull()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val allCourses: StateFlow<List<CourseEntity>> = repository.observeAllCourses()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allUnits: StateFlow<List<UnitEntity>> = repository.observeAllUnits()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allLessons: StateFlow<List<LessonEntity>> = repository.observeAllLessons()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allExercises: StateFlow<List<ExerciseEntity>> = repository.observeAllExercises()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userProgressList: StateFlow<List<UserProgressEntity>> = loggedInUserId
        .flatMapLatest { uid -> if (uid == null) flowOf(emptyList()) else repository.observeProgress(uid) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val dailyActivities: StateFlow<List<DailyActivityEntity>> = loggedInUserId
        .flatMapLatest { uid -> if (uid == null) flowOf(emptyList()) else repository.observeDailyActivity(uid) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeMistakes: StateFlow<List<MistakeEntity>> = loggedInUserId
        .flatMapLatest { uid -> if (uid == null) flowOf(emptyList()) else repository.observeActiveMistakes(uid) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val vocabularyForSelectedLanguage: StateFlow<List<VocabularyEntity>> = selectedLanguage
        .flatMapLatest { lang ->
            if (lang == null) flowOf(emptyList()) else repository.observeVocabulary(lang.id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allVocabulary: StateFlow<List<VocabularyEntity>> = repository.observeAllVocabulary()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val reviewSchedules: StateFlow<List<ReviewScheduleEntity>> = loggedInUserId
        .flatMapLatest { uid -> if (uid == null) flowOf(emptyList()) else repository.observeReviewSchedule(uid) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val achievements: StateFlow<List<AchievementEntity>> = repository.observeAchievements()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userAchievements: StateFlow<List<UserAchievementEntity>> = loggedInUserId
        .flatMapLatest { uid -> if (uid == null) flowOf(emptyList()) else repository.observeUserAchievements(uid) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val leaderboard: StateFlow<List<LeaderboardEntity>> = repository.observeLeaderboard()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val shopItems: StateFlow<List<ShopItemEntity>> = repository.observeShopItems()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userInventory: StateFlow<List<UserInventoryEntity>> = loggedInUserId
        .flatMapLatest { uid -> if (uid == null) flowOf(emptyList()) else repository.observeInventory(uid) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notifications: StateFlow<List<NotificationEntity>> = loggedInUserId
        .flatMapLatest { uid -> if (uid == null) repository.observeAllNotifications() else repository.observeNotifications(uid) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allUsersAdmin: StateFlow<List<UserProfileEntity>> = repository.observeAllUsers()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Active Lesson Engine State
    private val _lessonState = MutableStateFlow(LessonSessionUiState())
    val lessonState: StateFlow<LessonSessionUiState> = _lessonState.asStateFlow()

    // AI Conversation State
    private val _aiReply = MutableStateFlow<AiTutorReply?>(null)
    val aiReply: StateFlow<AiTutorReply?> = _aiReply.asStateFlow()

    init {
        viewModelScope.launch {
            repository.initializeDatabase()
            _isSeeded.value = true
        }
    }

    override fun onCleared() {
        super.onCleared()
        audioCoach.release()
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun showMessage(msg: String) {
        _snackbarMessage.value = msg
    }

    fun clearAuthError() {
        _authError.value = null
    }

    // --- Auth Actions ---
    fun register(fullName: String, email: String, password: String, role: String = "USER") {
        viewModelScope.launch {
            _authBusy.value = true
            _authError.value = null
            repository.registerUser(fullName, email, password, role)
                .onFailure { _authError.value = it.message ?: "خطا در ثبت‌نام" }
            _authBusy.value = false
        }
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _authBusy.value = true
            _authError.value = null
            repository.loginUser(email, password)
                .onFailure { _authError.value = it.message ?: "خطا در ورود" }
            _authBusy.value = false
        }
    }

    fun resetPassword(email: String, newPassword: String) {
        viewModelScope.launch {
            _authBusy.value = true
            _authError.value = null
            repository.resetPassword(email, newPassword)
                .onSuccess { _snackbarMessage.value = "رمز عبور با موفقیت تغییر یافت. اکنون وارد شوید." }
                .onFailure { _authError.value = it.message ?: "خطا در بازیابی رمز" }
            _authBusy.value = false
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.logout()
        }
    }

    fun completeOnboarding(languageId: Long, dailyGoalMinutes: Int, placementCorrect: Int) {
        val uid = loggedInUserId.value ?: return
        viewModelScope.launch {
            repository.completeOnboarding(uid, languageId, dailyGoalMinutes, placementCorrect)
        }
    }

    // --- Audio & Language ---
    fun speakTargetText(text: String, slow: Boolean = false) {
        val langCode = selectedLanguage.value?.code ?: "en"
        val soundEnabled = currentUser.value?.soundEnabled ?: true
        audioCoach.speak(text, langCode, slow = slow, soundEnabled = soundEnabled)
    }

    fun switchTargetLanguage(languageId: Long) {
        val uid = loggedInUserId.value ?: return
        viewModelScope.launch {
            repository.switchTargetLanguage(uid, languageId)
            _snackbarMessage.value = "زبان مقصد تغییر کرد!"
        }
    }

    // --- Lesson Engine ---
    fun startLesson(lessonId: Long) {
        viewModelScope.launch {
            _aiReply.value = null
            _lessonState.value = LessonSessionUiState(isLoading = true)
            val bundle = repository.loadLessonBundle(lessonId)
            _lessonState.value = LessonSessionUiState(
                bundle = bundle,
                currentIndex = 0,
                correctCount = 0,
                isLoading = false,
                completionResult = null
            )
        }
    }

    fun recordExerciseOutcome(exercise: ExerciseEntity, isCorrect: Boolean, userAnswer: String) {
        val uid = loggedInUserId.value ?: return
        val current = _lessonState.value
        val newCorrect = if (isCorrect) current.correctCount + 1 else current.correctCount
        _lessonState.value = current.copy(correctCount = newCorrect)
        if (!isCorrect) {
            viewModelScope.launch {
                repository.recordMistake(uid, exercise, userAnswer)
            }
        }
    }

    fun advanceExercise() {
        val uid = loggedInUserId.value ?: return
        val state = _lessonState.value
        val bundle = state.bundle ?: return
        val nextIndex = state.currentIndex + 1
        if (nextIndex < bundle.exercises.size) {
            _aiReply.value = null
            _lessonState.value = state.copy(currentIndex = nextIndex)
        } else {
            viewModelScope.launch {
                val result = repository.completeLesson(
                    userId = uid,
                    lessonId = bundle.lesson.id,
                    correctCount = state.correctCount,
                    totalCount = bundle.exercises.size
                )
                _lessonState.value = state.copy(completionResult = result)
            }
        }
    }

    fun clearLessonSession() {
        _lessonState.value = LessonSessionUiState()
        _aiReply.value = null
    }

    fun requestConversationReply(userMessage: String, topic: String) {
        val lang = selectedLanguage.value
        viewModelScope.launch {
            _aiReply.value = aiTutorRepository.generateConversationReply(
                languageNameFa = lang?.persianName ?: "انگلیسی",
                targetLanguageCode = lang?.code ?: "en",
                userMessage = userMessage,
                scenarioTopic = topic
            )
        }
    }

    fun refillHeartForFree() {
        val uid = loggedInUserId.value ?: return
        viewModelScope.launch {
            repository.refillHeartFreePractice(uid)
            _snackbarMessage.value = "یک قلب با تمرین رایگان جوجو اضافه شد! ❤️"
        }
    }

    fun resolveMistake(mistakeId: Long) {
        viewModelScope.launch {
            repository.resolveMistake(mistakeId)
            _snackbarMessage.value = "اشتباه مرور و برطرف شد!"
        }
    }

    // --- Spaced Repetition ---
    fun submitVocabReview(vocabId: Long, quality: Int) {
        val uid = loggedInUserId.value ?: return
        viewModelScope.launch {
            repository.submitVocabReview(uid, vocabId, quality)
        }
    }

    // --- Shop, Leaderboard, Settings ---
    fun buyOrEquipShopItem(item: ShopItemEntity) {
        val uid = loggedInUserId.value ?: return
        viewModelScope.launch {
            repository.purchaseOrEquipShopItem(uid, item)
                .onSuccess { _snackbarMessage.value = it }
                .onFailure { _snackbarMessage.value = it.message ?: "خطا در خرید" }
        }
    }

    fun toggleFriend(entry: LeaderboardEntity) {
        viewModelScope.launch {
            repository.toggleFriend(entry.id, !entry.isFriend)
        }
    }

    fun markNotificationRead(id: Long) {
        viewModelScope.launch {
            repository.markNotificationRead(id)
        }
    }

    fun setDarkMode(enabled: Boolean) {
        viewModelScope.launch { repository.setDarkMode(enabled) }
    }

    fun updateSettings(
        fullName: String? = null,
        dailyGoalMinutes: Int? = null,
        notificationsEnabled: Boolean? = null,
        soundEnabled: Boolean? = null,
        uiLanguage: String? = null,
        isPrivateProfile: Boolean? = null,
        avatarEmoji: String? = null
    ) {
        val uid = loggedInUserId.value ?: return
        viewModelScope.launch {
            repository.updateSettings(
                userId = uid,
                fullName = fullName,
                dailyGoalMinutes = dailyGoalMinutes,
                notificationsEnabled = notificationsEnabled,
                soundEnabled = soundEnabled,
                uiLanguage = uiLanguage,
                isPrivateProfile = isPrivateProfile,
                avatarEmoji = avatarEmoji
            )
            _snackbarMessage.value = "تنظیمات ذخیره شد"
        }
    }

    // --- Admin Actions ---
    fun adminAddLanguage(code: String, persianName: String, nativeName: String, flag: String) {
        if (code.isBlank() || persianName.isBlank()) return
        viewModelScope.launch {
            repository.adminAddLanguage(code, persianName, nativeName, flag)
            _snackbarMessage.value = "زبان جدید اضافه شد"
        }
    }

    fun adminDeleteLanguage(language: LanguageEntity) {
        viewModelScope.launch {
            repository.adminDeleteLanguage(language)
            _snackbarMessage.value = "زبان حذف شد"
        }
    }

    fun adminAddCourse(languageId: Long, title: String, description: String, level: String) {
        if (title.isBlank()) return
        viewModelScope.launch {
            repository.adminAddCourse(languageId, title, description, level)
            _snackbarMessage.value = "دوره جدید ثبت شد"
        }
    }

    fun adminDeleteCourse(course: CourseEntity) {
        viewModelScope.launch { repository.adminDeleteCourse(course) }
    }

    fun adminAddUnit(courseId: Long, title: String, subtitle: String, badge: String) {
        if (title.isBlank()) return
        viewModelScope.launch {
            repository.adminAddUnit(courseId, title, subtitle, badge)
            _snackbarMessage.value = "فصل جدید اضافه شد"
        }
    }

    fun adminDeleteUnit(unit: UnitEntity) {
        viewModelScope.launch { repository.adminDeleteUnit(unit) }
    }

    fun adminAddLesson(unitId: Long, title: String, description: String, xp: Int, isExam: Boolean) {
        if (title.isBlank()) return
        viewModelScope.launch {
            repository.adminAddLesson(unitId, title, description, xp, isExam)
            _snackbarMessage.value = "درس جدید اضافه شد"
        }
    }

    fun adminDeleteLesson(lesson: LessonEntity) {
        viewModelScope.launch { repository.adminDeleteLesson(lesson) }
    }

    fun adminAddExercise(
        lessonId: Long,
        type: ExerciseType,
        promptFa: String,
        targetText: String,
        translationFa: String,
        correctAnswer: String,
        wrong1: String,
        wrong2: String,
        tipFa: String
    ) {
        if (promptFa.isBlank() || correctAnswer.isBlank()) return
        viewModelScope.launch {
            repository.adminAddExercise(lessonId, type, promptFa, targetText, translationFa, correctAnswer, wrong1, wrong2, tipFa)
            _snackbarMessage.value = "تمرین جدید به درس اضافه شد"
        }
    }

    fun adminDeleteExercise(exercise: ExerciseEntity) {
        viewModelScope.launch { repository.adminDeleteExercise(exercise) }
    }

    fun adminAddVocabulary(
        languageId: Long,
        word: String,
        phonetic: String,
        translationFa: String,
        example: String,
        exampleFa: String,
        category: String
    ) {
        if (word.isBlank() || translationFa.isBlank()) return
        viewModelScope.launch {
            repository.adminAddVocabulary(languageId, word, phonetic, translationFa, example, exampleFa, category)
            _snackbarMessage.value = "واژه جدید به بانک لغات اضافه شد"
        }
    }

    fun adminDeleteVocabulary(vocab: VocabularyEntity) {
        viewModelScope.launch { repository.adminDeleteVocabulary(vocab) }
    }

    fun adminSendNotification(titleFa: String, bodyFa: String) {
        if (titleFa.isBlank() || bodyFa.isBlank()) return
        viewModelScope.launch {
            repository.adminSendNotification(titleFa, bodyFa)
            _snackbarMessage.value = "اعلان عمومی ارسال شد"
        }
    }

    fun adminAdjustUserXp(user: UserProfileEntity, deltaXp: Int) {
        viewModelScope.launch {
            repository.adminAdjustUserXp(user, deltaXp)
            _snackbarMessage.value = "امتیاز کاربر به‌روزرسانی شد"
        }
    }

    companion object {
        fun factory(context: Context): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val appContext = context.applicationContext
                val db = JoghdDatabase.getInstance(appContext)
                val prefs = SessionPreferences(appContext)
                val repo = JoghdRepository(db, prefs)
                val aiRepo = PlaceholderAiTutorRepository()
                val audio = AudioCoach(appContext)
                return JoghdViewModel(repo, aiRepo, audio) as T
            }
        }
    }
}
