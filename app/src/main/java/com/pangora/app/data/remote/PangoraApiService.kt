package com.pangora.app.data.remote

import okhttp3.ResponseBody
import com.pangora.app.data.remote.dto.*
import okhttp3.MultipartBody
import retrofit2.http.*

interface PangoraApiService {
    // Auth
    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequestDto): AuthResponseDto

    @POST("auth/verify-otp")
    suspend fun verifyOtp(@Body body: VerifyOtpRequestDto): AuthResponseDto

    @POST("auth/resend-otp")
    suspend fun resendOtp(@Body body: ResendOtpRequestDto): AuthResponseDto

    @POST("auth/login")
    suspend fun login(@Body body: LoginRequestDto): AuthResponseDto

    @POST("auth/forgot-password")
    suspend fun forgotPassword(@Body body: ForgotPasswordRequestDto): AuthResponseDto

    @POST("auth/reset-password")
    suspend fun resetPassword(@Body body: ResetPasswordRequestDto): ApiMessageDto

    @POST("auth/logout")
    suspend fun logout(): ApiMessageDto

    // Profile & Setup
    @GET("me")
    suspend fun getMe(): FullProfileDto

    @PATCH("me/profile")
    suspend fun updateProfile(@Body body: UpdateProfileRequestDto): FullProfileDto

    @PUT("me/preferences")
    suspend fun updatePreferences(@Body body: UpdatePreferencesRequestDto): FullProfileDto

    @PUT("me/locations")
    suspend fun updateLocation(@Body body: UpdateLocationRequestDto): FullProfileDto

    @PUT("me/onboarding")
    suspend fun completeOnboarding(@Body body: OnboardingRequestDto): FullProfileDto

    // Home & Menus
    @GET("home")
    suspend fun getHome(@Query("lat") lat: Double? = null, @Query("lng") lng: Double? = null): HomeResponseDto

    @GET("menus/search")
    suspend fun searchMenus(
        @Query("q") query: String? = null,
        @Query("category") category: String? = null,
        @Query("maxPrice") maxPrice: Int? = null,
        @Query("sort") sort: String? = null
    ): MenuSearchResponseDto

    @GET("menus/{id}/reviews")
    suspend fun getMenuReviews(@Path("id") menuId: String): ReviewsResponseDto

    @POST("menus/{id}/reviews")
    suspend fun submitMenuReview(@Path("id") menuId: String, @Body body: CreateReviewRequestDto): ApiMessageDto

    // Warungs & Route
    @GET("warungs/nearby")
    suspend fun getNearbyWarungs(@Query("lat") lat: Double, @Query("lng") lng: Double): WarungNearbyResponseDto

    @GET("warungs/{id}/route")
    suspend fun getWarungRoute(
        @Path("id") warungId: String,
        @Query("mode") mode: String,
        @Query("originLat") originLat: Double,
        @Query("originLng") originLng: Double
    ): WarungRouteResponseDto

    // Budget & Expenses
    @GET("budget/summary")
    suspend fun getBudgetSummary(): BudgetSummaryDto

    @PUT("budget/config")
    suspend fun updateBudgetConfig(@Body body: BudgetConfigDto): ApiMessageDto

    @GET("expenses")
    suspend fun getExpenses(@Query("sourceType") sourceType: String? = null): ExpensesListResponseDto

    @POST("expenses")
    suspend fun createExpense(@Body body: CreateExpenseRequestDto): ExpenseResponseDto

    @PATCH("expenses/{id}")
    suspend fun updateExpense(@Path("id") id: String, @Body body: UpdateExpenseRequestDto): ExpenseResponseDto

    @DELETE("expenses/{id}")
    suspend fun deleteExpense(@Path("id") id: String): ApiMessageDto

    // Scan Bahan
    @Multipart
    @POST("scan/detect")
    suspend fun detectIngredients(@Part image: MultipartBody.Part): ScanDetectResponseDto

    @POST("scan/match-recipes")
    suspend fun matchRecipes(@Body body: MatchRecipesRequestDto): MatchRecipesResponseDto

    // Creator & Recipes
    @POST("creator/activate")
    suspend fun activateCreator(): ApiMessageDto

    @GET("creator/dashboard")
    suspend fun getCreatorDashboard(): CreatorDashboardDto

    @GET("creators/{id}")
    suspend fun getCreator(@Path("id") creatorId: String): CreatorResponseDto

    @POST("messages")
    suspend fun sendMessage(@Body body: SendMessageRequestDto): ResponseBody

    @GET("collections")
    suspend fun getCollections(): CollectionsResponseDto

    @Multipart
    @POST("uploads/image")
    suspend fun uploadImage(@Part file: MultipartBody.Part): UploadResponseDto

    @GET("recipes/{id}")
    suspend fun getRecipe(@Path("id") recipeId: String): RecipeSingleResponseDto

    @GET("recipes/feed")
    suspend fun getRecipesFeed(): RecipeFeedResponseDto

    @POST("recipes")
    suspend fun createRecipeDraft(@Body body: CreateRecipeRequestDto): RecipeSingleResponseDto

    @PATCH("recipes/{id}")
    suspend fun updateRecipeDraft(@Path("id") recipeId: String, @Body body: CreateRecipeRequestDto): RecipeSingleResponseDto

    @POST("recipes/{id}/submit")
    suspend fun submitRecipeForReview(@Path("id") recipeId: String): ApiMessageDto

    // Community
    @GET("recipes/{id}/comments")
    suspend fun getComments(@Path("id") recipeId: String): CommentsResponseDto

    @POST("comments")
    suspend fun postComment(@Body body: CreateCommentRequestDto): CommentSingleResponseDto

    @POST("comments/{id}/like")
    suspend fun toggleCommentLike(@Path("id") commentId: String): ApiMessageDto

    @POST("recipes/{id}/recooks")
    suspend fun submitRecook(@Path("id") recipeId: String, @Body body: RecookRequestDto): ApiMessageDto

    @POST("users/{id}/follow")
    suspend fun toggleFollow(@Path("id") creatorId: String): FollowResponseDto

    @POST("reports")
    suspend fun submitReport(@Body body: ReportRequestDto): ApiMessageDto

    @GET("favorites")
    suspend fun getFavorites(): FavoritesResponseDto

    @POST("favorites/toggle")
    suspend fun toggleFavorite(@Body body: ToggleFavoriteRequestDto): ToggleFavoriteResponseDto

    // Meal Plans
    @GET("meal-plans/active")
    suspend fun getActiveMealPlan(): MealPlanResponseDto

    @POST("meal-plans/generate")
    suspend fun generateMealPlan(@Body body: GenerateMealPlanRequestDto): MealPlanResponseDto

    @POST("meal-plans/slots")
    suspend fun assignMealSlot(@Body body: AssignMealSlotRequestDto): MealPlanResponseDto

    @PATCH("shopping-list/{itemId}")
    suspend fun toggleShoppingItem(@Path("itemId") itemId: String, @Body body: ToggleShoppingRequestDto): ApiMessageDto

    // Engagement
    @GET("achievements")
    suspend fun getAchievements(): AchievementsDto

    @GET("notifications")
    suspend fun getNotifications(): NotificationsResponseDto

    @PATCH("notifications/read-all")
    suspend fun markAllNotificationsRead(): ApiMessageDto

    @POST("help/tickets")
    suspend fun submitSupportTicket(@Body body: SupportTicketRequestDto): ApiMessageDto
}
