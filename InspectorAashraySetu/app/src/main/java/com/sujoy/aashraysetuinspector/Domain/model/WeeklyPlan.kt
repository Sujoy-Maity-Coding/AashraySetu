package com.sujoy.aashraysetuinspector.Domain.model

enum class InspectionStatus {
    NEVER,      // never inspected
    OVERDUE,    // last inspected more than 7 days ago
    DUE_SOON,   // inspected 5 to 7 days ago
    OK          // inspected less than 5 days ago
}

data class HomeTask(
    val home: CareHome,
    val status: InspectionStatus,
    val daysSince: Int?,
    val daysLeft: Int?
)

data class WeeklyPlan(
    val tasks: List<HomeTask> = emptyList(),
    val needNow: Int = 0,
    val dueSoon: Int = 0,
    val upToDate: Int = 0
)