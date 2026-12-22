package com.pangora.app.navigation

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
                        if (state.hasValidSession()) {
                            navController.navigate(PangoraRoutes.HOME) {
                                popUpTo(PangoraRoutes.SPLASH) { inclusive = true }
                            }
                        } else {
                            navController.navigate(PangoraRoutes.WELCOME) {
                                popUpTo(PangoraRoutes.SPLASH) { inclusive = true }
                            }
                        }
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
                    onRegisterSuccess = { name, email ->
                        state.profile = state.profile.copy(name = name, email = email)
                        navController.navigate(PangoraRoutes.VERIFY_OTP)
                    },
                    onLoginClick = { navController.navigate(PangoraRoutes.LOGIN) },
                    onRegisterSubmit = { name, email, password ->
                        state.performRegister(name, email, password) {
                            navController.navigate(PangoraRoutes.VERIFY_OTP)
                        }
                    }
                )
            }
            composable(PangoraRoutes.VERIFY_OTP) {
                VerifyOtpScreen(
                    email = state.profile.email,
                    onBackClick = { navController.popBackStack() },
                    onVerified = { navController.navigate(PangoraRoutes.SETUP_PROFILE) },
                    onResendClick = { state.performResendOtp() },
                    onVerifyCode = { code ->
                        state.performVerifyOtp(code) {
                            navController.navigate(PangoraRoutes.SETUP_PROFILE)
                        }
                    }
                )
            }
            composable(PangoraRoutes.LOGIN) {
                LoginScreen(
                    onBackClick = { navController.popBackStack() },
                    onLoginSuccess = {
                        navController.navigate(PangoraRoutes.HOME) {
                            popUpTo(PangoraRoutes.WELCOME) { inclusive = true }
                        }
                    },
                    onForgotPasswordClick = { navController.navigate(PangoraRoutes.FORGOT_PASSWORD) },
                    onRegisterClick = { navController.navigate(PangoraRoutes.REGISTER) },
                    onLoginSubmit = { email, password ->
                        state.performLogin(email, password) {
                            navController.navigate(PangoraRoutes.HOME) {
                                popUpTo(PangoraRoutes.WELCOME) { inclusive = true }
                            }
                        }
                    }
                )
            }
            composable(PangoraRoutes.FORGOT_PASSWORD) {
                ForgotPasswordScreen(
                    onBackClick = { navController.popBackStack() },
                    onSendResetLink = { state.showToast("Tautan reset kata sandi dikirim") }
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
                        val cur = state.profile.allergies
                        state.profile = state.profile.copy(
                            allergies = if (item in cur) cur - item else cur + item
                        )
                    },
                    onSpiceLevelChange = { state.profile = state.profile.copy(spiceLevel = it) },
                    onBackClick = { navController.popBackStack() },
                    onNextClick = { navController.navigate(PangoraRoutes.SETUP_REMINDER) }
                )
            }
            composable(PangoraRoutes.SETUP_REMINDER) {
                SetupReminderScreen(
                    reminders = state.mealReminders,
                    onToggleReminder = { state.toggleReminder(it) },
                    onBackClick = { navController.popBackStack() },
                    onNextClick = { navController.navigate(PangoraRoutes.SETUP_LOCATION) }
                )
            }
            composable(PangoraRoutes.SETUP_LOCATION) {
                LocationPermissionScreen(
                    initialAddress = state.profile.addressLabel,
                    onBackClick = { navController.popBackStack() },
                    onLocationConfirmed = { label, detail ->
                        state.profile = state.profile.copy(addressLabel = label, addressDetail = detail)
                        navController.navigate(PangoraRoutes.SETUP_COMPLETE)
                    }
                )
            }
            composable(PangoraRoutes.SETUP_COMPLETE) {
                SetupCompleteScreen(
                    profile = state.profile,
                    budget = state.budgetSettings,
                    onEditProfile = { navController.navigate(PangoraRoutes.SETUP_PROFILE) },
                    onEditBudget = { navController.navigate(PangoraRoutes.SETUP_BUDGET) },
                    onEditRestrictions = { navController.navigate(PangoraRoutes.SETUP_TASTE) },
                    onEditLocation = { navController.navigate(PangoraRoutes.SETUP_LOCATION) },
                    onEditReminder = { navController.navigate(PangoraRoutes.SETUP_REMINDER) },
                    onFinishClick = {
                        state.saveOnboardingToBackend()
                        state.tourStep = 0
                        navController.navigate(PangoraRoutes.HOME) {
                            popUpTo(PangoraRoutes.WELCOME) { inclusive = true }
                        }
                    },
                    onSkipTour = {
                        state.saveOnboardingToBackend()
                        state.tourStep = null
                        navController.navigate(PangoraRoutes.HOME) {
                            popUpTo(PangoraRoutes.WELCOME) { inclusive = true }
                        }
                    }
                )
            }

            // === ROLE: USER — Top-level Tabs ===
            composable(PangoraRoutes.HOME, enterTransition = dissolveFromSplash) {
                HomeScreen(
                    profile = state.profile,
                    dailyBudget = state.budgetSettings.dailyBudget,
                    spentToday = state.spentToday,
                    mealsLoggedCount = state.expenses.size,
                    unreadNotificationCount = state.unreadNotificationCount,
                    menus = state.menus,
                    warungs = state.warungs,
                    recipes = state.recipes,
                    bookmarkedRecipeIds = state.bookmarkedRecipeIds,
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
                    onPlanClick = { navController.navigate(PangoraRoutes.MEAL_PLAN) },
                    onCategoryClick = { cat -> navController.navigate(PangoraRoutes.searchResults(cat)) },
                    onMenuClick = { id -> navController.navigate(PangoraRoutes.menuDetail(id)) },
                    onSeeAllMenus = { navController.navigate(PangoraRoutes.searchResults("Semua")) },
                    onWarungMapClick = { navController.navigate(PangoraRoutes.WARUNG_MAP) },
                    onWarungClick = { id -> navController.navigate(PangoraRoutes.warungDetail(id)) },
                    onRecipeClick = { id -> navController.navigate(PangoraRoutes.recipeDetail(id)) },
                    onSeeAllRecipes = { navController.navigate(PangoraRoutes.RECIPES) },
                    onToggleBookmark = { state.toggleBookmarkRecipe(it) },
                    onCreatorClick = { id -> navController.navigate(PangoraRoutes.creatorProfile(id)) },
                    onChallengeDetailClick = { navController.navigate(PangoraRoutes.ACHIEVEMENTS) },
                    onProfileClick = { navController.navigate(PangoraRoutes.PROFILE) }
                )
            }

            composable(PangoraRoutes.MEAL_PLAN) {
                MealPlanScreen(
                    days = state.mealPlanDays,
                    dailyBudget = state.budgetSettings.dailyBudget,
                    menus = state.menus,
                    onAssignMeal = { dayId, slot, menu ->
                        state.assignMeal(dayId, slot, menu)
                        state.showToast("${menu.title} ditambahkan ke ${slot.label.lowercase()}")
                    },
                    onAutoPlanClick = { navController.navigate(PangoraRoutes.AUTO_MEAL_PLAN) },
                    onShoppingListClick = { navController.navigate(PangoraRoutes.SHOPPING_LIST) },
                    onMenuClick = { id -> navController.navigate(PangoraRoutes.menuDetail(id)) }
                )
            }

            composable(PangoraRoutes.RECIPES) {
                RecipesHubScreen(
                    recipes = state.recipes,
                    creators = state.creators,
                    bookmarkedRecipeIds = state.bookmarkedRecipeIds,
                    onCollectionsClick = { navController.navigate(PangoraRoutes.COLLECTIONS) },
                    onScanBannerClick = { navController.navigate(PangoraRoutes.SCAN_GUIDE) },
                    onRecipeClick = { id -> navController.navigate(PangoraRoutes.recipeDetail(id)) },
                    onToggleBookmark = { state.toggleBookmarkRecipe(it) },
                    onCreatorClick = { id -> navController.navigate(PangoraRoutes.creatorProfile(id)) },
                    onWriteRecipeClick = { navController.navigate(PangoraRoutes.WRITE_RECIPE_INFO) }
                )
            }

            composable(PangoraRoutes.PROFILE) {
                ProfileScreen(
                    profile = state.profile,
                    budget = state.budgetSettings,
                    remindersEnabled = state.remindersMasterEnabled,
                    onToggleReminders = { state.toggleMasterReminders(it) },
                    onEditProfileClick = { navController.navigate(PangoraRoutes.EDIT_PROFILE) },
                    onCreatorDashboardClick = { navController.navigate(PangoraRoutes.CREATOR_DASHBOARD) },
                    onBecomeCreatorClick = { navController.navigate(PangoraRoutes.BECOME_CREATOR) },
                    onPreferencesClick = { navController.navigate(PangoraRoutes.PREFERENCES) },
                    onEditBudgetClick = { navController.navigate(PangoraRoutes.EDIT_BUDGET) },
                    onFavoritesClick = { navController.navigate(PangoraRoutes.FAVORITES) },
                    onAchievementsClick = { navController.navigate(PangoraRoutes.ACHIEVEMENTS) },
                    onRemindersClick = { navController.navigate(PangoraRoutes.MEAL_REMINDERS) },
                    onHelpClick = { navController.navigate(PangoraRoutes.HELP_CENTER) },
                    onLogoutConfirmed = {
                        state.performLogout()
                        navController.navigate(PangoraRoutes.LOGIN) {
                            popUpTo(PangoraRoutes.HOME) { inclusive = true }
                        }
                    }
                )
            }

            // === Section 04 Notifications ===
            composable(PangoraRoutes.NOTIFICATIONS) {
                NotificationScreen(
                    notifications = state.notifications,
                    onBackClick = { navController.popBackStack() },
                    onMarkAllRead = {
                        state.markAllNotificationsRead()
                        state.showToast("Semua notifikasi ditandai dibaca")
                    },
                    onNotificationClick = { entry ->
                        if (entry.type == "budget") navController.navigate(PangoraRoutes.BUDGET_MONITOR)
                        else if (entry.type == "recipe") navController.navigate(PangoraRoutes.recipeDetail("r1"))
                        else navController.navigate(PangoraRoutes.ACHIEVEMENTS)
                    }
                )
            }

            // === Section 05 Search & Detail Menu ===
            composable(PangoraRoutes.SEARCH) {
                SearchScreen(
                    onBackClick = { navController.popBackStack() },
                    onSearchSubmit = { q -> navController.navigate(PangoraRoutes.searchResults(q)) },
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
                val menu = state.menus.find { it.id == id } ?: state.menus.first()
                MenuDetailScreen(
                    menu = menu,
                    warungs = state.warungs,
                    isFavorite = menu.id in state.favoriteMenuIds,
                    onToggleFavorite = { state.toggleFavoriteMenu(menu.id) },
                    onBackClick = { navController.popBackStack() },
                    onNutritionClick = { navController.navigate(PangoraRoutes.nutritionInfo(menu.id)) },
                    onReviewsClick = { navController.navigate(PangoraRoutes.reviews(menu.id)) },
                    onWarungMapClick = { navController.navigate(PangoraRoutes.WARUNG_MAP) },
                    onWarungClick = { wid -> navController.navigate(PangoraRoutes.warungDetail(wid)) },
                    onLogPurchaseClick = { total ->
                        state.logExpenseDefaultTitle = menu.title
                        state.logExpenseDefaultAmount = total
                        state.logExpenseDefaultSlot = MealSlotType.LUNCH
                        state.logExpenseDefaultMode = EatingMode.BUY
                        state.showLogExpenseSheet = true
                    },
                    onStartCookingClick = { navController.navigate(PangoraRoutes.cookingOverview("r1")) }
                )
            }
            composable(
                PangoraRoutes.NUTRITION_INFO,
                arguments = listOf(navArgument("menuId") { type = NavType.StringType })
            ) { entry ->
                val menu = state.menus.find { it.id == entry.arguments?.getString("menuId") } ?: state.menus.first()
                NutritionInfoScreen(menu = menu, onBackClick = { navController.popBackStack() })
            }
            composable(
                PangoraRoutes.REVIEWS,
                arguments = listOf(navArgument("menuId") { type = NavType.StringType })
            ) { entry ->
                val menu = state.menus.find { it.id == entry.arguments?.getString("menuId") } ?: state.menus.first()
                ReviewsScreen(
                    title = menu.title,
                    rating = menu.rating,
                    reviews = state.reviews,
                    onBackClick = { navController.popBackStack() },
                    onWriteReviewClick = { navController.navigate(PangoraRoutes.writeReview(menu.id)) }
                )
            }
            composable(
                PangoraRoutes.WRITE_REVIEW,
                arguments = listOf(navArgument("menuId") { type = NavType.StringType })
            ) { entry ->
                val menu = state.menus.find { it.id == entry.arguments?.getString("menuId") } ?: state.menus.first()
                WriteReviewScreen(
                    menuTitle = menu.title,
                    onBackClick = { navController.popBackStack() },
                    onSubmitReview = { rating, comment ->
                        state.submitMenuReview(menu.id, rating, comment)
                        state.showToast("Terima kasih! Ulasanmu berhasil dikirim")
                        navController.popBackStack()
                    }
                )
            }

            // === Section 06 Warung ===
            composable(PangoraRoutes.WARUNG_MAP) {
                WarungMapScreen(
                    warungs = state.warungs,
                    onBackClick = { navController.popBackStack() },
                    onWarungDetailClick = { id -> navController.navigate(PangoraRoutes.warungDetail(id)) },
                    onRouteClick = { id -> navController.navigate(PangoraRoutes.warungRoute(id)) }
                )
            }
            composable(
                PangoraRoutes.WARUNG_DETAIL,
                arguments = listOf(navArgument("warungId") { type = NavType.StringType })
            ) { entry ->
                val w = state.warungs.find { it.id == entry.arguments?.getString("warungId") } ?: state.warungs.first()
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
                val w = state.warungs.find { it.id == entry.arguments?.getString("warungId") } ?: state.warungs.first()
                WarungRouteScreen(
                    originAddress = state.profile.addressLabel,
                    warung = w,
                    onBackClick = { navController.popBackStack() },
                    onStartNavigation = { msg ->
                        if (msg.contains("Google Maps", ignoreCase = true)) {
                            state.openWarungInMaps(w)
                        } else {
                            state.showToast(msg)
                        }
                    }
                )
            }

            // === Section 07 Budget ===
            composable(PangoraRoutes.BUDGET_MONITOR) {
                BudgetMonitorScreen(
                    dailyBudget = state.budgetSettings.dailyBudget,
                    expenses = state.expenses,
                    onBackClick = { navController.popBackStack() },
                    onEditBudgetClick = { navController.navigate(PangoraRoutes.EDIT_BUDGET) },
                    onGuideClick = { navController.navigate(PangoraRoutes.BUDGET_GUIDE) },
                    onHistoryClick = { navController.navigate(PangoraRoutes.EXPENSE_HISTORY) },
                    onExpenseClick = { id -> navController.navigate(PangoraRoutes.expenseDetail(id)) },
                    onAddExpenseClick = {
                        state.logExpenseDefaultTitle = "Makan siang hemat"
                        state.logExpenseDefaultAmount = 12_000
                        state.logExpenseDefaultMode = EatingMode.BUY
                        state.showLogExpenseSheet = true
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
                    onSave = {
                        state.saveBudgetConfig(it)
                        state.showToast("Pengaturan budget diperbarui")
                        navController.popBackStack()
                    }
                )
            }
            composable(PangoraRoutes.EXPENSE_HISTORY) {
                ExpenseHistoryScreen(
                    expenses = state.historyExpenses,
                    onBackClick = { navController.popBackStack() },
                    onExpenseClick = { id -> navController.navigate(PangoraRoutes.expenseDetail(id)) }
                )
            }
            composable(
                PangoraRoutes.EXPENSE_DETAIL,
                arguments = listOf(navArgument("expenseId") { type = NavType.StringType })
            ) { entry ->
                val exp = state.historyExpenses.find { it.id == entry.arguments?.getString("expenseId") }
                    ?: state.expenses.firstOrNull()
                    ?: return@composable
                ExpenseDetailScreen(
                    expense = exp,
                    onBackClick = { navController.popBackStack() },
                    onEditClick = {
                        state.logExpenseDefaultTitle = exp.title
                        state.logExpenseDefaultAmount = exp.amount
                        state.showLogExpenseSheet = true
                    },
                    onDeleteConfirmed = {
                        state.deleteExpense(exp.id)
                        state.showToast("Catatan pengeluaran dihapus")
                        navController.popBackStack()
                    }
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
                    amount = entry.arguments?.getInt("amount") ?: 15_000,
                    remainingBudget = state.remainingToday,
                    onViewBudgetClick = { navController.navigate(PangoraRoutes.BUDGET_MONITOR) },
                    onBackHomeClick = {
                        navController.navigate(PangoraRoutes.HOME) {
                            popUpTo(PangoraRoutes.HOME) { inclusive = true }
                        }
                    }
                )
            }

            // === Section 08 Scan Bahan & Masak ===
            composable(PangoraRoutes.SCAN_GUIDE) {
                ScanGuideScreen(
                    onBackClick = { navController.popBackStack() },
                    onCameraAllowed = { navController.navigate(PangoraRoutes.SCAN_CAMERA) }
                )
            }
            composable(PangoraRoutes.SCAN_CAMERA) {
                ScanCameraScreen(
                    onCloseClick = { navController.popBackStack() },
                    onReviewIngredientsClick = { navController.navigate(PangoraRoutes.REVIEW_INGREDIENTS) },
                    onFindRecipesClick = { navController.navigate(PangoraRoutes.MATCHED_RECIPES) },
                    onAddManualClick = { navController.navigate(PangoraRoutes.REVIEW_INGREDIENTS) },
                    onPhotoCaptured = { bytes, onDone ->
                        state.uploadScanPhoto(bytes) { onDone() }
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
                MatchedRecipesScreen(
                    ingredients = state.scannedIngredients,
                    recipes = state.recipes,
                    onBackClick = { navController.popBackStack() },
                    onRecipeClick = { id -> navController.navigate(PangoraRoutes.recipeDetail(id)) }
                )
            }
            composable(
                PangoraRoutes.RECIPE_DETAIL,
                arguments = listOf(navArgument("recipeId") { type = NavType.StringType })
            ) { entry ->
                val r = state.recipes.find { it.id == entry.arguments?.getString("recipeId") } ?: state.recipes.first()
                RecipeDetailScreen(
                    recipe = r,
                    isBookmarked = r.id in state.bookmarkedRecipeIds,
                    onToggleBookmark = { state.toggleBookmarkRecipe(r.id) },
                    onShareClick = { state.showToast("Tautan resep disalin") },
                    onAuthorClick = { cid -> navController.navigate(PangoraRoutes.creatorProfile(cid)) },
                    onCommentsClick = { navController.navigate(PangoraRoutes.comments(r.id)) },
                    onRecookClick = { navController.navigate(PangoraRoutes.submitRecook(r.id)) },
                    onStartCookingClick = { navController.navigate(PangoraRoutes.cookingOverview(r.id)) },
                    onBackClick = { navController.popBackStack() }
                )
            }
            composable(
                PangoraRoutes.COOKING_OVERVIEW,
                arguments = listOf(navArgument("recipeId") { type = NavType.StringType })
            ) { entry ->
                val r = state.recipes.find { it.id == entry.arguments?.getString("recipeId") } ?: state.recipes.first()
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
                val r = state.recipes.find { it.id == entry.arguments?.getString("recipeId") } ?: state.recipes.first()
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
                val r = state.recipes.find { it.id == entry.arguments?.getString("recipeId") } ?: state.recipes.first()
                CookingCompleteScreen(
                    recipe = r,
                    onLogExpenseClick = {
                        state.logExpenseDefaultTitle = r.title
                        state.logExpenseDefaultAmount = r.costPerPortion
                        state.logExpenseDefaultSlot = MealSlotType.DINNER
                        state.logExpenseDefaultMode = EatingMode.COOK
                        state.showLogExpenseSheet = true
                    },
                    onSendRecookClick = { navController.navigate(PangoraRoutes.submitRecook(r.id)) },
                    onBackHomeClick = {
                        navController.navigate(PangoraRoutes.HOME) {
                            popUpTo(PangoraRoutes.HOME) { inclusive = true }
                        }
                    }
                )
            }

            // === Section 09 Community ===
            composable(
                PangoraRoutes.COMMENTS,
                arguments = listOf(navArgument("recipeId") { type = NavType.StringType })
            ) { entry ->
                val r = state.recipes.find { it.id == entry.arguments?.getString("recipeId") } ?: state.recipes.first()
                CommentsScreen(
                    recipeTitle = r.title,
                    comments = state.comments,
                    onAddComment = { state.addComment(it, r.id) },
                    onToggleLike = { state.toggleCommentLike(it) },
                    onBackClick = { navController.popBackStack() }
                )
            }
            composable(
                PangoraRoutes.SUBMIT_RECOOK,
                arguments = listOf(navArgument("recipeId") { type = NavType.StringType })
            ) { entry ->
                val r = state.recipes.find { it.id == entry.arguments?.getString("recipeId") } ?: state.recipes.first()
                SubmitRecookScreen(
                    recipe = r,
                    onBackClick = { navController.popBackStack() },
                    onSubmit = {
                        state.submitRecook(r.id)
                        state.showToast("Recook berhasil dikirim! Terima kasih")
                        navController.popBackStack()
                    }
                )
            }
            composable(
                PangoraRoutes.CREATOR_PROFILE,
                arguments = listOf(navArgument("creatorId") { type = NavType.StringType })
            ) { entry ->
                val c = state.creators.find { it.id == entry.arguments?.getString("creatorId") } ?: state.creators.first()
                CreatorProfileScreen(
                    creator = c,
                    isFollowed = c.id in state.followedCreatorIds,
                    recipes = state.recipes,
                    onToggleFollow = { state.toggleFollowCreator(c.id) },
                    onMessageSent = { state.showToast(it) },
                    onRecipeClick = { id -> navController.navigate(PangoraRoutes.recipeDetail(id)) },
                    onBackClick = { navController.popBackStack() }
                )
            }
            composable(PangoraRoutes.COLLECTIONS) {
                RecipeCollectionScreen(
                    folders = state.collectionFolders,
                    savedRecipes = state.recipes.filter { it.id in state.bookmarkedRecipeIds }.ifEmpty { state.recipes.take(2) },
                    onBackClick = { navController.popBackStack() },
                    onRecipeClick = { id -> navController.navigate(PangoraRoutes.recipeDetail(id)) }
                )
            }

            // === Section 10 Meal Plan ===
            composable(PangoraRoutes.AUTO_MEAL_PLAN) {
                AutoMealPlanWizardScreen(
                    onBackClick = { navController.popBackStack() },
                    onApplyPlan = {
                        state.generateAutoMealPlan(7) {
                            state.showToast("Rencana makan 7 hari berhasil diterapkan")
                            navController.popBackStack()
                        }
                    }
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
                    onSave = { name, email, phone, place ->
                        state.saveProfileUpdate(name, email, phone, place)
                        state.showToast("Profil berhasil disimpan")
                        navController.popBackStack()
                    }
                )
            }
            composable(PangoraRoutes.PREFERENCES) {
                EatingPreferencesScreen(
                    selectedRestrictions = state.profile.dietaryPreferences,
                    selectedAllergies = state.profile.allergies,
                    spiceLevel = state.profile.spiceLevel,
                    onSave = { rest, allergy, spice ->
                        state.savePreferencesUpdate(rest, allergy, spice)
                        state.showToast("Preferensi makan disimpan")
                        navController.popBackStack()
                    },
                    onBackClick = { navController.popBackStack() }
                )
            }
            composable(PangoraRoutes.FAVORITES) {
                FavoritesScreen(
                    favoriteMenus = state.menus.filter { it.id in state.favoriteMenuIds },
                    savedRecipes = state.recipes.filter { it.id in state.bookmarkedRecipeIds },
                    warungs = state.warungs,
                    onMenuClick = { id -> navController.navigate(PangoraRoutes.menuDetail(id)) },
                    onRecipeClick = { id -> navController.navigate(PangoraRoutes.recipeDetail(id)) },
                    onWarungClick = { id -> navController.navigate(PangoraRoutes.warungDetail(id)) },
                    onBackClick = { navController.popBackStack() }
                )
            }
            composable(PangoraRoutes.ACHIEVEMENTS) {
                AchievementsScreen(
                    achievements = state.achievements,
                    onBackClick = { navController.popBackStack() }
                )
            }
            composable(PangoraRoutes.HELP_CENTER) {
                HelpCenterScreen(
                    faqs = state.faqs,
                    onBackClick = { navController.popBackStack() },
                    onContactSupportClick = {
                        state.submitSupportTicket("Bantuan Aplikasi", "Halo tim Pangora, saya membutuhkan bantuan terkait akun/menu.")
                    }
                )
            }
            composable(PangoraRoutes.MEAL_REMINDERS) {
                MealRemindersScreen(
                    masterEnabled = state.remindersMasterEnabled,
                    reminders = state.mealReminders,
                    onToggleMaster = { state.toggleMasterReminders(it) },
                    onToggleReminder = { state.toggleReminder(it) },
                    onBackClick = { navController.popBackStack() }
                )
            }

            // === ROLE: CREATOR (Section 12) ===
            composable(PangoraRoutes.BECOME_CREATOR) {
                BecomeCreatorScreen(
                    onBackClick = { navController.popBackStack() },
                    onStartCreatorClick = {
                        state.activateCreatorRole()
                        navController.navigate(PangoraRoutes.CREATOR_DASHBOARD)
                    }
                )
            }
            composable(PangoraRoutes.CREATOR_DASHBOARD) {
                CreatorDashboardScreen(
                    creatorName = state.profile.name,
                    recipes = state.creatorRecipes,
                    activities = state.creatorActivities,
                    onBackClick = { navController.popBackStack() },
                    onPublicProfileClick = { navController.navigate(PangoraRoutes.creatorProfile("c1")) },
                    onSettingsClick = { navController.navigate(PangoraRoutes.EDIT_PROFILE) },
                    onRecipeClick = { id -> navController.navigate(PangoraRoutes.recipeDetail(id)) },
                    onWriteRecipeClick = { navController.navigate(PangoraRoutes.WRITE_RECIPE_INFO) }
                )
            }
            composable(PangoraRoutes.WRITE_RECIPE_INFO) {
                WriteRecipeInfoScreen(
                    onBackClick = { navController.popBackStack() },
                    onSaveDraftClick = {
                        state.autosaveRecipeDraft()
                        state.showToast("Draf resep disimpan ke perangkat")
                        navController.popBackStack()
                    },
                    onNextClick = { title, duration ->
                        state.autosaveRecipeDraft(title = title, duration = duration)
                        navController.navigate(PangoraRoutes.WRITE_RECIPE_INGREDIENTS)
                    }
                )
            }
            composable(PangoraRoutes.WRITE_RECIPE_INGREDIENTS) {
                WriteRecipeIngredientsScreen(
                    onBackClick = { navController.popBackStack() },
                    onNextClick = { totalCost, portions ->
                        val perPortion = if (portions > 0) totalCost / portions else totalCost
                        state.autosaveRecipeDraft(costPerPortion = perPortion)
                        navController.navigate(PangoraRoutes.WRITE_RECIPE_STEPS)
                    }
                )
            }
            composable(PangoraRoutes.WRITE_RECIPE_STEPS) {
                WriteRecipeStepsScreen(
                    onBackClick = { navController.popBackStack() },
                    onSaveDraftClick = {
                        state.autosaveRecipeDraft()
                        state.showToast("Draf langkah disimpan ke perangkat")
                    },
                    onNextClick = { navController.navigate(PangoraRoutes.PREVIEW_PUBLISH) }
                )
            }
            composable(PangoraRoutes.PREVIEW_PUBLISH) {
                PreviewPublishRecipeScreen(
                    draftTitle = state.draftRecipeTitle,
                    draftDuration = state.draftRecipeDuration,
                    draftCostPerPortion = state.draftRecipeCostPerPortion,
                    onBackClick = { navController.popBackStack() },
                    onSaveDraftClick = {
                        state.autosaveRecipeDraft()
                        state.showToast("Draf resep disimpan ke perangkat")
                    },
                    onPublishClick = { isPublic ->
                        state.publishCreatorRecipe(isPublic) {
                            navController.navigate(PangoraRoutes.RECIPE_SUBMITTED)
                        }
                    }
                )
            }
            composable(PangoraRoutes.RECIPE_SUBMITTED) {
                RecipeSubmittedScreen(
                    onBackToDashboardClick = {
                        navController.navigate(PangoraRoutes.CREATOR_DASHBOARD) {
                            popUpTo(PangoraRoutes.CREATOR_DASHBOARD) { inclusive = true }
                        }
                    },
                    onWriteAnotherClick = { navController.navigate(PangoraRoutes.WRITE_RECIPE_INFO) }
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
                    if (route != currentRoute) {
                        navController.navigate(route) {
                            popUpTo(PangoraRoutes.HOME) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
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
            state.toastMessage?.let { PangoraToast(message = it) }
        }

        // Root ModalBottomSheets
        if (state.showLocationSheet) {
            LocationPickerSheet(
                addresses = state.savedAddresses,
                activeAddressLabel = state.profile.addressLabel,
                onSelectAddress = { addr ->
                    state.selectLocation(addr.title, addr.subtitle)
                    state.showLocationSheet = false
                    state.showToast("Lokasi diubah ke ${addr.title}")
                },
                onUseCurrentGps = {
                    state.showLocationSheet = false
                    state.useCurrentGpsLocation()
                },
                onDismiss = { state.showLocationSheet = false }
            )
        }

        if (state.showFilterSheet) {
            FilterSortSheet(
                onDismiss = { state.showFilterSheet = false },
                onApply = { sort, _, maxPrice ->
                    state.showFilterSheet = false
                    state.showToast("Filter diterapkan: $sort · $maxPrice")
                    navController.navigate(PangoraRoutes.searchResults("Semua"))
                }
            )
        }

        if (state.showLogExpenseSheet) {
            LogExpenseSheet(
                defaultTitle = state.logExpenseDefaultTitle,
                defaultAmount = state.logExpenseDefaultAmount,
                defaultSlot = state.logExpenseDefaultSlot,
                defaultMode = state.logExpenseDefaultMode,
                onDismiss = { state.showLogExpenseSheet = false },
                onSave = { title, amount, slot, mode, note ->
                    state.addExpense(title, amount, slot, mode, note)
                    state.showLogExpenseSheet = false
                    navController.navigate(PangoraRoutes.expenseLogged(slot.label, amount))
                }
            )
        }
    }
}
