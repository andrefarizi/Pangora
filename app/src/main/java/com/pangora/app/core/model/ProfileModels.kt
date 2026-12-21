package com.pangora.app.core.model

import androidx.annotation.DrawableRes

data class UserProfile(
    val name: String = "Raka Pratama",
    val email: String = "raka@email.com",
    val phone: String = "0812-3456-7890",
    val profileType: ProfileType = ProfileType.ANAK_KOS,
    val livingPlace: String = "Kos / asrama",
    val addressLabel: String = "Kos Raka, Jl. Melati",
    val addressDetail: String = "Jl. Melati No. 14 · 8 warung hemat sekitar",
    val dietaryPreferences: Set<String> = setOf("Halal"),
    val allergies: Set<String> = emptySet(),
    val spiceLevel: String = "Sedang",
    val streakDays: Int = 9,
    val monthlySaved: Int = 64_000,
    val badgeCount: Int = 3,
    val role: UserRole = UserRole.CREATOR
)

data class SavedAddress(
    val id: String,
    val title: String,
    val subtitle: String,
    val isSelected: Boolean = false
)

data class NotificationEntry(
    val id: String,
    val group: String,
    val title: String,
    val body: String,
    val timeLabel: String,
    val isUnread: Boolean,
    val type: String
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
