package com.pangora.app.core.data

import com.pangora.app.R
import com.pangora.app.core.model.AchievementEntry
import com.pangora.app.core.model.CategoryItem
import com.pangora.app.core.model.CollectionFolder
import com.pangora.app.core.model.CommentItem
import com.pangora.app.core.model.CookingStep
import com.pangora.app.core.model.CreatorActivityEntry
import com.pangora.app.core.model.CreatorItem
import com.pangora.app.core.model.EatingMode
import com.pangora.app.core.model.ExpenseItem
import com.pangora.app.core.model.FaqEntry
import com.pangora.app.core.model.IngredientItem
import com.pangora.app.core.model.MealPlanDay
import com.pangora.app.core.model.MealReminderEntry
import com.pangora.app.core.model.MealSlotType
import com.pangora.app.core.model.MenuItem
import com.pangora.app.core.model.NotificationEntry
import com.pangora.app.core.model.PlannedMeal
import com.pangora.app.core.model.RecipeItem
import com.pangora.app.core.model.ReviewItem
import com.pangora.app.core.model.SavedAddress
import com.pangora.app.core.model.ShoppingItem
import com.pangora.app.core.model.WarungItem
import java.text.NumberFormat
import java.util.Locale

fun formatRupiah(amount: Int, approx: Boolean = false): String {
    val nf = NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID"))
    val formatted = "Rp${nf.format(amount)}"
    return if (approx) "≈ $formatted" else formatted
}

fun formatRupiahShort(amount: Int): String {
    return if (amount >= 1000) "Rp${amount / 1000}rb" else "Rp$amount"
}

object PangoraMockData {

    val categories = listOf(
        CategoryItem("hemat", "Hemat", R.drawable.img_cari_under10k),
        CategoryItem("protein", "Tinggi Protein", R.drawable.img_cari_protein),
        CategoryItem("sayur", "Sayur & Buah", R.drawable.img_ilustrasi_sayur),
        CategoryItem("tanpa_masak", "Tanpa Masak", R.drawable.img_cari_no_cook),
        CategoryItem("sarapan", "Sarapan", R.drawable.img_cari_breakfast)
    )

    val defaultSteps = listOf(
        CookingStep(
            number = 1,
            instruction = "Potong tempe dadu dan siangi bayam atau kangkung. Kocok telur dengan sedikit garam.",
            prepSummary = "Tempe & sayur · Telur 2 butir",
            timerLabel = "Timer persiapan bahan",
            durationSeconds = 180
        ),
        CookingStep(
            number = 2,
            instruction = "Goreng tempe sampai kecokelatan, lalu buat telur dadar hangat.",
            prepSummary = "Tempe & 2 butir telur · Api sedang",
            timerLabel = "Timer goreng tempe",
            durationSeconds = 360
        ),
        CookingStep(
            number = 3,
            instruction = "Tumis bawang dan cabai sampai harum, masukkan bayam dan tempe, beri kecap.",
            prepSummary = "Sayur & bumbu iris · Api besar · 2 menit",
            timerLabel = "Timer tumis sayur",
            durationSeconds = 120
        ),
        CookingStep(
            number = 4,
            instruction = "Sajikan tumis sayur tempe hangat bersama telur dadar dan nasi putih.",
            prepSummary = "Telur dadar · Nasi hangat",
            timerLabel = "Siap disajikan",
            durationSeconds = 60
        )
    )

    val detectedIngredients = listOf(
        IngredientItem("ing1", "Telur ayam", "2 butir", 5_000, "Bahan utama", 98),
        IngredientItem("ing2", "Tempe", "1 papan kecil", 3_000, "Bahan utama", 95),
        IngredientItem("ing3", "Bayam", "1 ikat", 3_000, "Bahan utama", 92)
    )

    val defaultRecipeIngredients = listOf(
        IngredientItem("ri1", "Bayam segar", "1 ikat", 3_000, "Bahan utama", 95),
        IngredientItem("ri2", "Tempe", "1/2 papan", 3_000, "Bahan utama", 95),
        IngredientItem("ri3", "Telur ayam", "2 butir", 5_000, "Bahan utama", 98),
        IngredientItem("ri4", "Bawang putih & merah", "4 siung", 1_000, "Bumbu", 90),
        IngredientItem("ri5", "Kecap manis & garam", "secukupnya", 1_000, "Bumbu", 90)
    )

