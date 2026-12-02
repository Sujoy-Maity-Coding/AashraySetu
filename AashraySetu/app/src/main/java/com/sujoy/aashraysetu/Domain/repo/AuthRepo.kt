package com.sujoy.aashraysetu.Domain.repo

import android.app.Activity
import com.sujoy.aashraysetu.Common.ResultState
import com.sujoy.aashraysetu.Domain.model.FamilyUser
import kotlinx.coroutines.flow.Flow

interface AuthRepo {

    fun sendOtp(
        activity: Activity,
        phoneNumber: String
    ): Flow<ResultState<String>>

    fun verifyOtp(
        verificationId: String,
        otp: String
    ): Flow<ResultState<FamilyUser>>

    fun getCurrentUser(): Flow<ResultState<FamilyUser>>

    fun logout()

    fun saveFamilyProfile(
        familyUser: FamilyUser
    ): Flow<ResultState<FamilyUser>>
}