package com.sujoy.aashraysetusuperadmin.Presentation.State.Inspector

import com.sujoy.aashraysetusuperadmin.Domain.model.CareHome
import com.sujoy.aashraysetusuperadmin.Domain.model.StaffUser

data class InspectorListState(
    val isLoading: Boolean = true,
    val inspectors: List<StaffUser> = emptyList(),
    val homes: List<CareHome> = emptyList(),
    val busyUid: String? = null,
    val message: String = "",
    val error: String = ""
)