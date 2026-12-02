
package com.sujoy.aashraysetu.Presentation.State.Auth

import com.sujoy.aashraysetu.Domain.model.FamilyUser

sealed interface AuthSessionState {

    data object Loading : AuthSessionState

    data object Unauthenticated : AuthSessionState

    data class Authenticated(
        val user: FamilyUser
    ) : AuthSessionState

    data class Error(
        val message: String
    ) : AuthSessionState
}
