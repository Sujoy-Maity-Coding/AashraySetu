package com.sujoy.aashraysetu.Presentation.ViewModel

import android.app.Activity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sujoy.aashraysetu.Common.ResultState
import com.sujoy.aashraysetu.Domain.UseCase.Auth.GetCurrentUserUseCase
import com.sujoy.aashraysetu.Domain.UseCase.Auth.LogoutUseCase
import com.sujoy.aashraysetu.Domain.UseCase.Auth.SaveFamilyProfileUseCase
import com.sujoy.aashraysetu.Domain.UseCase.Auth.SendOtpUseCase
import com.sujoy.aashraysetu.Domain.UseCase.Auth.VerifyOtpUseCase
import com.sujoy.aashraysetu.Domain.model.FamilyUser
import com.sujoy.aashraysetu.Presentation.State.Auth.AuthSessionState
import com.sujoy.aashraysetu.Presentation.State.Auth.SendOtpState
import com.sujoy.aashraysetu.Presentation.State.Auth.VerifyOtpState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val sendOtpUseCase: SendOtpUseCase,
    private val verifyOtpUseCase: VerifyOtpUseCase,
    private val getCurrentUserUseCase: GetCurrentUserUseCase,
    private val logoutUseCase: LogoutUseCase,
    private val saveFamilyProfileUseCase: SaveFamilyProfileUseCase
) : ViewModel() {

    private val _sendOtpState = MutableStateFlow(SendOtpState())
    val sendOtpState: StateFlow<SendOtpState> =
        _sendOtpState.asStateFlow()

    private val _verifyOtpState = MutableStateFlow(VerifyOtpState())
    val verifyOtpState: StateFlow<VerifyOtpState> =
        _verifyOtpState.asStateFlow()

    private val _saveProfileState =
        MutableStateFlow<ResultState<FamilyUser>?>(null)

    val saveProfileState: StateFlow<ResultState<FamilyUser>?> =
        _saveProfileState.asStateFlow()

    private val _authSessionState =
        MutableStateFlow<AuthSessionState>(AuthSessionState.Loading)

    val authSessionState: StateFlow<AuthSessionState> =
        _authSessionState.asStateFlow()

    fun sendOtp(
        activity: Activity,
        phoneNumber: String
    ) {
        viewModelScope.launch {
            sendOtpUseCase(activity, phoneNumber).collect { result ->
                _sendOtpState.value = when (result) {
                    is ResultState.Loading ->
                        SendOtpState(isLoading = true)

                    is ResultState.Success ->
                        SendOtpState(
                            isSuccess = true,
                            verificationId = result.data
                        )

                    is ResultState.Error ->
                        SendOtpState(error = result.message)
                }
            }
        }
    }

    fun verifyOtp(
        verificationId: String,
        otp: String
    ) {
        viewModelScope.launch {
            verifyOtpUseCase(verificationId, otp).collect { result ->
                _verifyOtpState.value = when (result) {
                    is ResultState.Loading ->
                        VerifyOtpState(isLoading = true)

                    is ResultState.Success ->
                        VerifyOtpState(
                            isSuccess = true,
                            user = result.data
                        )

                    is ResultState.Error ->
                        VerifyOtpState(error = result.message)
                }
            }
        }
    }

    fun getCurrentUser() {
        viewModelScope.launch {
            getCurrentUserUseCase().collect { result ->
                if (result is ResultState.Error) {
                    _verifyOtpState.value = VerifyOtpState(
                        error = result.message
                    )
                } else if (result is ResultState.Success) {
                    _verifyOtpState.value = VerifyOtpState(
                        isSuccess = true,
                        user = result.data
                    )
                }
            }
        }
    }

    fun logout() {
        logoutUseCase()
        resetStates()
    }

    fun resetSendOtpState() {
        _sendOtpState.value = SendOtpState()
    }

    fun resetVerifyOtpState() {
        _verifyOtpState.value = VerifyOtpState()
    }

    fun resetStates() {
        resetSendOtpState()
        resetVerifyOtpState()
    }

    fun saveFamilyProfile(familyUser: FamilyUser) {
        viewModelScope.launch {
            saveFamilyProfileUseCase(familyUser).collect { result ->
                _saveProfileState.value = result
            }
        }
    }

    fun resetSaveProfileState() {
        _saveProfileState.value = null
    }

    fun restoreSession() {
        viewModelScope.launch {
            getCurrentUserUseCase().collect { result ->
                _authSessionState.value = when (result) {
                    is ResultState.Loading ->
                        AuthSessionState.Loading

                    is ResultState.Success ->
                        AuthSessionState.Authenticated(result.data)

                    is ResultState.Error -> {
                        if (result.message == "No logged-in user found.") {
                            AuthSessionState.Unauthenticated
                        } else {
                            AuthSessionState.Error(result.message)
                        }
                    }
                }
            }
        }
    }
}