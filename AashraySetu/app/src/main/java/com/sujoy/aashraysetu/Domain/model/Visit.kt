package com.sujoy.aashraysetu.Domain.model

data class Visit(
    val id: String = "",
    val careHomeId: String = "",
    val careHomeName: String = "",
    val familyUid: String = "",
    val visitedAt: Long = 0L,
    val method: String = "CODE",
    val visitCode: String = ""
)