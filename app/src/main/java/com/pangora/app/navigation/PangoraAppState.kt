package com.pangora.app.navigation

import com.pangora.app.core.model.HomeBanner
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.platform.LocalContext
import com.pangora.app.PangoraApplication
import com.pangora.app.core.data.PangoraMockData
import com.pangora.app.core.data.formatRupiah
import com.pangora.app.core.database.PendingExpenseEntity
import com.pangora.app.core.database.RecipeDraftEntity
import com.pangora.app.core.di.AppContainer
import com.pangora.app.core.location.GeoPoint
import com.pangora.app.core.model.AchievementSummary
import com.pangora.app.core.model.BudgetSettings
import com.pangora.app.core.model.CollectionFolder
import com.pangora.app.core.model.CommentItem
import com.pangora.app.core.model.CreatorActivityEntry
import com.pangora.app.core.model.CreatorItem
import com.pangora.app.core.model.CreatorStats
import com.pangora.app.core.model.DraftIngredient
import com.pangora.app.core.model.DraftStep
import com.pangora.app.core.model.EatingMode
import com.pangora.app.core.model.ExpenseItem
import com.pangora.app.core.model.IngredientItem
import com.pangora.app.core.model.MealPlanDay
import com.pangora.app.core.model.MealPlanPreview
import com.pangora.app.core.model.MealReminderEntry
import com.pangora.app.core.model.MealSlotType
import com.pangora.app.core.model.MenuItem
import com.pangora.app.core.model.NotificationEntry
import com.pangora.app.core.model.ProfileType
import com.pangora.app.core.model.RecipeDraft
import com.pangora.app.core.model.RecipeItem
import com.pangora.app.core.model.ReviewItem
import com.pangora.app.core.model.SavedAddress
import com.pangora.app.core.model.ShoppingItem
import com.pangora.app.core.model.UserProfile
import com.pangora.app.core.model.UserRole
import com.pangora.app.core.model.WarungItem
import com.pangora.app.core.network.ApiResult
import com.pangora.app.core.network.RetrofitProvider
import com.pangora.app.core.network.isOffline
import com.pangora.app.core.network.safeApiCall
import com.pangora.app.core.notification.MealReminderScheduler
import com.pangora.app.core.util.PangoraDates
import com.pangora.app.data.mapper.drawableKeyForMeal
import com.pangora.app.data.mapper.drawableKeyForTitle
import com.pangora.app.data.mapper.toApi
import com.pangora.app.data.mapper.toDomain
import com.pangora.app.data.remote.dto.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.serialization.encodeToString
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.UUID

enum class LoginDestination { HOME, SETUP, VERIFY_EMAIL }

/** Pilihan dari lembar "Filter & Urutkan"; null pada [maxPrice] berarti semua harga. */
data class SearchFilter(
    val sort: String = SORT_DEFAULT,
    val mode: EatingMode = EatingMode.ALL,
    val maxPrice: Int? = null
) {
    companion object {
        const val SORT_DEFAULT = "Paling pas budget"
    }
}

