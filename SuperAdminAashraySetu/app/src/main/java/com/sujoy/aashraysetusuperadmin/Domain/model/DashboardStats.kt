package com.sujoy.aashraysetusuperadmin.Domain.model

data class AttentionItem(
    val homeId: String,
    val homeName: String,
    val issues: List<String>
)

data class DashboardStats(
    val totalHomes: Int = 0,
    val verifiedHomes: Int = 0,
    val oldAgeHomes: Int = 0,
    val orphanHomes: Int = 0,
    val totalBeds: Int = 0,
    val freeBeds: Int = 0,
    val occupancyPercent: Int = 0,
    val totalAdmins: Int = 0,
    val activeAdmins: Int = 0,
    val disabledAdmins: Int = 0,
    val activeInspectors: Int = 0,
    val homesWithoutInspector: Int = 0,
    val overdueInspections: Int = 0,
    val neverInspected: Int = 0,
    val attention: List<AttentionItem> = emptyList()
)