package com.sujoy.aashraysetuinspector.Domain.model

/** A saved inspection, as read back from the database. */
data class InspectionRecord(
    val id: String = "",
    val careHomeId: String = "",
    val careHomeName: String = "",
    val inspectorName: String = "",
    val gpsAccuracy: Double = 0.0,
    val distanceMeters: Long = 0L,
    val submittedAt: Long = 0L,
    val scores: Map<String, Long> = emptyMap(),
    val comments: Map<String, String> = emptyMap(),
    val remarks: String = "",
    val totalScore: Double = 0.0
)