package com.sujoy.aashraysetuadmin.Presentation.State.Auth

import com.sujoy.aashraysetuadmin.Domain.model.StaffUser

data class LoginState(
    val isLoading: Boolean = false,
    val error: String = "",
    val user: StaffUser? = null
)