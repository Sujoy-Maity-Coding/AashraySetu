package com.sujoy.aashraysetuadmin.Domain.model

data class VisitCode(
    val code: String = "",
    val expiresAt: Long = 0L,
    val generatedAt: Long = 0L
)