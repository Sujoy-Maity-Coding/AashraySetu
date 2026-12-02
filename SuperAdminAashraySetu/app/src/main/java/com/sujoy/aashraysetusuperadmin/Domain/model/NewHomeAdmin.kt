package com.sujoy.aashraysetusuperadmin.Domain.model

data class NewHomeAdmin(
    val name: String,
    val email: String,
    val password: String,
    val careHomeId: String
)