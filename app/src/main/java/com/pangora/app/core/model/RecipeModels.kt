package com.pangora.app.core.model

import androidx.annotation.DrawableRes

data class IngredientItem(
    val id: String,
    val name: String,
    val amount: String,
    val estimatedPrice: Int,
    val group: String = "Bahan utama",
    val confidencePercent: Int = 95,
    val isManual: Boolean = false,
    val isOwned: Boolean = false
)

data class CookingStep(
    val number: Int,
    val instruction: String,
    val prepSummary: String,
    val timerLabel: String,
    val durationSeconds: Int
)

data class CreatorItem(
    val id: String,
    val name: String,
    val handle: String,
    val initials: String,
    val bio: String,
    val joinedYear: String,
    val recipeCount: Int,
    val followerCountLabel: String,
    val recookCount: Int,
    val isFollowed: Boolean = false
)

data class RecipeItem(
    val id: String,
    val title: String,
    val description: String,
    val author: CreatorItem,
    val timeAgo: String,
    val durationMinutes: Int,
    val costPerPortion: Int,
    val savingsVsBuy: Int,
    val difficulty: String,
    val portions: Int,
    val rating: Double,
    val reviewCount: Int,
    val recookCount: Int,
    val commentCount: Int,
    val matchedIngredientsCount: Int = 3,
    val totalIngredientsCount: Int = 3,
    val calories: Int,
    val proteinG: Int,
    val carbsG: Int,
    val fatG: Int,
    val isBookmarked: Boolean = false,
    val status: String = "Terbit",
    val viewsLabel: String = "1,2rb",
    val savesCount: Int = 86,
    @DrawableRes val imageRes: Int,
    val ingredients: List<IngredientItem> = emptyList(),
    val steps: List<CookingStep> = emptyList()
)

data class CommentItem(
    val id: String,
    val authorName: String,
    val handle: String,
    val initials: String,
    val timeAgo: String,
    val text: String,
    val likes: Int,
    val isLiked: Boolean = false,
    val replies: List<CommentItem> = emptyList()
)

data class CollectionFolder(
    val id: String,
    val name: String,
    val recipeCount: Int,
    val colorHex: Long,
    @DrawableRes val imageRes: Int
)
