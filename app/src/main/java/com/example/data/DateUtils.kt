package com.example.data

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object DateUtils {
    private val isoFormat get() = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    private val displayFormat get() = SimpleDateFormat("dd MMM yyyy", Locale.US)
    private val shortFormat get() = SimpleDateFormat("dd MMM", Locale.US)
    private val monthYearFormat get() = SimpleDateFormat("MMMM yyyy", Locale.US)
    private val dateTimeFormat get() = SimpleDateFormat("dd MMM, hh:mm a", Locale.US)

    fun todayIso(): String = isoFormat.format(Date())

    fun offsetDaysIso(offsetDays: Int): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, offsetDays)
        return isoFormat.format(cal.time)
    }

    fun formatDisplay(isoDate: String): String {
        return try {
            val parsed = isoFormat.parse(isoDate)
            if (parsed != null) displayFormat.format(parsed) else isoDate
        } catch (_: Exception) {
            isoDate
        }
    }

    fun formatShort(isoDate: String): String {
        return try {
            val parsed = isoFormat.parse(isoDate)
            if (parsed != null) shortFormat.format(parsed) else isoDate
        } catch (_: Exception) {
            isoDate
        }
    }

    fun nowTimestampLabel(): String = dateTimeFormat.format(Date())

    fun currentMonthPrefix(): String = todayIso().take(7)

    fun currentMonthTitle(): String = monthYearFormat.format(Date())

    fun currentMonthDays(): List<Pair<Int, String>> {
        val cal = Calendar.getInstance()
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH)
        val maxDay = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        return (1..maxDay).map { day ->
            val iso = String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, day)
            day to iso
        }
    }

    fun formatInr(amount: Int, symbol: String = "₹"): String {
        val formatter = NumberFormat.getNumberInstance(Locale.forLanguageTag("en-IN"))
        return "$symbol${formatter.format(amount)}"
    }

    fun addDaysToIso(isoDate: String, days: Int): String {
        return try {
            val parsed = isoFormat.parse(isoDate) ?: Date()
            val cal = Calendar.getInstance()
            cal.time = parsed
            cal.add(Calendar.DAY_OF_YEAR, days)
            isoFormat.format(cal.time)
        } catch (_: Exception) {
            offsetDaysIso(days)
        }
    }
}
