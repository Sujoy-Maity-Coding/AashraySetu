package com.sujoy.aashraysetu.Domain.model

data class CareHome(
    val id: String = "",
    val name: String = "",
    val type: String = "OLD_AGE",          // OLD_AGE or ORPHAN
    val address: String = "",
    val phone: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val trustScore: Double = 0.0,          // 0 to 5, public
    val inspectionScore: Double = 0.0,     // 0 to 5
    val reviewRating: Double = 0.0,        // 0 to 5
    val reviewCount: Int = 0,
    val complaintResolutionPercent: Double = 0.0, // 0 to 100
    val lastInspectionAt: Long = 0L,       // epoch millis, 0 = never
    val totalBeds: Int = 0,
    val availableBeds: Int = 0,
    val monthlyFee: Double = 0.0,          // 0 means free
    val imageUrl: String = "",
    val facilities: List<String> = emptyList(),
    val verified: Boolean = false
)