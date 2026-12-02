package com.sujoy.aashraysetu.Domain.UseCase.Auth

import android.app.Activity
import com.sujoy.aashraysetu.Domain.repo.AuthRepo
import javax.inject.Inject

class SendOtpUseCase @Inject constructor(
    private val repo: AuthRepo
) {
    operator fun invoke(
        activity: Activity,
        phoneNumber: String
    ) = repo.sendOtp(activity, phoneNumber)
}