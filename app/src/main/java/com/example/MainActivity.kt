package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Leaderboard
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Route
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.AppEntryState
import com.example.ui.JoghdViewModel
import com.example.ui.components.JoghdTopStatsBar
import com.example.ui.screens.*
import com.example.ui.theme.*

private object JoghdRoutes {
    const val HOME = "home"
    const val PATH = "path"
    const val REVIEW = "review?tab={tab}"
    const val LEADERBOARD = "leaderboard"
    const val PROFILE = "profile"
    const val SHOP = "shop"
    const val SETTINGS = "settings"
    const val ADMIN = "admin"
    const val LESSON = "lesson/{lessonId}"

    fun reviewRoute(tab: Int = 0) = "review?tab=$tab"
    fun lessonRoute(lessonId: Long) = "lesson/$lessonId"
}

private data class NavTabItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val context = LocalContext.current
            val vm: JoghdViewModel = viewModel(factory = JoghdViewModel.factory(context))
            val darkMode by vm.darkModeEnabled.collectAsStateWithLifecycle()

            JoghdTheme(darkTheme = darkMode) {
                JoghdRootApp(vm = vm)
            }
        }
    }
}

@Composable
private fun JoghdRootApp(vm: JoghdViewModel) {
    val entryState by vm.entryState.collectAsStateWithLifecycle()
    val authBusy by vm.authBusy.collectAsStateWithLifecycle()
    val authError by vm.authError.collectAsStateWithLifecycle()
    val languages by vm.languages.collectAsStateWithLifecycle()
    val snackbarMessage by vm.snackbarMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(snackbarMessage) {
        val msg = snackbarMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            vm.clearSnackbar()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            when (val state = entryState) {
                AppEntryState.Loading -> SplashScreen()

                AppEntryState.Unauthenticated -> AuthScreen(
                    isBusy = authBusy,
                    errorMessage = authError,
                    onClearError = vm::clearAuthError,
                    onLogin = vm::login,
                    onRegister = vm::register,
                    onResetPassword = vm::resetPassword
                )

                is AppEntryState.NeedsOnboarding -> OnboardingScreen(
                    userName = state.user.fullName,
                    languages = languages,
                    onFinishOnboarding = vm::completeOnboarding
                )

                is AppEntryState.Ready -> JoghdMainScaffold(vm = vm)
            }
        }
    }
}

