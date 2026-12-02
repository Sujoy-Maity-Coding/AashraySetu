package com.sujoy.aashraysetuinspector.Common

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private val IST: TimeZone = TimeZone.getTimeZone("Asia/Kolkata")

fun formatDate(millis: Long): String {
    val format = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    format.timeZone = IST
    return format.format(Date(millis))
}

/** For example: 11:30 AM, 10 Nov 2026 (India time). */
fun formatDateTime(millis: Long): String {
    val format = SimpleDateFormat("hh:mm a, dd MMM yyyy", Locale.getDefault())
    format.timeZone = IST
    return format.format(Date(millis))
}

/** For example: "Due in 3 days", "Due today" or "Overdue by 2 days". */
fun deadlineText(
    deadlineAt: Long,
    now: Long = System.currentTimeMillis()
): String {
    val diff = deadlineAt - now
    val days = (kotlin.math.abs(diff) / 86_400_000L).toInt()

    return if (diff < 0) {
        val late = maxOf(days, 1)
        "Overdue by $late " + if (late == 1) "day" else "days"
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