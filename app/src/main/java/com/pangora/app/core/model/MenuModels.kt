package com.pangora.app.core.model

import androidx.annotation.DrawableRes

data class MenuItem(
    val id: String,
    val title: String,
    val price: Int,
    val cookCost: Int,
    val calories: Int,
    val proteinG: Int,
    val carbsG: Int,
    val fatG: Int,
    val fiberG: Int = 6,
    val rating: Double,
    val reviewCount: Int,
    val distanceMeters: Int,
    val prepMinutes: Int,
    val category: String,
    val warungId: String,
    val warungName: String,
    val openUntil: String,
    val badgeLabel: String,
    val isHemat: Boolean = false,
    val isCookable: Boolean = true,
    @DrawableRes val imageRes: Int,
    val tags: List<String> = emptyList(),
    val ingredients: List<IngredientItem> = emptyList(),
    val steps: List<CookingStep> = emptyList(),
    val linkedRecipeId: String? = null
)

data class WarungItem(
    val id: String,
    val name: String,
    val rating: Double,
    val reviewCount: Int,
    val distanceMeters: Int,
    val walkMinutes: Int,
    val motorMinutes: Int,
    val address: String,
    val description: String,
    val priceRange: String,
    val lowestPrice: Int,
    val categories: String,
    val openStatus: String,
    val isOpen: Boolean,
    val hours: List<Pair<String, String>>,
    @DrawableRes val imageRes: Int,
    val mapXFraction: Float,
    val mapYFraction: Float,
    val menuIds: List<String> = emptyList()
)

data class ReviewItem(
    val id: String,
    val userName: String,
    val initials: String,
    val rating: Int,
    val dateLabel: String,
    val comment: String,
    val tags: List<String> = emptyList()
)

data class CategoryItem(
    val id: String,
    val title: String,
    @DrawableRes val imageRes: Int
)
