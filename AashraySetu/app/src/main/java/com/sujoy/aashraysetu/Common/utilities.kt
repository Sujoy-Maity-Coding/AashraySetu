package com.sujoy.aashraysetu.Common

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

fun formatDistance(km: Double): String =
    if (km < 1.0) {
        "${(km * 1000).roundToInt()} m away"
    } else {
        String.format(Locale.US, "%.1f km away", km)
    }

fun formatFee(monthlyFee: Double): String =
    if (monthlyFee <= 0.0) "Free" else "₹${monthlyFee.toLong()} / month"

/** Returns null when the home has never been inspected. */
fun inspectionDaysAgo(
    lastInspectionAt: Long,
    now: Long = System.currentTimeMillis()
): Int? =
    if (lastInspectionAt <= 0L) {
        null
    } else {
        ((now - lastInspectionAt) / 86_400_000L).toInt().coerceAtLeast(0)
    }

fun formatDate(millis: Long): String =
    SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(millis))

fun formatDateTime(millis: Long): String =
    SimpleDateFormat("hh:mm a, dd MMM yyyy", Locale.getDefault()).format(Date(millis))