    val menus = listOf(
        MenuItem(
            id = "m1",
            title = "Nasi + Ayam Bakar + Tumis Kangkung",
            price = 15_000,
            cookCost = 9_000,
            calories = 520,
            proteinG = 28,
            carbsG = 62,
            fatG = 14,
            fiberG = 7,
            rating = 4.8,
            reviewCount = 126,
            distanceMeters = 250,
            prepMinutes = 25,
            category = "Tinggi Protein",
            warungId = "w1",
            warungName = "Warung Bu Sri",
            openUntil = "21.00",
            badgeLabel = "Sesuai budget",
            isHemat = false,
            imageRes = R.drawable.img_menu_nasi_ayam_bakar_kangkung,
            tags = listOf("Tinggi Protein", "Makan siang", "Favorit"),
            ingredients = defaultRecipeIngredients,
            steps = defaultSteps
        ),
        MenuItem(
            id = "m2",
            title = "Nasi + Telur Balado + Sayur Sop",
            price = 10_000,
            cookCost = 6_000,
            calories = 430,
            proteinG = 18,
            carbsG = 58,
            fatG = 11,
            fiberG = 5,
            rating = 4.7,
            reviewCount = 94,
            distanceMeters = 250,
            prepMinutes = 20,
            category = "Hemat",
            warungId = "w1",
            warungName = "Warung Bu Sri",
            openUntil = "21.00",
            badgeLabel = "Hemat",
            isHemat = true,
            imageRes = R.drawable.img_menu_nasi_telur_balado_sop,
            tags = listOf("Hemat", "Di bawah Rp10rb", "Sayur & Buah"),
            ingredients = defaultRecipeIngredients,
            steps = defaultSteps
        ),
        MenuItem(
            id = "m3",
            title = "Ayam Geprek",
            price = 13_000,
            cookCost = 8_500,
            calories = 540,
            proteinG = 30,
            carbsG = 56,
            fatG = 18,
            rating = 4.8,
            reviewCount = 210,
            distanceMeters = 300,
            prepMinutes = 20,
            category = "Tinggi Protein",
            warungId = "w5",
            warungName = "Warung Geprek Mas Agus",
            openUntil = "22.00",
            badgeLabel = "Sesuai budget",
            imageRes = R.drawable.img_menu_ayam_geprek,
            tags = listOf("Pedas", "Tinggi Protein"),
            ingredients = defaultRecipeIngredients,
            steps = defaultSteps
        ),
        MenuItem(
            id = "m4",
            title = "Soto Ayam",
            price = 12_000,
            cookCost = 7_500,
            calories = 390,
            proteinG = 22,
            carbsG = 46,
            fatG = 10,
            rating = 4.7,
            reviewCount = 152,
            distanceMeters = 450,
            prepMinutes = 25,
            category = "Hemat",
            warungId = "w4",
            warungName = "Soto Lamongan Pak Budi",
            openUntil = "20.30",
            badgeLabel = "Sesuai budget",
            imageRes = R.drawable.img_menu_soto_ayam,
            tags = listOf("Berkuah", "Hemat"),
            ingredients = defaultRecipeIngredients,
            steps = defaultSteps
        ),
        MenuItem(
            id = "m5",
            title = "Gado-gado",
            price = 11_000,
            cookCost = 7_000,
            calories = 380,
            proteinG = 14,
            carbsG = 48,
            fatG = 13,
            fiberG = 9,
            rating = 4.6,
            reviewCount = 87,
            distanceMeters = 400,
            prepMinutes = 15,
            category = "Sayur & Buah",
            warungId = "w2",
            warungName = "Kantin Teknik",
            openUntil = "16.00",
            badgeLabel = "Sehat",
            imageRes = R.drawable.img_menu_gado_gado,
            tags = listOf("Sayur & Buah", "Tanpa Masak"),
            ingredients = defaultRecipeIngredients,
            steps = defaultSteps
        ),
        MenuItem(
            id = "m6",
            title = "Bubur Ayam + Telur",
            price = 8_000,
            cookCost = 4_500,
            calories = 320,
            proteinG = 14,
            carbsG = 45,
            fatG = 8,
            rating = 4.9,
            reviewCount = 180,
            distanceMeters = 180,
            prepMinutes = 15,
            category = "Sarapan",
            warungId = "w6",
            warungName = "Kedai Mbak Yanti",
            openUntil = "11.00",
            badgeLabel = "Hemat",
            isHemat = true,
            imageRes = R.drawable.img_menu_bubur_ayam,
            tags = listOf("Sarapan", "Hemat", "Di bawah Rp10rb"),
            ingredients = defaultRecipeIngredients,
            steps = defaultSteps
        ),
        MenuItem(
            id = "m7",
            title = "Mie Kuah Telur Sawi",
            price = 9_000,
            cookCost = 5_000,
            calories = 410,
            proteinG = 15,
            carbsG = 59,
            fatG = 12,
            rating = 4.6,
            reviewCount = 74,
            distanceMeters = 400,
            prepMinutes = 10,
            category = "Hemat",
            warungId = "w2",
            warungName = "Kantin Teknik",
            openUntil = "16.00",
            badgeLabel = "Hemat",
            isHemat = true,
            imageRes = R.drawable.img_menu_mie_kuah_telur_sawi,
            tags = listOf("Hemat", "Cepat", "Di bawah Rp10rb"),
            ingredients = defaultRecipeIngredients,
            steps = defaultSteps
        ),
        MenuItem(
            id = "m8",
            title = "Nasi Ikan Goreng Lalapan",
            price = 14_000,
            cookCost = 8_000,
            calories = 490,
            proteinG = 26,
            carbsG = 54,
            fatG = 15,
            rating = 4.7,
            reviewCount = 63,
            distanceMeters = 320,
            prepMinutes = 20,
            category = "Tinggi Protein",
            warungId = "w3",
            warungName = "Warteg Barokah",
            openUntil = "21.30",
            badgeLabel = "Sesuai budget",
            imageRes = R.drawable.img_menu_nasi_ikan_goreng_lalapan,
            tags = listOf("Tinggi Protein", "Lalapan"),
            ingredients = defaultRecipeIngredients,
            steps = defaultSteps
        ),
        MenuItem(
            id = "m9",
            title = "Nasi Tempe Orek Bayam",
            price = 9_500,
            cookCost = 5_000,
            calories = 395,
            proteinG = 16,
            carbsG = 54,
            fatG = 11,
            rating = 4.7,
            reviewCount = 112,
            distanceMeters = 250,
            prepMinutes = 15,
            category = "Hemat",
            warungId = "w1",
            warungName = "Warung Bu Sri",
            openUntil = "21.00",
            badgeLabel = "Hemat",
            isHemat = true,
            imageRes = R.drawable.img_menu_nasi_tempe_orek_bayam,
            tags = listOf("Hemat", "Sayur & Buah", "Di bawah Rp10rb"),
            ingredients = defaultRecipeIngredients,
            steps = defaultSteps
        ),
        MenuItem(
            id = "m10",
            title = "Nasi Telur Ceplok Hemat",
            price = 2_000,
            cookCost = 2_000,
            calories = 280,
            proteinG = 10,
            carbsG = 42,
            fatG = 7,
            rating = 4.5,
            reviewCount = 48,
            distanceMeters = 200,
            prepMinutes = 10,
            category = "Hemat",
            warungId = "w3",
            warungName = "Warteg Barokah",
            openUntil = "21.30",
            badgeLabel = "Super hemat",
            isHemat = true,
            imageRes = R.drawable.img_menu_nasi_telur_ceplok,
            tags = listOf("Hemat", "Akhir bulan", "Makan malam"),
            ingredients = defaultRecipeIngredients,
            steps = defaultSteps
        ),
        MenuItem(
            id = "m11",
            title = "Telur Dadar Sayur",
            price = 8_000,
            cookCost = 4_500,
            calories = 260,
            proteinG = 14,
            carbsG = 18,
            fatG = 14,
            rating = 4.6,
            reviewCount = 61,
            distanceMeters = 320,
            prepMinutes = 12,
            category = "Sarapan",
            warungId = "w3",
            warungName = "Warteg Barokah",
            openUntil = "21.30",
            badgeLabel = "Hemat",
            isHemat = true,
            imageRes = R.drawable.img_menu_telur_dadar_sayur,
            tags = listOf("Sarapan", "Hemat"),
            ingredients = defaultRecipeIngredients,
            steps = defaultSteps
        ),
        MenuItem(
            id = "m12",
            title = "Semur Daging Sapi",
            price = 22_000,
            cookCost = 16_000,
            calories = 580,
            proteinG = 32,
            carbsG = 42,
            fatG = 22,
            rating = 4.8,
            reviewCount = 72,
            distanceMeters = 520,
            prepMinutes = 45,
            category = "Tinggi Protein",
            warungId = "w3",
            warungName = "Warteg Barokah",
            openUntil = "21.30",
            badgeLabel = "Spesial",
            imageRes = R.drawable.img_menu_semur_daging,
            tags = listOf("Tinggi Protein"),
            ingredients = defaultRecipeIngredients,
            steps = defaultSteps
        ),
        MenuItem(
            id = "m13",
            title = "Ayam Bumbu Rendang",
            price = 18_000,
            cookCost = 13_000,
            calories = 560,
            proteinG = 29,
            carbsG = 44,
            fatG = 24,
            rating = 4.9,
            reviewCount = 91,
            distanceMeters = 520,
            prepMinutes = 40,
            category = "Tinggi Protein",
            warungId = "w3",
            warungName = "Warteg Barokah",
            openUntil = "21.30",
            badgeLabel = "Favorit",
            imageRes = R.drawable.img_menu_ayam_bumbu_rendang,
            tags = listOf("Tinggi Protein", "Rendang"),
            ingredients = defaultRecipeIngredients,
            steps = defaultSteps
        )
    )

