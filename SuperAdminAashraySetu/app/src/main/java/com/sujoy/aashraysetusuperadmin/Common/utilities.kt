package com.sujoy.aashraysetusuperadmin.Common

fun formatFee(monthlyFee: Double): String =
    if (monthlyFee <= 0.0) "Free" else "₹${monthlyFee.toLong()} / month"

fun generatePassword(length: Int = 10): String {
    val chars = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnpqrstuvwxyz23456789"
    val random = java.security.SecureRandom()

    return (1..length)
        .map { chars[random.nextInt(chars.length)] }
        .joinToString("")
}