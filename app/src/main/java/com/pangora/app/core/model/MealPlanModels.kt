package com.pangora.app.core.model

import androidx.annotation.DrawableRes

data class MealPlanDay(
    val id: String,
    val dayShort: String,
    val dateNumber: String,
    val fullDateLabel: String,
    val breakfast: PlannedMeal? = null,
    val lunch: PlannedMeal? = null,
    val dinner: PlannedMeal? = null,
    /** yyyy-MM-dd */
    val date: String = ""
) {
    val meals: List<PlannedMeal> get() = listOfNotNull(breakfast, lunch, dinner)
    val totalCost: Int get() = (breakfast?.price ?: 0) + (lunch?.price ?: 0) + (dinner?.price ?: 0)
    val hasAnyMeal: Boolean get() = breakfast != null || lunch != null || dinner != null
}

data class PlannedMeal(
    val menuId: String,
    val title: String,
    val price: Int,
    val calories: Int,
    val isDone: Boolean = false,
    @DrawableRes val imageRes: Int
)

data class ShoppingItem(
    val id: String,
    val name: String,
    val qty: String,
    val estimatedPrice: Int,
    val category: String,
    val isChecked: Boolean = false
)

data class MealPlanPreview(
    val days: List<MealPlanDay>,
    val shoppingItems: List<ShoppingItem>,
    val dailyBudget: Int
) {
    val totalCost: Int get() = days.sumOf { it.totalCost }
}