    val warungs = listOf(
        WarungItem(
            id = "w1",
            name = "Warung Bu Sri",
            rating = 4.8,
            reviewCount = 126,
            distanceMeters = 250,
            walkMinutes = 4,
            motorMinutes = 1,
            address = "Jl. Melati No. 8, dekat gerbang kampus",
            description = "Jl. Melati No. 8, dekat gerbang kampus. 250 m dari kosmu, sekitar 4 menit jalan kaki.",
            priceRange = "Rp8–15rb",
            lowestPrice = 15_000,
            categories = "Nasi · Ayam · Sayur · Rp8–15rb",
            openStatus = "Buka sampai 21.00",
            isOpen = true,
            hours = listOf(
                "Senin – Jumat" to "07.00 – 21.00",
                "Sabtu" to "08.00 – 20.00",
                "Minggu" to "Tutup"
            ),
            imageRes = R.drawable.img_warung_bu_sri,
            mapXFraction = 0.40f,
            mapYFraction = 0.36f,
            menuIds = listOf("m1", "m2", "m9")
        ),
        WarungItem(
            id = "w2",
            name = "Kantin Teknik",
            rating = 4.8,
            reviewCount = 126,
            distanceMeters = 400,
            walkMinutes = 6,
            motorMinutes = 2,
            address = "Jl. Ganesha No. 10, Area Kampus",
            description = "Kantin favorit mahasiswa dengan porsi mengenyangkan dan harga ramah kantong.",
            priceRange = "Rp6–14rb",
            lowestPrice = 14_000,
            categories = "Nasi · Mie · Minuman · Rp6–14rb",
            openStatus = "Buka sampai 16.00",
            isOpen = true,
            hours = listOf(
                "Senin – Jumat" to "07.00 – 16.00",
                "Sabtu – Minggu" to "Tutup"
            ),
            imageRes = R.drawable.img_warung_kantin_teknik,
            mapXFraction = 0.16f,
            mapYFraction = 0.25f,
            menuIds = listOf("m5", "m7")
        ),
        WarungItem(
            id = "w3",
            name = "Warteg Barokah",
            rating = 4.6,
            reviewCount = 89,
            distanceMeters = 320,
            walkMinutes = 5,
            motorMinutes = 2,
            address = "Jl. Mawar No. 22",
            description = "Pilihan lauk rumahan lengkap setiap hari, bisa ambil setengah porsi.",
            priceRange = "Rp8–18rb",
            lowestPrice = 10_000,
            categories = "Nasi · Lauk · Sayur · Rp8–18rb",
            openStatus = "Buka sampai 21.30",
            isOpen = true,
            hours = listOf("Setiap hari" to "06.30 – 21.30"),
            imageRes = R.drawable.img_warung_bu_sri,
            mapXFraction = 0.65f,
            mapYFraction = 0.56f,
            menuIds = listOf("m8", "m10", "m11")
        ),
        WarungItem(
            id = "w4",
            name = "Soto Lamongan Pak Budi",
            rating = 4.7,
            reviewCount = 152,
            distanceMeters = 450,
            walkMinutes = 6,
            motorMinutes = 2,
            address = "Jl. Kenanga No. 5",
            description = "Kuah gurih kaldu ayam kampung dengan koya sepuasnya.",
            priceRange = "Rp10–14rb",
            lowestPrice = 12_000,
            categories = "Soto · Kuah · Rp10–14rb",
            openStatus = "Buka sampai 20.30",
            isOpen = true,
            hours = listOf("Setiap hari" to "09.00 – 20.30"),
            imageRes = R.drawable.img_warung_kantin_teknik,
            mapXFraction = 0.80f,
            mapYFraction = 0.37f,
            menuIds = listOf("m4")
        ),
        WarungItem(
            id = "w5",
            name = "Warung Geprek Mas Agus",
            rating = 4.8,
            reviewCount = 210,
            distanceMeters = 300,
            walkMinutes = 4,
            motorMinutes = 1,
            address = "Jl. Melati No. 31",
            description = "Ayam geprek renyah dengan pilihan level pedas 1 sampai 5.",
            priceRange = "Rp12–18rb",
            lowestPrice = 18_000,
            categories = "Ayam · Pedas · Rp12–18rb",
            openStatus = "Buka sampai 22.00",
            isOpen = true,
            hours = listOf("Setiap hari" to "10.00 – 22.00"),
            imageRes = R.drawable.img_warung_bu_sri,
            mapXFraction = 0.24f,
            mapYFraction = 0.56f,
            menuIds = listOf("m3")
        ),
        WarungItem(
            id = "w6",
            name = "Kedai Mbak Yanti",
            rating = 4.9,
            reviewCount = 180,
            distanceMeters = 180,
            walkMinutes = 3,
            motorMinutes = 1,
            address = "Jl. Melati Gang 2",
            description = "Sarapan bubur ayam hangat dan gorengan renyah tiap pagi.",
            priceRange = "Rp7–10rb",
            lowestPrice = 9_000,
            categories = "Sarapan · Bubur · Rp7–10rb",
            openStatus = "Buka besok 06.00",
            isOpen = false,
            hours = listOf("Setiap hari" to "06.00 – 11.00"),
            imageRes = R.drawable.img_warung_kantin_teknik,
            mapXFraction = 0.84f,
            mapYFraction = 0.62f,
            menuIds = listOf("m6")
        )
    )

