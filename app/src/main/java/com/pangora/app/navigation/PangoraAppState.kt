package com.pangora.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.pangora.app.R
import com.pangora.app.core.data.PangoraMockData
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
import com.pangora.app.core.model.ShoppingItem
import com.pangora.app.core.model.UserProfile
import com.pangora.app.core.model.UserRole

@Stable
class PangoraAppState {
    var profile by mutableStateOf(UserProfile())
    var budgetSettings by mutableStateOf(BudgetSettings())
    var tourStep by mutableStateOf<Int?>(null)
    var toastMessage by mutableStateOf<String?>(null)
    var remindersMasterEnabled by mutableStateOf(true)

    // Lists
    val menus = PangoraMockData.menus
    val warungs = PangoraMockData.warungs
    val recipes = PangoraMockData.recipes
    val creators = PangoraMockData.creators
    val creatorRecipes = PangoraMockData.creatorRecipes
    val creatorActivities = PangoraMockData.creatorActivities
    val collectionFolders = PangoraMockData.collectionFolders
    val reviews = PangoraMockData.reviews
    val savedAddresses = PangoraMockData.savedAddresses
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

    // Draft recipe being authored by Creator
    var draftRecipeTitle by mutableStateOf("Tumis Bayam Tempe + Telur Dadar")
    var draftRecipeDuration by mutableIntStateOf(20)
    var draftRecipeCostPerPortion by mutableIntStateOf(6_500)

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

    fun showToast(message: String) {
        toastMessage = message
    }

    fun toggleFavoriteMenu(menuId: String) {
        favoriteMenuIds = if (menuId in favoriteMenuIds) favoriteMenuIds - menuId else favoriteMenuIds + menuId
    }

    fun toggleBookmarkRecipe(recipeId: String) {
        bookmarkedRecipeIds = if (recipeId in bookmarkedRecipeIds) bookmarkedRecipeIds - recipeId else bookmarkedRecipeIds + recipeId
    }

    fun toggleFollowCreator(creatorId: String) {
        followedCreatorIds = if (creatorId in followedCreatorIds) followedCreatorIds - creatorId else followedCreatorIds + creatorId
    }

    fun markAllNotificationsRead() {
        notifications.indices.forEach { idx ->
            notifications[idx] = notifications[idx].copy(isUnread = false)
        }
    }

    fun addExpense(title: String, amount: Int, slot: MealSlotType, mode: EatingMode, note: String) {
        val newItem = ExpenseItem(
            id = "e_${System.currentTimeMillis()}",
            title = title,
            amount = amount,
            mealSlot = slot,
            mode = mode,
            dateLabel = "Hari ini · 14 Nov",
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
    }

    fun deleteExpense(expenseId: String) {
        expenses.removeAll { it.id == expenseId }
        historyExpenses.removeAll { it.id == expenseId }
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

    fun toggleShoppingItem(id: String) {
        val idx = shoppingItems.indexOfFirst { it.id == id }
        if (idx >= 0) {
            val item = shoppingItems[idx]
            shoppingItems[idx] = item.copy(isChecked = !item.isChecked)
        }
    }

    fun toggleReminder(id: String) {
        val idx = mealReminders.indexOfFirst { it.id == id }
        if (idx >= 0) {
            val r = mealReminders[idx]
            mealReminders[idx] = r.copy(enabled = !r.enabled)
        }
    }

    fun addComment(text: String) {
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
    }

    fun toggleCommentLike(id: String) {
        val idx = comments.indexOfFirst { it.id == id }
        if (idx >= 0) {
            val cm = comments[idx]
            comments[idx] = cm.copy(isLiked = !cm.isLiked, likes = if (cm.isLiked) cm.likes - 1 else cm.likes + 1)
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
    }
}

@Composable
fun rememberPangoraAppState(): PangoraAppState = remember { PangoraAppState() }
