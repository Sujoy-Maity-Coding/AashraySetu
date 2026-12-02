package com.sujoy.aashraysetuinspector.Domain.model

data class GpsFix(
    val latitude: Double,
    val longitude: Double,
    val accuracyMeters: Double
)

data class CheckInResult(
    val verified: Boolean,
    val distanceMeters: Int,
    val message: String
)

data class InspectionInput(
    val careHomeId: String,
    val careHomeName: String,
    val gpsLat: Double,
    val gpsLng: Double,
    val gpsAccuracy: Double,
    val distanceMeters: Int,
    val startedAt: Long,
    val scores: Map<String, Int>,
    val comments: Map<String, String>,
    val remarks: String
)

object InspectionScoring {

    /** Average of all scores, rounded to 2 decimals. */
    fun average(scores: Map<String, Int>): Double {
        if (scores.isEmpty()) return 0.0

        val raw = scores.values.sum().toDouble() / scores.size

        return Math.round(raw * 100) / 100.0
    }
}