    val creators = listOf(
        CreatorItem(
            id = "c1",
            name = "Dapur Mbak Rina",
            handle = "@mbakrina",
            initials = "MR",
            bio = "Masak rumahan hemat untuk anak kos dan keluarga kecil. Semua resep di bawah Rp10.000 per porsi.",
            joinedYear = "2024",
            recipeCount = 128,
            followerCountLabel = "2,4rb",
            recookCount = 86,
            isFollowed = false
        ),
        CreatorItem(
            id = "c2",
            name = "Dapur Kos Dimas",
            handle = "@kosdimas",
            initials = "KD",
            bio = "Resep kilat 15 menit modal rice cooker & teflon untuk mahasiswa.",
            joinedYear = "2025",
            recipeCount = 64,
            followerCountLabel = "1,1rb",
            recookCount = 53,
            isFollowed = true
        ),
        CreatorItem(
            id = "c3",
            name = "Bu Yanti",
            handle = "@buyanti",
            initials = "BY",
            bio = "Menu sehat keluarga hemat dan bergizi seimbang setiap minggu.",
            joinedYear = "2024",
            recipeCount = 210,
            followerCountLabel = "5,6rb",
            recookCount = 194,
            isFollowed = false
        ),
        CreatorItem(
            id = "c4",
            name = "Anak Kos ID",
            handle = "@anakkosid",
            initials = "AK",
            bio = "Tips survival akhir bulan, meal prep mingguan, dan ide lauk irit.",
            joinedYear = "2025",
            recipeCount = 45,
            followerCountLabel = "890",
            recookCount = 31,
            isFollowed = false
        )
    )

