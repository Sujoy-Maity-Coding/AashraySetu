package com.sujoy.aashraysetuinspector.Presentation.State.Auth

import com.sujoy.aashraysetuinspector.Domain.model.StaffUser

sealed class AuthSessionState {
    data object Loading : AuthSessionState()
    data object Unauthenticated : AuthSessionState()
    data class Authenticated(val user: StaffUser) : AuthSessionState()
    data class Error(val message: String) : AuthSessionState()
}