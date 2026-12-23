package com.pangora.app.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ApiMessageDto(val message: String = "")

@Serializable
data class UserDto(
    val id: String = "",
    val fullName: String = "",
    val email: String = "",
    val phone: String = "",
    val handle: String = "",
    val bio: String = "",
    val avatarUrl: String? = null,
    val role: String = "USER",
    val isCreator: Boolean = false,
    val onboardingCompleted: Boolean = false,
    val streakDays: Int = 0,
    val emailVerified: Boolean = false
)

@Serializable
data class AuthResponseDto(
    val message: String = "",
    val user: UserDto? = null,
    val accessToken: String? = null,
    val refreshToken: String? = null,
    val otpLength: Int = 4,
    val devOtp: String? = null
)

@Serializable
data class RegisterRequestDto(val fullName: String, val email: String, val password: String)

@Serializable
data class VerifyOtpRequestDto(val email: String, val code: String)

@Serializable
data class ResendOtpRequestDto(val email: String)

@Serializable
data class LoginRequestDto(val email: String, val password: String)

@Serializable
data class ForgotPasswordRequestDto(val email: String)

@Serializable
data class ResetPasswordRequestDto(val email: String, val code: String, val newPassword: String)

@Serializable
data class LocationDto(
    val id: String? = null,
    val title: String = "",
    val label: String = "",
    val subtitle: String = "",
    val addressDetail: String = "",
    val areaTag: String = "",
    val latitude: Double = 3.5621,
    val longitude: Double = 98.6565,
    val isSelected: Boolean = false
)

@Serializable
data class BudgetConfigDto(
    val isMonthly: Boolean = false,
    val dailyBudget: Int = 25_000,
    val monthlyBudget: Int = 750_000,
    val breakfastPercent: Int = 30,
    val lunchPercent: Int = 40,
    val dinnerPercent: Int = 30,
    val endOfMonthMode: Boolean = true
)

@Serializable
data class ReminderDto(
    val id: String = "",
    val title: String = "",
    val subtitle: String = "",
    val time: String = "",
    val enabled: Boolean = false
)

@Serializable
data class FullProfileDto(
    val id: String = "",
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val handle: String = "",
    val bio: String = "",
    val role: String = "USER",
    val isCreator: Boolean = false,
    val onboardingCompleted: Boolean = false,
    val streakDays: Int = 0,
    val badgeCount: Int = 0,
    val monthlySaved: Int = 0,
    val profileType: String = "ANAK_KOS",
    val livingPlace: String = "Kos / asrama",
    val dietaryPreferences: List<String> = emptyList(),
    val allergies: List<String> = emptyList(),
    val spiceLevel: String = "Sedang",
    val remindersMasterEnabled: Boolean = true,
    val reminderSchedule: List<ReminderDto> = emptyList(),
    val activeLocation: LocationDto = LocationDto(),
    val locations: List<LocationDto> = emptyList(),
    val budget: BudgetConfigDto = BudgetConfigDto()
)

@Serializable
data class UpdateProfileRequestDto(
    val name: String? = null,
    val email: String? = null,
    val phone: String? = null,
    val livingPlace: String? = null
)

@Serializable
data class UpdatePreferencesRequestDto(
    val profileType: String? = null,
    val livingPlace: String? = null,
    val restrictions: List<String>? = null,
    val allergies: List<String>? = null,
    val spiceLevel: String? = null,
    val remindersMasterEnabled: Boolean? = null,
    val reminderSchedule: List<ReminderDto>? = null
)

@Serializable
data class UpdateLocationRequestDto(
    val id: String? = null,
    val label: String,
    val addressDetail: String,
    val areaTag: String = "Sekitar Kampus USU",
    val latitude: Double = 3.5621,
    val longitude: Double = 98.6565
)

