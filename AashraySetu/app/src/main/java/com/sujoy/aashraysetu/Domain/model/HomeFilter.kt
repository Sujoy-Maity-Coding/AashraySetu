package com.sujoy.aashraysetu.Domain.model

enum class HomeSort {
    BEST_MATCH,
    NEAREST
}

data class HomeFilter(
    val type: String? = null,          // "OLD_AGE", "ORPHAN", or null for all
    val freeOnly: Boolean = false,
    val bedsAvailableOnly: Boolean = false,
    val minTrustScore: Double = 0.0,
    val sort: HomeSort = HomeSort.BEST_MATCH
)