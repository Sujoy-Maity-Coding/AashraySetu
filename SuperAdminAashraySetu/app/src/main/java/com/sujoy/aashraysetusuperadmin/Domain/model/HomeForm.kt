package com.sujoy.aashraysetusuperadmin.Domain.model

object HomeType {
    const val OLD_AGE = "OLD_AGE"
    const val ORPHAN = "ORPHAN"

    val ALL = listOf(OLD_AGE, ORPHAN)

    fun label(value: String): String =
        if (value == ORPHAN) "Orphan ashram" else "Old age home"
}

/** Raw text exactly as typed on the form. */
data class HomeForm(
    val name: String = "",
    val type: String = HomeType.OLD_AGE,
    val address: String = "",
    val phone: String = "",
    val location: String = "",       // "22.5867, 88.4171"
    val monthlyFee: String = "",     // empty = free
    val facilities: String = "",     // "Meals, Yoga, Medical Care"
    val verified: Boolean = true
)

/** Cleaned and checked values, ready to save. */
data class HomeInput(
    val name: String,
    val type: String,
    val address: String,
    val phone: String,
    val latitude: Double,
    val longitude: Double,
    val monthlyFee: Double,
    val facilities: List<String>,
    val verified: Boolean
)