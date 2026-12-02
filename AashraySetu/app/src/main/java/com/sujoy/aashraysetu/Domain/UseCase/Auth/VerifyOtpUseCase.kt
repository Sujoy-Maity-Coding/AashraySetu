package com.sujoy.aashraysetu.Domain.UseCase.Auth

import com.sujoy.aashraysetu.Domain.repo.AuthRepo
import javax.inject.Inject

class VerifyOtpUseCase @Inject constructor(
    private val repo: AuthRepo
) {
    operator fun invoke(
        verificationId: String,
        otp: String
    ) = repo.verifyOtp(verificationId, otp)
}