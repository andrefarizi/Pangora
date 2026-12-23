package com.pangora.app.navigation

import android.net.Uri

object PangoraRoutes {
    // Role: Guest (01-03)
    const val SPLASH = "guest/splash"
    const val WELCOME = "guest/welcome"
    const val ONBOARDING = "guest/onboarding"
    const val REGISTER = "guest/register"
    const val VERIFY_OTP = "guest/verify_otp"
    const val LOGIN = "guest/login"
    const val FORGOT_PASSWORD = "guest/forgot_password"
    const val SETUP_PROFILE = "guest/setup_profile"
    const val SETUP_BUDGET = "guest/setup_budget"
    const val SETUP_TASTE = "guest/setup_taste"
    const val SETUP_REMINDER = "guest/setup_reminder"
    const val SETUP_LOCATION = "guest/setup_location"
    const val SETUP_COMPLETE = "guest/setup_complete"

    // Role: User — Top-level tabs
    const val HOME = "user/home"
    const val MEAL_PLAN = "user/meal_plan"
    const val RECIPES = "user/recipes"
    const val PROFILE = "user/profile"

    // Role: User — Section 04
    const val NOTIFICATIONS = "user/notifications"

    // Role: User — Section 05
    const val SEARCH = "user/search"
    const val SEARCH_RESULTS = "user/search_results/{query}"
    fun searchResults(query: String) = "user/search_results/${Uri.encode(query.trim().ifBlank { "Semua" })}"
    const val MENU_DETAIL = "user/menu/{menuId}"
    fun menuDetail(menuId: String) = "user/menu/$menuId"
    const val NUTRITION_INFO = "user/nutrition/{menuId}"
    fun nutritionInfo(menuId: String) = "user/nutrition/$menuId"
    const val REVIEWS = "user/reviews/{menuId}"
    fun reviews(menuId: String) = "user/reviews/$menuId"
    const val WRITE_REVIEW = "user/write_review/{menuId}"
    fun writeReview(menuId: String) = "user/write_review/$menuId"

    // Role: User — Section 06
    const val WARUNG_MAP = "user/warung_map"
    const val WARUNG_DETAIL = "user/warung/{warungId}"
    fun warungDetail(warungId: String) = "user/warung/$warungId"
    const val WARUNG_ROUTE = "user/warung_route/{warungId}"
    fun warungRoute(warungId: String) = "user/warung_route/$warungId"

    // Role: User — Section 07
    const val BUDGET_MONITOR = "user/budget_monitor"
    const val BUDGET_GUIDE = "user/budget_guide"
    const val EDIT_BUDGET = "user/edit_budget"
    const val EXPENSE_HISTORY = "user/expense_history"
    const val EXPENSE_DETAIL = "user/expense/{expenseId}"
    fun expenseDetail(expenseId: String) = "user/expense/$expenseId"
    const val EXPENSE_LOGGED = "user/expense_logged/{slot}/{amount}"
    fun expenseLogged(slot: String, amount: Int) = "user/expense_logged/${Uri.encode(slot)}/$amount"

    // Role: User — Section 08
    const val SCAN_GUIDE = "user/scan_guide"
    const val SCAN_CAMERA = "user/scan_camera"
    const val REVIEW_INGREDIENTS = "user/review_ingredients"
    const val MATCHED_RECIPES = "user/matched_recipes"
    const val RECIPE_DETAIL = "user/recipe/{recipeId}"
    fun recipeDetail(recipeId: String) = "user/recipe/$recipeId"
    const val COOKING_OVERVIEW = "user/cooking_overview/{recipeId}"
    fun cookingOverview(recipeId: String) = "user/cooking_overview/$recipeId"
    const val COOKING_MODE = "user/cooking_mode/{recipeId}"
    fun cookingMode(recipeId: String) = "user/cooking_mode/$recipeId"
    const val COOKING_COMPLETE = "user/cooking_complete/{recipeId}"
    fun cookingComplete(recipeId: String) = "user/cooking_complete/$recipeId"

    // Role: User — Section 09
    const val COMMENTS = "user/comments/{recipeId}"
    fun comments(recipeId: String) = "user/comments/$recipeId"
    const val SUBMIT_RECOOK = "user/submit_recook/{recipeId}"
    fun submitRecook(recipeId: String) = "user/submit_recook/$recipeId"
    const val CREATOR_PROFILE = "user/creator_profile/{creatorId}"
    fun creatorProfile(creatorId: String) = "user/creator_profile/$creatorId"
    const val COLLECTIONS = "user/collections"

    // Role: User — Section 10
    const val AUTO_MEAL_PLAN = "user/auto_meal_plan"
    const val SHOPPING_LIST = "user/shopping_list"

    // Role: User — Section 11
    const val EDIT_PROFILE = "user/edit_profile"
    const val PREFERENCES = "user/preferences"
    const val FAVORITES = "user/favorites"
    const val ACHIEVEMENTS = "user/achievements"
    const val HELP_CENTER = "user/help_center"
    const val MEAL_REMINDERS = "user/meal_reminders"

    // Role: Creator — Section 12
    const val BECOME_CREATOR = "creator/become"
    const val CREATOR_DASHBOARD = "creator/dashboard"
    const val WRITE_RECIPE_INFO = "creator/write_info"
    const val WRITE_RECIPE_INGREDIENTS = "creator/write_ingredients"
    const val WRITE_RECIPE_STEPS = "creator/write_steps"
    const val PREVIEW_PUBLISH = "creator/preview_publish"
    const val RECIPE_SUBMITTED = "creator/submitted"

    /** Halaman yang boleh dibuka dari banner Beranda. Samakan dengan BANNER_ROUTES di server. */
    val BANNER_TARGETS = setOf(RECIPES, SEARCH, SCAN_GUIDE, ACHIEVEMENTS, BUDGET_MONITOR, MEAL_PLAN, WARUNG_MAP)
}
