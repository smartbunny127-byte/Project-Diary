package com.example.util

import android.content.Context
import android.content.Intent
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToLong

object InrFormatter {
    fun format(amount: Double, showPaiseWhenNonZero: Boolean = true): String {
        val isNegative = amount < 0
        val absolute = abs(amount)
        val whole = absolute.toLong()
        val paise = ((absolute - whole) * 100.0).roundToLong().coerceIn(0L, 99L)
        val formattedWhole = formatIndianDigits(whole)
        val prefix = if (isNegative) "-₹" else "₹"
        return if (showPaiseWhenNonZero && paise > 0L) {
            "$prefix$formattedWhole.${paise.toString().padStart(2, '0')}"
        } else {
            "$prefix$formattedWhole"
        }
    }

    private fun formatIndianDigits(value: Long): String {
        val raw = value.toString()
        if (raw.length <= 3) return raw
        val lastThree = raw.takeLast(3)
        val rest = raw.dropLast(3)
        val groupedRest = rest.reversed().chunked(2).joinToString(",").reversed()
        return "$groupedRest,$lastThree"
    }
}

data class CalendarDayCell(
    val dateKey: String,
    val dayNumber: Int,
    val inCurrentMonth: Boolean,
)

object DateKeyUtils {
    private val keyFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    private val displayFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    private val weekdayDisplayFormat = SimpleDateFormat("EEE, dd MMM", Locale.getDefault())
    private val monthYearFormat = SimpleDateFormat("MMMM yyyy", Locale.getDefault())

    fun todayKey(): String = keyFormat.format(Date())

    fun tomorrowKey(): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_MONTH, 1)
        return keyFormat.format(cal.time)
    }

    fun fromMillis(millis: Long): String = keyFormat.format(Date(millis))

    fun toMillis(dateKey: String): Long {
        return runCatching { keyFormat.parse(dateKey)?.time }.getOrNull()
            ?: System.currentTimeMillis()
    }

    fun formatReadable(dateKey: String): String {
        if (dateKey.isBlank()) return ""
        return runCatching {
            val parsed = keyFormat.parse(dateKey) ?: return dateKey
            displayFormat.format(parsed)
        }.getOrDefault(dateKey)
    }

    fun formatWeekdayDate(dateKey: String): String {
        val today = todayKey()
        val tomorrow = tomorrowKey()
        val base = runCatching {
            val parsed = keyFormat.parse(dateKey) ?: return dateKey
            weekdayDisplayFormat.format(parsed)
        }.getOrDefault(dateKey)
        return when (dateKey) {
            today -> "Today · $base"
            tomorrow -> "Tomorrow · $base"
            else -> base
        }
    }

    fun currentYearMonth(): Pair<Int, Int> {
        val cal = Calendar.getInstance()
        return cal.get(Calendar.YEAR) to cal.get(Calendar.MONTH)
    }

    fun shiftYearMonth(year: Int, monthZeroBased: Int, deltaMonths: Int): Pair<Int, Int> {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthZeroBased)
            set(Calendar.DAY_OF_MONTH, 1)
            add(Calendar.MONTH, deltaMonths)
        }
        return cal.get(Calendar.YEAR) to cal.get(Calendar.MONTH)
    }

    fun monthPrefix(year: Int, monthZeroBased: Int): String {
        val mm = (monthZeroBased + 1).toString().padStart(2, '0')
        return "$year-$mm"
    }

    fun formatMonthTitle(year: Int, monthZeroBased: Int): String {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthZeroBased)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        return monthYearFormat.format(cal.time)
    }

    fun buildMonthGrid(year: Int, monthZeroBased: Int): List<CalendarDayCell> {
        val firstOfMonth = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthZeroBased)
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val firstDayOfWeek = firstOfMonth.get(Calendar.DAY_OF_WEEK) // Sunday = 1
        val leadingDays = firstDayOfWeek - Calendar.SUNDAY
        val daysInMonth = firstOfMonth.getActualMaximum(Calendar.DAY_OF_MONTH)
        val totalCells = if (leadingDays + daysInMonth > 35) 42 else 35

        val cursor = (firstOfMonth.clone() as Calendar).apply {
            add(Calendar.DAY_OF_MONTH, -leadingDays)
        }
        return buildList(totalCells) {
            repeat(totalCells) {
                val cellYear = cursor.get(Calendar.YEAR)
                val cellMonth = cursor.get(Calendar.MONTH)
                val cellDay = cursor.get(Calendar.DAY_OF_MONTH)
                add(
                    CalendarDayCell(
                        dateKey = keyFormat.format(cursor.time),
                        dayNumber = cellDay,
                        inCurrentMonth = cellYear == year && cellMonth == monthZeroBased,
                    ),
                )
                cursor.add(Calendar.DAY_OF_MONTH, 1)
            }
        }
    }
}

object ShareHelpers {
    fun shareText(context: Context, subject: String, body: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, body)
        }
        context.startActivity(Intent.createChooser(intent, subject))
    }
}
