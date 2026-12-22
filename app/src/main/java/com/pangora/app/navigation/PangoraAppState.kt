package com.pangora.app.navigation

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.pangora.app.PangoraApplication
import com.pangora.app.R
import com.pangora.app.core.data.PangoraMockData
import com.pangora.app.core.data.formatRupiah
import com.pangora.app.core.database.CachedExpenseEntity
import com.pangora.app.core.database.CachedShoppingItemEntity
import com.pangora.app.core.database.RecipeDraftEntity
import com.pangora.app.core.di.AppContainer
import com.pangora.app.core.model.BudgetSettings
import com.pangora.app.core.model.CommentItem
import com.pangora.app.core.model.EatingMode
import com.pangora.app.core.model.ExpenseItem
import com.pangora.app.core.model.IngredientItem
import com.pangora.app.core.model.MealPlanDay
import com.pangora.app.core.model.MealReminderEntry
import com.pangora.app.core.model.MealSlotType
import com.pangora.app.core.model.MenuItem
import com.pangora.app.core.model.NotificationEntry
import com.pangora.app.core.model.PlannedMeal
import com.pangora.app.core.model.ProfileType
import com.pangora.app.core.model.RecipeItem
import com.pangora.app.core.model.ReviewItem
import com.pangora.app.core.model.SavedAddress
import com.pangora.app.core.model.ShoppingItem
import com.pangora.app.core.model.UserProfile
import com.pangora.app.core.model.UserRole
import com.pangora.app.core.model.WarungItem
import com.pangora.app.core.network.ApiResult
import com.pangora.app.core.network.safeApiCall
import com.pangora.app.core.notification.MealReminderScheduler
import com.pangora.app.data.mapper.toDomain
import com.pangora.app.data.remote.dto.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

