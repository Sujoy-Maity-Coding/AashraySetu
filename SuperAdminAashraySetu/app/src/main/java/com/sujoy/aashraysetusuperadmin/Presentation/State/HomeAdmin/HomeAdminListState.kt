package com.sujoy.aashraysetusuperadmin.Presentation.State.HomeAdmin

import com.sujoy.aashraysetusuperadmin.Domain.model.StaffUser

data class HomeAdminListState(
    val isLoading: Boolean = false,
    val admins: List<StaffUser> = emptyList(),
    val homeNames: Map<String, String> = emptyMap(),
    val busyUid: String? = null,
    val actionMessage: String = "",
    val error: String = ""
)