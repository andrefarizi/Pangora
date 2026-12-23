package com.pangora.app.core.util

import java.util.Calendar

/** Tanggal berformat ISO (yyyy-MM-dd) dengan label bahasa Indonesia; aman untuk API 24. */
object PangoraDates {
    private val dayNames = listOf("Minggu", "Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu")
    private val monthNames = listOf(
        "Januari", "Februari", "Maret", "April", "Mei", "Juni",
        "Juli", "Agustus", "September", "Oktober", "November", "Desember"
    )

    fun today(): String = iso(Calendar.getInstance())

    fun iso(cal: Calendar): String = "%04d-%02d-%02d".format(
        java.util.Locale.US,
        cal.get(Calendar.YEAR),
        cal.get(Calendar.MONTH) + 1,
        cal.get(Calendar.DAY_OF_MONTH)
    )

    fun parse(iso: String): Calendar? {
        val parts = iso.take(10).split("-").mapNotNull { it.toIntOrNull() }
        if (parts.size != 3) return null
        return Calendar.getInstance().apply {
            clear()
            set(parts[0], parts[1] - 1, parts[2], 12, 0, 0)
        }
    }

    fun addDays(iso: String, days: Int): String {
        val cal = parse(iso) ?: return iso
        cal.add(Calendar.DAY_OF_YEAR, days)
        return iso(cal)
    }

    /** Senin pada minggu yang memuat [iso]. */
    fun mondayOf(iso: String): String {
        val cal = parse(iso) ?: return iso
        return addDays(iso, -((cal.get(Calendar.DAY_OF_WEEK) + 5) % 7))
    }

    fun weekOf(iso: String): List<String> = mondayOf(iso).let { start -> (0..6).map { addDays(start, it) } }

    fun dayName(iso: String): String = parse(iso)?.let { dayNames[it.get(Calendar.DAY_OF_WEEK) - 1] }.orEmpty()

    fun dayShort(iso: String): String = dayName(iso).take(3)

    fun dayNumber(iso: String): String = parse(iso)?.get(Calendar.DAY_OF_MONTH)?.toString().orEmpty()

    fun monthName(iso: String): String = parse(iso)?.let { monthNames[it.get(Calendar.MONTH)] }.orEmpty()

    fun year(iso: String): String = iso.take(4)

    fun fullLabel(iso: String): String = "${dayName(iso)}, ${dayNumber(iso)} ${monthName(iso)}"

    fun rangeLabel(from: String, to: String): String =
        if (from.take(7) == to.take(7)) "${dayNumber(from)}–${dayNumber(to)} ${monthName(to)}"
        else "${dayNumber(from)} ${monthName(from)} – ${dayNumber(to)} ${monthName(to)}"

    /** "Hari ini", "Kemarin", atau "21 Des 2026". */
    fun relativeLabel(iso: String): String = when (daysBetween(iso, today())) {
        0 -> "Hari ini"
        1 -> "Kemarin"
        else -> "${dayNumber(iso)} ${monthName(iso).take(3)} ${year(iso)}"
    }

    fun daysInMonth(iso: String): Int = parse(iso)?.getActualMaximum(Calendar.DAY_OF_MONTH) ?: 30

    fun daysBetween(from: String, to: String): Int {
        val a = parse(from) ?: return 0
        val b = parse(to) ?: return 0
        return Math.round((b.timeInMillis - a.timeInMillis) / 86_400_000.0).toInt()
    }
}

/** 350 → "350 m", 1200 → "1,2 km". */
fun formatDistance(meters: Int): String = when {
    meters < 1000 -> "$meters m"
    meters < 100_000 -> "%.1f km".format(java.util.Locale.US, meters / 1000.0).replace('.', ',')
    else -> "${meters / 1000} km"
}

/** Semua kata dalam [query] harus muncul di salah satu [fields], tanpa memedulikan urutan. */
fun matchesAllWords(query: String, vararg fields: String): Boolean {
    val words = query.lowercase().split(Regex("[^\\p{L}\\p{N}]+")).filter { it.isNotBlank() }
    val haystack = fields.joinToString(" ").lowercase()
    return words.all { it in haystack }
}

private val emailPattern = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*\\.[A-Za-z]{2,}$")

fun isValidEmail(value: String): Boolean = emailPattern.matches(value.trim())
