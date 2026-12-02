package com.sujoy.aashraysetusuperadmin.Presentation.State.Dashboard

import com.sujoy.aashraysetusuperadmin.Domain.model.CareHome
import com.sujoy.aashraysetusuperadmin.Domain.model.DashboardStats
import com.sujoy.aashraysetusuperadmin.Domain.model.StaffUser

data class DashboardState(
    val isLoading: Boolean = true,
    val homes: List<CareHome> = emptyList(),
    val admins: List<StaffUser> = emptyList(),
    val inspectors: List<StaffUser> = emptyList(),
    val homesLoaded: Boolean = false,
    val adminsLoaded: Boolean = false,
    val inspectorsLoaded: Boolean = false,
    val stats: DashboardStats = DashboardStats(),
    val error: String = ""
)