    val recipes = listOf(
        RecipeItem(
            id = "r1",
            title = "Tumis Bayam Tempe + Telur Dadar",
            description = "Lauk sayur andalan anak kos. Bahannya murah, 20 menit jadi, cocok untuk makan malam hemat.",
            author = creators[0],
            timeAgo = "2 jam lalu",
            durationMinutes = 20,
            costPerPortion = 6_000,
            savingsVsBuy = 6_000,
            difficulty = "Mudah",
            portions = 2,
            rating = 4.8,
            reviewCount = 126,
            recookCount = 24,
            commentCount = 8,
            matchedIngredientsCount = 3,
            totalIngredientsCount = 3,
            calories = 420,
            proteinG = 22,
            carbsG = 48,
            fatG = 14,
            imageRes = R.drawable.img_menu_tumis_bayam_tempe_telur,
            ingredients = defaultRecipeIngredients,
            steps = defaultSteps
        ),
        RecipeItem(
            id = "r2",
            title = "Nasi Goreng Kampung Telur Ceplok",
            description = "Nasi goreng bumbu iris sederhana dengan telur ceplok setengah matang dan acar timun.",
            author = creators[1],
            timeAgo = "Kemarin",
            durationMinutes = 15,
            costPerPortion = 7_000,
            savingsVsBuy = 7_000,
            difficulty = "Mudah",
            portions = 1,
            rating = 4.7,
            reviewCount = 203,
            recookCount = 41,
            commentCount = 15,
            matchedIngredientsCount = 2,
            totalIngredientsCount = 3,
            calories = 480,
            proteinG = 16,
            carbsG = 66,
            fatG = 15,
            status = "Terbit",
            viewsLabel = "2,1rb",
            savesCount = 140,
            imageRes = R.drawable.img_menu_nasi_goreng_telur,
            ingredients = defaultRecipeIngredients,
            steps = defaultSteps
        ),
        RecipeItem(
            id = "r3",
            title = "Orek Tempe Telur",
            description = "Manis gurih pedas, tahan sampai 2 hari disimpan di wadah tertutup.",
            author = creators[0],
            timeAgo = "3 hari lalu",
            durationMinutes = 15,
            costPerPortion = 5_000,
            savingsVsBuy = 8_000,
            difficulty = "Mudah",
            portions = 2,
            rating = 4.7,
            reviewCount = 88,
            recookCount = 9,
            commentCount = 6,
            matchedIngredientsCount = 2,
            totalIngredientsCount = 3,
            calories = 370,
            proteinG = 19,
            carbsG = 32,
            fatG = 16,
            status = "Terbit",
            viewsLabel = "980",
            savesCount = 64,
            imageRes = R.drawable.img_menu_nasi_tempe_orek_bayam,
            ingredients = defaultRecipeIngredients,
            steps = defaultSteps
        ),
        RecipeItem(
            id = "r4",
            title = "Sayur Sop Ayam Hemat",
            description = "Kuah hangat penuh sayuran wortel, kentang, dan potongan ayam segar.",
            author = creators[2],
            timeAgo = "4 hari lalu",
            durationMinutes = 25,
            costPerPortion = 9_000,
            savingsVsBuy = 5_000,
            difficulty = "Mudah",
            portions = 3,
            rating = 4.9,
            reviewCount = 145,
            recookCount = 27,
            commentCount = 11,
            matchedIngredientsCount = 1,
            totalIngredientsCount = 3,
            calories = 310,
            proteinG = 18,
            carbsG = 34,
            fatG = 9,
            status = "Draf",
            viewsLabel = "—",
            savesCount = 0,
            imageRes = R.drawable.img_menu_sayur_sop_ayam,
            ingredients = defaultRecipeIngredients,
            steps = defaultSteps
        ),
        RecipeItem(
            id = "r5",
            title = "Cah Kangkung Bawang",
            description = "Tumis kangkung super cepat 10 menit dengan bawang putih dan sedikit cabai.",
            author = creators[0],
            timeAgo = "5 hari lalu",
            durationMinutes = 10,
            costPerPortion = 4_500,
            savingsVsBuy = 6_500,
            difficulty = "Mudah",
            portions = 2,
            rating = 4.8,
            reviewCount = 114,
            recookCount = 12,
            commentCount = 5,
            calories = 180,
            proteinG = 6,
            carbsG = 14,
            fatG = 8,
            status = "Terbit",
            viewsLabel = "1,2rb",
            savesCount = 86,
            imageRes = R.drawable.img_menu_cah_kangkung_bawang,
            ingredients = defaultRecipeIngredients,
            steps = defaultSteps
        )
    )

