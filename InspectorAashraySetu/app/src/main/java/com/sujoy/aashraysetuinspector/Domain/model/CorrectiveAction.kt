package com.sujoy.aashraysetuinspector.Domain.model

object ActionStatus {
    const val OPEN = "OPEN"
    const val RESPONDED = "RESPONDED"
    const val VERIFIED = "VERIFIED"
}

data class CorrectiveAction(
    val id: String = "",
    val careHomeId: String = "",
    val careHomeName: String = "",
    val inspectionId: String = "",
    val category: String = "",
    val categoryTitle: String = "",
    val score: Int = 0,
    val issue: String = "",
    val status: String = ActionStatus.OPEN,
    val createdByName: String = "",
    val createdAt: Long = 0L,
    val deadlineAt: Long = 0L,
    val homeResponse: String = "",
    val respondedAt: Long = 0L,
    val inspectorNote: String = "",
    val verifiedAt: Long = 0L,
    val updatedAt: Long = 0L
)