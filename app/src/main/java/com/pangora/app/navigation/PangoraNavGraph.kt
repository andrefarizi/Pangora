package com.pangora.app.navigation

import com.pangora.app.core.util.rememberPhotoPicker
import com.pangora.app.core.util.rememberNotificationPermissionRequest
import com.pangora.app.core.util.rememberLocationPermissionRequest
import com.pangora.app.core.model.UserRole
import com.pangora.app.core.model.TasteOptions
import com.pangora.app.core.model.RecipeItem
import com.pangora.app.core.designsystem.theme.Neutral500
import com.pangora.app.core.designsystem.theme.Neutral50
import com.pangora.app.core.designsystem.components.PangoraTopBar
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.background
import android.app.Activity
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.EaseOut
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.pangora.app.core.designsystem.components.PangoraBottomBar
import com.pangora.app.core.designsystem.components.PangoraTab
import com.pangora.app.core.designsystem.components.PangoraToast
import com.pangora.app.core.model.EatingMode
import com.pangora.app.core.model.MealSlotType
import com.pangora.app.roles.creator.dashboard.CreatorDashboardScreen
import com.pangora.app.roles.creator.onboarding.BecomeCreatorScreen
import com.pangora.app.roles.creator.recipe_editor.PreviewPublishRecipeScreen
import com.pangora.app.roles.creator.recipe_editor.RecipeSubmittedScreen
import com.pangora.app.roles.creator.recipe_editor.WriteRecipeInfoScreen
import com.pangora.app.roles.creator.recipe_editor.WriteRecipeIngredientsScreen
import com.pangora.app.roles.creator.recipe_editor.WriteRecipeStepsScreen
import com.pangora.app.roles.guest.auth.ForgotPasswordScreen
import com.pangora.app.roles.guest.auth.LoginScreen
import com.pangora.app.roles.guest.auth.RegisterScreen
import com.pangora.app.roles.guest.auth.VerifyOtpScreen
import com.pangora.app.roles.guest.setup.LocationPermissionScreen
import com.pangora.app.roles.guest.setup.SelectProfileScreen
import com.pangora.app.roles.guest.setup.SetupBudgetScreen
import com.pangora.app.roles.guest.setup.SetupCompleteScreen
import com.pangora.app.roles.guest.setup.SetupReminderScreen
import com.pangora.app.roles.guest.setup.TasteRestrictionsScreen
import com.pangora.app.roles.guest.splash.OnboardingScreen
import com.pangora.app.roles.guest.splash.SplashScreen
import com.pangora.app.roles.guest.splash.WelcomeScreen
import com.pangora.app.roles.user.budget.BudgetGuideScreen
import com.pangora.app.roles.user.budget.BudgetMonitorScreen
import com.pangora.app.roles.user.budget.EditBudgetScreen
import com.pangora.app.roles.user.budget.ExpenseDetailScreen
import com.pangora.app.roles.user.budget.ExpenseHistoryScreen
import com.pangora.app.roles.user.budget.ExpenseLoggedScreen
import com.pangora.app.roles.user.budget.LogExpenseSheet
import com.pangora.app.roles.user.community.CommentsScreen
import com.pangora.app.roles.user.community.CreatorProfileScreen
import com.pangora.app.roles.user.community.RecipeCollectionScreen
import com.pangora.app.roles.user.community.RecipesHubScreen
import com.pangora.app.roles.user.community.SubmitRecookScreen
import com.pangora.app.roles.user.home.HomeScreen
import com.pangora.app.roles.user.home.LocationPickerSheet
import com.pangora.app.roles.user.home.NotificationScreen
import com.pangora.app.roles.user.mealplan.AutoMealPlanWizardScreen
import com.pangora.app.roles.user.mealplan.MealPlanScreen
import com.pangora.app.roles.user.mealplan.ShoppingListScreen
import com.pangora.app.roles.user.profile.AchievementsScreen
import com.pangora.app.roles.user.profile.EatingPreferencesScreen
import com.pangora.app.roles.user.profile.EditProfileScreen
import com.pangora.app.roles.user.profile.FavoritesScreen
import com.pangora.app.roles.user.profile.HelpCenterScreen
import com.pangora.app.roles.user.profile.MealRemindersScreen
import com.pangora.app.roles.user.profile.ProfileScreen
import com.pangora.app.roles.user.scan.CookingCompleteScreen
import com.pangora.app.roles.user.scan.CookingModeScreen
import com.pangora.app.roles.user.scan.CookingOverviewScreen
import com.pangora.app.roles.user.scan.MatchedRecipesScreen
import com.pangora.app.roles.user.scan.RecipeDetailScreen
import com.pangora.app.roles.user.scan.ReviewIngredientsScreen
import com.pangora.app.roles.user.scan.ScanCameraScreen
import com.pangora.app.roles.user.scan.ScanGuideScreen
import com.pangora.app.roles.user.search.FilterSortSheet
import com.pangora.app.roles.user.search.MenuDetailScreen
import com.pangora.app.roles.user.search.NutritionInfoScreen
import com.pangora.app.roles.user.search.ReviewsScreen
import com.pangora.app.roles.user.search.SearchResultsScreen
import com.pangora.app.roles.user.search.SearchScreen
import com.pangora.app.roles.user.search.WriteReviewScreen
import com.pangora.app.roles.user.warung.WarungDetailScreen
import com.pangora.app.roles.user.warung.WarungMapScreen
import com.pangora.app.roles.user.warung.WarungRouteScreen
import kotlinx.coroutines.delay

