package com.sujoy.aashraysetusuperadmin.Domain.model

data class CareHome(
    val id: String = "",
    val name: String = "",
    val type: String = "OLD_AGE",
    val address: String = "",
    val phone: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val trustScore: Double = 0.0,
    val inspectionScore: Double = 0.0,
    val reviewRating: Double = 0.0,
    val reviewCount: Int = 0,
    val complaintResolutionPercent: Double = 0.0,
    val lastInspectionAt: Long = 0L,
    val totalBeds: Int = 0,
    val availableBeds: Int = 0,
    val monthlyFee: Double = 0.0,
    val imageUrl: String = "",
    val facilities: List<String> = emptyList(),
    val verified: Boolean = false
)