@Stable
class PangoraAppState(
    private val context: Context,
    private val container: AppContainer,
    private val scope: CoroutineScope
) {
    private val api get() = container.api
    private val db get() = container.localDb
    private val json = RetrofitProvider.json
    private val sessionFlags = context.getSharedPreferences("pangora_session_flags", Context.MODE_PRIVATE)

    /** Induk semua pekerjaan milik akun yang sedang masuk; dibatalkan saat keluar akun. */
    private var sessionJob = SupervisorJob()

    // --- Akun ---
    var profile by mutableStateOf(UserProfile())
    var budgetSettings by mutableStateOf(BudgetSettings())
    var savedAddresses by mutableStateOf<List<SavedAddress>>(emptyList())
    var activeLat by mutableDoubleStateOf(DEFAULT_LAT)
    var activeLng by mutableDoubleStateOf(DEFAULT_LNG)
    var isBusy by mutableStateOf(false)
    var sessionExpired by mutableStateOf(false)

    /** Benar selama ada akun yang masuk; membedakan sesi yang berakhir dari salah kata sandi. */
    private var isSignedIn = false

    // --- Katalog (contoh bawaan dipakai sampai data server atau salinan lokal tersedia) ---
    val menus = mutableStateListOf<MenuItem>().apply { addAll(PangoraMockData.menus) }
    val warungs = mutableStateListOf<WarungItem>().apply { addAll(PangoraMockData.warungs) }
    val recipes = mutableStateListOf<RecipeItem>().apply { addAll(PangoraMockData.recipes) }
    private val openedRecipes = mutableStateMapOf<String, RecipeItem>()
    val faqs = PangoraMockData.faqs

    // --- Pengeluaran ---
    private var serverExpenses: List<ExpenseDto> = emptyList()
    private var queuedExpenses: List<CreateExpenseRequestDto> = emptyList()
    private val syncLock = Mutex()
    var historyExpenses by mutableStateOf<List<ExpenseItem>>(emptyList())
        private set
    var pendingExpenseCount by mutableIntStateOf(0)
        private set
    val expenses: List<ExpenseItem> get() = PangoraDates.today().let { today -> historyExpenses.filter { it.date == today } }
    val spentToday: Int get() = expenses.sumOf { it.amount }

    // --- Rencana, notifikasi, komunitas ---
    var mealPlanDays by mutableStateOf<List<MealPlanDay>>(emptyList())
    val shoppingItems = mutableStateListOf<ShoppingItem>()
    val notifications = mutableStateListOf<NotificationEntry>()
    val unreadNotificationCount: Int get() = notifications.count { it.isUnread }
    var achievements by mutableStateOf(AchievementSummary())
    var homeBanners by mutableStateOf<List<HomeBanner>>(emptyList())
    var favoriteMenuIds by mutableStateOf(setOf<String>())
    var bookmarkedRecipeIds by mutableStateOf(setOf<String>())
    var followedCreatorIds by mutableStateOf(setOf<String>())
    var collectionFolders by mutableStateOf<List<CollectionFolder>>(emptyList())

    var reviews by mutableStateOf<List<ReviewItem>?>(null)
        private set
    var comments by mutableStateOf<List<CommentItem>?>(null)
        private set
    var creatorProfile by mutableStateOf<CreatorItem?>(null)
        private set
    var creatorStats by mutableStateOf(CreatorStats())
    var creatorRecipes by mutableStateOf<List<RecipeItem>>(emptyList())
    var creatorActivities by mutableStateOf<List<CreatorActivityEntry>>(emptyList())
    var recipeDraft by mutableStateOf(RecipeDraft())
        private set

    // --- Scan bahan ---
    val scannedIngredients = mutableStateListOf<IngredientItem>()
    var matchedRecipes by mutableStateOf<List<RecipeItem>?>(null)
        private set

    // --- Pengingat ---
    var remindersMasterEnabled by mutableStateOf(false)
    val mealReminders = mutableStateListOf<MealReminderEntry>().apply { addAll(PangoraMockData.mealReminders) }

    // --- UI ---
    var tourStep by mutableStateOf<Int?>(null)
    var toastMessage by mutableStateOf<String?>(null)
    var toastIsError by mutableStateOf(false)
        private set
    var showLocationSheet by mutableStateOf(false)
    var showFilterSheet by mutableStateOf(false)
    var searchFilter by mutableStateOf(SearchFilter())
    var recentSearches by mutableStateOf<List<String>>(emptyList())
    var expenseForm by mutableStateOf<ExpenseForm?>(null)

    /** Isi lembar catat pengeluaran; [editId] terisi kalau sedang mengubah catatan lama. */
    data class ExpenseForm(
        val title: String = "",
        val amount: Int = 0,
        val slot: MealSlotType = currentMealSlot(),
        val mode: EatingMode = EatingMode.BUY,
        val note: String = "",
        val editId: String? = null
    )

    fun hasValidSession(): Boolean = !container.tokenVault.getAccessToken().isNullOrBlank()

    /** Akun sudah dibuat tetapi langkah pengaturan awal belum selesai. */
    var isSetupPending: Boolean
        get() = sessionFlags.getBoolean("setup_pending", false)
        private set(value) = sessionFlags.edit().putBoolean("setup_pending", value).apply()

    fun showToast(message: String, isError: Boolean = false) {
        toastMessage = message
        toastIsError = isError
    }

    private fun launchUser(block: suspend CoroutineScope.() -> Unit) = scope.launch(sessionJob, block = block)

    /** Menampilkan alasan kegagalan; mengembalikan pengguna ke layar masuk kalau sesinya berakhir. */
    private fun report(error: ApiResult.Error) {
        if (error.code == 401 && isSignedIn && !hasValidSession()) sessionExpired = true
        showToast(error.message, isError = true)
    }

    /** Menjalankan aksi yang harus diterima server dulu sebelum dianggap berhasil. */
    private fun <T> submit(call: suspend () -> T, onSuccess: suspend (T) -> Unit) {
        if (isBusy) return
        isBusy = true
        launchUser {
            try {
                when (val res = safeApiCall(call)) {
                    is ApiResult.Success -> {
                        isBusy = false
                        onSuccess(res.data)
                    }
                    is ApiResult.Error -> report(res)
                }
            } finally {
                isBusy = false
            }
        }
    }

    private fun <T> SnapshotStateList<T>.replaceWith(items: List<T>) {
        clear()
        addAll(items)
    }

    // ---------------------------------------------------------------------
    // Memuat data
    // ---------------------------------------------------------------------

    /** Memuat salinan lokal lalu data terbaru dari server. Dipanggil saat aplikasi dibuka dan setelah masuk. */
    fun hydrateFromBackend() {
        isSignedIn = hasValidSession()
        launchUser {
            recentSearches = container.sessionPrefs.snapshotFlow.first().recentSearches
            if (hasValidSession()) restoreCache()
            refreshCatalog()
            if (hasValidSession() && isSetupPending) restoreSetupIdentity()
            if (hasValidSession() && !isSetupPending) {
                launch { refreshProfile() }
                launch {
                    syncPendingExpenses()
                    refreshExpenses()
                }
                launch { refreshPlan() }
                launch { refreshNotifications() }
                launch { refreshFavorites() }
                launch { loadAchievementsNow() }
            }
        }
    }

    private inline fun <reified T> decode(raw: String?): T? = raw?.let { runCatching { json.decodeFromString<T>(it) }.getOrNull() }

    /** Pengaturan awal yang dilanjutkan hanya memuat nama, supaya pilihan yang sedang diisi tidak tertimpa. */
    private suspend fun restoreSetupIdentity() {
        if (profile.name.isNotBlank()) return
        (safeApiCall { api.getMe() } as? ApiResult.Success)?.let {
            profile = profile.copy(name = it.data.name, email = it.data.email)
        }
    }

    private suspend fun restoreCache() {
        decode<HomeResponseDto>(db.getCache(CACHE_HOME))?.let { applyHome(it) }
        decode<RecipeFeedResponseDto>(db.getCache(CACHE_FEED))?.let { applyFeed(it) }
        decode<FullProfileDto>(db.getCache(CACHE_PROFILE))?.let {
            applyProfile(it)
            loadQueuedExpenses()
            loadRecipeDraft()
        }
        decode<List<ExpenseDto>>(db.getCache(CACHE_EXPENSES))?.let { serverExpenses = it }
        rebuildExpenses()
        decode<MealPlanDto>(db.getCache(CACHE_PLAN))?.let { applyPlan(it) }
        decode<FavoritesResponseDto>(db.getCache(CACHE_FAVORITES))?.let { applyFavorites(it) }
    }

    private suspend fun refreshCatalog() {
        refreshHome()
        (safeApiCall { api.getRecipesFeed() } as? ApiResult.Success)?.let {
            applyFeed(it.data)
            db.putCache(CACHE_FEED, json.encodeToString(it.data))
        }
    }

    private suspend fun refreshHome() {
        (safeApiCall { api.getHome(activeLat, activeLng) } as? ApiResult.Success)?.let {
            applyHome(it.data)
            db.putCache(CACHE_HOME, json.encodeToString(it.data))
        }
    }

    private fun applyHome(home: HomeResponseDto) {
        homeBanners = home.banners
            .filter { it.targetRoute in PangoraRoutes.BANNER_TARGETS }
            .map { HomeBanner(it.id, it.title, it.subtitle, it.ctaLabel, it.targetRoute, it.bgColorHex) }
        if (home.recommendedMenus.isNotEmpty()) menus.replaceWith(home.recommendedMenus.map { it.toDomain() })
        if (home.nearbyWarungs.isNotEmpty()) warungs.replaceWith(home.nearbyWarungs.map { it.toDomain() })
    }

    private fun applyFeed(feed: RecipeFeedResponseDto) {
        if (feed.recipes.isNotEmpty()) recipes.replaceWith(feed.recipes.map { it.toDomain() })
    }

    private suspend fun refreshProfile() {
        when (val res = safeApiCall { api.getMe() }) {
            is ApiResult.Success -> storeProfile(res.data)
            is ApiResult.Error -> if (res.code == 401 && isSignedIn && !hasValidSession()) {
                sessionExpired = true
                showToast("Sesimu berakhir. Silakan masuk lagi.", isError = true)
            }
        }
    }

    private suspend fun storeProfile(me: FullProfileDto) {
        val firstLoad = profile.id != me.id
        applyProfile(me)
        db.putCache(CACHE_PROFILE, json.encodeToString(me))
        if (firstLoad) {
            loadQueuedExpenses()
            loadRecipeDraft()
        }
        rebuildExpenses()
    }

    private fun applyProfile(me: FullProfileDto) {
        profile = UserProfile(
            id = me.id,
            name = me.name,
            email = me.email,
            phone = me.phone,
            handle = me.handle,
            bio = me.bio,
            profileType = if (me.profileType == "KELUARGA") ProfileType.KELUARGA else ProfileType.ANAK_KOS,
            livingPlace = me.livingPlace,
            addressLabel = me.activeLocation.label,
            addressDetail = me.activeLocation.addressDetail,
            dietaryPreferences = me.dietaryPreferences.toSet(),
            allergies = me.allergies.toSet(),
            spiceLevel = me.spiceLevel,
            streakDays = me.streakDays,
            monthlySaved = me.monthlySaved,
            badgeCount = me.badgeCount,
            role = if (me.isCreator || me.role == "CREATOR") UserRole.CREATOR else UserRole.USER
        )
        activeLat = me.activeLocation.latitude
        activeLng = me.activeLocation.longitude
        savedAddresses = me.locations.map {
            SavedAddress(
                id = it.id.orEmpty(),
                title = it.title.ifBlank { it.label },
                subtitle = it.subtitle.ifBlank { it.addressDetail },
                isSelected = it.isSelected,
                latitude = it.latitude,
                longitude = it.longitude
            )
        }
        budgetSettings = BudgetSettings(
            isMonthly = me.budget.isMonthly,
            dailyBudget = me.budget.dailyBudget,
            monthlyBudget = me.budget.monthlyBudget,
            breakfastPercent = me.budget.breakfastPercent,
            lunchPercent = me.budget.lunchPercent,
            dinnerPercent = me.budget.dinnerPercent,
            endOfMonthMode = me.budget.endOfMonthMode
        )
        remindersMasterEnabled = me.remindersMasterEnabled
        val saved = me.reminderSchedule.associateBy { it.id }
        mealReminders.replaceWith(
            PangoraMockData.mealReminders.map { base ->
                val stored = saved[base.id]
                base.copy(
                    subtitle = reminderSubtitle(base),
                    time = stored?.time?.ifBlank { null } ?: base.time,
                    enabled = stored?.enabled ?: base.enabled
                )
            }
        )
        MealReminderScheduler.syncReminders(context, remindersMasterEnabled, mealReminders)
    }

    private fun reminderSubtitle(entry: MealReminderEntry): String = when (entry.id) {
        "rm1" -> "Saran menu ≤ ${formatRupiah(budgetSettings.allocationFor(MealSlotType.BREAKFAST))}"
        "rm2" -> "Saran menu ≤ ${formatRupiah(budgetSettings.allocationFor(MealSlotType.LUNCH))}"
        "rm3" -> "Saran menu ≤ ${formatRupiah(budgetSettings.allocationFor(MealSlotType.DINNER))}"
        else -> entry.subtitle
    }

    private suspend fun refreshPlan() {
        (safeApiCall { api.getActiveMealPlan() } as? ApiResult.Success)?.let { storePlan(it.data.mealPlan) }
    }

    private suspend fun storePlan(plan: MealPlanDto?) {
        val current = plan ?: MealPlanDto(id = "")
        applyPlan(current)
        db.putCache(CACHE_PLAN, json.encodeToString(current))
    }

    private fun applyPlan(plan: MealPlanDto) {
        mealPlanDays = plan.days.map { it.toDomain() }
        shoppingItems.replaceWith(plan.shoppingItems.map { it.toDomain() })
    }

    private suspend fun refreshNotifications() {
        (safeApiCall { api.getNotifications() } as? ApiResult.Success)?.let { res ->
            notifications.replaceWith(res.data.notifications.map { it.toDomain() })
        }
    }

    private suspend fun refreshFavorites() {
        (safeApiCall { api.getFavorites() } as? ApiResult.Success)?.let {
            applyFavorites(it.data)
            db.putCache(CACHE_FAVORITES, json.encodeToString(it.data))
        }
    }

    private fun applyFavorites(data: FavoritesResponseDto) {
        favoriteMenuIds = data.menuIds.toSet()
        bookmarkedRecipeIds = data.recipeIds.toSet()
        followedCreatorIds = data.creatorIds.toSet()
    }

    private suspend fun loadAchievementsNow() {
        (safeApiCall { api.getAchievements() } as? ApiResult.Success)?.let { achievements = it.data.toDomain() }
    }

    fun loadNotifications() {
        launchUser { refreshNotifications() }
    }

    fun loadAchievements() {
        launchUser { loadAchievementsNow() }
    }

    fun loadCollections() {
        launchUser {
            when (val res = safeApiCall { api.getCollections() }) {
                is ApiResult.Success -> collectionFolders = res.data.collections.map { it.toDomain() }
                is ApiResult.Error -> report(res)
            }
        }
    }

    // ---------------------------------------------------------------------
    // Masuk, daftar, keluar
    // ---------------------------------------------------------------------

    /** Menghapus semua data akun dari memori supaya tidak terlihat oleh akun berikutnya. */
    private fun resetUserState() {
        sessionJob.cancel()
        sessionJob = SupervisorJob()
        isBusy = false
        profile = UserProfile()
        budgetSettings = BudgetSettings()
        savedAddresses = emptyList()
        activeLat = DEFAULT_LAT
        activeLng = DEFAULT_LNG
        serverExpenses = emptyList()
        queuedExpenses = emptyList()
        rebuildExpenses()
        mealPlanDays = emptyList()
        shoppingItems.clear()
        notifications.clear()
        achievements = AchievementSummary()
        favoriteMenuIds = emptySet()
        bookmarkedRecipeIds = emptySet()
        followedCreatorIds = emptySet()
        collectionFolders = emptyList()
        reviews = null
        comments = null
        creatorProfile = null
        creatorStats = CreatorStats()
        creatorRecipes = emptyList()
        creatorActivities = emptyList()
        recipeDraft = RecipeDraft()
        openedRecipes.clear()
        scannedIngredients.clear()
        matchedRecipes = null
        recentSearches = emptyList()
        searchFilter = SearchFilter()
        expenseForm = null
        tourStep = null
        remindersMasterEnabled = false
        mealReminders.replaceWith(PangoraMockData.mealReminders)
        MealReminderScheduler.syncReminders(context, false, mealReminders)
    }

    private suspend fun clearLocalAccount() {
        isSignedIn = false
        container.tokenVault.clear()
        isSetupPending = false
        db.clearUserData()
        container.sessionPrefs.setRecentSearches(emptyList())
        container.sessionPrefs.setUserEmail("")
    }

    fun performLogin(email: String, password: String, onSuccess: (LoginDestination) -> Unit) {
        submit({ api.login(LoginRequestDto(email.trim(), password)) }) { res ->
            val access = res.accessToken
            val refresh = res.refreshToken
            val user = res.user
            if (access.isNullOrBlank() || refresh.isNullOrBlank() || user == null) {
                showToast("Respons server tidak lengkap. Coba lagi.", isError = true)
                return@submit
            }
            if (!user.emailVerified) {
                profile = UserProfile(name = user.fullName, email = user.email)
                performResendOtp()
                onSuccess(LoginDestination.VERIFY_EMAIL)
                return@submit
            }
            startSession(user, access, refresh)
            if (user.onboardingCompleted) {
                showToast("Berhasil masuk sebagai ${user.fullName}")
                onSuccess(LoginDestination.HOME)
            } else {
                onSuccess(LoginDestination.SETUP)
            }
        }
    }

    private fun startSession(user: UserDto, accessToken: String, refreshToken: String) {
        // Token disimpan lebih dulu karena layar berikutnya langsung memuat data akun ini.
        container.tokenVault.saveTokens(accessToken, refreshToken)
        isSetupPending = !user.onboardingCompleted
        scope.launch {
            resetUserState()
            sessionExpired = false
            db.clearUserData()
            container.sessionPrefs.setUserEmail(user.email)
            container.sessionPrefs.setOnboardingSeen(true)
            profile = UserProfile(name = user.fullName, email = user.email)
            hydrateFromBackend()
        }
    }

    fun performRegister(name: String, email: String, password: String, onSuccess: () -> Unit) {
        submit({ api.register(RegisterRequestDto(name, email, password)) }) { res ->
            profile = UserProfile(name = name, email = email)
            showToast(res.devOtp?.let { "Kode OTP (dev): $it" } ?: res.message)
            onSuccess()
        }
    }

    fun performVerifyOtp(code: String, onSuccess: (LoginDestination) -> Unit) {
        submit({ api.verifyOtp(VerifyOtpRequestDto(profile.email, code)) }) { res ->
            val access = res.accessToken
            val refresh = res.refreshToken
            if (access.isNullOrBlank() || refresh.isNullOrBlank()) {
                showToast("Respons server tidak lengkap. Coba lagi.", isError = true)
                return@submit
            }
            val user = res.user ?: UserDto(fullName = profile.name, email = profile.email)
            startSession(user, access, refresh)
            showToast("Email berhasil diverifikasi!")
            onSuccess(if (user.onboardingCompleted) LoginDestination.HOME else LoginDestination.SETUP)
        }
    }

    fun performResendOtp(onSent: () -> Unit = {}) {
        launchUser {
            when (val res = safeApiCall { api.resendOtp(ResendOtpRequestDto(profile.email)) }) {
                is ApiResult.Success -> {
                    showToast(res.data.devOtp?.let { "Kode baru (dev): $it" } ?: res.data.message)
                    onSent()
                }
                is ApiResult.Error -> report(res)
            }
        }
    }

    fun requestPasswordReset(email: String, onSent: () -> Unit) {
        submit({ api.forgotPassword(ForgotPasswordRequestDto(email)) }) { res ->
            showToast(res.devOtp?.let { "Kode reset (dev): $it" } ?: "Permintaan terkirim. Cek email kamu.")
            onSent()
        }
    }

    fun resetPassword(email: String, code: String, newPassword: String, onSuccess: () -> Unit) {
        submit({ api.resetPassword(ResetPasswordRequestDto(email, code, newPassword)) }) {
            showToast("Kata sandi baru tersimpan. Silakan masuk.")
            onSuccess()
        }
    }

    fun performLogout(onDone: () -> Unit) {
        if (isBusy) return
        isBusy = true
        scope.launch {
            withTimeoutOrNull(3_000) { safeApiCall { api.logout() } }
            resetUserState()
            clearLocalAccount()
            onDone()
            launchUser { refreshCatalog() }
        }
    }

    /** Dipanggil saat server menolak sesi; data akun dibersihkan sebelum kembali ke layar masuk. */
    fun endExpiredSession(onDone: () -> Unit) {
        scope.launch {
            resetUserState()
            clearLocalAccount()
            sessionExpired = false
            onDone()
        }
    }

    // ---------------------------------------------------------------------
    // Pengaturan awal, profil, budget
    // ---------------------------------------------------------------------

    private fun reminderDtos() = mealReminders.map { ReminderDto(it.id, it.title, it.subtitle, it.time, it.enabled) }

    fun completeOnboarding(onSuccess: () -> Unit) {
        val request = OnboardingRequestDto(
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
            longitude = activeLng,
            reminderSchedule = reminderDtos()
        )
        val remindersOn = remindersMasterEnabled
        submit({
            api.completeOnboarding(request)
            api.updatePreferences(UpdatePreferencesRequestDto(remindersMasterEnabled = remindersOn))
        }) { me ->
            isSetupPending = false
            storeProfile(me)
            onSuccess()
            hydrateFromBackend()
        }
    }

    fun saveProfileUpdate(name: String, email: String, phone: String, place: String, onSuccess: () -> Unit) {
        submit({ api.updateProfile(UpdateProfileRequestDto(name, email, phone, place)) }) { me ->
            storeProfile(me)
            showToast("Profil berhasil disimpan")
            onSuccess()
        }
    }

    fun savePreferencesUpdate(rest: Set<String>, allergy: Set<String>, spice: String, onSuccess: () -> Unit) {
        submit({ api.updatePreferences(UpdatePreferencesRequestDto(restrictions = rest.toList(), allergies = allergy.toList(), spiceLevel = spice)) }) { me ->
            storeProfile(me)
            showToast("Preferensi makan disimpan")
            onSuccess()
        }
    }

    fun saveBudgetConfig(settings: BudgetSettings, onSuccess: () -> Unit) {
        submit({
            api.updateBudgetConfig(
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
            api.getMe()
        }) { me ->
            storeProfile(me)
            showToast("Pengaturan budget diperbarui")
            onSuccess()
        }
    }

    // ---------------------------------------------------------------------
    // Lokasi
    // ---------------------------------------------------------------------

    private suspend fun locate(): Triple<GeoPoint, String, String>? {
        val point = container.locationHelper.getCurrentLocation() ?: return null
        val address = container.locationHelper.describe(point)
        return Triple(point, address?.first ?: "Lokasi GPS saat ini", address?.second ?: "%.4f, %.4f".format(java.util.Locale.US, point.lat, point.lng))
    }

    /** Mengisi lokasi dari GPS saat pengaturan awal; belum disimpan ke server. */
    fun useGpsForSetup(onSuccess: () -> Unit) {
        if (isBusy) return
        isBusy = true
        launchUser {
            val found = locate()
            isBusy = false
            if (found == null) {
                showToast("Lokasi belum terbaca. Nyalakan GPS atau isi alamat manual.", isError = true)
            } else {
                val (point, label, detail) = found
                activeLat = point.lat
                activeLng = point.lng
                profile = profile.copy(addressLabel = label, addressDetail = detail)
                onSuccess()
            }
        }
    }

    fun useManualAddress(label: String, detail: String, onSuccess: () -> Unit) {
        if (isBusy) return
        isBusy = true
        launchUser {
            val point = container.locationHelper.findAddress(detail)
            isBusy = false
            if (point != null) {
                activeLat = point.lat
                activeLng = point.lng
            } else {
                showToast("Titik alamat tidak ditemukan. Jarak warung memakai pusat Kampus USU.", isError = true)
            }
            profile = profile.copy(addressLabel = label, addressDetail = detail)
            onSuccess()
        }
    }

    fun useCurrentGpsLocation() {
        launchUser {
            showToast("Mencari lokasimu…")
            val found = locate()
            if (found == null) {
                showToast("Lokasi belum terbaca. Pastikan GPS aktif.", isError = true)
                return@launchUser
            }
            val (point, label, detail) = found
            val known = savedAddresses.firstOrNull { it.title == label }?.id?.ifBlank { null }
            saveLocation(UpdateLocationRequestDto(known, label, detail, latitude = point.lat, longitude = point.lng), "Lokasi GPS diperbarui")
        }
    }

    fun selectLocation(address: SavedAddress) {
        launchUser {
            saveLocation(
                UpdateLocationRequestDto(
                    id = address.id.ifBlank { null },
                    label = address.title,
                    addressDetail = address.subtitle,
                    latitude = address.latitude ?: activeLat,
                    longitude = address.longitude ?: activeLng
                ),
                "Lokasi diubah ke ${address.title}"
            )
        }
    }

    private suspend fun saveLocation(request: UpdateLocationRequestDto, successMessage: String) {
        when (val res = safeApiCall { api.updateLocation(request) }) {
            is ApiResult.Success -> {
                storeProfile(res.data)
                showToast(successMessage)
                refreshHome()
            }
            is ApiResult.Error -> report(res)
        }
    }

    // ---------------------------------------------------------------------
    // Favorit, ikuti, notifikasi
    // ---------------------------------------------------------------------

    fun toggleFavoriteMenu(menuId: String) {
        favoriteMenuIds = favoriteMenuIds.toggled(menuId)
        launchUser {
            when (val res = safeApiCall { api.toggleFavorite(ToggleFavoriteRequestDto("MENU", menuId)) }) {
                is ApiResult.Success -> favoriteMenuIds = favoriteMenuIds.with(menuId, res.data.isFavorite)
                is ApiResult.Error -> {
                    favoriteMenuIds = favoriteMenuIds.toggled(menuId)
                    report(res)
                }
            }
        }
    }

    fun toggleBookmarkRecipe(recipeId: String) {
        bookmarkedRecipeIds = bookmarkedRecipeIds.toggled(recipeId)
        launchUser {
            when (val res = safeApiCall { api.toggleFavorite(ToggleFavoriteRequestDto("RECIPE", recipeId)) }) {
                is ApiResult.Success -> bookmarkedRecipeIds = bookmarkedRecipeIds.with(recipeId, res.data.isFavorite)
                is ApiResult.Error -> {
                    bookmarkedRecipeIds = bookmarkedRecipeIds.toggled(recipeId)
                    report(res)
                }
            }
        }
    }

    fun toggleFollowCreator(creatorId: String) {
        followedCreatorIds = followedCreatorIds.toggled(creatorId)
        launchUser {
            when (val res = safeApiCall { api.toggleFollow(creatorId) }) {
                is ApiResult.Success -> {
                    followedCreatorIds = followedCreatorIds.with(creatorId, res.data.following)
                    if (creatorProfile?.id == creatorId) refreshCreator(creatorId)
                }
                is ApiResult.Error -> {
                    followedCreatorIds = followedCreatorIds.toggled(creatorId)
                    report(res)
                }
            }
        }
    }

    private fun Set<String>.toggled(id: String) = if (id in this) this - id else this + id
    private fun Set<String>.with(id: String, present: Boolean) = if (present) this + id else this - id

    fun markAllNotificationsRead() {
        submit({ api.markAllNotificationsRead() }) {
            notifications.replaceWith(notifications.map { it.copy(isUnread = false) })
            showToast("Semua notifikasi ditandai dibaca")
        }
    }

    // ---------------------------------------------------------------------
    // Pengeluaran
    // ---------------------------------------------------------------------

    private suspend fun loadQueuedExpenses() {
        queuedExpenses = db.getPendingExpenses(profile.id).mapNotNull { decode<CreateExpenseRequestDto>(it.json) }
        rebuildExpenses()
    }

    private suspend fun refreshExpenses() {
        (safeApiCall { api.getExpenses() } as? ApiResult.Success)?.let { storeServerExpenses(it.data.expenses) }
    }

    private suspend fun storeServerExpenses(items: List<ExpenseDto>) {
        serverExpenses = items
        rebuildExpenses()
        db.putCache(CACHE_EXPENSES, json.encodeToString(items))
    }

    private fun rebuildExpenses() {
        val queued = queuedExpenses.map { it.toLocalDto() }
        val queuedIds = queued.map { it.id }.toSet()
        pendingExpenseCount = queued.size
        historyExpenses = (queued + serverExpenses.filter { it.id !in queuedIds })
            .sortedByDescending { it.spentDate }
            .map { it.toDomain(budgetSettings) }
    }

    /** Gizi catatan offline diambil dari menu yang namanya sama; kalau tidak ada, dibiarkan 0. */
    private fun CreateExpenseRequestDto.toLocalDto(): ExpenseDto {
        val menu = menus.find { it.title.equals(title, ignoreCase = true) }
        return ExpenseDto(
            id = id.orEmpty(),
            title = title,
            amount = amount,
            mealSlot = mealSlot,
            mode = mode,
            timeLabel = "Menunggu dikirim",
            calories = menu?.calories ?: 0,
            proteinG = menu?.proteinG ?: 0,
            carbsG = menu?.carbsG ?: 0,
            fatG = menu?.fatG ?: 0,
            note = note,
            drawableKey = drawableKey,
            spentDate = spentDate.orEmpty(),
            isPending = true
        )
    }

    fun addExpense(title: String, amount: Int, slot: MealSlotType, mode: EatingMode, note: String) {
        val request = CreateExpenseRequestDto(
            title = title,
            amount = amount,
            mealSlot = slot.toApi(),
            mode = mode.toApi(),
            note = note,
            drawableKey = drawableKeyForMeal(title, slot),
            id = UUID.randomUUID().toString(),
            spentDate = PangoraDates.today()
        )
        queuedExpenses = listOf(request) + queuedExpenses
        rebuildExpenses()
        launchUser {
            // Disimpan di perangkat lebih dulu, jadi tidak hilang kalau koneksi putus atau aplikasi ditutup.
            queueExpense(request)
            syncPendingExpenses()
            if (queuedExpenses.any { it.id == request.id }) {
                showToast("Tersimpan di perangkat. Dikirim otomatis saat server terhubung.")
            }
        }
    }

    private suspend fun queueExpense(request: CreateExpenseRequestDto) {
        db.savePendingExpense(PendingExpenseEntity(request.id.orEmpty(), profile.id, json.encodeToString(request)))
    }

    fun retryPendingExpenses() {
        launchUser { syncPendingExpenses() }
    }

    private suspend fun syncPendingExpenses() = syncLock.withLock {
        var sent = 0
        for (request in queuedExpenses.reversed()) {
            when (val res = safeApiCall { api.createExpense(request) }) {
                is ApiResult.Success -> {
                    db.deletePendingExpense(request.id.orEmpty())
                    queuedExpenses = queuedExpenses.filter { it.id != request.id }
                    storeServerExpenses(listOf(res.data.expense) + serverExpenses.filter { it.id != request.id })
                    sent++
                }
                is ApiResult.Error -> {
                    val rejected = res.code == 400 || res.code == 409
                    if (!rejected) break
                    db.deletePendingExpense(request.id.orEmpty())
                    queuedExpenses = queuedExpenses.filter { it.id != request.id }
                    rebuildExpenses()
                    showToast("Catatan \"${request.title}\" ditolak server: ${res.message}", isError = true)
                }
            }
        }
        if (sent > 0) refreshStats()
    }

    private suspend fun refreshStats() {
        refreshProfile()
        loadAchievementsNow()
    }

    fun updateExpense(id: String, title: String, amount: Int, slot: MealSlotType, mode: EatingMode, note: String, onSuccess: () -> Unit) {
        val queued = queuedExpenses.find { it.id == id }
        if (queued != null) {
            val updated = queued.copy(
                title = title,
                amount = amount,
                mealSlot = slot.toApi(),
                mode = mode.toApi(),
                note = note,
                drawableKey = drawableKeyForMeal(title, slot)
            )
            queuedExpenses = queuedExpenses.map { if (it.id == id) updated else it }
            rebuildExpenses()
            launchUser { queueExpense(updated) }
            onSuccess()
            return
        }
        submit({ api.updateExpense(id, UpdateExpenseRequestDto(title, amount, slot.toApi(), mode.toApi(), note)) }) { res ->
            storeServerExpenses(serverExpenses.map { if (it.id == id) res.expense else it })
            showToast("Catatan diperbarui")
            onSuccess()
            refreshStats()
        }
    }

    fun deleteExpense(id: String, onSuccess: () -> Unit) {
        if (queuedExpenses.any { it.id == id }) {
            queuedExpenses = queuedExpenses.filter { it.id != id }
            rebuildExpenses()
            launchUser { db.deletePendingExpense(id) }
            showToast("Catatan pengeluaran dihapus")
            onSuccess()
            return
        }
        submit({ api.deleteExpense(id) }) {
            storeServerExpenses(serverExpenses.filter { it.id != id })
            showToast("Catatan pengeluaran dihapus")
            onSuccess()
            refreshStats()
        }
    }

    // ---------------------------------------------------------------------
    // Rencana makan
    // ---------------------------------------------------------------------

    /** Tujuh hari Senin–Minggu; hari tanpa rencana tetap muncul dengan slot kosong. */
    fun planWeek(weekOffset: Int): List<MealPlanDay> {
        val byDate = mealPlanDays.associateBy { it.date }
        return PangoraDates.weekOf(PangoraDates.addDays(PangoraDates.today(), weekOffset * 7)).map { date ->
            val planned = byDate[date]
            MealPlanDay(
                id = date,
                dayShort = PangoraDates.dayShort(date),
                dateNumber = PangoraDates.dayNumber(date),
                fullDateLabel = PangoraDates.fullLabel(date),
                breakfast = planned?.breakfast,
                lunch = planned?.lunch,
                dinner = planned?.dinner,
                date = date
            )
        }
    }

    fun assignMeal(date: String, slot: MealSlotType, menu: MenuItem) {
        submit({ api.assignMealSlot(AssignMealSlotRequestDto(date, slot.toApi(), menu.id)) }) { res ->
            storePlan(res.mealPlan)
            showToast("${menu.title} ditambahkan ke ${slot.label.lowercase()}")
        }
    }

    fun copyThisWeekToNext(onSuccess: () -> Unit) {
        val requests = planWeek(0).flatMap { day ->
            val target = PangoraDates.addDays(day.date, 7)
            listOf(MealSlotType.BREAKFAST to day.breakfast, MealSlotType.LUNCH to day.lunch, MealSlotType.DINNER to day.dinner)
                .mapNotNull { (slot, meal) -> meal?.takeIf { it.menuId.isNotBlank() }?.let { AssignMealSlotRequestDto(target, slot.toApi(), it.menuId) } }
        }
        if (requests.isEmpty()) {
            showToast("Minggu ini belum punya rencana untuk disalin.", isError = true)
            return
        }
        submit({
            var last: MealPlanResponseDto? = null
            requests.forEach { last = api.assignMealSlot(it) }
            last
        }) { res ->
            storePlan(res?.mealPlan)
            showToast("Rencana minggu ini disalin ke minggu depan")
            onSuccess()
        }
    }

    private fun autoPlanRequest(daysCount: Int, usePantry: Boolean, preview: Boolean) = GenerateMealPlanRequestDto(
        daysCount = daysCount,
        usePantry = usePantry,
        pantryItems = if (usePantry) scannedIngredients.map { it.name } else emptyList(),
        preview = preview
    )

    fun previewAutoPlan(daysCount: Int, usePantry: Boolean, onResult: (MealPlanPreview?) -> Unit) {
        launchUser {
            when (val res = safeApiCall { api.generateMealPlan(autoPlanRequest(daysCount, usePantry, preview = true)) }) {
                is ApiResult.Success -> onResult(
                    res.data.mealPlan?.let { plan ->
                        MealPlanPreview(plan.days.map { it.toDomain() }, plan.shoppingItems.map { it.toDomain() }, plan.dailyBudgetIdr)
                    }
                )
                is ApiResult.Error -> {
                    report(res)
                    onResult(null)
                }
            }
        }
    }

    fun applyAutoPlan(daysCount: Int, usePantry: Boolean, onSuccess: () -> Unit) {
        submit({ api.generateMealPlan(autoPlanRequest(daysCount, usePantry, preview = false)) }) { res ->
            storePlan(res.mealPlan)
            showToast("Rencana $daysCount hari mulai besok sudah diterapkan")
            onSuccess()
        }
    }

    fun toggleShoppingItem(id: String) {
        val idx = shoppingItems.indexOfFirst { it.id == id }
        if (idx < 0) return
        val next = !shoppingItems[idx].isChecked
        shoppingItems[idx] = shoppingItems[idx].copy(isChecked = next)
        launchUser {
            val res = safeApiCall { api.toggleShoppingItem(id, ToggleShoppingRequestDto(next)) }
            if (res is ApiResult.Error) {
                val current = shoppingItems.indexOfFirst { it.id == id }
                if (current >= 0) shoppingItems[current] = shoppingItems[current].copy(isChecked = !next)
                report(res)
            }
        }
    }

    fun shareShoppingList() {
        val total = shoppingItems.sumOf { it.estimatedPrice }
        val text = buildString {
            appendLine("Daftar Belanja Pangora (Estimasi ${formatRupiah(total)}):")
            shoppingItems.groupBy { it.category }.forEach { (cat, items) ->
                appendLine("\n[$cat]")
                items.forEach {
                    val mark = if (it.isChecked) "[x]" else "[ ]"
                    appendLine("$mark ${it.name} (${it.qty}) - ${formatRupiah(it.estimatedPrice)}")
                }
            }
        }
        shareText("Daftar Belanja Pangora", text)
    }

    fun shareRecipe(recipe: RecipeItem) {
        val text = buildString {
            appendLine("${recipe.title} — resep ${recipe.author.name} di Pangora")
            appendLine("${formatRupiah(recipe.costPerPortion)}/porsi · ${recipe.durationMinutes} menit")
            appendLine("\nBahan:")
            recipe.ingredients.forEach { appendLine("- ${it.name} (${it.amount})") }
            appendLine("\nLangkah:")
            recipe.steps.forEach { appendLine("${it.number}. ${it.instruction}") }
        }
        shareText(recipe.title, text)
    }

    private fun shareText(subject: String, text: String) {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, text)
        }
        runCatching {
            context.startActivity(Intent.createChooser(sendIntent, "Bagikan").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }.onFailure { showToast("Tidak ada aplikasi untuk membagikan.", isError = true) }
    }

    fun openWarungInMaps(warung: WarungItem) {
        val uri = Uri.parse("geo:0,0?q=${Uri.encode("${warung.name}, ${warung.address}")}")
        runCatching {
            context.startActivity(Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }.onFailure { showToast("Aplikasi peta tidak ditemukan di HP ini.", isError = true) }
    }

    // ---------------------------------------------------------------------
    // Pengingat
    // ---------------------------------------------------------------------

    fun setRemindersEnabled(enabled: Boolean) {
        val before = remindersMasterEnabled
        remindersMasterEnabled = enabled
        MealReminderScheduler.syncReminders(context, enabled, mealReminders)
        saveReminders { remindersMasterEnabled = before }
    }

    fun toggleReminder(id: String) {
        fun flip() {
            val idx = mealReminders.indexOfFirst { it.id == id }
            if (idx >= 0) mealReminders[idx] = mealReminders[idx].copy(enabled = !mealReminders[idx].enabled)
        }
        flip()
        MealReminderScheduler.syncReminders(context, remindersMasterEnabled, mealReminders)
        saveReminders { flip() }
    }

    private fun saveReminders(revert: () -> Unit) {
        // Saat pengaturan awal, pilihan ini dikirim bersama langkah lainnya di akhir.
        if (!hasValidSession() || isSetupPending) return
        launchUser {
            val res = safeApiCall {
                api.updatePreferences(
                    UpdatePreferencesRequestDto(remindersMasterEnabled = remindersMasterEnabled, reminderSchedule = reminderDtos())
                )
            }
            when (res) {
                is ApiResult.Success -> db.putCache(CACHE_PROFILE, json.encodeToString(res.data))
                is ApiResult.Error -> {
                    revert()
                    MealReminderScheduler.syncReminders(context, remindersMasterEnabled, mealReminders)
                    report(res)
                }
            }
        }
    }

    // ---------------------------------------------------------------------
    // Pencarian
    // ---------------------------------------------------------------------

    fun rememberSearch(term: String) {
        val clean = term.trim()
        if (clean.isBlank()) return
        updateRecentSearches((listOf(clean) + recentSearches.filterNot { it.equals(clean, ignoreCase = true) }).take(6))
    }

    fun updateRecentSearches(terms: List<String>) {
        recentSearches = terms
        launchUser { container.sessionPrefs.setRecentSearches(terms) }
    }

    // ---------------------------------------------------------------------
    // Scan bahan
    // ---------------------------------------------------------------------

    /** Mengirim foto untuk dikenali; [onDone] menerima true kalau ada bahan yang terbaca. */
    fun uploadScanPhoto(jpegBytes: ByteArray, onDone: (Boolean) -> Unit) {
        launchUser {
            val part = MultipartBody.Part.createFormData("image", "scan.jpg", jpegBytes.toRequestBody("image/jpeg".toMediaType()))
            when (val res = safeApiCall { api.detectIngredients(part) }) {
                is ApiResult.Success -> {
                    val found = res.data.ingredients.map { it.toDomain() }
                    if (found.isNotEmpty()) scannedIngredients.replaceWith(found)
                    onDone(found.isNotEmpty())
                }
                is ApiResult.Error -> {
                    report(res)
                    onDone(false)
                }
            }
        }
    }

    fun addManualIngredient(name: String, amount: String) {
        if (scannedIngredients.any { it.name.equals(name, ignoreCase = true) }) {
            showToast("$name sudah ada di daftar")
            return
        }
        scannedIngredients.add(
            IngredientItem(
                id = "ing_m_${UUID.randomUUID()}",
                name = name,
                amount = amount,
                estimatedPrice = 0,
                confidencePercent = 100,
                isManual = true
            )
        )
    }

    fun removeIngredient(id: String) {
        scannedIngredients.removeAll { it.id == id }
    }

    fun loadMatchedRecipes() {
        matchedRecipes = null
        launchUser {
            when (val res = safeApiCall { api.matchRecipes(MatchRecipesRequestDto(scannedIngredients.map { it.name })) }) {
                is ApiResult.Success -> matchedRecipes = res.data.recipes.filter { it.matchedIngredientsCount > 0 }.mapNotNull { match ->
                    recipeById(match.id)?.copy(
                        matchedIngredientsCount = match.matchedIngredientsCount,
                        totalIngredientsCount = match.totalIngredientsCount
                    )
                }
                is ApiResult.Error -> {
                    report(res)
                    matchedRecipes = emptyList()
                }
            }
        }
    }

    // ---------------------------------------------------------------------
    // Resep, komentar, recook, ulasan
    // ---------------------------------------------------------------------

    fun recipeById(id: String?): RecipeItem? =
        openedRecipes[id] ?: recipes.find { it.id == id } ?: creatorRecipes.find { it.id == id }

    /** Mengambil versi terbaru sebuah resep; [onMissing] dipanggil kalau resepnya tidak ada lagi. */
    fun openRecipe(id: String, onMissing: () -> Unit) {
        launchUser {
            when (val res = safeApiCall { api.getRecipe(id) }) {
                is ApiResult.Success -> openedRecipes[id] = res.data.recipe.toDomain()
                is ApiResult.Error -> if (recipeById(id) == null) {
                    report(res)
                    onMissing()
                }
            }
        }
    }

    fun loadComments(recipeId: String) {
        comments = null
        launchUser { refreshComments(recipeId) }
    }

    private suspend fun refreshComments(recipeId: String) {
        when (val res = safeApiCall { api.getComments(recipeId) }) {
            is ApiResult.Success -> comments = res.data.comments.map { it.toDomain() }
            is ApiResult.Error -> {
                report(res)
                if (comments == null) comments = emptyList()
            }
        }
    }

    fun addComment(recipeId: String, text: String, parentId: String?, onSuccess: () -> Unit) {
        submit({ api.postComment(CreateCommentRequestDto(recipeId, text, parentId)) }) {
            onSuccess()
            refreshComments(recipeId)
            openedRecipes[recipeId]?.let { openedRecipes[recipeId] = it.copy(commentCount = it.commentCount + 1) }
        }
    }

    private fun List<CommentItem>.toggleLike(id: String): List<CommentItem> = map { c ->
        if (c.id == id) c.copy(isLiked = !c.isLiked, likes = (c.likes + if (c.isLiked) -1 else 1).coerceAtLeast(0))
        else c.copy(replies = c.replies.toggleLike(id))
    }

    fun toggleCommentLike(id: String) {
        comments = comments?.toggleLike(id)
        launchUser {
            val res = safeApiCall { api.toggleCommentLike(id) }
            if (res is ApiResult.Error) {
                comments = comments?.toggleLike(id)
                report(res)
            }
        }
    }

    fun reportComment(comment: CommentItem, reason: String, onSuccess: () -> Unit) {
        submit({ api.submitReport(ReportRequestDto("COMMENT", comment.id, comment.text.take(120), reason)) }) { onSuccess() }
    }

    fun uploadPhoto(bytes: ByteArray?, onUploaded: (String) -> Unit) {
        if (bytes == null) {
            showToast("Foto tidak bisa dibaca. Pilih foto lain.", isError = true)
            return
        }
        val part = MultipartBody.Part.createFormData("file", "foto.jpg", bytes.toRequestBody("image/jpeg".toMediaType()))
        submit({ api.uploadImage(part) }) { onUploaded(it.url) }
    }

    fun submitRecook(recipeId: String, caption: String, rating: Int, photoUrl: String, onSuccess: () -> Unit) {
        submit({ api.submitRecook(recipeId, RecookRequestDto(caption, rating, photoUrl)) }) {
            openedRecipes[recipeId]?.let { openedRecipes[recipeId] = it.copy(recookCount = it.recookCount + 1) }
            showToast("Recook berhasil dikirim! Terima kasih")
            onSuccess()
        }
    }

    fun loadReviews(menuId: String) {
        reviews = null
        launchUser { refreshReviews(menuId) }
    }

    private suspend fun refreshReviews(menuId: String) {
        when (val res = safeApiCall { api.getMenuReviews(menuId) }) {
            is ApiResult.Success -> reviews = res.data.reviews.map { it.toDomain() }
            is ApiResult.Error -> {
                report(res)
                if (reviews == null) reviews = emptyList()
            }
        }
    }

    fun submitMenuReview(menuId: String, rating: Int, comment: String, tags: List<String>, photoUrl: String?, onSuccess: () -> Unit) {
        submit({ api.submitMenuReview(menuId, CreateReviewRequestDto(rating, comment, tags, photoUrl)) }) {
            showToast("Terima kasih! Ulasanmu berhasil dikirim")
            onSuccess()
            refreshReviews(menuId)
            refreshHome()
        }
    }

    fun submitSupportTicket(subject: String, message: String, onSuccess: () -> Unit) {
        submit({ api.submitSupportTicket(SupportTicketRequestDto(subject, message)) }) {
            showToast("Pesanmu terkirim ke tim Pangora")
            onSuccess()
        }
    }

    // ---------------------------------------------------------------------
    // Kreator
    // ---------------------------------------------------------------------

    fun loadCreator(id: String) {
        if (creatorProfile?.id != id) creatorProfile = null
        launchUser { refreshCreator(id) }
    }

    private suspend fun refreshCreator(id: String) {
        when (val res = safeApiCall { api.getCreator(id) }) {
            is ApiResult.Success -> creatorProfile = res.data.creator.toDomain()
            is ApiResult.Error -> {
                report(res)
                if (creatorProfile == null) creatorProfile = (recipes + creatorRecipes).firstOrNull { it.author.id == id }?.author
            }
        }
    }

    fun sendMessage(recipientId: String, text: String, onSuccess: () -> Unit) {
        submit({ api.sendMessage(SendMessageRequestDto(recipientId, text)) }) {
            showToast("Pesan terkirim")
            onSuccess()
        }
    }

    fun activateCreatorRole(onSuccess: () -> Unit) {
        submit({
            api.activateCreator()
            api.getMe()
        }) { me ->
            storeProfile(me)
            onSuccess()
        }
    }

    fun loadCreatorDashboard() {
        launchUser {
            when (val res = safeApiCall { api.getCreatorDashboard() }) {
                is ApiResult.Success -> {
                    creatorStats = res.data.kpis.toDomain()
                    creatorRecipes = res.data.recipes.map { it.toDomain() }
                    creatorActivities = res.data.activities.map { it.toDomain() }
                }
                is ApiResult.Error -> report(res)
            }
        }
    }

    private suspend fun loadRecipeDraft() {
        val saved = db.getRecipeDraft(profile.id) ?: return
        recipeDraft = RecipeDraft(
            title = saved.title,
            story = saved.story,
            category = saved.category,
            difficulty = saved.difficulty,
            durationMinutes = saved.durationMinutes,
            portions = saved.portions,
            ingredients = decode<List<DraftIngredient>>(saved.ingredientsJson).orEmpty().ifEmpty { listOf(DraftIngredient()) },
            steps = decode<List<DraftStep>>(saved.stepsJson).orEmpty().ifEmpty { listOf(DraftStep()) },
            photoUrl = saved.photoUrl,
            remoteId = saved.remoteId
        )
    }

    fun updateRecipeDraft(draft: RecipeDraft) {
        recipeDraft = draft
        launchUser { persistDraft() }
    }

    private suspend fun persistDraft() {
        val d = recipeDraft
        db.saveRecipeDraft(
            RecipeDraftEntity(
                id = profile.id,
                remoteId = d.remoteId,
                title = d.title,
                story = d.story,
                category = d.category,
                difficulty = d.difficulty,
                durationMinutes = d.durationMinutes,
                portions = d.portions,
                costPerPortion = d.costPerPortion,
                ingredientsJson = json.encodeToString(d.ingredients),
                stepsJson = json.encodeToString(d.steps),
                photoUrl = d.photoUrl
            )
        )
    }

    fun publishRecipe(isPublic: Boolean, onSuccess: () -> Unit) {
        val d = recipeDraft
        val request = CreateRecipeRequestDto(
            title = d.title.trim(),
            shortStory = d.story.trim(),
            category = d.category,
            difficulty = d.difficulty,
            servings = d.portions,
            cookTimeMinutes = d.durationMinutes,
            estimatedCostPerServing = d.costPerPortion,
            isPublic = isPublic,
            ingredients = d.filledIngredients.map { CreateRecipeIngredientDto(it.name.trim(), it.amount.trim().ifBlank { "secukupnya" }, it.price) },
            steps = d.filledSteps.map { CreateRecipeStepDto(it.instruction.trim(), durationSeconds = it.minutes * 60) },
            coverPhotoUrl = d.photoUrl,
            drawableKey = drawableKeyForTitle(d.title)
        )
        submit({
            val existing = recipeDraft.remoteId
            val id = if (existing == null) api.createRecipeDraft(request).recipe.id else api.updateRecipeDraft(existing, request).recipe.id
            // ID disimpan dulu, jadi percobaan ulang setelah gagal kirim tidak membuat resep ganda.
            recipeDraft = recipeDraft.copy(remoteId = id)
            persistDraft()
            if (isPublic) api.submitRecipeForReview(id)
        }) {
            db.clearRecipeDraft(profile.id)
            recipeDraft = RecipeDraft()
            showToast(if (isPublic) "Resep dikirim ke antrean tinjauan moderator" else "Resep privat tersimpan di dasbormu")
            onSuccess()
            refreshNotifications()
        }
    }

    companion object {
        private const val DEFAULT_LAT = 3.5621
        private const val DEFAULT_LNG = 98.6565
        private const val CACHE_PROFILE = "profile"
        private const val CACHE_EXPENSES = "expenses"
        private const val CACHE_PLAN = "plan"
        private const val CACHE_FAVORITES = "favorites"
        private const val CACHE_HOME = "home"
        private const val CACHE_FEED = "feed"

        /** Waktu makan yang paling dekat dengan jam sekarang. */
        fun currentMealSlot(): MealSlotType =
            when (java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)) {
                in 4..9 -> MealSlotType.BREAKFAST
                in 10..14 -> MealSlotType.LUNCH
                in 15..16 -> MealSlotType.SNACK
                else -> MealSlotType.DINNER
            }
    }
}

@Composable
fun rememberPangoraAppState(): PangoraAppState {
    val context = LocalContext.current.applicationContext
    val scope = rememberCoroutineScope()
    val container = (context as PangoraApplication).container
    return remember(container) { PangoraAppState(context, container, scope) }
}
