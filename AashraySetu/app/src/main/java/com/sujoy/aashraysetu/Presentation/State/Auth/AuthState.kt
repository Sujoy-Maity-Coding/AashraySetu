package com.sujoy.aashraysetu.Presentation.State.Auth

import com.sujoy.aashraysetu.Domain.model.FamilyUser

data class SendOtpState(
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val verificationId: String = "",
    val error: String = ""
)

data class VerifyOtpState(
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val user: FamilyUser? = null,
    val error: String = ""
)