@Composable
private fun JoghdMainScaffold(vm: JoghdViewModel) {
    val navController = rememberNavController()
    val navBackStack by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStack?.destination?.route

    val user by vm.currentUser.collectAsStateWithLifecycle()
    val activeUser = user ?: return
    val languages by vm.languages.collectAsStateWithLifecycle()
    val selectedLang by vm.selectedLanguage.collectAsStateWithLifecycle()
    val courses by vm.allCourses.collectAsStateWithLifecycle()
    val units by vm.allUnits.collectAsStateWithLifecycle()
    val lessons by vm.allLessons.collectAsStateWithLifecycle()
    val exercises by vm.allExercises.collectAsStateWithLifecycle()
    val progressList by vm.userProgressList.collectAsStateWithLifecycle()
    val dailyActivities by vm.dailyActivities.collectAsStateWithLifecycle()
    val activeMistakes by vm.activeMistakes.collectAsStateWithLifecycle()
    val vocabulary by vm.vocabularyForSelectedLanguage.collectAsStateWithLifecycle()
    val allVocabulary by vm.allVocabulary.collectAsStateWithLifecycle()
    val reviewSchedules by vm.reviewSchedules.collectAsStateWithLifecycle()
    val achievements by vm.achievements.collectAsStateWithLifecycle()
    val userAchievements by vm.userAchievements.collectAsStateWithLifecycle()
    val leaderboard by vm.leaderboard.collectAsStateWithLifecycle()
    val shopItems by vm.shopItems.collectAsStateWithLifecycle()
    val inventory by vm.userInventory.collectAsStateWithLifecycle()
    val notifications by vm.notifications.collectAsStateWithLifecycle()
    val allUsersAdmin by vm.allUsersAdmin.collectAsStateWithLifecycle()
    val lessonState by vm.lessonState.collectAsStateWithLifecycle()
    val aiReply by vm.aiReply.collectAsStateWithLifecycle()
    val darkMode by vm.darkModeEnabled.collectAsStateWithLifecycle()

    var showLanguageDialog by remember { mutableStateOf(false) }
    var showNotificationsDialog by remember { mutableStateOf(false) }

    val progressMap = remember(progressList) { progressList.associateBy { it.lessonId } }
    val selectedCourseIds = remember(courses, selectedLang) {
        courses.filter { it.languageId == selectedLang?.id }.map { it.id }.toSet()
    }
    val selectedUnitIds = remember(units, selectedCourseIds) {
        units.filter { it.courseId in selectedCourseIds }.map { it.id }.toSet()
    }
    val selectedLangLessons = remember(lessons, selectedUnitIds) {
        lessons.filter { it.unitId in selectedUnitIds }
    }
    val completedCount = remember(selectedLangLessons, progressMap) {
        selectedLangLessons.count { progressMap[it.id]?.status == "COMPLETED" }
    }
    val nextLesson = remember(selectedLangLessons, progressMap) {
        selectedLangLessons.firstOrNull { progressMap[it.id]?.status == "UNLOCKED" }
            ?: selectedLangLessons.firstOrNull { progressMap[it.id]?.status != "COMPLETED" }
    }

    val now = System.currentTimeMillis()
    val dueReviewsCount = remember(vocabulary, reviewSchedules) {
        val map = reviewSchedules.associateBy { it.vocabularyId }
        vocabulary.count { v -> (map[v.id]?.nextReviewAt ?: 0L) <= now }
    }
    val todayEpoch = System.currentTimeMillis() / (24L * 60L * 60L * 1000L)
    val todayActivity = dailyActivities.firstOrNull { it.dateEpochDay == todayEpoch }
    val unreadNotifications = notifications.count { !it.isRead }

    val topLevelTabs = listOf(
        NavTabItem(JoghdRoutes.HOME, "خانه", Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
        NavTabItem(JoghdRoutes.PATH, "مسیر", Icons.Filled.Route, Icons.Outlined.Route, "nav_path"),
        NavTabItem(JoghdRoutes.REVIEW, "مرور", Icons.Filled.Psychology, Icons.Outlined.Psychology, "nav_review"),
        NavTabItem(JoghdRoutes.LEADERBOARD, "لیگ", Icons.Filled.Leaderboard, Icons.Outlined.Leaderboard, "nav_leaderboard"),
        NavTabItem(JoghdRoutes.PROFILE, "پروفایل", Icons.Filled.Person, Icons.Outlined.Person, "nav_profile")
    )

    val showMainChrome = currentRoute !in listOf(JoghdRoutes.LESSON, JoghdRoutes.SETTINGS, JoghdRoutes.ADMIN)

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isExpanded = maxWidth >= 720.dp

        Scaffold(
            topBar = {
                if (showMainChrome) {
                    Surface(modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars)) {
                        JoghdTopStatsBar(
                            user = activeUser,
                            language = selectedLang,
                            onLanguageClick = { showLanguageDialog = true },
                            onHeartsClick = {
                                if (activeUser.hearts < activeUser.maxHearts) {
                                    vm.refillHeartForFree()
                                } else {
                                    vm.showMessage("همه قلب‌هایت پر است! ❤️")
                                }
                            },
                            onNotificationsClick = { showNotificationsDialog = true },
                            unreadNotifications = unreadNotifications
                        )
                    }
                }
            },
            bottomBar = {
                if (showMainChrome && !isExpanded) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        topLevelTabs.forEach { tab ->
                            val selected = currentRoute?.startsWith(tab.route.substringBefore("?")) == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    val target = if (tab.route == JoghdRoutes.REVIEW) JoghdRoutes.reviewRoute(0) else tab.route
                                    navController.navigate(target) {
                                        popUpTo(JoghdRoutes.HOME) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag(tab.testTag),
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = ForestGreen,
                                    selectedTextColor = ForestGreen,
                                    indicatorColor = MintSoft
                                )
                            )
                        }
                    }
                }
            }
        ) { padding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                if (showMainChrome && isExpanded) {
                    NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                        topLevelTabs.forEach { tab ->
                            val selected = currentRoute?.startsWith(tab.route.substringBefore("?")) == true
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    val target = if (tab.route == JoghdRoutes.REVIEW) JoghdRoutes.reviewRoute(0) else tab.route
                                    navController.navigate(target) {
                                        popUpTo(JoghdRoutes.HOME) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) }
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = JoghdRoutes.HOME,
                        modifier = Modifier.widthIn(max = 840.dp).fillMaxSize()
                    ) {
                        composable(JoghdRoutes.HOME) {
                            HomeDashboardScreen(
                                user = activeUser,
                                selectedLanguage = selectedLang,
                                nextLesson = nextLesson,
                                completedLessonsCount = completedCount,
                                totalLessonsCount = selectedLangLessons.size,
                                dueReviewsCount = dueReviewsCount,
                                activeMistakesCount = activeMistakes.size,
                                todayActivity = todayActivity,
                                recentActivities = dailyActivities,
                                onStartNextLesson = { lid ->
                                    vm.startLesson(lid)
                                    navController.navigate(JoghdRoutes.lessonRoute(lid))
                                },
                                onOpenPath = { navController.navigate(JoghdRoutes.PATH) },
                                onOpenSmartReview = { navController.navigate(JoghdRoutes.reviewRoute(0)) },
                                onOpenConversation = { navController.navigate(JoghdRoutes.reviewRoute(2)) },
                                onOpenShop = { navController.navigate(JoghdRoutes.SHOP) }
                            )
                        }

                        composable(JoghdRoutes.PATH) {
                            LearningPathScreen(
                                selectedLanguage = selectedLang,
                                courses = courses,
                                units = units,
                                lessons = lessons,
                                progressMap = progressMap,
                                onStartLesson = { lid ->
                                    vm.startLesson(lid)
                                    navController.navigate(JoghdRoutes.lessonRoute(lid))
                                },
                                onLockedLessonClick = {
                                    vm.showMessage("ابتدا درس قبلی را کامل کن تا این مرحله باز شود!")
                                }
                            )
                        }

                        composable(
                            route = JoghdRoutes.REVIEW,
                            arguments = listOf(navArgument("tab") { type = NavType.IntType; defaultValue = 0 })
                        ) { entry ->
                            val initialTab = entry.arguments?.getInt("tab") ?: 0
                            SmartReviewScreen(
                                vocabulary = vocabulary,
                                reviews = reviewSchedules,
                                mistakes = activeMistakes,
                                equippedSkinId = activeUser.equippedSkinId,
                                aiReply = aiReply,
                                initialTab = initialTab,
                                onSpeak = { text -> vm.speakTargetText(text, slow = false) },
                                onSubmitSrsReview = vm::submitVocabReview,
                                onResolveMistake = vm::resolveMistake,
                                onSendConversation = vm::requestConversationReply
                            )
                        }

                        composable(JoghdRoutes.LEADERBOARD) {
                            LeaderboardScreen(
                                entries = leaderboard,
                                onToggleFriend = vm::toggleFriend
                            )
                        }

                        composable(JoghdRoutes.PROFILE) {
                            ProfileScreen(
                                user = activeUser,
                                language = selectedLang,
                                completedLessonsCount = completedCount,
                                achievements = achievements,
                                unlockedIds = userAchievements.map { it.achievementId }.toSet(),
                                dailyActivities = dailyActivities,
                                onOpenSettings = { navController.navigate(JoghdRoutes.SETTINGS) },
                                onOpenShop = { navController.navigate(JoghdRoutes.SHOP) },
                                onOpenAdmin = { navController.navigate(JoghdRoutes.ADMIN) }
                            )
                        }

                        composable(JoghdRoutes.SHOP) {
                            ShopScreen(
                                user = activeUser,
                                items = shopItems,
                                inventory = inventory,
                                onBuyOrEquip = vm::buyOrEquipShopItem
                            )
                        }

                        composable(JoghdRoutes.SETTINGS) {
                            SettingsScreen(
                                user = activeUser,
                                darkModeEnabled = darkMode,
                                onToggleDarkMode = vm::setDarkMode,
                                onSaveSettings = vm::updateSettings,
                                onLogout = vm::logout,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(JoghdRoutes.ADMIN) {
                            AdminPanelScreen(
                                languages = languages,
                                courses = courses,
                                units = units,
                                lessons = lessons,
                                exercises = exercises,
                                vocabulary = allVocabulary,
                                users = allUsersAdmin,
                                notifications = notifications,
                                onAddLanguage = vm::adminAddLanguage,
                                onDeleteLanguage = vm::adminDeleteLanguage,
                                onAddCourse = vm::adminAddCourse,
                                onDeleteCourse = vm::adminDeleteCourse,
                                onAddUnit = vm::adminAddUnit,
                                onDeleteUnit = vm::adminDeleteUnit,
                                onAddLesson = vm::adminAddLesson,
                                onDeleteLesson = vm::adminDeleteLesson,
                                onAddExercise = vm::adminAddExercise,
                                onDeleteExercise = vm::adminDeleteExercise,
                                onAddVocabulary = vm::adminAddVocabulary,
                                onDeleteVocabulary = vm::adminDeleteVocabulary,
                                onSendNotification = vm::adminSendNotification,
                                onAdjustUserXp = vm::adminAdjustUserXp,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(
                            route = JoghdRoutes.LESSON,
                            arguments = listOf(navArgument("lessonId") { type = NavType.LongType })
                        ) {
                            LessonEngineScreen(
                                session = lessonState,
                                hearts = activeUser.hearts,
                                equippedSkinId = activeUser.equippedSkinId,
                                languageCode = selectedLang?.code ?: "en",
                                aiReply = aiReply,
                                onSpeak = vm::speakTargetText,
                                onAskConversationReply = vm::requestConversationReply,
                                onCheckOutcome = vm::recordExerciseOutcome,
                                onAdvance = vm::advanceExercise,
                                onRefillHeart = vm::refillHeartForFree,
                                onClose = {
                                    vm.clearLessonSession()
                                    navController.popBackStack()
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showLanguageDialog) {
        AlertDialog(
            onDismissRequest = { showLanguageDialog = false },
            title = { Text("انتخاب زبان مقصد") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    languages.forEach { lang ->
                        val active = lang.id == activeUser.selectedLanguageId
                        Surface(
                            onClick = {
                                vm.switchTargetLanguage(lang.id)
                                showLanguageDialog = false
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = if (active) MintSoft else CreamWarm,
                            border = BorderStroke(1.dp, if (active) PrimaryGreen else BorderSoft),
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("${lang.flagEmoji} ${lang.persianName}", style = MaterialTheme.typography.titleSmall)
                                if (active) Text("فعال ✓", color = PrimaryGreenPressed)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showLanguageDialog = false }) { Text("بستن") }
            }
        )
    }

    if (showNotificationsDialog) {
        AlertDialog(
            onDismissRequest = { showNotificationsDialog = false },
            title = { Text("🔔 اعلان‌های جغد") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (notifications.isEmpty()) {
                        Text("اعلان جدیدی وجود ندارد.")
                    } else {
                        notifications.take(5).forEach { n ->
                            Surface(
                                onClick = { vm.markNotificationRead(n.id) },
                                shape = RoundedCornerShape(12.dp),
                                color = if (n.isRead) CreamWarm else MintSoft,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(n.titleFa, style = MaterialTheme.typography.titleSmall, color = ForestGreen)
                                    Text(n.bodyFa, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showNotificationsDialog = false }) { Text("متوجه شدم") }
            }
        )
    }
}
