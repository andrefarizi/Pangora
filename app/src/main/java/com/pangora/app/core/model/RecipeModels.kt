package com.pangora.app.core.model

import kotlinx.serialization.Serializable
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
    val matchedIngredientsCount: Int = 0,
    val totalIngredientsCount: Int = 0,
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
    val steps: List<CookingStep> = emptyList(),
    val photoUrl: String? = null,
    val viewsCount: Int = 0,
    val category: String = ""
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
    @DrawableRes val imageRes: Int,
    val recipeIds: Set<String> = emptySet()
)

@Serializable
data class DraftIngredient(val name: String = "", val amount: String = "", val price: Int = 0)

@Serializable
data class DraftStep(val instruction: String = "", val minutes: Int = 0)

/** Resep yang sedang ditulis kreator; tersimpan di perangkat sampai dikirim. */
data class RecipeDraft(
    val title: String = "",
    val story: String = "",
    val category: String = "Hemat",
    val difficulty: String = "Mudah",
    val durationMinutes: Int = 0,
    val portions: Int = 2,
    val ingredients: List<DraftIngredient> = listOf(DraftIngredient()),
    val steps: List<DraftStep> = listOf(DraftStep()),
    val photoUrl: String? = null,
    val remoteId: String? = null
) {
    val filledIngredients: List<DraftIngredient> get() = ingredients.filter { it.name.isNotBlank() }
    val filledSteps: List<DraftStep> get() = steps.filter { it.instruction.isNotBlank() }
    val totalCost: Int get() = filledIngredients.sumOf { it.price }
    val costPerPortion: Int get() = totalCost / portions.coerceAtLeast(1)
    val isEmpty: Boolean
        get() = title.isBlank() && story.isBlank() && filledIngredients.isEmpty() && filledSteps.isEmpty() && photoUrl == null
}

data class CreatorStats(
    val totalRecipes: Int = 0,
    val publishedRecipes: Int = 0,
    val inReviewRecipes: Int = 0,
    val totalViews: Int = 0,
    val totalSaves: Int = 0,
    val totalRecooks: Int = 0,
    val followers: Int = 0
)
