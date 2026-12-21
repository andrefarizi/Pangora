package com.pangora.app.core.model

enum class UserRole {
    GUEST,
    USER,
    CREATOR
}

enum class ProfileType(val label: String, val subtitle: String) {
    ANAK_KOS("Anak Kos", "Tinggal sendiri, budget ketat"),
    KELUARGA("Keluarga", "Ikut mengatur menu rumah")
}

enum class EatingMode(val label: String) {
    ALL("Semua"),
    BUY("Beli Jadi"),
    COOK("Masak Sendiri")
}

enum class MealSlotType(val label: String, val time: String) {
    BREAKFAST("Sarapan", "07.00"),
    LUNCH("Makan siang", "12.30"),
    DINNER("Makan malam", "19.00"),
    SNACK("Camilan", "15.30")
}