@Composable
fun PangoraApp() {
    val navController = rememberNavController()
    val state = rememberPangoraAppState()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    var splashIsLight by remember { mutableStateOf(false) }
    LaunchedEffect(currentRoute) {
        if (currentRoute == PangoraRoutes.SPLASH) splashIsLight = false
    }
    // Figma: the splash dissolves in 400 ms on its own, or in 300 ms when tapped to skip
    var splashDissolveMillis by remember { mutableStateOf(400) }
    val dissolveFromSplash: AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition? = {
        if (initialState.destination.route == PangoraRoutes.SPLASH) {
            fadeIn(tween(splashDissolveMillis, easing = EaseOut))
        } else {
            null
        }
    }
    // Bintang yang dipilih di layar "Masakan selesai" dibawa ke formulir recook
    var submittedPublicly by rememberSaveable { mutableStateOf(true) }
    var recookRating by rememberSaveable { mutableIntStateOf(0) }
    val isDarkBarScreen = (currentRoute == PangoraRoutes.SPLASH && !splashIsLight) || currentRoute == PangoraRoutes.SCAN_CAMERA
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !isDarkBarScreen
            controller.isAppearanceLightNavigationBars = !isDarkBarScreen
        }
    }

    // Auto-hydrate backend data on startup (public menus/warungs + authenticated profile if token present)
    LaunchedEffect(Unit) {
        state.hydrateFromBackend()
    }

    // Auto-dismiss toast
    LaunchedEffect(state.toastMessage) {
        if (state.toastMessage != null) {
            delay(2400)
            state.toastMessage = null
        }
    }

    // Catatan yang dibuat saat offline dikirim ulang sampai semuanya tersimpan di server
    LaunchedEffect(state.pendingExpenseCount > 0) {
        while (state.pendingExpenseCount > 0) {
            delay(20_000)
            state.retryPendingExpenses()
        }
    }

    val clearAndOpen: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.id) { inclusive = true }
            launchSingleTop = true
        }
    }
    val openLogin = {
        clearAndOpen(PangoraRoutes.WELCOME)
        navController.navigate(PangoraRoutes.LOGIN)
    }
    val openAfterLogin: (LoginDestination) -> Unit = { destination ->
        when (destination) {
            LoginDestination.HOME -> clearAndOpen(PangoraRoutes.HOME)
            LoginDestination.SETUP -> clearAndOpen(PangoraRoutes.SETUP_PROFILE)
            LoginDestination.VERIFY_EMAIL -> navController.navigate(PangoraRoutes.VERIFY_OTP) { launchSingleTop = true }
        }
    }
    val backHome: () -> Unit = {
        if (!navController.popBackStack(PangoraRoutes.HOME, inclusive = false)) clearAndOpen(PangoraRoutes.HOME)
    }
    // Tab utama dibuka dengan cara yang sama dari navbar maupun dari tombol di Beranda
    val openTab: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(PangoraRoutes.HOME) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    LaunchedEffect(state.sessionExpired) {
        if (state.sessionExpired) state.endExpiredSession { openLogin() }
    }

    val activeTab = when (currentRoute) {
        PangoraRoutes.HOME -> PangoraTab.Beranda
        PangoraRoutes.MEAL_PLAN -> PangoraTab.Rencana
        PangoraRoutes.RECIPES -> PangoraTab.Resep
        PangoraRoutes.PROFILE -> PangoraTab.Profil
        else -> null
    }

    Box(modifier = Modifier.fillMaxSize()) {
        NavHost(
            navController = navController,
            startDestination = PangoraRoutes.SPLASH
        ) {
            // === ROLE: GUEST (Sections 01-03) ===
            composable(
                route = PangoraRoutes.SPLASH,
                exitTransition = { ExitTransition.KeepUntilTransitionsFinished }
            ) {
                SplashScreen(
                    onFinished = { skipped ->
                        splashDissolveMillis = if (skipped) 300 else 400
                        val next = when {
                            !state.hasValidSession() -> PangoraRoutes.WELCOME
                            state.isSetupPending -> PangoraRoutes.SETUP_PROFILE
                            else -> PangoraRoutes.HOME
                        }
                        navController.navigate(next) { popUpTo(PangoraRoutes.SPLASH) { inclusive = true } }
                    },
                    onLightBackgroundChange = { splashIsLight = it }
                )
            }
            composable(PangoraRoutes.WELCOME, enterTransition = dissolveFromSplash) {
                WelcomeScreen(
                    onStartClick = { navController.navigate(PangoraRoutes.ONBOARDING) },
                    onLoginClick = { navController.navigate(PangoraRoutes.LOGIN) }
                )
            }
            composable(PangoraRoutes.ONBOARDING) {
                OnboardingScreen(
                    onFinished = { navController.navigate(PangoraRoutes.REGISTER) },
                    onBackClick = { navController.popBackStack() },
                    onLoginClick = { navController.navigate(PangoraRoutes.LOGIN) }
                )
            }
            composable(PangoraRoutes.REGISTER) {
                RegisterScreen(
                    onBackClick = { navController.popBackStack() },
                    isBusy = state.isBusy,
                    onLoginClick = { navController.navigate(PangoraRoutes.LOGIN) { launchSingleTop = true } },
                    onRegisterSubmit = { name, email, password ->
                        state.performRegister(name, email, password) { navController.navigate(PangoraRoutes.VERIFY_OTP) }
                    }
                )
            }
            composable(PangoraRoutes.VERIFY_OTP) {
                VerifyOtpScreen(
                    email = state.profile.email,
                    onBackClick = { navController.popBackStack() },
                    isBusy = state.isBusy,
                    onResendClick = { onSent -> state.performResendOtp(onSent) },
                    onVerifyCode = { code -> state.performVerifyOtp(code, openAfterLogin) }
                )
            }
            composable(PangoraRoutes.LOGIN) {
                LoginScreen(
                    onBackClick = { navController.popBackStack() },
                    onForgotPasswordClick = { navController.navigate(PangoraRoutes.FORGOT_PASSWORD) },
                    onRegisterClick = { navController.navigate(PangoraRoutes.REGISTER) { launchSingleTop = true } },
                    isBusy = state.isBusy,
                    onLoginSubmit = { email, password -> state.performLogin(email, password, openAfterLogin) }
                )
            }
            composable(PangoraRoutes.FORGOT_PASSWORD) {
                ForgotPasswordScreen(
                    isBusy = state.isBusy,
                    onBackClick = { navController.popBackStack() },
                    onRequestCode = { email, onSent -> state.requestPasswordReset(email, onSent) },
                    onResetPassword = { email, code, password ->
                        state.resetPassword(email, code, password) { navController.popBackStack() }
                    }
                )
            }
            composable(PangoraRoutes.SETUP_PROFILE) {
                SelectProfileScreen(
                    selectedType = state.profile.profileType,
                    livingPlace = state.profile.livingPlace,
                    onSelectType = { state.profile = state.profile.copy(profileType = it) },
                    onLivingPlaceChange = { state.profile = state.profile.copy(livingPlace = it) },
                    onBackClick = { navController.popBackStack() },
                    onNextClick = { navController.navigate(PangoraRoutes.SETUP_BUDGET) }
                )
            }
            composable(PangoraRoutes.SETUP_BUDGET) {
                SetupBudgetScreen(
                    settings = state.budgetSettings,
                    onUpdate = { state.budgetSettings = it },
                    onBackClick = { navController.popBackStack() },
                    onNextClick = { navController.navigate(PangoraRoutes.SETUP_TASTE) }
                )
            }
            composable(PangoraRoutes.SETUP_TASTE) {
                TasteRestrictionsScreen(
                    selectedRestrictions = state.profile.dietaryPreferences,
                    selectedAllergies = state.profile.allergies,
                    spiceLevel = state.profile.spiceLevel,
                    onToggleRestriction = { item ->
                        val cur = state.profile.dietaryPreferences
                        state.profile = state.profile.copy(
                            dietaryPreferences = if (item in cur) cur - item else cur + item
                        )
                    },
                    onToggleAllergy = { item ->
                        state.profile = state.profile.copy(allergies = TasteOptions.toggleAllergy(state.profile.allergies, item))
                    },
                    onSpiceLevelChange = { state.profile = state.profile.copy(spiceLevel = it) },
                    onBackClick = { navController.popBackStack() },
                    onNextClick = { navController.navigate(PangoraRoutes.SETUP_REMINDER) }
                )
            }
            composable(PangoraRoutes.SETUP_REMINDER) {
                var remindersWanted by remember { mutableStateOf(false) }
                val askNotifications = rememberNotificationPermissionRequest { granted ->
                    state.remindersMasterEnabled = remindersWanted && granted
                    if (remindersWanted && !granted) state.showToast("Izin notifikasi ditolak. Pengingat bisa dinyalakan nanti di Profil.", isError = true)
                    navController.navigate(PangoraRoutes.SETUP_LOCATION)
                }
                SetupReminderScreen(
                    reminders = state.mealReminders,
                    onToggleReminder = { state.toggleReminder(it) },
                    onBackClick = { navController.popBackStack() },
                    onNextClick = { enabled ->
                        remindersWanted = enabled
                        if (enabled) {
                            askNotifications()
                        } else {
                            state.remindersMasterEnabled = false
                            navController.navigate(PangoraRoutes.SETUP_LOCATION)
                        }
                    }
                )
            }
            composable(PangoraRoutes.SETUP_LOCATION) {
                val openComplete = { navController.navigate(PangoraRoutes.SETUP_COMPLETE) }
                val askLocation = rememberLocationPermissionRequest { granted ->
                    if (granted) state.useGpsForSetup(openComplete)
                    else state.showToast("Izin lokasi ditolak. Isi alamatmu secara manual.", isError = true)
                }
                LocationPermissionScreen(
                    isBusy = state.isBusy,
                    onBackClick = { navController.popBackStack() },
                    onUseGps = askLocation,
                    onManualAddress = { label, detail -> state.useManualAddress(label, detail, openComplete) }
                )
            }
            composable(PangoraRoutes.SETUP_COMPLETE) {
                SetupCompleteScreen(
                    profile = state.profile,
                    budget = state.budgetSettings,
                    activeReminderCount = if (state.remindersMasterEnabled) state.mealReminders.count { it.enabled } else 0,
                    isBusy = state.isBusy,
                    onEditProfile = { navController.navigate(PangoraRoutes.SETUP_PROFILE) },
                    onEditBudget = { navController.navigate(PangoraRoutes.SETUP_BUDGET) },
                    onEditRestrictions = { navController.navigate(PangoraRoutes.SETUP_TASTE) },
                    onEditLocation = { navController.navigate(PangoraRoutes.SETUP_LOCATION) },
                    onEditReminder = { navController.navigate(PangoraRoutes.SETUP_REMINDER) },
                    onFinishClick = {
                        state.completeOnboarding {
                            state.tourStep = 0
                            clearAndOpen(PangoraRoutes.HOME)
                        }
                    },
                    onSkipTour = {
                        state.completeOnboarding {
                            state.tourStep = null
                            clearAndOpen(PangoraRoutes.HOME)
                        }
                    }
                )
            }

            // === ROLE: USER — Top-level Tabs ===
            composable(PangoraRoutes.HOME, enterTransition = dissolveFromSplash) {
                LaunchedEffect(Unit) { state.loadAchievements() }
                HomeScreen(
                    profile = state.profile,
                    dailyBudget = state.budgetSettings.dailyBudget,
                    spentToday = state.spentToday,
                    mealsLoggedCount = state.expenses.map { it.mealSlot }.distinct().count { it != MealSlotType.SNACK },
                    unreadNotificationCount = state.unreadNotificationCount,
                    menus = state.menus,
                    warungs = state.warungs,
                    recipes = state.recipes,
                    bookmarkedRecipeIds = state.bookmarkedRecipeIds,
                    followedCreatorIds = state.followedCreatorIds,
                    challenge = state.achievements.challenge,
                    banners = state.homeBanners,
                    onBannerClick = { route ->
                        if (route == PangoraRoutes.RECIPES || route == PangoraRoutes.MEAL_PLAN) openTab(route) else navController.navigate(route)
                    },
                    showTourStep = state.tourStep,
                    onTourNext = {
                        val cur = state.tourStep ?: 0
                        state.tourStep = if (cur >= 2) null else cur + 1
                    },
                    onTourSkip = { state.tourStep = null },
                    onLocationClick = { state.showLocationSheet = true },
                    onNotificationClick = { navController.navigate(PangoraRoutes.NOTIFICATIONS) },
                    onSearchClick = { navController.navigate(PangoraRoutes.SEARCH) },
                    onFilterClick = { state.showFilterSheet = true },
                    onBudgetDetailClick = { navController.navigate(PangoraRoutes.BUDGET_MONITOR) },
                    onScanClick = { navController.navigate(PangoraRoutes.SCAN_GUIDE) },
                    onPlanClick = { openTab(PangoraRoutes.MEAL_PLAN) },
                    onCategoryClick = { cat -> navController.navigate(PangoraRoutes.searchResults(cat)) },
                    onMenuClick = { id -> navController.navigate(PangoraRoutes.menuDetail(id)) },
                    onSeeAllMenus = { navController.navigate(PangoraRoutes.searchResults("Semua")) },
                    onWarungMapClick = { navController.navigate(PangoraRoutes.WARUNG_MAP) },
                    onWarungClick = { id -> navController.navigate(PangoraRoutes.warungDetail(id)) },
                    onRecipeClick = { id -> navController.navigate(PangoraRoutes.recipeDetail(id)) },
                    onSeeAllRecipes = { openTab(PangoraRoutes.RECIPES) },
                    onToggleBookmark = { state.toggleBookmarkRecipe(it) },
                    onCreatorClick = { id -> navController.navigate(PangoraRoutes.creatorProfile(id)) },
                    onChallengeDetailClick = { navController.navigate(PangoraRoutes.ACHIEVEMENTS) },
                    onProfileClick = { openTab(PangoraRoutes.PROFILE) }
                )
            }

            composable(PangoraRoutes.MEAL_PLAN) {
                MealPlanScreen(
                    planWeek = { offset -> state.planWeek(offset) },
                    dailyBudget = state.budgetSettings.dailyBudget,
                    menus = state.menus,
                    onAssignMeal = { date, slot, menu -> state.assignMeal(date, slot, menu) },
                    onCopyWeek = { onSuccess -> state.copyThisWeekToNext(onSuccess) },
                    onAutoPlanClick = { navController.navigate(PangoraRoutes.AUTO_MEAL_PLAN) },
                    onShoppingListClick = { navController.navigate(PangoraRoutes.SHOPPING_LIST) },
                    onMenuClick = { id -> navController.navigate(PangoraRoutes.menuDetail(id)) }
                )
            }

            composable(PangoraRoutes.RECIPES) {
                RecipesHubScreen(
                    recipes = state.recipes,
                    followedCreatorIds = state.followedCreatorIds,
                    bookmarkedRecipeIds = state.bookmarkedRecipeIds,
                    onCollectionsClick = { navController.navigate(PangoraRoutes.COLLECTIONS) },
                    onScanBannerClick = { navController.navigate(PangoraRoutes.SCAN_GUIDE) },
                    onRecipeClick = { id -> navController.navigate(PangoraRoutes.recipeDetail(id)) },
                    onToggleBookmark = { state.toggleBookmarkRecipe(it) },
                    onCreatorClick = { id -> navController.navigate(PangoraRoutes.creatorProfile(id)) },
                    onWriteRecipeClick = {
                        navController.navigate(
                            if (state.profile.role == UserRole.CREATOR) PangoraRoutes.WRITE_RECIPE_INFO else PangoraRoutes.BECOME_CREATOR
                        )
                    }
                )
            }

            composable(PangoraRoutes.PROFILE) {
                val askNotifications = rememberNotificationPermissionRequest { granted ->
                    if (granted) state.setRemindersEnabled(true) else state.showToast("Izin notifikasi ditolak. Nyalakan lewat pengaturan HP.", isError = true)
                }
                val isCreator = state.profile.role == UserRole.CREATOR
                LaunchedEffect(isCreator) {
                    state.loadAchievements()
                    if (isCreator) state.loadCreatorDashboard()
                }
                ProfileScreen(
                    recipeCount = state.creatorRecipes.size,
                    profile = state.profile,
                    budget = state.budgetSettings,
                    remindersEnabled = state.remindersMasterEnabled,
                    onToggleReminders = { if (it) askNotifications() else state.setRemindersEnabled(false) },
                    onEditProfileClick = { navController.navigate(PangoraRoutes.EDIT_PROFILE) },
                    onCreatorDashboardClick = { navController.navigate(PangoraRoutes.CREATOR_DASHBOARD) },
                    onBecomeCreatorClick = { navController.navigate(PangoraRoutes.BECOME_CREATOR) },
                    onPreferencesClick = { navController.navigate(PangoraRoutes.PREFERENCES) },
                    onEditBudgetClick = { navController.navigate(PangoraRoutes.EDIT_BUDGET) },
                    onFavoritesClick = { navController.navigate(PangoraRoutes.FAVORITES) },
                    onAchievementsClick = { navController.navigate(PangoraRoutes.ACHIEVEMENTS) },
                    onRemindersClick = { navController.navigate(PangoraRoutes.MEAL_REMINDERS) },
                    onHelpClick = { navController.navigate(PangoraRoutes.HELP_CENTER) },
                    onLogoutConfirmed = { state.performLogout { openLogin() } }
                )
            }

            // === Section 04 Notifications ===
            composable(PangoraRoutes.NOTIFICATIONS) {
                LaunchedEffect(Unit) { state.loadNotifications() }
                NotificationScreen(
                    notifications = state.notifications,
                    onBackClick = { navController.popBackStack() },
                    onMarkAllRead = {
                        state.markAllNotificationsRead()
                    },
                    onNotificationClick = { entry ->
                        val ref = entry.refId
                        when {
                            entry.type == "budget" -> navController.navigate(PangoraRoutes.BUDGET_MONITOR)
                            entry.type == "recipe" && !ref.isNullOrBlank() -> navController.navigate(PangoraRoutes.recipeDetail(ref))
                            entry.type == "recipe" -> openTab(PangoraRoutes.RECIPES)
                            entry.type == "achievement" || entry.type == "challenge" -> navController.navigate(PangoraRoutes.ACHIEVEMENTS)
                        }
                    }
                )
            }

            // === Section 05 Search & Detail Menu ===
            composable(PangoraRoutes.SEARCH) {
                SearchScreen(
                    recent = state.recentSearches,
                    menus = state.menus,
                    onRecentChange = { state.updateRecentSearches(it) },
                    onBackClick = { navController.popBackStack() },
                    onSearchSubmit = { q ->
                        state.rememberSearch(q)
                        navController.navigate(PangoraRoutes.searchResults(q))
                    },
                    onFilterClick = { state.showFilterSheet = true }
                )
            }
            composable(
                PangoraRoutes.SEARCH_RESULTS,
                arguments = listOf(navArgument("query") { type = NavType.StringType })
            ) { entry ->
                val q = entry.arguments?.getString("query").orEmpty()
                SearchResultsScreen(
                    initialQuery = if (q == "Semua") "" else q,
                    menus = state.menus,
                    recipes = state.recipes,
                    filter = state.searchFilter,
                    remainingBudget = state.budgetSettings.dailyBudget - state.spentToday,
                    onSearch = { state.rememberSearch(it) },
                    onResetFilter = { state.searchFilter = SearchFilter() },
                    onRecipesClick = { openTab(PangoraRoutes.RECIPES) },
                    onBackClick = { navController.popBackStack() },
                    onFilterClick = { state.showFilterSheet = true },
                    onMenuClick = { id -> navController.navigate(PangoraRoutes.menuDetail(id)) }
                )
            }
            composable(
                PangoraRoutes.MENU_DETAIL,
                arguments = listOf(navArgument("menuId") { type = NavType.StringType })
            ) { entry ->
                val id = entry.arguments?.getString("menuId")
                val menu = state.menus.find { it.id == id }
                if (menu == null) {
                    NotFoundScreen("Menu ini tidak ditemukan", onBackClick = { navController.popBackStack() })
                    return@composable
                }
                val linkedRecipe = menu.linkedRecipeId?.let { state.recipeById(it) }
                LaunchedEffect(menu.linkedRecipeId) {
                    menu.linkedRecipeId?.let { state.openRecipe(it) {} }
                }
                MenuDetailScreen(
                    menu = menu,
                    warung = state.warungs.find { it.id == menu.warungId },
                    linkedRecipe = linkedRecipe,
                    isFavorite = menu.id in state.favoriteMenuIds,
                    onToggleFavorite = { state.toggleFavoriteMenu(menu.id) },
                    onBackClick = { navController.popBackStack() },
                    onNutritionClick = { navController.navigate(PangoraRoutes.nutritionInfo(menu.id)) },
                    onReviewsClick = { navController.navigate(PangoraRoutes.reviews(menu.id)) },
                    onWarungMapClick = { navController.navigate(PangoraRoutes.WARUNG_MAP) },
                    onWarungClick = { wid -> navController.navigate(PangoraRoutes.warungDetail(wid)) },
                    onLogPurchaseClick = { total ->
                        state.expenseForm = PangoraAppState.ExpenseForm(title = menu.title, amount = total)
                    },
                    onStartCookingClick = { linkedRecipe?.let { navController.navigate(PangoraRoutes.cookingOverview(it.id)) } },
                    onBrowseRecipesClick = { openTab(PangoraRoutes.RECIPES) }
                )
            }
            composable(
                PangoraRoutes.NUTRITION_INFO,
                arguments = listOf(navArgument("menuId") { type = NavType.StringType })
            ) { entry ->
                val menu = state.menus.find { it.id == entry.arguments?.getString("menuId") }
                if (menu == null) {
                    NotFoundScreen("Menu ini tidak ditemukan", onBackClick = { navController.popBackStack() })
                    return@composable
                }
                NutritionInfoScreen(menu = menu, onBackClick = { navController.popBackStack() })
            }
            composable(
                PangoraRoutes.REVIEWS,
                arguments = listOf(navArgument("menuId") { type = NavType.StringType })
            ) { entry ->
                val menu = state.menus.find { it.id == entry.arguments?.getString("menuId") }
                if (menu == null) {
                    NotFoundScreen("Menu ini tidak ditemukan", onBackClick = { navController.popBackStack() })
                    return@composable
                }
                LaunchedEffect(menu.id) { state.loadReviews(menu.id) }
                ReviewsScreen(
                    title = menu.title,
                    rating = menu.rating,
                    reviewCount = menu.reviewCount,
                    reviews = state.reviews,
                    onBackClick = { navController.popBackStack() },
                    onWriteReviewClick = { navController.navigate(PangoraRoutes.writeReview(menu.id)) }
                )
            }
            composable(
                PangoraRoutes.WRITE_REVIEW,
                arguments = listOf(navArgument("menuId") { type = NavType.StringType })
            ) { entry ->
                val menu = state.menus.find { it.id == entry.arguments?.getString("menuId") }
                if (menu == null) {
                    NotFoundScreen("Menu ini tidak ditemukan", onBackClick = { navController.popBackStack() })
                    return@composable
                }
                var photoUrl by rememberSaveable { mutableStateOf<String?>(null) }
                val pickPhoto = rememberPhotoPicker { bytes -> state.uploadPhoto(bytes) { photoUrl = it } }
                WriteReviewScreen(
                    menuTitle = menu.title,
                    onBackClick = { navController.popBackStack() },
                    isBusy = state.isBusy,
                    photoUrl = photoUrl,
                    onPickPhoto = pickPhoto,
                    onSubmitReview = { rating, comment, tags ->
                        state.submitMenuReview(menu.id, rating, comment, tags, photoUrl) { navController.popBackStack() }
                    }
                )
            }

            // === Section 06 Warung ===
            composable(PangoraRoutes.WARUNG_MAP) {
                WarungMapScreen(
                    warungs = state.warungs,
                    menus = state.menus,
                    onBackClick = { navController.popBackStack() },
                    onWarungDetailClick = { id -> navController.navigate(PangoraRoutes.warungDetail(id)) },
                    onRouteClick = { id -> navController.navigate(PangoraRoutes.warungRoute(id)) }
                )
            }
            composable(
                PangoraRoutes.WARUNG_DETAIL,
                arguments = listOf(navArgument("warungId") { type = NavType.StringType })
            ) { entry ->
                val w = state.warungs.find { it.id == entry.arguments?.getString("warungId") }
                if (w == null) {
                    NotFoundScreen("Warung ini tidak ditemukan", onBackClick = { navController.popBackStack() })
                    return@composable
                }
                WarungDetailScreen(
                    warung = w,
                    menus = state.menus,
                    onBackClick = { navController.popBackStack() },
                    onMenuClick = { id -> navController.navigate(PangoraRoutes.menuDetail(id)) },
                    onRouteClick = { navController.navigate(PangoraRoutes.warungRoute(w.id)) }
                )
            }
            composable(
                PangoraRoutes.WARUNG_ROUTE,
                arguments = listOf(navArgument("warungId") { type = NavType.StringType })
            ) { entry ->
                val w = state.warungs.find { it.id == entry.arguments?.getString("warungId") }
                if (w == null) {
                    NotFoundScreen("Warung ini tidak ditemukan", onBackClick = { navController.popBackStack() })
                    return@composable
                }
                WarungRouteScreen(
                    originAddress = state.profile.addressLabel,
                    warung = w,
                    onBackClick = { navController.popBackStack() },
                    onOpenMaps = { state.openWarungInMaps(w) }
                )
            }

            // === Section 07 Budget ===
            composable(PangoraRoutes.BUDGET_MONITOR) {
                BudgetMonitorScreen(
                    dailyBudget = state.budgetSettings.dailyBudget,
                    monthlyBudget = state.budgetSettings.monthlyBudget,
                    streakDays = state.profile.streakDays,
                    history = state.historyExpenses,
                    pendingCount = state.pendingExpenseCount,
                    onBackClick = { navController.popBackStack() },
                    onEditBudgetClick = { navController.navigate(PangoraRoutes.EDIT_BUDGET) },
                    onGuideClick = { navController.navigate(PangoraRoutes.BUDGET_GUIDE) },
                    onHistoryClick = { navController.navigate(PangoraRoutes.EXPENSE_HISTORY) },
                    onExpenseClick = { id -> navController.navigate(PangoraRoutes.expenseDetail(id)) },
                    onAddExpenseClick = {
                        state.expenseForm = PangoraAppState.ExpenseForm()
                    }
                )
            }
            composable(PangoraRoutes.BUDGET_GUIDE) {
                BudgetGuideScreen(onBackClick = { navController.popBackStack() })
            }
            composable(PangoraRoutes.EDIT_BUDGET) {
                EditBudgetScreen(
                    settings = state.budgetSettings,
                    onBackClick = { navController.popBackStack() },
                    isBusy = state.isBusy,
                    onSave = { state.saveBudgetConfig(it) { navController.popBackStack() } }
                )
            }
            composable(PangoraRoutes.EXPENSE_HISTORY) {
                ExpenseHistoryScreen(
                    expenses = state.historyExpenses,
                    dailyBudget = state.budgetSettings.dailyBudget,
                    onBackClick = { navController.popBackStack() },
                    onExpenseClick = { id -> navController.navigate(PangoraRoutes.expenseDetail(id)) }
                )
            }
            composable(
                PangoraRoutes.EXPENSE_DETAIL,
                arguments = listOf(navArgument("expenseId") { type = NavType.StringType })
            ) { entry ->
                val exp = state.historyExpenses.find { it.id == entry.arguments?.getString("expenseId") }
                if (exp == null) {
                    NotFoundScreen("Catatan ini sudah tidak ada", onBackClick = { navController.popBackStack() })
                    return@composable
                }
                ExpenseDetailScreen(
                    expense = exp,
                    isBusy = state.isBusy,
                    onBackClick = { navController.popBackStack() },
                    onEditClick = {
                        state.expenseForm = PangoraAppState.ExpenseForm(exp.title, exp.amount, exp.mealSlot, exp.mode, exp.note, editId = exp.id)
                    },
                    onDeleteConfirmed = { state.deleteExpense(exp.id) { navController.popBackStack() } }
                )
            }
            composable(
                PangoraRoutes.EXPENSE_LOGGED,
                arguments = listOf(
                    navArgument("slot") { type = NavType.StringType },
                    navArgument("amount") { type = NavType.IntType }
                )
            ) { entry ->
                ExpenseLoggedScreen(
                    mealSlotLabel = entry.arguments?.getString("slot") ?: "Makan siang",
                    amount = entry.arguments?.getInt("amount") ?: 0,
                    remainingBudget = state.budgetSettings.dailyBudget - state.spentToday,
                    isPending = state.pendingExpenseCount > 0,
                    onViewBudgetClick = {
                        if (!navController.popBackStack(PangoraRoutes.BUDGET_MONITOR, inclusive = false)) {
                            navController.navigate(PangoraRoutes.BUDGET_MONITOR) { popUpTo(PangoraRoutes.HOME) }
                        }
                    },
                    onBackHomeClick = backHome
                )
            }

            // === Section 08 Scan Bahan & Masak ===
            composable(PangoraRoutes.SCAN_GUIDE) {
                ScanGuideScreen(
                    onBackClick = { navController.popBackStack() },
                    onCameraAllowed = { navController.navigate(PangoraRoutes.SCAN_CAMERA) },
                    onAddManualClick = { navController.navigate(PangoraRoutes.REVIEW_INGREDIENTS) }
                )
            }
            composable(PangoraRoutes.SCAN_CAMERA) {
                ScanCameraScreen(
                    ingredients = state.scannedIngredients,
                    onCloseClick = { navController.popBackStack() },
                    onReviewIngredientsClick = { navController.navigate(PangoraRoutes.REVIEW_INGREDIENTS) },
                    onFindRecipesClick = { navController.navigate(PangoraRoutes.MATCHED_RECIPES) },
                    onAddManualClick = { navController.navigate(PangoraRoutes.REVIEW_INGREDIENTS) },
                    onPhotoCaptured = { bytes, onDone ->
                        state.uploadScanPhoto(bytes, onDone)
                    }
                )
            }
            composable(PangoraRoutes.REVIEW_INGREDIENTS) {
                ReviewIngredientsScreen(
                    ingredients = state.scannedIngredients,
                    onRemoveIngredient = { state.removeIngredient(it) },
                    onAddManualIngredient = { n, q -> state.addManualIngredient(n, q) },
                    onBackClick = { navController.popBackStack() },
                    onFindRecipesClick = { navController.navigate(PangoraRoutes.MATCHED_RECIPES) }
                )
            }
            composable(PangoraRoutes.MATCHED_RECIPES) {
                LaunchedEffect(Unit) { state.loadMatchedRecipes() }
                MatchedRecipesScreen(
                    ingredients = state.scannedIngredients,
                    recipes = state.matchedRecipes,
                    onBackClick = { navController.popBackStack() },
                    onRecipeClick = { id -> navController.navigate(PangoraRoutes.recipeDetail(id)) },
                    onEditIngredientsClick = { navController.navigate(PangoraRoutes.REVIEW_INGREDIENTS) { launchSingleTop = true } }
                )
            }
            composable(
                PangoraRoutes.RECIPE_DETAIL,
                arguments = listOf(navArgument("recipeId") { type = NavType.StringType })
            ) { entry ->
                val r = rememberRecipe(state, entry, onBackClick = { navController.popBackStack() }) ?: return@composable
                RecipeDetailScreen(
                    recipe = r,
                    isBookmarked = r.id in state.bookmarkedRecipeIds,
                    onToggleBookmark = { state.toggleBookmarkRecipe(r.id) },
                    onShareClick = { state.shareRecipe(r) },
                    onAuthorClick = { cid -> navController.navigate(PangoraRoutes.creatorProfile(cid)) },
                    onCommentsClick = { navController.navigate(PangoraRoutes.comments(r.id)) },
                    onRecookClick = {
                        recookRating = 0
                        navController.navigate(PangoraRoutes.submitRecook(r.id))
                    },
                    onStartCookingClick = { navController.navigate(PangoraRoutes.cookingOverview(r.id)) },
                    onBackClick = { navController.popBackStack() }
                )
            }
            composable(
                PangoraRoutes.COOKING_OVERVIEW,
                arguments = listOf(navArgument("recipeId") { type = NavType.StringType })
            ) { entry ->
                val r = rememberRecipe(state, entry, onBackClick = { navController.popBackStack() }) ?: return@composable
                CookingOverviewScreen(
                    recipe = r,
                    onBackClick = { navController.popBackStack() },
                    onEnterCookingMode = { navController.navigate(PangoraRoutes.cookingMode(r.id)) }
                )
            }
            composable(
                PangoraRoutes.COOKING_MODE,
                arguments = listOf(navArgument("recipeId") { type = NavType.StringType })
            ) { entry ->
                val r = rememberRecipe(state, entry, onBackClick = { navController.popBackStack() }) ?: return@composable
                CookingModeScreen(
                    recipe = r,
                    onBackClick = { navController.popBackStack() },
                    onFinished = { navController.navigate(PangoraRoutes.cookingComplete(r.id)) }
                )
            }
            composable(
                PangoraRoutes.COOKING_COMPLETE,
                arguments = listOf(navArgument("recipeId") { type = NavType.StringType })
            ) { entry ->
                val r = rememberRecipe(state, entry, onBackClick = { navController.popBackStack() }) ?: return@composable
                CookingCompleteScreen(
                    recipe = r,
                    onLogExpenseClick = {
                        state.expenseForm = PangoraAppState.ExpenseForm(title = r.title, amount = r.costPerPortion, mode = EatingMode.COOK)
                    },
                    onSendRecookClick = { rating ->
                        recookRating = rating
                        navController.navigate(PangoraRoutes.submitRecook(r.id))
                    },
                    onCookAgainClick = {
                        navController.navigate(PangoraRoutes.cookingOverview(r.id)) { popUpTo(PangoraRoutes.COOKING_OVERVIEW) { inclusive = true } }
                    },
                    onBackHomeClick = backHome
                )
            }

            // === Section 09 Community ===
            composable(
                PangoraRoutes.COMMENTS,
                arguments = listOf(navArgument("recipeId") { type = NavType.StringType })
            ) { entry ->
                val r = rememberRecipe(state, entry, onBackClick = { navController.popBackStack() }) ?: return@composable
                LaunchedEffect(r.id) { state.loadComments(r.id) }
                CommentsScreen(
                    recipeTitle = r.title,
                    comments = state.comments,
                    isBusy = state.isBusy,
                    onAddComment = { text, parentId, onSuccess -> state.addComment(r.id, text, parentId, onSuccess) },
                    onReport = { comment, reason, onSuccess -> state.reportComment(comment, reason, onSuccess) },
                    onToggleLike = { state.toggleCommentLike(it) },
                    onBackClick = { navController.popBackStack() }
                )
            }
            composable(
                PangoraRoutes.SUBMIT_RECOOK,
                arguments = listOf(navArgument("recipeId") { type = NavType.StringType })
            ) { entry ->
                val r = rememberRecipe(state, entry, onBackClick = { navController.popBackStack() }) ?: return@composable
                var photoUrl by rememberSaveable { mutableStateOf<String?>(null) }
                val pickPhoto = rememberPhotoPicker { bytes -> state.uploadPhoto(bytes) { photoUrl = it } }
                SubmitRecookScreen(
                    recipe = r,
                    initialRating = recookRating,
                    photoUrl = photoUrl,
                    isBusy = state.isBusy,
                    onPickPhoto = pickPhoto,
                    onBackClick = { navController.popBackStack() },
                    onSubmit = { caption, rating ->
                        photoUrl?.let { url -> state.submitRecook(r.id, caption, rating, url) { navController.popBackStack() } }
                    }
                )
            }
            composable(
                PangoraRoutes.CREATOR_PROFILE,
                arguments = listOf(navArgument("creatorId") { type = NavType.StringType })
            ) { entry ->
                val id = entry.arguments?.getString("creatorId").orEmpty()
                LaunchedEffect(id) { state.loadCreator(id) }
                val c = state.creatorProfile?.takeIf { it.id == id } ?: state.recipes.firstOrNull { it.author.id == id }?.author
                if (c == null) {
                    NotFoundScreen("Memuat profil kreator…", onBackClick = { navController.popBackStack() })
                    return@composable
                }
                CreatorProfileScreen(
                    creator = c,
                    isOwnProfile = id == state.profile.id,
                    isBusy = state.isBusy,
                    isFollowed = id in state.followedCreatorIds,
                    recipes = state.recipes.filter { it.author.id == id },
                    onToggleFollow = { state.toggleFollowCreator(id) },
                    onSendMessage = { text, onSuccess -> state.sendMessage(id, text, onSuccess) },
                    onRecipeClick = { recipeId -> navController.navigate(PangoraRoutes.recipeDetail(recipeId)) },
                    onBackClick = { navController.popBackStack() }
                )
            }
            composable(PangoraRoutes.COLLECTIONS) {
                LaunchedEffect(Unit) { state.loadCollections() }
                RecipeCollectionScreen(
                    folders = state.collectionFolders,
                    savedRecipes = state.recipes.filter { it.id in state.bookmarkedRecipeIds },
                    onBackClick = { navController.popBackStack() },
                    onRecipeClick = { id -> navController.navigate(PangoraRoutes.recipeDetail(id)) }
                )
            }

            // === Section 10 Meal Plan ===
            composable(PangoraRoutes.AUTO_MEAL_PLAN) {
                AutoMealPlanWizardScreen(
                    dailyBudget = state.budgetSettings.dailyBudget,
                    pantryItems = state.scannedIngredients.map { it.name },
                    isBusy = state.isBusy,
                    onBackClick = { navController.popBackStack() },
                    onPreview = { days, usePantry, onResult -> state.previewAutoPlan(days, usePantry, onResult) },
                    onApplyPlan = { days, usePantry -> state.applyAutoPlan(days, usePantry) { navController.popBackStack() } }
                )
            }
            composable(PangoraRoutes.SHOPPING_LIST) {
                ShoppingListScreen(
                    items = state.shoppingItems,
                    onToggleItem = { state.toggleShoppingItem(it) },
                    onBackClick = { navController.popBackStack() },
                    onFinishShopping = {
                        state.shareShoppingList()
                    }
                )
            }

            // === Section 11 Profile ===
            composable(PangoraRoutes.EDIT_PROFILE) {
                EditProfileScreen(
                    profile = state.profile,
                    onBackClick = { navController.popBackStack() },
                    isBusy = state.isBusy,
                    onSave = { name, email, phone, place ->
                        state.saveProfileUpdate(name, email, phone, place) { navController.popBackStack() }
                    }
                )
            }
            composable(PangoraRoutes.PREFERENCES) {
                EatingPreferencesScreen(
                    selectedRestrictions = state.profile.dietaryPreferences,
                    selectedAllergies = state.profile.allergies,
                    spiceLevel = state.profile.spiceLevel,
                    isBusy = state.isBusy,
                    onSave = { rest, allergy, spice ->
                        state.savePreferencesUpdate(rest, allergy, spice) { navController.popBackStack() }
                    },
                    onBackClick = { navController.popBackStack() }
                )
            }
            composable(PangoraRoutes.FAVORITES) {
                FavoritesScreen(
                    favoriteMenus = state.menus.filter { it.id in state.favoriteMenuIds },
                    savedRecipes = state.recipes.filter { it.id in state.bookmarkedRecipeIds },
                    warungs = state.warungs.filter { w -> state.menus.any { it.id in state.favoriteMenuIds && it.warungId == w.id } },
                    onMenuClick = { id -> navController.navigate(PangoraRoutes.menuDetail(id)) },
                    onRecipeClick = { id -> navController.navigate(PangoraRoutes.recipeDetail(id)) },
                    onWarungClick = { id -> navController.navigate(PangoraRoutes.warungDetail(id)) },
                    onBackClick = { navController.popBackStack() }
                )
            }
            composable(PangoraRoutes.ACHIEVEMENTS) {
                LaunchedEffect(Unit) { state.loadAchievements() }
                AchievementsScreen(
                    summary = state.achievements,
                    dailyBudget = state.budgetSettings.dailyBudget,
                    onBackClick = { navController.popBackStack() }
                )
            }
            composable(PangoraRoutes.HELP_CENTER) {
                HelpCenterScreen(
                    firstName = state.profile.firstName,
                    faqs = state.faqs,
                    isBusy = state.isBusy,
                    onBackClick = { navController.popBackStack() },
                    onSubmitTicket = { subject, message, onSuccess -> state.submitSupportTicket(subject, message, onSuccess) }
                )
            }
            composable(PangoraRoutes.MEAL_REMINDERS) {
                val askNotifications = rememberNotificationPermissionRequest { granted ->
                    if (granted) state.setRemindersEnabled(true) else state.showToast("Izin notifikasi ditolak. Nyalakan lewat pengaturan HP.", isError = true)
                }
                MealRemindersScreen(
                    masterEnabled = state.remindersMasterEnabled,
                    reminders = state.mealReminders,
                    onToggleMaster = { if (it) askNotifications() else state.setRemindersEnabled(false) },
                    onToggleReminder = { state.toggleReminder(it) },
                    onBackClick = { navController.popBackStack() }
                )
            }

            // === ROLE: CREATOR (Section 12) ===
            composable(PangoraRoutes.BECOME_CREATOR) {
                BecomeCreatorScreen(
                    isBusy = state.isBusy,
                    onBackClick = { navController.popBackStack() },
                    onStartCreatorClick = {
                        state.activateCreatorRole {
                            navController.navigate(PangoraRoutes.CREATOR_DASHBOARD) { popUpTo(PangoraRoutes.BECOME_CREATOR) { inclusive = true } }
                        }
                    }
                )
            }
            composable(PangoraRoutes.CREATOR_DASHBOARD) {
                LaunchedEffect(Unit) { state.loadCreatorDashboard() }
                val writeRecipe = { navController.navigate(PangoraRoutes.WRITE_RECIPE_INFO) }
                CreatorDashboardScreen(
                    creatorName = state.profile.name,
                    creatorInitials = state.profile.initials,
                    stats = state.creatorStats,
                    draft = state.recipeDraft,
                    recipes = state.creatorRecipes,
                    activities = state.creatorActivities,
                    onBackClick = { navController.popBackStack() },
                    onPublicProfileClick = { navController.navigate(PangoraRoutes.creatorProfile(state.profile.id)) },
                    onSettingsClick = { navController.navigate(PangoraRoutes.EDIT_PROFILE) },
                    onContinueDraftClick = writeRecipe,
                    onRecipeClick = { id -> navController.navigate(PangoraRoutes.recipeDetail(id)) },
                    onWriteRecipeClick = writeRecipe
                )
            }
            composable(PangoraRoutes.WRITE_RECIPE_INFO) {
                val pickPhoto = rememberPhotoPicker { bytes ->
                    state.uploadPhoto(bytes) { state.updateRecipeDraft(state.recipeDraft.copy(photoUrl = it)) }
                }
                WriteRecipeInfoScreen(
                    draft = state.recipeDraft,
                    isBusy = state.isBusy,
                    onDraftChange = { state.updateRecipeDraft(it) },
                    onPickPhoto = pickPhoto,
                    onBackClick = { navController.popBackStack() },
                    onSaveDraftClick = {
                        state.showToast("Draf resep tersimpan di HP ini")
                        navController.popBackStack()
                    },
                    onNextClick = { navController.navigate(PangoraRoutes.WRITE_RECIPE_INGREDIENTS) }
                )
            }
            composable(PangoraRoutes.WRITE_RECIPE_INGREDIENTS) {
                WriteRecipeIngredientsScreen(
                    draft = state.recipeDraft,
                    onDraftChange = { state.updateRecipeDraft(it) },
                    onBackClick = { navController.popBackStack() },
                    onNextClick = { navController.navigate(PangoraRoutes.WRITE_RECIPE_STEPS) }
                )
            }
            composable(PangoraRoutes.WRITE_RECIPE_STEPS) {
                WriteRecipeStepsScreen(
                    draft = state.recipeDraft,
                    onDraftChange = { state.updateRecipeDraft(it) },
                    onBackClick = { navController.popBackStack() },
                    onSaveDraftClick = {
                        state.showToast("Draf resep tersimpan di HP ini")
                        navController.popBackStack(PangoraRoutes.WRITE_RECIPE_INFO, inclusive = true)
                    },
                    onNextClick = { navController.navigate(PangoraRoutes.PREVIEW_PUBLISH) }
                )
            }
            composable(PangoraRoutes.PREVIEW_PUBLISH) {
                PreviewPublishRecipeScreen(
                    draft = state.recipeDraft,
                    authorName = state.profile.name,
                    isBusy = state.isBusy,
                    onBackClick = { navController.popBackStack() },
                    onSaveDraftClick = {
                        state.showToast("Draf resep tersimpan di HP ini")
                        navController.popBackStack(PangoraRoutes.WRITE_RECIPE_INFO, inclusive = true)
                    },
                    onPublishClick = { isPublic ->
                        state.publishRecipe(isPublic) {
                            submittedPublicly = isPublic
                            navController.navigate(PangoraRoutes.RECIPE_SUBMITTED) { popUpTo(PangoraRoutes.WRITE_RECIPE_INFO) { inclusive = true } }
                        }
                    }
                )
            }
            composable(PangoraRoutes.RECIPE_SUBMITTED) {
                RecipeSubmittedScreen(
                    isPublic = submittedPublicly,
                    onBackToDashboardClick = {
                        if (!navController.popBackStack(PangoraRoutes.CREATOR_DASHBOARD, inclusive = false)) {
                            navController.navigate(PangoraRoutes.CREATOR_DASHBOARD) { popUpTo(PangoraRoutes.RECIPE_SUBMITTED) { inclusive = true } }
                        }
                    },
                    onWriteAnotherClick = {
                        navController.navigate(PangoraRoutes.WRITE_RECIPE_INFO) { popUpTo(PangoraRoutes.RECIPE_SUBMITTED) { inclusive = true } }
                    }
                )
            }
        }

        // Floating Bottom Pill Navigation Bar (visible on 4 main tabs)
        if (activeTab != null && state.tourStep == null) {
            PangoraBottomBar(
                activeTab = activeTab,
                onTabSelected = { tab ->
                    val route = when (tab) {
                        PangoraTab.Beranda -> PangoraRoutes.HOME
                        PangoraTab.Rencana -> PangoraRoutes.MEAL_PLAN
                        PangoraTab.Resep -> PangoraRoutes.RECIPES
                        PangoraTab.Profil -> PangoraRoutes.PROFILE
                    }
                    if (route != currentRoute) openTab(route)
                },
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }

        // Global Toast Overlay
        AnimatedVisibility(
            visible = state.toastMessage != null,
            enter = fadeIn() + slideInVertically { -it },
            exit = fadeOut() + slideOutVertically { -it },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 12.dp)
        ) {
            state.toastMessage?.let { PangoraToast(message = it, isError = state.toastIsError) }
        }

        // Root ModalBottomSheets
        if (state.showLocationSheet) {
            LocationPickerSheet(
                addresses = state.savedAddresses,
                activeAddressLabel = state.profile.addressLabel,
                onSelectAddress = { addr ->
                    state.showLocationSheet = false
                    state.selectLocation(addr)
                },
                onUseCurrentGps = { granted ->
                    state.showLocationSheet = false
                    if (granted) state.useCurrentGpsLocation() else state.showToast("Izin lokasi ditolak. Nyalakan lewat pengaturan HP.", isError = true)
                },
                onDismiss = { state.showLocationSheet = false }
            )
        }

        if (state.showFilterSheet) {
            FilterSortSheet(
                current = state.searchFilter,
                onDismiss = { state.showFilterSheet = false },
                onApply = { filter ->
                    state.searchFilter = filter
                    state.showFilterSheet = false
                    if (currentRoute != PangoraRoutes.SEARCH_RESULTS) navController.navigate(PangoraRoutes.searchResults("Semua"))
                }
            )
        }

        state.expenseForm?.let { form ->
            LogExpenseSheet(
                defaultTitle = form.title,
                defaultAmount = form.amount,
                defaultSlot = form.slot,
                defaultMode = form.mode,
                defaultNote = form.note,
                isEditing = form.editId != null,
                isBusy = state.isBusy,
                onDismiss = { state.expenseForm = null },
                onSave = { title, amount, slot, mode, note ->
                    val editId = form.editId
                    if (editId == null) {
                        state.expenseForm = null
                        state.addExpense(title, amount, slot, mode, note)
                        navController.navigate(PangoraRoutes.expenseLogged(slot.label, amount))
                    } else {
                        state.updateExpense(editId, title, amount, slot, mode, note) { state.expenseForm = null }
                    }
                }
            )
        }
    }
}

/** Resep untuk rute dengan argumen recipeId; menampilkan layar tunggu selama resepnya diambil. */
@Composable
private fun rememberRecipe(state: PangoraAppState, entry: NavBackStackEntry, onBackClick: () -> Unit): RecipeItem? {
    val id = entry.arguments?.getString("recipeId").orEmpty()
    var isMissing by remember(id) { mutableStateOf(false) }
    LaunchedEffect(id) { state.openRecipe(id) { isMissing = true } }
    val recipe = state.recipeById(id)
    if (recipe == null) NotFoundScreen(if (isMissing) "Resep ini tidak ditemukan" else "Memuat resep…", onBackClick)
    return recipe
}

@Composable
private fun NotFoundScreen(message: String, onBackClick: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize().background(Neutral50).statusBarsPadding()) {
        PangoraTopBar(title = "", onBackClick = onBackClick)
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(message, style = MaterialTheme.typography.bodyLarge, color = Neutral500)
        }
    }
}
