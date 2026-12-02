package com.sujoy.aashraysetu.Domain.model

data class Review(
    val id: String = "",
    val careHomeId: String = "",
    val familyUid: String = "",
    val reviewerName: String = "",
    val rating: Int = 0,
    val comment: String = "",
    val visitId: String = "",
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L
)