    val creatorRecipes = listOf(recipes[4], recipes[1], recipes[2], recipes[3])

    val creatorActivities = listOf(
        CreatorActivityEntry(
            id = "act1",
            title = "Sari W. mengirim recook",
            description = "Di resep Cah Kangkung Bawang.",
            timeAgo = "10 menit lalu",
            isUnread = true,
            isRecook = true
        ),
        CreatorActivityEntry(
            id = "act2",
            title = "Fajar R. bertanya",
            description = "Kalau tidak ada bayam, bisa diganti kangkung?",
            timeAgo = "3 jam lalu",
            isUnread = false,
            isRecook = false
        )
    )

    val collectionFolders = listOf(
        CollectionFolder("f1", "Semua Tersimpan", 12, 0xFFD6F2E9, R.drawable.img_cari_under10k),
        CollectionFolder("f2", "Akhir Bulan", 6, 0xFFFEF3D2, R.drawable.img_cari_15min),
        CollectionFolder("f3", "Masak 15 Menit", 8, 0xFFFDE7D6, R.drawable.img_cari_no_cook),
        CollectionFolder("f4", "Tinggi Protein", 5, 0xFFE8F1FC, R.drawable.img_cari_protein)
    )

    val reviews = listOf(
        ReviewItem("rv1", "Dimas A.", "DA", 5, "2 hari lalu", "Porsinya banyak banget buat harga Rp15.000. Ayam bakarnya empuk dan bumbunya meresap.", listOf("Enak", "Porsi pas")),
        ReviewItem("rv2", "Sari W.", "SW", 5, "5 hari lalu", "Tumis kangkungnya masih segar dan nggak terlalu berminyak. Langganan makan siang!", listOf("Hemat", "Bersih")),
        ReviewItem("rv3", "Budi S.", "BS", 4, "1 minggu lalu", "Rasanya mantap, cuma kalau jam 12 siang agak antri sedikit.", listOf("Enak"))
    )

    val comments = listOf(
        CommentItem(
            id = "cm1",
            authorName = "Fajar R.",
            handle = "@fajar_r",
            initials = "FR",
            timeAgo = "1 jam lalu",
            text = "Kalau tidak ada bayam, bisa diganti kangkung?",
            likes = 12,
            replies = listOf(
                CommentItem("cm1r", "Dapur Mbak Rina", "@mbakrina", "MR", "45 menit lalu", "Bisa banget! Malah lebih renyah kalau ditumis api besar sebentar.", 5)
            )
        ),
        CommentItem(
            id = "cm2",
            authorName = "Nadia K.",
            handle = "@nadiak",
            initials = "NK",
            timeAgo = "2 jam lalu",
            text = "Barusan recook buat makan malam, modal Rp12.000 bisa jadi 2 porsi. Mantap!",
            likes = 24
        ),
        CommentItem(
            id = "cm3",
            authorName = "akun_promo99",
            handle = "@akun_promo99",
            initials = "AP",
            timeAgo = "3 jam lalu",
            text = "Mau makan hemat tiap hari? Klik link di bio, diskon 90%!!! Buruan sebelum habis",
            likes = 0
        )
    )

