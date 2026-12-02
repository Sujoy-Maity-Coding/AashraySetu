package com.sujoy.aashraysetusuperadmin.Presentation.ViewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sujoy.aashraysetusuperadmin.Common.ResultState
import com.sujoy.aashraysetusuperadmin.Domain.UseCase.Auth.GetCurrentUserUseCase
import com.sujoy.aashraysetusuperadmin.Domain.UseCase.Auth.LoginUseCase
import com.sujoy.aashraysetusuperadmin.Domain.UseCase.Auth.LogoutUseCase
import com.sujoy.aashraysetusuperadmin.Presentation.State.Auth.AuthSessionState
import com.sujoy.aashraysetusuperadmin.Presentation.State.Auth.LoginState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase,
    private val getCurrentUserUseCase: GetCurrentUserUseCase,
    private val logoutUseCase: LogoutUseCase
) : ViewModel() {

    private val _authSessionState =
        MutableStateFlow<AuthSessionState>(AuthSessionState.Loading)
    val authSessionState: StateFlow<AuthSessionState> =
        _authSessionState.asStateFlow()

    private val _loginState = MutableStateFlow(LoginState())
    val loginState: StateFlow<LoginState> = _loginState.asStateFlow()

    fun restoreSession() {
        viewModelScope.launch {
            getCurrentUserUseCase().collect { result ->
                when (result) {
                    is ResultState.Loading ->
                        _authSessionState.value = AuthSessionState.Loading

                    is ResultState.Success -> {
                        val user = result.data
                        _authSessionState.value =
                            if (user == null) {
                                AuthSessionState.Unauthenticated
                            } else {
                                AuthSessionState.Authenticated(user)
                            }
                    }

                    is ResultState.Error ->
                        _authSessionState.value =
                            AuthSessionState.Error(result.message)
                }
            }
        }
    }

    fun login(email: String, password: String) {
        if (_loginState.value.isLoading) return

        viewModelScope.launch {
            loginUseCase(email, password).collect { result ->
                when (result) {
                    is ResultState.Loading ->
                        _loginState.value = LoginState(isLoading = true)

                    is ResultState.Success -> {
                        _loginState.value = LoginState(user = result.data)
                        _authSessionState.value =
                            AuthSessionState.Authenticated(result.data)
                    }

                    is ResultState.Error ->
                        _loginState.value = LoginState(error = result.message)
                }
            }
        }
    }

    fun logout() {
        logoutUseCase()
        _loginState.value = LoginState()
        _authSessionState.value = AuthSessionState.Unauthenticated
    }
}