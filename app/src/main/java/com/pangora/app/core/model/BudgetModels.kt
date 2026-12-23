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
    @DrawableRes val imageRes: Int,
    /** Tanggal pengeluaran, yyyy-MM-dd. */
    val date: String = "",
    /** Tersimpan di perangkat dan belum terkirim ke server. */
    val isPending: Boolean = false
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
    fun allocationFor(slot: MealSlotType): Int = dailyBudget * when (slot) {
        MealSlotType.BREAKFAST -> breakfastPercent
        MealSlotType.LUNCH -> lunchPercent
        MealSlotType.DINNER -> dinnerPercent
        MealSlotType.SNACK -> 0
    } / 100

    /** Null kalau nominal bisa disimpan, selain itu alasan penolakannya. */
    val validationError: String?
        get() = when {
            dailyBudget < 5_000 -> if (isMonthly) "Minimal Rp150.000 per bulan." else "Minimal Rp5.000 per hari."
            dailyBudget > 1_000_000 || monthlyBudget > 30_000_000 -> if (isMonthly) "Maksimal Rp30.000.000 per bulan." else "Maksimal Rp1.000.000 per hari."
            else -> null
        }
    val dinnerAmount: Int get() = (if (isMonthly) monthlyBudget else dailyBudget) * dinnerPercent / 100
}
