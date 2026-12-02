package com.sujoy.aashraysetusuperadmin.Domain.model

object StaffRole {
    const val SUPER_ADMIN = "SUPER_ADMIN"
    const val HOME_ADMIN = "HOME_ADMIN"
    const val INSPECTOR = "INSPECTOR"
}

data class StaffUser(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val role: String = "",
    val careHomeId: String = "",
    val assignedHomeIds: List<String> = emptyList(),
    val active: Boolean = true,
    val createdAt: Long = 0L
)