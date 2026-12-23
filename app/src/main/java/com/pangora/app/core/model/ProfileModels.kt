package com.pangora.app.core.model

import androidx.annotation.DrawableRes

data class UserProfile(
    val id: String = "",
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val handle: String = "",
    val bio: String = "",
    val profileType: ProfileType = ProfileType.ANAK_KOS,
    val livingPlace: String = "Kos / asrama",
    val addressLabel: String = "Lokasi belum diatur",
    val addressDetail: String = "Atur alamatmu untuk melihat warung terdekat",
    val dietaryPreferences: Set<String> = setOf("Halal"),
    val allergies: Set<String> = emptySet(),
    val spiceLevel: String = "Sedang",
    val streakDays: Int = 0,
    val monthlySaved: Int = 0,
    val badgeCount: Int = 0,
    val role: UserRole = UserRole.USER
) {
    val initials: String
        get() = name.split(" ").filter { it.isNotBlank() }.take(2).joinToString("") { it.take(1) }.uppercase()
    val firstName: String get() = name.trim().substringBefore(" ")
}

data class SavedAddress(
    val id: String,
    val title: String,
    val subtitle: String,
    val isSelected: Boolean = false,
    val latitude: Double? = null,
    val longitude: Double? = null
)

data class NotificationEntry(
    val id: String,
    val group: String,
    val title: String,
    val body: String,
    val timeLabel: String,
    val isUnread: Boolean,
    val type: String,
    val refId: String? = null
)

data class AchievementEntry(
    val id: String,
    val title: String,
    val description: String,
    val unlocked: Boolean,
    val progressLabel: String,
    @DrawableRes val imageRes: Int
)

data class FaqEntry(
    val id: String,
    val topic: String,
    val question: String,
    val answer: String
)

data class MealReminderEntry(
    val id: String,
    val title: String,
    val subtitle: String,
    val time: String,
    val enabled: Boolean
)

data class CreatorActivityEntry(
    val id: String,
    val title: String,
    val description: String,
    val timeAgo: String,
    val isUnread: Boolean,
    val isRecook: Boolean
)

/** Tantangan mingguan yang sedang aktif beserta progres pengguna. */
/** Banner promosi di Beranda yang diatur dari panel admin. */
data class HomeBanner(
    val id: String,
    val title: String,
    val subtitle: String,
    val ctaLabel: String,
    val targetRoute: String,
    val bgColorHex: String
)

data class ChallengeProgress(
    val title: String,
    val description: String,
    val targetDays: Int,
    val budgetCap: Int,
    val daysDone: Int,
    val spent: Int
)

data class AchievementSummary(
    val streakDays: Int = 0,
    val loggedDates: Set<String> = emptySet(),
    val challenge: ChallengeProgress? = null,
    val badges: List<AchievementEntry> = emptyList()
)

/** Pilihan selera yang dipakai bersama oleh pengaturan awal dan layar Preferensi Makan. */
object TasteOptions {
    const val NO_ALLERGY = "Tidak ada"
    val restrictions = listOf("Halal", "Vegetarian", "Tanpa seafood", "Tanpa santan")
    val allergies = listOf("Udang", "Kacang", "Susu", "Telur", "Gluten", NO_ALLERGY)
    val spiceLevels = listOf("Tidak pedas", "Sedang", "Pedas")

    /** "Tidak ada" dan alergi lain saling meniadakan. */
    fun toggleAllergy(current: Set<String>, item: String): Set<String> = when {
        item in current -> current - item
        item == NO_ALLERGY -> setOf(NO_ALLERGY)
        else -> current - NO_ALLERGY + item
    }
}
