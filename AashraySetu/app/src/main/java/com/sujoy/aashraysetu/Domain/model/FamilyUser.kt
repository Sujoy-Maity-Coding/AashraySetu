package com.sujoy.aashraysetu.Domain.model

data class FamilyUser(
    val uid: String = "",
    val phoneNumber: String = "",
    val name: String = "",
    val role: String = "FAMILY",
    val preferredLanguage: String = "en",
    val createdAt: Long = System.currentTimeMillis()
)