package com.sujoy.aashraysetusuperadmin.Presentation.State.Auth

import com.sujoy.aashraysetusuperadmin.Domain.model.StaffUser

data class LoginState(
    val isLoading: Boolean = false,
    val error: String = "",
    val user: StaffUser? = null
)