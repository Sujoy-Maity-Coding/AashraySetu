package com.sujoy.aashraysetuadmin.Domain.model

object ResidentGender {
    const val MALE = "MALE"
    const val FEMALE = "FEMALE"
    const val OTHER = "OTHER"

    val ALL = listOf(MALE, FEMALE, OTHER)

    fun label(value: String): String = when (value) {
        MALE -> "Male"
        FEMALE -> "Female"
        OTHER -> "Other"
        else -> value
    }
}

object ResidentStatus {
    const val ACTIVE = "ACTIVE"
    const val DISCHARGED = "DISCHARGED"
}

data class Resident(
    val id: String = "",
    val careHomeId: String = "",
    val name: String = "",
    val age: Int = 0,
    val gender: String = "",
    val careNeed: String = CareNeed.INDEPENDENT,
    val roomId: String = "",
    val familyUid: String = "",
    val familyName: String = "",
    val familyPhone: String = "",
    val enquiryId: String = "",
    val notes: String = "",
    val status: String = ResidentStatus.ACTIVE,
    val admittedAt: Long = 0L,
    val dischargedAt: Long = 0L,
    val dischargeNote: String = ""
)

data class AdmitInput(
    val careHomeId: String,
    val enquiryId: String?,
    val name: String,
    val age: Int,
    val gender: String,
    val careNeed: String,
    val roomId: String,
    val familyUid: String,
    val familyName: String,
    val familyPhone: String,
    val notes: String
)