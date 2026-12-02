package com.sujoy.aashraysetu.Domain.model

enum class EngagementLevel(val label: String) {
    NOT_STARTED("Not started yet"),
    NEEDS_REMINDER("Needs a gentle reminder"),
    OCCASIONAL("Occasionally engaged"),
    HIGH("Highly engaged")
}

data class EngagementScore(
    val score: Double = 0.0,                 // 0 to 5
    val level: EngagementLevel = EngagementLevel.NOT_STARTED,
    val message: String = "",
    val visitsInWindow: Int = 0,
    val activeWeeks: Int = 0,
    val windowWeeks: Int = 8,
    val lastVisitAt: Long = 0L,
    val daysSinceLastVisit: Int? = null
)