    val todayExpenses = listOf(
        ExpenseItem(
            id = "e1",
            title = "Nasi + Ayam Bakar + Tumis Kangkung",
            amount = 15_000,
            mealSlot = MealSlotType.LUNCH,
            mode = EatingMode.BUY,
            dateLabel = "Hari ini · 14 Nov",
            timeLabel = "12.40",
            calories = 520,
            proteinG = 28,
            carbsG = 62,
            fatG = 14,
            budgetAllocation = 10_000,
            note = "Warung Bu Sri",
            imageRes = R.drawable.img_menu_nasi_ayam_bakar_kangkung
        ),
        ExpenseItem(
            id = "e2",
            title = "Bubur Ayam + Telur",
            amount = 8_000,
            mealSlot = MealSlotType.BREAKFAST,
            mode = EatingMode.BUY,
            dateLabel = "Hari ini · 14 Nov",
            timeLabel = "07.10",
            calories = 320,
            proteinG = 18,
            carbsG = 42,
            fatG = 8,
            budgetAllocation = 7_500,
            note = "Kedai Mbak Yanti",
            imageRes = R.drawable.img_menu_bubur_ayam
        )
    )

    val historyExpenses = todayExpenses + listOf(
        ExpenseItem("e3", "Tumis Bayam Tempe + Telur Dadar", 6_000, MealSlotType.DINNER, EatingMode.COOK, "Kemarin · 13 Nov", "19.15", 420, 22, 48, 14, 7_500, "Masak sendiri di kos", R.drawable.img_menu_tumis_bayam_tempe_telur),
        ExpenseItem("e4", "Soto Ayam", 12_000, MealSlotType.LUNCH, EatingMode.BUY, "Kemarin · 13 Nov", "12.20", 390, 22, 46, 10, 10_000, "Soto Lamongan Pak Budi", R.drawable.img_menu_soto_ayam),
        ExpenseItem("e5", "Orek Tempe Telur", 5_000, MealSlotType.DINNER, EatingMode.COOK, "12 Nov 2026", "18.50", 370, 19, 32, 16, 7_500, "Resep Dapur Mbak Rina", R.drawable.img_menu_nasi_tempe_orek_bayam)
    )

    val initialMealPlan = listOf(
        MealPlanDay("d1", "Sen", "9", "Senin, 9 November",
            PlannedMeal("m6", "Bubur Ayam + Telur", 8_000, 320, true, R.drawable.img_menu_bubur_ayam),
            PlannedMeal("m2", "Nasi + Telur Balado + Sayur Sop", 10_000, 430, true, R.drawable.img_menu_nasi_telur_balado_sop),
            PlannedMeal("m9", "Nasi Tempe Orek Bayam", 6_500, 395, true, R.drawable.img_menu_nasi_tempe_orek_bayam)
        ),
        MealPlanDay("d2", "Sel", "10", "Selasa, 10 November",
            PlannedMeal("m11", "Telur Dadar Sayur", 7_000, 260, true, R.drawable.img_menu_telur_dadar_sayur),
            PlannedMeal("m4", "Soto Ayam", 12_000, 390, true, R.drawable.img_menu_soto_ayam),
            PlannedMeal("m7", "Mie Kuah Telur Sawi", 5_000, 410, true, R.drawable.img_menu_mie_kuah_telur_sawi)
        ),
        MealPlanDay("d3", "Rab", "11", "Rabu, 11 November",
            PlannedMeal("m6", "Bubur Ayam + Telur", 8_000, 320, true, R.drawable.img_menu_bubur_ayam),
            PlannedMeal("m5", "Gado-gado", 11_000, 380, true, R.drawable.img_menu_gado_gado),
            PlannedMeal("m9", "Nasi Tempe Orek Bayam", 5_500, 395, true, R.drawable.img_menu_nasi_tempe_orek_bayam)
        ),
        MealPlanDay("d4", "Kam", "12", "Kamis, 12 November",
            PlannedMeal("m11", "Telur Dadar Sayur", 6_000, 260, true, R.drawable.img_menu_telur_dadar_sayur),
            PlannedMeal("m3", "Ayam Geprek", 13_000, 540, true, R.drawable.img_menu_ayam_geprek),
            PlannedMeal("m7", "Mie Kuah Telur Sawi", 5_000, 410, true, R.drawable.img_menu_mie_kuah_telur_sawi)
        ),
        MealPlanDay("d5", "Jum", "13", "Jumat, 13 November",
            PlannedMeal("m6", "Bubur Ayam + Telur", 8_000, 320, true, R.drawable.img_menu_bubur_ayam),
            PlannedMeal("m4", "Soto Ayam", 12_000, 390, true, R.drawable.img_menu_soto_ayam),
            PlannedMeal("m9", "Nasi Tempe Orek Bayam", 5_000, 395, true, R.drawable.img_menu_nasi_tempe_orek_bayam)
        ),
        MealPlanDay("d6", "Sab", "14", "Sabtu, 14 November",
            PlannedMeal("m6", "Bubur Ayam + Telur", 8_000, 320, true, R.drawable.img_menu_bubur_ayam),
            PlannedMeal("m1", "Nasi + Ayam Bakar + Tumis Kangkung", 15_000, 520, false, R.drawable.img_menu_nasi_ayam_bakar_kangkung),
            null
        ),
        MealPlanDay("d7", "Min", "15", "Minggu, 15 November", null, null, null)
    )

