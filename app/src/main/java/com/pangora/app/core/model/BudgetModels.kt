package com.pangora.app.core.model

import androidx.annotation.DrawableRes

data class ExpenseItem(
    val id: String,
    val title: String,
    val amount: Int,
    val mealSlot: MealSlotType,
    val mode: EatingMode,
    val dateLabel: String,
    val timeLabel: String,
    val calories: Int,
    val proteinG: Int,
    val carbsG: Int,
    val fatG: Int,
    val budgetAllocation: Int,
    val note: String = "",
    @DrawableRes val imageRes: Int
)

data class BudgetSettings(
    val isMonthly: Boolean = false,
    val dailyBudget: Int = 25_000,
    val monthlyBudget: Int = 750_000,
    val breakfastPercent: Int = 30,
    val lunchPercent: Int = 40,
    val dinnerPercent: Int = 30,
    val endOfMonthMode: Boolean = true
) {
    val breakfastAmount: Int get() = (if (isMonthly) monthlyBudget else dailyBudget) * breakfastPercent / 100
    val lunchAmount: Int get() = (if (isMonthly) monthlyBudget else dailyBudget) * lunchPercent / 100
    val dinnerAmount: Int get() = (if (isMonthly) monthlyBudget else dailyBudget) * dinnerPercent / 100
}
