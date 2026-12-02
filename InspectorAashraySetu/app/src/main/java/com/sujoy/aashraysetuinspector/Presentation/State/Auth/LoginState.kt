package com.sujoy.aashraysetuinspector.Presentation.State.Auth

import com.sujoy.aashraysetuinspector.Domain.model.StaffUser

data class LoginState(
    val isLoading: Boolean = false,
    val error: String = "",
    val user: StaffUser? = null
)