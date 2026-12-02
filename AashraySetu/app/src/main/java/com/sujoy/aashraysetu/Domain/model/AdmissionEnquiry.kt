package com.sujoy.aashraysetu.Domain.model

object CareNeed {
    const val INDEPENDENT = "INDEPENDENT"
    const val DAILY_HELP = "DAILY_HELP"
    const val MEDICAL_CARE = "MEDICAL_CARE"

    val ALL = listOf(INDEPENDENT, DAILY_HELP, MEDICAL_CARE)

    fun label(value: String): String = when (value) {
        INDEPENDENT -> "Independent"
        DAILY_HELP -> "Needs daily help"
        MEDICAL_CARE -> "Needs medical care"
        else -> value
    }
}

object EnquiryStatus {
    const val PENDING = "PENDING"
    const val MEETING_SCHEDULED = "MEETING_SCHEDULED"
    const val ADMITTED = "ADMITTED"
    const val DECLINED = "DECLINED"
    const val DISCHARGED = "DISCHARGED"

    /** The family never sees these. After a discharge the card resets. */
    val HIDDEN_FROM_FAMILY = listOf(DISCHARGED)

    fun label(value: String): String = when (value) {
        PENDING -> "Pending"
        MEETING_SCHEDULED -> "Meeting scheduled"
        ADMITTED -> "Admitted"
        DECLINED -> "Declined"
        else -> value
    }
}

data class AdmissionEnquiry(
    val id: String = "",
    val careHomeId: String = "",
    val careHomeName: String = "",
    val familyUid: String = "",
    val familyName: String = "",
    val familyPhone: String = "",
    val parentName: String = "",
    val parentAge: Int = 0,
    val careNeed: String = CareNeed.INDEPENDENT,
    val monthlyBudget: Double = 0.0,
    val notes: String = "",
    val elderConsent: Boolean = false,
    val status: String = EnquiryStatus.PENDING,
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L,
    val meetingAt: Long = 0L,
    val adminNote: String = ""
)

/** What the family fills in on the form. */
data class NewEnquiry(
    val careHomeId: String,
    val careHomeName: String,
    val parentName: String,
    val parentAge: Int,
    val careNeed: String,
    val monthlyBudget: Double,
    val notes: String,
    val elderConsent: Boolean
)