@Serializable
data class OnboardingRequestDto(
    val profileType: String,
    val livingPlace: String,
    val isMonthly: Boolean,
    val dailyBudget: Int,
    val monthlyBudget: Int,
    val breakfastPercent: Int,
    val lunchPercent: Int,
    val dinnerPercent: Int,
    val endOfMonthMode: Boolean,
    val restrictions: List<String>,
    val allergies: List<String>,
    val spiceLevel: String,
    val addressLabel: String,
    val addressDetail: String,
    val latitude: Double,
    val longitude: Double,
    val reminderSchedule: List<ReminderDto> = emptyList()
)

@Serializable
data class MenuDto(
    val id: String,
    val title: String,
    val price: Int,
    val cookCost: Int = 7_000,
    val calories: Int = 420,
    val proteinG: Int = 18,
    val carbsG: Int = 50,
    val fatG: Int = 12,
    val fiberG: Int = 6,
    val rating: Double = 4.7,
    val reviewCount: Int = 0,
    val distanceMeters: Int = 250,
    val prepMinutes: Int = 20,
    val category: String = "Hemat",
    val warungId: String = "",
    val warungName: String = "",
    val openUntil: String = "21.00",
    val badgeLabel: String = "Hemat",
    val isHemat: Boolean = false,
    val drawableKey: String = "img_menu_nasi_ayam_bakar_kangkung",
    val tags: List<String> = emptyList(),
    val linkedRecipeId: String? = null
)

@Serializable
data class WarungDto(
    val id: String,
    val name: String,
    val rating: Double = 4.7,
    val reviewCount: Int = 0,
    val distanceMeters: Int = 250,
    val walkMinutes: Int = 4,
    val motorMinutes: Int = 1,
    val address: String = "",
    val description: String = "",
    val priceRange: String = "Rp8–15rb",
    val lowestPrice: Int = 10_000,
    val categories: String = "",
    val openStatus: String = "Buka sampai 21.00",
    val isOpen: Boolean = true,
    val drawableKey: String = "img_warung_bu_sri",
    val latitude: Double = 3.5621,
    val longitude: Double = 98.6565,
    val mapXFraction: Float = 0.5f,
    val mapYFraction: Float = 0.5f,
    val menuIds: List<String> = emptyList(),
    val hours: List<List<String>> = emptyList()
)

@Serializable
data class HomeBudgetDto(
    val dailyBudget: Int = 25_000,
    val spentToday: Int = 0,
    val remainingToday: Int = 25_000,
    val mealsLoggedCount: Int = 0
)

@Serializable
data class HomeResponseDto(
    val activeLocation: LocationDto = LocationDto(),
    val budget: HomeBudgetDto = HomeBudgetDto(),
    val unreadNotificationCount: Int = 0,
    val recommendedMenus: List<MenuDto> = emptyList(),
    val nearbyWarungs: List<WarungDto> = emptyList(),
    val banners: List<HomeBannerDto> = emptyList()
)

@Serializable
data class HomeBannerDto(
    val id: String = "",
    val title: String = "",
    val subtitle: String = "",
    @SerialName("cta_label") val ctaLabel: String = "Lihat",
    @SerialName("target_route") val targetRoute: String = "",
    @SerialName("bg_color_hex") val bgColorHex: String = ""
)

@Serializable
data class MenuSearchResponseDto(val menus: List<MenuDto> = emptyList(), val total: Int = 0)

@Serializable
data class WarungNearbyResponseDto(val warungs: List<WarungDto> = emptyList())

@Serializable
data class RouteStepDto(val instruction: String = "", val distanceMeters: Int = 0)

@Serializable
data class RoutePointDto(val lat: Double = 0.0, val lng: Double = 0.0)

@Serializable
data class WarungRouteResponseDto(
    val warungName: String = "",
    val mode: String = "walk",
    val source: String = "fallback",
    val distanceMeters: Int = 250,
    val durationMinutes: Int = 4,
    val destination: RoutePointDto = RoutePointDto(),
    val steps: List<RouteStepDto> = emptyList()
)

@Serializable
data class ReviewDto(
    val id: String = "",
    val userName: String = "",
    val initials: String = "U",
    val rating: Int = 5,
    val dateLabel: String = "Baru-baru ini",
    val comment: String = "",
    val tags: List<String> = emptyList()
)

