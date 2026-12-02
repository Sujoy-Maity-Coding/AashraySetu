package com.sujoy.aashraysetusuperadmin.Domain.model

data class NewInspector(
    val name: String,
    val email: String,
    val password: String,
    val assignedHomeIds: List<String>
)