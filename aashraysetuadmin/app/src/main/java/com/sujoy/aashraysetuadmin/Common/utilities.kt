package com.sujoy.aashraysetuadmin.Common

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private val IST: TimeZone = TimeZone.getTimeZone("Asia/Kolkata")

fun formatFee(monthlyFee: Double): String =
    if (monthlyFee <= 0.0) "Free" else "₹${monthlyFee.toLong()} / month"

fun inspectionText(
    lastInspectionAt: Long,
    now: Long = System.currentTimeMillis()
): String {
    if (lastInspectionAt <= 0L) return "Not inspected yet"

    val days = ((now - lastInspectionAt) / 86_400_000L).toInt().coerceAtLeast(0)

    return when (days) {
        0 -> "Inspected today"
        1 -> "Inspected 1 day ago"
        else -> "Inspected $days days ago"
    }
}

/** For example: 11:00 AM, 10 Nov 2026 (India time). */
fun formatDateTime(millis: Long): String {
    val format = SimpleDateFormat("hh:mm a, dd MMM yyyy", Locale.getDefault())
    format.timeZone = IST
    return format.format(Date(millis))
}

/** For example: 10 Nov 2026 (India time). */
fun formatDate(millis: Long): String {
    val format = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    format.timeZone = IST
    return format.format(Date(millis))
}

data class DayOption(
    val label: String,
    val startMillis: Long
)

/** Today and the next days, each with its midnight (India time). */
fun nextDays(
    count: Int = 8,
    now: Long = System.currentTimeMillis()
): List<DayOption> {
    val labelFormat = SimpleDateFormat("EEE, dd MMM", Locale.getDefault())
    labelFormat.timeZone = IST

    return (0 until count).map { offset ->
        val calendar = Calendar.getInstance(IST)
        calendar.timeInMillis = now
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        calendar.add(Calendar.DAY_OF_YEAR, offset)

        val start = calendar.timeInMillis

        DayOption(
            label = when (offset) {
                0 -> "Today"
                1 -> "Tomorrow"
                else -> labelFormat.format(Date(start))
            },
            startMillis = start
        )
    }
}

/** Meeting hours the admin can choose from (24-hour clock). */
val MEETING_HOURS = listOf(10, 11, 12, 15, 16, 17)

fun formatHour(hour: Int): String = when {
    hour == 0 -> "12:00 AM"
    hour < 12 -> "$hour:00 AM"
    hour == 12 -> "12:00 PM"
    else -> "${hour - 12}:00 PM"
}

/** For example: "Due in 3 days", "Due today" or "Overdue by 2 days". */
fun deadlineText(
    deadlineAt: Long,
    now: Long = System.currentTimeMillis()
): String {
    val diff = deadlineAt - now
    val days = (kotlin.math.abs(diff) / 86_400_000L).toInt()

    return if (diff < 0) {
        "Overdue by ${maxOf(days, 1)} " + if (maxOf(days, 1) == 1) "day" else "days"
    } else {
        when (days) {
            0 -> "Due today"
            1 -> "Due in 1 day"
            else -> "Due in $days days"
        }
    }
}

fun isOverdue(
    deadlineAt: Long,
    now: Long = System.currentTimeMillis()
): Boolean = deadlineAt < now