@Serializable
data class ReviewsResponseDto(val reviews: List<ReviewDto> = emptyList())

@Serializable
data class CreateReviewRequestDto(
    val rating: Int,
    val comment: String,
    val tags: List<String> = emptyList(),
    val photoUrl: String? = null
)

@Serializable
data class ExpenseDto(
    val id: String,
    val title: String,
    val amount: Int,
    val mealSlot: String = "SIANG",
    val mode: String = "BELI_JADI",
    val dateLabel: String = "Hari ini",
    val timeLabel: String = "",
    val calories: Int = 0,
    val proteinG: Int = 0,
    val carbsG: Int = 0,
    val fatG: Int = 0,
    val note: String = "",
    val drawableKey: String = "img_menu_nasi_ayam_bakar_kangkung",
    val spentDate: String = "",
    val isPending: Boolean = false
)

@Serializable
data class CreateExpenseRequestDto(
    val title: String,
    val amount: Int,
    val mealSlot: String,
    val mode: String,
    val note: String = "",
    val drawableKey: String = "",
    val id: String? = null,
    val spentDate: String? = null
)

@Serializable
data class UpdateExpenseRequestDto(
    val title: String,
    val amount: Int,
    val mealSlot: String,
    val mode: String,
    val note: String
)

@Serializable
data class ExpenseResponseDto(val expense: ExpenseDto)

@Serializable
data class ExpensesListResponseDto(val expenses: List<ExpenseDto> = emptyList())

@Serializable
data class BudgetSummaryDto(
    val config: BudgetConfigDto = BudgetConfigDto(),
    val spentToday: Int = 0,
    val remainingToday: Int = 25_000,
    val usagePercent: Int = 0,
    val warningLevel: String = "SAFE",
    val monthlyTotal: Int = 0,
    val todayExpenses: List<ExpenseDto> = emptyList()
)

@Serializable
data class DetectedIngredientDto(
    val id: String,
    val name: String,
    val amount: String = "secukupnya",
    val estimatedPrice: Int = 3_000,
    val confidencePercent: Int = 95,
    val isManual: Boolean = false
)

@Serializable
data class ScanDetectResponseDto(
    val source: String = "unavailable",
    val ingredients: List<DetectedIngredientDto> = emptyList()
)

@Serializable
data class MatchRecipesRequestDto(
    val ingredients: List<String>,
    val remainingDailyBudget: Int? = null
)

@Serializable
data class MatchedRecipeDto(
    val id: String,
    val title: String,
    val description: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val authorHandle: String = "",
    val durationMinutes: Int = 20,
    val costPerPortion: Int = 6_000,
    val savingsVsBuy: Int = 6_000,
    val difficulty: String = "Mudah",
    val portions: Int = 2,
    val rating: Double = 4.8,
    val reviewCount: Int = 0,
    val calories: Int = 420,
    val proteinG: Int = 20,
    val carbsG: Int = 48,
    val fatG: Int = 12,
    val drawableKey: String = "img_menu_tumis_bayam_tempe_telur",
    val matchedIngredientsCount: Int = 0,
    val totalIngredientsCount: Int = 0,
    val matchScore: Double = 0.0
)

@Serializable
data class MatchRecipesResponseDto(val recipes: List<MatchedRecipeDto> = emptyList())

@Serializable
data class RecipeAuthorDto(
    val id: String = "",
    val name: String = "Kreator",
    val handle: String = "@kreator",
    val initials: String = "KR",
    val bio: String = ""
)

@Serializable
data class RecipeIngredientDto(
    val id: String = "",
    val name: String = "",
    val amount: String = "",
    val estimatedPrice: Int = 0,
    val group: String = "Bahan utama"
)

@Serializable
data class RecipeStepDto(
    val number: Int = 1,
    val instruction: String = "",
    val prepSummary: String = "",
    val timerLabel: String = "Timer memasak",
    val durationSeconds: Int = 180
)

