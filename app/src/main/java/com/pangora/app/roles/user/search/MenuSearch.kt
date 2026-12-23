package com.pangora.app.roles.user.search

import com.pangora.app.core.model.EatingMode
import com.pangora.app.core.model.MenuItem
import com.pangora.app.core.util.matchesAllWords
import com.pangora.app.navigation.SearchFilter

/** Kata kunci khusus dari kartu "Di bawah Rp10rb"; disaring dari harga, bukan dari teks menu. */
const val SEARCH_UNDER_10K = "Di bawah Rp10rb"

fun MenuItem.matchesSearch(query: String): Boolean =
    if (query.trim().equals(SEARCH_UNDER_10K, ignoreCase = true)) price <= 10_000
    else matchesAllWords(query, title, category, warungName, tags.joinToString(" "))

fun List<MenuItem>.applyFilter(filter: SearchFilter, remainingBudget: Int): List<MenuItem> {
    fun cost(menu: MenuItem) = if (filter.mode == EatingMode.COOK) menu.cookCost else menu.price
    val kept = filter { menu ->
        (filter.mode != EatingMode.COOK || menu.linkedRecipeId != null) &&
            (filter.maxPrice == null || cost(menu) <= filter.maxPrice)
    }
    return when (filter.sort) {
        "Termurah" -> kept.sortedBy { cost(it) }
        "Terdekat" -> kept.sortedBy { it.distanceMeters }
        "Rating tertinggi" -> kept.sortedByDescending { it.rating }
        // Menu yang masih muat di sisa budget didahulukan, lalu yang ratingnya terbaik.
        else -> kept.sortedWith(compareBy<MenuItem> { cost(it) > remainingBudget }.thenByDescending { it.rating })
    }
}