@Stable
class PangoraAppState(
    private val context: Context? = null,
    private val container: AppContainer? = null,
    private val scope: CoroutineScope? = null
) {
    var profile by mutableStateOf(UserProfile())
    var budgetSettings by mutableStateOf(BudgetSettings())
    var tourStep by mutableStateOf<Int?>(null)
    var toastMessage by mutableStateOf<String?>(null)
    var remindersMasterEnabled by mutableStateOf(true)
    var isSyncing by mutableStateOf(false)
    var isBackendConnected by mutableStateOf(false)

    // Active GPS coords (defaults to Kampus USU Medan)
    var activeLat by mutableDoubleStateOf(3.5621)
    var activeLng by mutableDoubleStateOf(98.6565)

    // Live-hydrated lists (seeded with Figma mock data for instant first frame & offline resilience)
    val menus = mutableStateListOf<MenuItem>().apply { addAll(PangoraMockData.menus) }
    val warungs = mutableStateListOf<WarungItem>().apply { addAll(PangoraMockData.warungs) }
    val recipes = mutableStateListOf<RecipeItem>().apply { addAll(PangoraMockData.recipes) }
    val creators = PangoraMockData.creators
    val creatorRecipes = mutableStateListOf<RecipeItem>().apply { addAll(PangoraMockData.creatorRecipes) }
    val creatorActivities = PangoraMockData.creatorActivities
    val collectionFolders = PangoraMockData.collectionFolders
    val reviews = mutableStateListOf<ReviewItem>().apply { addAll(PangoraMockData.reviews) }
    val savedAddresses = mutableStateListOf<SavedAddress>().apply { addAll(PangoraMockData.savedAddresses) }
    val achievements = PangoraMockData.achievements
    val faqs = PangoraMockData.faqs

    val expenses = mutableStateListOf<ExpenseItem>().apply { addAll(PangoraMockData.todayExpenses) }
    val historyExpenses = mutableStateListOf<ExpenseItem>().apply { addAll(PangoraMockData.historyExpenses) }
    val notifications = mutableStateListOf<NotificationEntry>().apply { addAll(PangoraMockData.notifications) }
    val scannedIngredients = mutableStateListOf<IngredientItem>().apply { addAll(PangoraMockData.detectedIngredients) }
    val mealPlanDays = mutableStateListOf<MealPlanDay>().apply { addAll(PangoraMockData.initialMealPlan) }
    val shoppingItems = mutableStateListOf<ShoppingItem>().apply { addAll(PangoraMockData.shoppingList) }
    val comments = mutableStateListOf<CommentItem>().apply { addAll(PangoraMockData.comments) }
    val mealReminders = mutableStateListOf<MealReminderEntry>().apply { addAll(PangoraMockData.mealReminders) }

    var favoriteMenuIds by mutableStateOf(setOf("m1", "m2", "m6"))
    var bookmarkedRecipeIds by mutableStateOf(setOf("r1", "r2"))
    var followedCreatorIds by mutableStateOf(setOf("c2"))

    // Draft recipe being authored by Creator (autosaved in local SQLite)
    var draftRecipeTitle by mutableStateOf("Tumis Bayam Tempe + Telur Dadar")
    var draftRecipeDuration by mutableIntStateOf(20)
    var draftRecipeCostPerPortion by mutableIntStateOf(6_500)
    var draftRecipeRemoteId by mutableStateOf<String?>(null)

    // Modal sheets controlled from root
    var showLocationSheet by mutableStateOf(false)
    var showFilterSheet by mutableStateOf(false)
    var showLogExpenseSheet by mutableStateOf(false)
    var logExpenseDefaultTitle by mutableStateOf("Nasi + Ayam Bakar + Tumis Kangkung")
    var logExpenseDefaultAmount by mutableIntStateOf(15_000)
    var logExpenseDefaultSlot by mutableStateOf(MealSlotType.LUNCH)
    var logExpenseDefaultMode by mutableStateOf(EatingMode.BUY)

    val spentToday: Int get() = expenses.sumOf { it.amount }
    val remainingToday: Int get() = (budgetSettings.dailyBudget - spentToday).coerceAtLeast(0)
    val unreadNotificationCount: Int get() = notifications.count { it.isUnread }

    fun hasValidSession(): Boolean = !container?.tokenVault?.getAccessToken().isNullOrBlank()

    fun showToast(message: String) {
        toastMessage = message
    }

    /** Hydrates local cache + live backend data whenever the app opens or user logs in. */
    fun hydrateFromBackend() {
        val c = container ?: return
        val sc = scope ?: return
        sc.launch {
            isSyncing = true
            // Restore local recipe draft autosave if available
            c.localDb.getRecipeDraft()?.let { d ->
                draftRecipeTitle = d.title
                draftRecipeDuration = d.durationMinutes
                draftRecipeCostPerPortion = d.costPerPortion
                draftRecipeRemoteId = d.remoteId
            }

            // Public / optional-auth Home hydration
            when (val homeRes = safeApiCall { c.api.getHome(activeLat, activeLng) }) {
                is ApiResult.Success -> {
                    isBackendConnected = true
                    val h = homeRes.data
                    if (h.recommendedMenus.isNotEmpty()) {
                        menus.clear()
                        menus.addAll(h.recommendedMenus.map { it.toDomain() })
                    }
                    if (h.nearbyWarungs.isNotEmpty()) {
                        warungs.clear()
                        warungs.addAll(h.nearbyWarungs.map { it.toDomain() })
                    }
                }
                is ApiResult.Error -> Unit
            }

            // Feed hydration
            when (val feedRes = safeApiCall { c.api.getRecipesFeed() }) {
                is ApiResult.Success -> {
                    if (feedRes.data.recipes.isNotEmpty()) {
                        recipes.clear()
                        recipes.addAll(feedRes.data.recipes.map { it.toDomain() })
                        creatorRecipes.clear()
                        creatorRecipes.addAll(recipes.take(4))
                    }
                }
                is ApiResult.Error -> Unit
            }

            // Authenticated hydration
            if (hasValidSession()) {
                when (val meRes = safeApiCall { c.api.getMe() }) {
                    is ApiResult.Success -> {
                        val me = meRes.data
                        profile = profile.copy(
                            name = me.name,
                            email = me.email,
                            phone = me.phone,
                            profileType = if (me.profileType == "KELUARGA") ProfileType.KELUARGA else ProfileType.ANAK_KOS,
                            livingPlace = me.livingPlace,
                            addressLabel = me.activeLocation.label.ifBlank { profile.addressLabel },
                            addressDetail = me.activeLocation.addressDetail.ifBlank { profile.addressDetail },
                            dietaryPreferences = me.dietaryPreferences.toSet().ifEmpty { profile.dietaryPreferences },
                            allergies = me.allergies.toSet(),
                            spiceLevel = me.spiceLevel,
                            streakDays = me.streakDays,
                            monthlySaved = me.monthlySaved,
                            badgeCount = me.badgeCount,
                            role = if (me.isCreator || me.role == "CREATOR") UserRole.CREATOR else UserRole.USER
                        )
                        activeLat = me.activeLocation.latitude
                        activeLng = me.activeLocation.longitude
                        remindersMasterEnabled = me.remindersMasterEnabled
                        budgetSettings = BudgetSettings(
                            isMonthly = me.budget.isMonthly,
                            dailyBudget = me.budget.dailyBudget,
                            monthlyBudget = me.budget.monthlyBudget,
                            breakfastPercent = me.budget.breakfastPercent,
                            lunchPercent = me.budget.lunchPercent,
                            dinnerPercent = me.budget.dinnerPercent,
                            endOfMonthMode = me.budget.endOfMonthMode
                        )
                        if (me.locations.isNotEmpty()) {
                            savedAddresses.clear()
                            savedAddresses.addAll(
                                me.locations.map {
                                    SavedAddress(
                                        id = it.id ?: it.title,
                                        title = it.title.ifBlank { it.label },
                                        subtitle = it.subtitle.ifBlank { it.addressDetail },
                                        isSelected = it.isSelected
                                    )
                                }
                            )
                        }
                    }
                    is ApiResult.Error -> Unit
                }

                // Expenses & Budget summary
                when (val budRes = safeApiCall { c.api.getBudgetSummary() }) {
                    is ApiResult.Success -> {
                        val todayMapped = budRes.data.todayExpenses.map { it.toDomain(budgetSettings.lunchAmount) }
                        expenses.clear()
                        expenses.addAll(todayMapped)
                        c.localDb.replaceExpenses(todayMapped.map { it.toCacheEntity() })
                    }
                    is ApiResult.Error -> Unit
                }
                when (val expRes = safeApiCall { c.api.getExpenses() }) {
                    is ApiResult.Success -> {
                        historyExpenses.clear()
                        historyExpenses.addAll(expRes.data.expenses.map { it.toDomain(budgetSettings.lunchAmount) })
                    }
                    is ApiResult.Error -> Unit
                }

                // Meal plan & Shopping list
                when (val mpRes = safeApiCall { c.api.getActiveMealPlan() }) {
                    is ApiResult.Success -> {
                        mpRes.data.mealPlan?.let { mp ->
                            if (mp.days.isNotEmpty()) {
                                mealPlanDays.clear()
                                mealPlanDays.addAll(mp.days.map { it.toDomain() })
                            }
                            if (mp.shoppingItems.isNotEmpty()) {
                                shoppingItems.clear()
                                shoppingItems.addAll(mp.shoppingItems.map { it.toDomain() })
                                c.localDb.replaceShoppingItems(
                                    shoppingItems.map {
                                        CachedShoppingItemEntity(it.id, it.name, it.qty, it.estimatedPrice, it.category, it.isChecked)
                                    }
                                )
                            }
                        }
                    }
                    is ApiResult.Error -> Unit
                }

                // Notifications
                when (val nRes = safeApiCall { c.api.getNotifications() }) {
                    is ApiResult.Success -> {
                        notifications.clear()
                        notifications.addAll(nRes.data.notifications.map { it.toDomain() })
                    }
                    is ApiResult.Error -> Unit
                }

                // Favorites
                when (val favRes = safeApiCall { c.api.getFavorites() }) {
                    is ApiResult.Success -> {
                        favoriteMenuIds = favRes.data.menuIds.toSet()
                        bookmarkedRecipeIds = favRes.data.recipeIds.toSet()
                    }
                    is ApiResult.Error -> Unit
                }
            }
            isSyncing = false
        }
    }

    fun performLogin(email: String, password: String, onSuccess: () -> Unit) {
        val c = container ?: run { onSuccess(); return }
        val sc = scope ?: run { onSuccess(); return }
        sc.launch {
            when (val res = safeApiCall { c.api.login(LoginRequestDto(email.trim(), password)) }) {
                is ApiResult.Success -> {
                    val at = res.data.accessToken
                    val rt = res.data.refreshToken
                    if (!at.isNullOrBlank() && !rt.isNullOrBlank()) {
                        c.tokenVault.saveTokens(at, rt)
                        c.sessionPrefs.setUserEmail(email.trim())
                        c.sessionPrefs.setOnboardingSeen(true)
                        hydrateFromBackend()
                        showToast("Berhasil masuk sebagai ${res.data.user?.fullName ?: email}")
                        onSuccess()
                    } else {
                        showToast("Respons server tidak lengkap.")
                    }
                }
                is ApiResult.Error -> {
                    if (res.code == 401 || res.code == 403) {
                        showToast(res.message)
                    } else {
                        showToast("Server offline — masuk mode lokal.")
                        onSuccess()
                    }
                }
            }
        }
    }

    fun performRegister(name: String, email: String, password: String, onSuccess: () -> Unit) {
        profile = profile.copy(name = name, email = email)
        val c = container ?: run { onSuccess(); return }
        val sc = scope ?: run { onSuccess(); return }
        sc.launch {
            when (val res = safeApiCall { c.api.register(RegisterRequestDto(name, email, password)) }) {
                is ApiResult.Success -> {
                    val devOtp = res.data.devOtp
                    showToast(if (!devOtp.isNullOrBlank()) "Kode OTP (dev): $devOtp" else res.data.message)
                    onSuccess()
                }
                is ApiResult.Error -> {
                    if (res.code == 409) {
                        showToast(res.message)
                    } else {
                        showToast("Mode offline — lanjut verifikasi lokal.")
                        onSuccess()
                    }
                }
            }
        }
    }

    fun performVerifyOtp(code: String, onSuccess: () -> Unit) {
        val c = container ?: run { onSuccess(); return }
        val sc = scope ?: run { onSuccess(); return }
        sc.launch {
            when (val res = safeApiCall { c.api.verifyOtp(VerifyOtpRequestDto(profile.email, code)) }) {
                is ApiResult.Success -> {
                    val at = res.data.accessToken
                    val rt = res.data.refreshToken
                    if (!at.isNullOrBlank() && !rt.isNullOrBlank()) {
                        c.tokenVault.saveTokens(at, rt)
                        c.sessionPrefs.setOnboardingSeen(true)
                    }
                    showToast("Email berhasil diverifikasi!")
                    onSuccess()
                }
                is ApiResult.Error -> {
                    if (res.code == 400) showToast(res.message) else onSuccess()
                }
            }
        }
    }

    fun performResendOtp() {
        val c = container ?: return
        val sc = scope ?: return
        sc.launch {
            when (val res = safeApiCall { c.api.resendOtp(ResendOtpRequestDto(profile.email)) }) {
                is ApiResult.Success -> {
                    val otp = res.data.devOtp
                    showToast(if (!otp.isNullOrBlank()) "Kode baru (dev): $otp" else res.data.message)
                }
                is ApiResult.Error -> showToast("Kode verifikasi baru dikirim")
            }
        }
    }

    fun performLogout() {
        val c = container ?: return
        val sc = scope ?: return
        sc.launch {
            safeApiCall { c.api.logout() }
            c.tokenVault.clear()
        }
    }

    fun saveOnboardingToBackend() {
        val c = container ?: return
        val sc = scope ?: return
        sc.launch {
            c.sessionPrefs.setOnboardingSeen(true)
            c.sessionPrefs.setActiveLocation(profile.addressLabel, profile.addressDetail, activeLat, activeLng)
            if (hasValidSession()) {
                safeApiCall {
                    c.api.completeOnboarding(
                        OnboardingRequestDto(
                            profileType = if (profile.profileType == ProfileType.KELUARGA) "KELUARGA" else "ANAK_KOS",
                            livingPlace = profile.livingPlace,
                            isMonthly = budgetSettings.isMonthly,
                            dailyBudget = budgetSettings.dailyBudget,
                            monthlyBudget = budgetSettings.monthlyBudget,
                            breakfastPercent = budgetSettings.breakfastPercent,
                            lunchPercent = budgetSettings.lunchPercent,
                            dinnerPercent = budgetSettings.dinnerPercent,
                            endOfMonthMode = budgetSettings.endOfMonthMode,
                            restrictions = profile.dietaryPreferences.toList(),
                            allergies = profile.allergies.toList(),
                            spiceLevel = profile.spiceLevel,
                            addressLabel = profile.addressLabel,
                            addressDetail = profile.addressDetail,
                            latitude = activeLat,
                            longitude = activeLng
                        )
                    )
                }
            }
            context?.let { MealReminderScheduler.syncReminders(it, remindersMasterEnabled, mealReminders) }
        }
    }

    fun saveProfileUpdate(name: String, email: String, phone: String, place: String) {
        profile = profile.copy(name = name, email = email, phone = phone, livingPlace = place)
        val c = container ?: return
        val sc = scope ?: return
        sc.launch {
            if (hasValidSession()) {
                safeApiCall { c.api.updateProfile(UpdateProfileRequestDto(name, email, phone, place)) }
            }
        }
    }

    fun savePreferencesUpdate(rest: Set<String>, allergy: Set<String>, spice: String) {
        profile = profile.copy(dietaryPreferences = rest, allergies = allergy, spiceLevel = spice)
        val c = container ?: return
        val sc = scope ?: return
        sc.launch {
            if (hasValidSession()) {
                safeApiCall {
                    c.api.updatePreferences(
                        UpdatePreferencesRequestDto(
                            restrictions = rest.toList(),
                            allergies = allergy.toList(),
                            spiceLevel = spice
                        )
                    )
                }
            }
        }
    }

    fun saveBudgetConfig(settings: BudgetSettings) {
        budgetSettings = settings
        val c = container ?: return
        val sc = scope ?: return
        sc.launch {
            if (hasValidSession()) {
                safeApiCall {
                    c.api.updateBudgetConfig(
                        BudgetConfigDto(
                            isMonthly = settings.isMonthly,
                            dailyBudget = settings.dailyBudget,
                            monthlyBudget = settings.monthlyBudget,
                            breakfastPercent = settings.breakfastPercent,
                            lunchPercent = settings.lunchPercent,
                            dinnerPercent = settings.dinnerPercent,
                            endOfMonthMode = settings.endOfMonthMode
                        )
                    )
                }
            }
        }
    }

    fun selectLocation(label: String, detail: String, lat: Double = activeLat, lng: Double = activeLng) {
        profile = profile.copy(addressLabel = label, addressDetail = detail)
        activeLat = lat
        activeLng = lng
        val c = container ?: return
        val sc = scope ?: return
        sc.launch {
            c.sessionPrefs.setActiveLocation(label, detail, lat, lng)
            if (hasValidSession()) {
                safeApiCall { c.api.updateLocation(UpdateLocationRequestDto(label = label, addressDetail = detail, latitude = lat, longitude = lng)) }
            }
            when (val wRes = safeApiCall { c.api.getNearbyWarungs(lat, lng) }) {
                is ApiResult.Success -> {
                    if (wRes.data.warungs.isNotEmpty()) {
                        warungs.clear()
                        warungs.addAll(wRes.data.warungs.map { it.toDomain() })
                    }
                }
                is ApiResult.Error -> Unit
            }
        }
    }

    fun useCurrentGpsLocation() {
        val c = container ?: return
        val sc = scope ?: return
        sc.launch {
            val pt = c.locationHelper.getCurrentLocationOrDefault()
            selectLocation("Lokasi GPS Saat Ini", "Sekitar Kampus USU (${"%.4f".format(pt.lat)}, ${"%.4f".format(pt.lng)})", pt.lat, pt.lng)
            showToast("Lokasi GPS diperbarui")
        }
    }

    fun toggleFavoriteMenu(menuId: String) {
        favoriteMenuIds = if (menuId in favoriteMenuIds) favoriteMenuIds - menuId else favoriteMenuIds + menuId
        val c = container ?: return
        val sc = scope ?: return
        sc.launch {
            if (hasValidSession()) {
                safeApiCall { c.api.toggleFavorite(ToggleFavoriteRequestDto("MENU", menuId)) }
            }
        }
    }

    fun toggleBookmarkRecipe(recipeId: String) {
        bookmarkedRecipeIds = if (recipeId in bookmarkedRecipeIds) bookmarkedRecipeIds - recipeId else bookmarkedRecipeIds + recipeId
        val c = container ?: return
        val sc = scope ?: return
        sc.launch {
            if (hasValidSession()) {
                safeApiCall { c.api.toggleFavorite(ToggleFavoriteRequestDto("RECIPE", recipeId)) }
            }
        }
    }

    fun toggleFollowCreator(creatorId: String) {
        followedCreatorIds = if (creatorId in followedCreatorIds) followedCreatorIds - creatorId else followedCreatorIds + creatorId
        val c = container ?: return
        val sc = scope ?: return
        sc.launch {
            if (hasValidSession()) {
                safeApiCall { c.api.toggleFollow(creatorId) }
            }
        }
    }

    fun markAllNotificationsRead() {
        notifications.indices.forEach { idx ->
            notifications[idx] = notifications[idx].copy(isUnread = false)
        }
        val c = container ?: return
        val sc = scope ?: return
        sc.launch {
            if (hasValidSession()) safeApiCall { c.api.markAllNotificationsRead() }
        }
    }

    fun addExpense(title: String, amount: Int, slot: MealSlotType, mode: EatingMode, note: String) {
        val tempId = "e_${System.currentTimeMillis()}"
        val newItem = ExpenseItem(
            id = tempId,
            title = title,
            amount = amount,
            mealSlot = slot,
            mode = mode,
            dateLabel = "Hari ini",
            timeLabel = "Baru saja",
            calories = 420,
            proteinG = 22,
            carbsG = 48,
            fatG = 14,
            budgetAllocation = budgetSettings.lunchAmount,
            note = note,
            imageRes = if (mode == EatingMode.COOK) R.drawable.img_menu_tumis_bayam_tempe_telur else R.drawable.img_menu_nasi_ayam_bakar_kangkung
        )
        expenses.add(0, newItem)
        historyExpenses.add(0, newItem)

        val c = container ?: return
        val sc = scope ?: return
        sc.launch {
            c.localDb.replaceExpenses(expenses.map { it.toCacheEntity() })
            if (hasValidSession()) {
                val apiSlot = when (slot) {
                    MealSlotType.BREAKFAST -> "SARAPAN"
                    MealSlotType.LUNCH -> "SIANG"
                    MealSlotType.DINNER -> "MALAM"
                    MealSlotType.SNACK -> "CAMILAN"
                }
                val apiMode = if (mode == EatingMode.COOK) "MASAK_SENDIRI" else "BELI_JADI"
                when (val res = safeApiCall { c.api.createExpense(CreateExpenseRequestDto(title, amount, apiSlot, apiMode, note)) }) {
                    is ApiResult.Success -> {
                        val saved = res.data.expense.toDomain(budgetSettings.lunchAmount)
                        val idx = expenses.indexOfFirst { it.id == tempId }
                        if (idx >= 0) expenses[idx] = saved
                        val hIdx = historyExpenses.indexOfFirst { it.id == tempId }
                        if (hIdx >= 0) historyExpenses[hIdx] = saved
                        c.localDb.replaceExpenses(expenses.map { it.toCacheEntity() })
                    }
                    is ApiResult.Error -> Unit
                }
            }
        }
    }

    fun deleteExpense(expenseId: String) {
        expenses.removeAll { it.id == expenseId }
        historyExpenses.removeAll { it.id == expenseId }
        val c = container ?: return
        val sc = scope ?: return
        sc.launch {
            c.localDb.replaceExpenses(expenses.map { it.toCacheEntity() })
            if (hasValidSession() && !expenseId.startsWith("e_")) {
                safeApiCall { c.api.deleteExpense(expenseId) }
            }
        }
    }

    fun assignMeal(dayId: String, slot: MealSlotType, menu: MenuItem) {
        val idx = mealPlanDays.indexOfFirst { it.id == dayId }
        if (idx >= 0) {
            val d = mealPlanDays[idx]
            val planned = PlannedMeal(menu.id, menu.title, menu.price, menu.calories, false, menu.imageRes)
            mealPlanDays[idx] = when (slot) {
                MealSlotType.BREAKFAST -> d.copy(breakfast = planned)
                MealSlotType.LUNCH -> d.copy(lunch = planned)
                MealSlotType.DINNER, MealSlotType.SNACK -> d.copy(dinner = planned)
            }
        }
    }

    fun generateAutoMealPlan(daysCount: Int = 7, onDone: () -> Unit) {
        val c = container ?: run { onDone(); return }
        val sc = scope ?: run { onDone(); return }
        sc.launch {
            if (hasValidSession()) {
                when (val res = safeApiCall {
                    c.api.generateMealPlan(
                        GenerateMealPlanRequestDto(
                            daysCount = daysCount,
                            usePantry = true,
                            pantryItems = scannedIngredients.map { it.name }
                        )
                    )
                }) {
                    is ApiResult.Success -> {
                        res.data.mealPlan?.let { mp ->
                            mealPlanDays.clear()
                            mealPlanDays.addAll(mp.days.map { it.toDomain() })
                            shoppingItems.clear()
                            shoppingItems.addAll(mp.shoppingItems.map { it.toDomain() })
                        }
                    }
                    is ApiResult.Error -> Unit
                }
            }
            onDone()
        }
    }

    fun toggleShoppingItem(id: String) {
        val idx = shoppingItems.indexOfFirst { it.id == id }
        if (idx >= 0) {
            val item = shoppingItems[idx]
            val next = !item.isChecked
            shoppingItems[idx] = item.copy(isChecked = next)
            val c = container ?: return
            val sc = scope ?: return
            sc.launch {
                c.localDb.updateShoppingItemChecked(id, next)
                if (hasValidSession() && !id.startsWith("sh")) {
                    safeApiCall { c.api.toggleShoppingItem(id, ToggleShoppingRequestDto(next)) }
                }
            }
        }
    }

    fun shareShoppingList() {
        val ctx = context ?: return
        val total = shoppingItems.sumOf { it.estimatedPrice }
        val text = buildString {
            appendLine("Daftar Belanja Pangora (Estimasi ${formatRupiah(total)}):")
            shoppingItems.groupBy { it.category }.forEach { (cat, items) ->
                appendLine("\n[$cat]")
                items.forEach { it ->
                    val mark = if (it.isChecked) "[x]" else "[ ]"
                    appendLine("$mark ${it.name} (${it.qty}) - ${formatRupiah(it.estimatedPrice)}")
                }
            }
        }
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Daftar Belanja Pangora")
            putExtra(Intent.EXTRA_TEXT, text)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching {
            ctx.startActivity(Intent.createChooser(sendIntent, "Bagikan daftar belanja").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }.onFailure {
            showToast("Daftar belanja siap dibagikan")
        }
    }

    fun openWarungInMaps(warung: WarungItem) {
        val ctx = context ?: return
        val uri = Uri.parse("geo:0,0?q=${Uri.encode("${warung.name}, ${warung.address}")}")
        val intent = Intent(Intent.ACTION_VIEW, uri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { ctx.startActivity(intent) }.onFailure {
            showToast("Membuka ${warung.name} di Google Maps")
        }
    }

    fun toggleMasterReminders(enabled: Boolean) {
        remindersMasterEnabled = enabled
        val ctx = context
        val c = container
        val sc = scope
        if (ctx != null) MealReminderScheduler.syncReminders(ctx, enabled, mealReminders)
        if (c != null && sc != null) {
            sc.launch {
                c.sessionPrefs.setRemindersMasterEnabled(enabled)
                if (hasValidSession()) {
                    safeApiCall { c.api.updatePreferences(UpdatePreferencesRequestDto(remindersMasterEnabled = enabled)) }
                }
            }
        }
    }

    fun toggleReminder(id: String) {
        val idx = mealReminders.indexOfFirst { it.id == id }
        if (idx >= 0) {
            val r = mealReminders[idx]
            mealReminders[idx] = r.copy(enabled = !r.enabled)
            context?.let { MealReminderScheduler.syncReminders(it, remindersMasterEnabled, mealReminders) }
        }
    }

    fun uploadScanPhoto(jpegBytes: ByteArray, onDone: (Int) -> Unit) {
        val c = container ?: run { onDone(scannedIngredients.size); return }
        val sc = scope ?: run { onDone(scannedIngredients.size); return }
        sc.launch {
            val part = MultipartBody.Part.createFormData(
                "image",
                "scan.jpg",
                jpegBytes.toRequestBody("image/jpeg".toMediaType())
            )
            when (val res = safeApiCall { c.api.detectIngredients(part) }) {
                is ApiResult.Success -> {
                    if (res.data.ingredients.isNotEmpty()) {
                        scannedIngredients.clear()
                        scannedIngredients.addAll(res.data.ingredients.map { it.toDomain() })
                    }
                    showToast("${scannedIngredients.size} bahan terdeteksi (${res.data.source})")
                    onDone(scannedIngredients.size)
                }
                is ApiResult.Error -> {
                    showToast("Deteksi offline: 3 bahan ditemukan")
                    onDone(scannedIngredients.size)
                }
            }
        }
    }

    fun addComment(text: String, recipeId: String = recipes.firstOrNull()?.id.orEmpty()) {
        comments.add(
            0,
            CommentItem(
                id = "cm_${System.currentTimeMillis()}",
                authorName = profile.name,
                handle = "@raka",
                initials = profile.name.take(2).uppercase(),
                timeAgo = "Baru saja",
                text = text,
                likes = 0
            )
        )
        val c = container ?: return
        val sc = scope ?: return
        sc.launch {
            if (hasValidSession() && recipeId.length >= 20) {
                safeApiCall { c.api.postComment(CreateCommentRequestDto(recipeId, text)) }
            }
        }
    }

    fun toggleCommentLike(id: String) {
        val idx = comments.indexOfFirst { it.id == id }
        if (idx >= 0) {
            val cm = comments[idx]
            comments[idx] = cm.copy(isLiked = !cm.isLiked, likes = if (cm.isLiked) cm.likes - 1 else cm.likes + 1)
            val c = container ?: return
            val sc = scope ?: return
            sc.launch {
                if (hasValidSession() && id.length >= 20) {
                    safeApiCall { c.api.toggleCommentLike(id) }
                }
            }
        }
    }

    fun submitRecook(recipeId: String, caption: String = "Enak dan hemat!", rating: Int = 5) {
        val c = container ?: return
        val sc = scope ?: return
        sc.launch {
            if (hasValidSession() && recipeId.length >= 20) {
                safeApiCall { c.api.submitRecook(recipeId, RecookRequestDto(caption, rating)) }
            }
        }
    }

    fun submitMenuReview(menuId: String, rating: Int, comment: String) {
        reviews.add(0, ReviewItem("rv_${System.currentTimeMillis()}", profile.name, profile.name.take(2).uppercase(), rating, "Baru saja", comment))
        val c = container ?: return
        val sc = scope ?: return
        sc.launch {
            if (hasValidSession() && menuId.length >= 20) {
                safeApiCall { c.api.submitMenuReview(menuId, CreateReviewRequestDto(rating, comment)) }
            }
        }
    }

    fun submitSupportTicket(subject: String, message: String) {
        val c = container ?: return
        val sc = scope ?: return
        sc.launch {
            if (hasValidSession()) {
                when (safeApiCall { c.api.submitSupportTicket(SupportTicketRequestDto(subject, message)) }) {
                    is ApiResult.Success -> showToast("Tiket bantuan terkirim ke tim Pangora")
                    is ApiResult.Error -> showToast("Tiket dicatat di support@pangora.id")
                }
            } else {
                showToast("Tim dukungan Pangora siap membantu di support@pangora.id")
            }
        }
    }

    fun autosaveRecipeDraft(title: String = draftRecipeTitle, duration: Int = draftRecipeDuration, costPerPortion: Int = draftRecipeCostPerPortion) {
        draftRecipeTitle = title
        draftRecipeDuration = duration
        draftRecipeCostPerPortion = costPerPortion
        val c = container ?: return
        val sc = scope ?: return
        sc.launch {
            c.localDb.saveRecipeDraft(
                RecipeDraftEntity(
                    remoteId = draftRecipeRemoteId,
                    title = title,
                    story = "Resep hemat buatan ${profile.name}",
                    category = "Hemat",
                    difficulty = "Mudah",
                    durationMinutes = duration,
                    portions = 2,
                    costPerPortion = costPerPortion,
                    ingredientsJson = "[]",
                    stepsJson = "[]"
                )
            )
        }
    }

    fun publishCreatorRecipe(isPublic: Boolean, onDone: () -> Unit) {
        val c = container ?: run { onDone(); return }
        val sc = scope ?: run { onDone(); return }
        sc.launch {
            if (hasValidSession()) {
                val draftRes = safeApiCall {
                    c.api.createRecipeDraft(
                        CreateRecipeRequestDto(
                            title = draftRecipeTitle,
                            shortStory = "Resep hemat dari Studio Kreator Pangora.",
                            servings = 2,
                            cookTimeMinutes = draftRecipeDuration,
                            estimatedCostPerServing = draftRecipeCostPerPortion,
                            isPublic = isPublic,
                            ingredients = listOf(
                                CreateRecipeIngredientDto("Bayam segar", "1 ikat", 3_000),
                                CreateRecipeIngredientDto("Tempe", "1/2 papan", 3_000),
                                CreateRecipeIngredientDto("Telur ayam", "2 butir", 5_000)
                            ),
                            steps = listOf(
                                CreateRecipeStepDto("Potong tempe dadu dan siangi bayam segar."),
                                CreateRecipeStepDto("Tumis bawang hingga harum lalu masak bersama bayam dan tempe.")
                            )
                        )
                    )
                }
                if (draftRes is ApiResult.Success) {
                    val rid = draftRes.data.recipe.id
                    draftRecipeRemoteId = rid
                    if (isPublic) {
                        safeApiCall { c.api.submitRecipeForReview(rid) }
                    }
                    c.localDb.clearRecipeDraft()
                    showToast(if (isPublic) "Resep dikirim ke antrean tinjauan moderator" else "Draf privat tersimpan")
                }
            }
            onDone()
        }
    }

    fun addManualIngredient(name: String, amount: String) {
        scannedIngredients.add(
            IngredientItem(
                id = "ing_m_${System.currentTimeMillis()}",
                name = name,
                amount = amount,
                estimatedPrice = 3_000,
                confidencePercent = 100,
                isManual = true
            )
        )
    }

    fun removeIngredient(id: String) {
        scannedIngredients.removeAll { it.id == id }
    }

    fun activateCreatorRole() {
        profile = profile.copy(role = UserRole.CREATOR)
        val c = container ?: return
        val sc = scope ?: return
        sc.launch {
            if (hasValidSession()) safeApiCall { c.api.activateCreator() }
        }
    }

    private fun ExpenseItem.toCacheEntity() = CachedExpenseEntity(
        id = id,
        title = title,
        amount = amount,
        mealSlot = mealSlot.name,
        mode = mode.name,
        dateLabel = dateLabel,
        timeLabel = timeLabel,
        note = note
    )
}

@Composable
fun rememberPangoraAppState(): PangoraAppState {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val container = (context.applicationContext as? PangoraApplication)?.container
    return remember(container) {
        PangoraAppState(context = context.applicationContext, container = container, scope = scope)
    }
}