@Serializable
data class RecipeDto(
    val id: String,
    val title: String,
    val description: String = "",
    val author: RecipeAuthorDto = RecipeAuthorDto(),
    val durationMinutes: Int = 20,
    val costPerPortion: Int = 6_000,
    val savingsVsBuy: Int = 6_000,
    val difficulty: String = "Mudah",
    val portions: Int = 2,
    val rating: Double = 4.8,
    val reviewCount: Int = 0,
    val recookCount: Int = 0,
    val commentCount: Int = 0,
    val calories: Int = 420,
    val proteinG: Int = 20,
    val carbsG: Int = 48,
    val fatG: Int = 12,
    val status: String = "PUBLISHED",
    val viewsCount: Int = 0,
    val savesCount: Int = 0,
    val drawableKey: String = "img_menu_tumis_bayam_tempe_telur",
    val ingredients: List<RecipeIngredientDto> = emptyList(),
    val steps: List<RecipeStepDto> = emptyList(),
    val category: String = "",
    val timeAgo: String = "",
    val coverPhotoUrl: String? = null,
    val isPublic: Boolean = true
)

@Serializable
data class RecipeFeedResponseDto(val recipes: List<RecipeDto> = emptyList())

@Serializable
data class RecipeSingleResponseDto(val recipe: RecipeDto)

@Serializable
data class CreateRecipeIngredientDto(
    val name: String,
    val amount: String,
    val estimatedPrice: Int,
    val group: String = "Bahan utama"
)

@Serializable
data class CreateRecipeStepDto(
    val instruction: String,
    val prepSummary: String = "",
    val timerLabel: String = "Timer memasak",
    val durationSeconds: Int = 180
)

@Serializable
data class CreateRecipeRequestDto(
    val title: String,
    val shortStory: String = "",
    val category: String = "Hemat",
    val difficulty: String = "Mudah",
    val servings: Int = 2,
    val cookTimeMinutes: Int = 20,
    val estimatedCostPerServing: Int = 6_500,
    val isPublic: Boolean = true,
    val ingredients: List<CreateRecipeIngredientDto> = emptyList(),
    val steps: List<CreateRecipeStepDto> = emptyList(),
    val coverPhotoUrl: String? = null,
    val drawableKey: String? = null
)

@Serializable
data class CommentDto(
    val id: String,
    val authorName: String,
    val handle: String = "",
    val initials: String = "U",
    val timeAgo: String = "Baru saja",
    val text: String,
    val likes: Int = 0,
    val isLiked: Boolean = false,
    val replies: List<CommentDto> = emptyList()
)

@Serializable
data class CommentsResponseDto(val comments: List<CommentDto> = emptyList())

@Serializable
data class CreateCommentRequestDto(val recipeId: String, val body: String, val parentCommentId: String? = null)

@Serializable
data class CommentSingleResponseDto(val comment: CommentDto)

@Serializable
data class ToggleFavoriteRequestDto(val targetType: String, val targetId: String)

@Serializable
data class ToggleFavoriteResponseDto(val isFavorite: Boolean)

@Serializable
data class FavoritesResponseDto(
    val menuIds: List<String> = emptyList(),
    val recipeIds: List<String> = emptyList(),
    val warungIds: List<String> = emptyList(),
    val creatorIds: List<String> = emptyList()
)

@Serializable
data class PlannedMealDto(
    val slotId: String = "",
    val menuId: String = "",
    val title: String = "",
    val price: Int = 0,
    val calories: Int = 400,
    val isDone: Boolean = false,
    val drawableKey: String = "img_menu_bubur_ayam"
)

@Serializable
data class MealPlanDayDto(
    val id: String,
    val dayShort: String,
    val dateNumber: String,
    val fullDateLabel: String,
    val breakfast: PlannedMealDto? = null,
    val lunch: PlannedMealDto? = null,
    val dinner: PlannedMealDto? = null,
    val date: String = ""
)

@Serializable
data class ShoppingItemDto(
    val id: String,
    val name: String,
    val qty: String,
    val estimatedPrice: Int,
    val category: String,
    val isChecked: Boolean = false
)