    val shoppingList = listOf(
        ShoppingItem("s1", "Bayam segar", "2 ikat", 6_000, "Sayuran", true),
        ShoppingItem("s2", "Kangkung segar", "2 ikat", 6_000, "Sayuran", false),
        ShoppingItem("s3", "Wortel & kentang", "500 gr", 8_000, "Sayuran", false),
        ShoppingItem("s4", "Telur ayam", "1/2 kg", 14_000, "Protein", true),
        ShoppingItem("s5", "Tempe papan", "2 papan", 6_000, "Protein", true),
        ShoppingItem("s6", "Dada ayam", "250 gr", 12_000, "Protein", false),
        ShoppingItem("s7", "Bawang merah & putih", "1 paket", 6_000, "Bumbu & Pokok", false),
        ShoppingItem("s8", "Kecap manis sachet", "2 pcs", 4_000, "Bumbu & Pokok", false)
    )

    val savedAddresses = listOf(
        SavedAddress("a1", "Kos Raka, Jl. Melati", "Jl. Melati No. 14 · 8 warung hemat sekitar", true),
        SavedAddress("a2", "Kampus · Fakultas Teknik", "Jl. Ganesha No. 10 · Dekat Kantin Teknik", false),
        SavedAddress("a3", "Perpustakaan Kota", "Jl. Diponegoro No. 4 · 5 warung sekitar", false)
    )

    val notifications = listOf(
        NotificationEntry("n1", "Hari ini", "Sisa budget tinggal Rp2.000", "Pilih menu hemat makan malam mulai Rp2.000 supaya tetap aman.", "10 menit lalu", true, "budget"),
        NotificationEntry("n2", "Hari ini", "Resep baru dari Dapur Mbak Rina", "Tumis Bayam Tempe + Telur Dadar · ≈ Rp6.000/porsi.", "2 jam lalu", true, "recipe"),
        NotificationEntry("n3", "Kemarin", "Streak 9 hari tercapai!", "Keren! Kamu konsisten makan sesuai budget selama 9 hari.", "Kemarin", false, "streak"),
        NotificationEntry("n4", "Kemarin", "Pengingat makan malam", "Waktunya catat makan malammu agar laporan bulanan akurat.", "Kemarin", false, "reminder")
    )

    val achievements = listOf(
        AchievementEntry("ac1", "Pejuang Hemat", "7 hari berturut-turut di bawah budget.", true, "Tercapai", R.drawable.img_ilustrasi_uang),
        AchievementEntry("ac2", "Streak 9 Hari", "Catat makan tanpa putus 9 hari.", true, "9 / 9 hari", R.drawable.img_ilustrasi_api),
        AchievementEntry("ac3", "Chef Kos Pemula", "Masak sendiri 5 resep dari Pangora.", true, "5 / 5 resep", R.drawable.img_ilustrasi_piala),
        AchievementEntry("ac4", "Master Meal Prep", "Lengkapi rencana makan 4 minggu.", false, "2 / 4 minggu", R.drawable.img_ilustrasi_target)
    )

    val faqs = listOf(
        FaqEntry("fq1", "Budget", "Bagaimana cara Pangora membagi budget harian?", "Secara otomatis Pangora membagi 30% untuk sarapan, 40% untuk makan siang, dan 30% untuk makan malam. Kamu bisa mengubahnya kapan saja di menu Ubah Budget."),
        FaqEntry("fq2", "Budget", "Apa fungsi Mode Hemat Akhir Bulan?", "Mulai tanggal 25 setiap bulan, Pangora memprioritaskan rekomendasi menu di bawah Rp10.000 dan resep masak sendiri."),
        FaqEntry("fq3", "Scan Bahan", "Kenapa bahan di fotoku tidak terbaca?", "Pastikan cahaya terang, bahan dijajarkan tidak bertumpuk, dan jarak kamera sekitar 30 cm."),
        FaqEntry("fq4", "Rencana", "Apakah daftar belanja dibuat otomatis?", "Ya! Setiap kali kamu menyusun atau menerapkan rencana makan mingguan, daftar belanja dihitung otomatis."),
        FaqEntry("fq5", "Akun", "Bagaimana cara menjadi kreator resep?", "Masuk ke tab Profil lalu pilih Dasbor Kreator atau Jadi Kreator untuk mulai menulis dan menerbitkan resep hematmu.")
    )

    val mealReminders = listOf(
        MealReminderEntry("rm1", "Sarapan", "Saran menu ≤ Rp7.500", "06.30", true),
        MealReminderEntry("rm2", "Makan siang", "Saran menu ≤ Rp10.000", "11.30", true),
        MealReminderEntry("rm3", "Makan malam", "Saran menu ≤ Rp7.500", "17.30", true),
        MealReminderEntry("rm4", "Catat harian", "Ingatkan sebelum hari berakhir", "20.30", false)
    )
}
