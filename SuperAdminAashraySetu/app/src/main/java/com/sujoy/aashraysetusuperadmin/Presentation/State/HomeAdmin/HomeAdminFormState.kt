package com.sujoy.aashraysetusuperadmin.Presentation.State.HomeAdmin

import com.sujoy.aashraysetusuperadmin.Domain.model.CareHome

data class CreatedAccount(
    val email: String,
    val password: String,
    val homeName: String
)

data class HomeAdminFormState(
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val careHomeId: String = "",
    val homes: List<CareHome> = emptyList(),
    val isSaving: Boolean = false,
    val error: String = "",
    val created: CreatedAccount? = null
)