@Serializable
data class MealPlanDto(
    val id: String,
    val title: String = "",
    val daysCount: Int = 7,
    val dailyBudgetIdr: Int = 25_000,
    val totalEstimatedIdr: Int = 0,
    val days: List<MealPlanDayDto> = emptyList(),
    val shoppingItems: List<ShoppingItemDto> = emptyList()
)

@Serializable
data class MealPlanResponseDto(val mealPlan: MealPlanDto? = null)

@Serializable
data class GenerateMealPlanRequestDto(
    val daysCount: Int = 7,
    val usePantry: Boolean = true,
    val pantryItems: List<String> = emptyList(),
    val avoidRepeats: Boolean = true,
    val preview: Boolean = false
)

@Serializable
data class AssignMealSlotRequestDto(val date: String, val mealSlot: String, val menuId: String)

@Serializable
data class ToggleShoppingRequestDto(val isChecked: Boolean)

@Serializable
data class NotificationDto(
    val id: String,
    val group: String = "Hari ini",
    val type: String = "system",
    val title: String,
    val body: String,
    val timeLabel: String = "",
    val isUnread: Boolean = false,
    val refId: String? = null
)

@Serializable
data class NotificationsResponseDto(val notifications: List<NotificationDto> = emptyList())

@Serializable
data class SupportTicketRequestDto(val subject: String, val message: String)

@Serializable
data class ReportRequestDto(
    val targetType: String,
    val targetId: String,
    val targetPreview: String = "",
    val reason: String
)

@Serializable
data class RecookRequestDto(val caption: String = "", val rating: Int = 5, val photoUrl: String)

@Serializable
data class UploadResponseDto(val url: String)

@Serializable
data class SendMessageRequestDto(val recipientId: String, val body: String)

@Serializable
data class FollowResponseDto(val following: Boolean = false)

@Serializable
data class CreatorDto(
    val id: String,
    val name: String = "",
    val handle: String? = null,
    val initials: String = "",
    val bio: String? = null,
    val joinedYear: String = "",
    val recipeCount: Int = 0,
    val followerCountLabel: String = "0",
    val recookCount: Int = 0,
    val isFollowed: Boolean = false
)

@Serializable
data class CreatorResponseDto(val creator: CreatorDto)

@Serializable
data class CollectionDto(
    val id: String,
    val name: String,
    val colorHex: String = "#D6F2E9",
    val drawableKey: String? = null,
    val recipeCount: Int = 0,
    val recipeIds: List<String> = emptyList()
)

@Serializable
data class CollectionsResponseDto(val collections: List<CollectionDto> = emptyList())

@Serializable
data class CreatorKpisDto(
    val totalRecipes: Int = 0,
    val publishedRecipes: Int = 0,
    val inReviewRecipes: Int = 0,
    val totalViews: Int = 0,
    val totalSaves: Int = 0,
    val totalRecooks: Int = 0,
    val followers: Int = 0
)

@Serializable
data class CreatorActivityDto(
    val id: String,
    val title: String = "",
    val description: String = "",
    val timeAgo: String = "",
    val isUnread: Boolean = false,
    val isRecook: Boolean = false
)

@Serializable
data class CreatorDashboardDto(
    val kpis: CreatorKpisDto = CreatorKpisDto(),
    val recipes: List<RecipeDto> = emptyList(),
    val activities: List<CreatorActivityDto> = emptyList()
)

@Serializable
data class ChallengeDto(
    val title: String = "",
    val description: String = "",
    val targetDays: Int = 7,
    val budgetCapIdr: Int = 0,
    val daysDone: Int = 0,
    val spentIdr: Int = 0
)

@Serializable
data class BadgeDto(
    val id: String,
    val title: String = "",
    val description: String = "",
    val unlocked: Boolean = false,
    val progressLabel: String = "",
    val drawableKey: String? = null
)

@Serializable
data class AchievementsDto(
    val streakDays: Int = 0,
    val loggedDates: List<String> = emptyList(),
    val activeChallenge: ChallengeDto? = null,
    val badges: List<BadgeDto> = emptyList()
)
