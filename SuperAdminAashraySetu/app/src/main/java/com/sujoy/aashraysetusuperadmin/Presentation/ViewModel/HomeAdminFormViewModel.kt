package com.sujoy.aashraysetusuperadmin.Presentation.ViewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sujoy.aashraysetusuperadmin.Common.ResultState
import com.sujoy.aashraysetusuperadmin.Common.generatePassword
import com.sujoy.aashraysetusuperadmin.Domain.UseCase.CareHome.GetCareHomesUseCase
import com.sujoy.aashraysetusuperadmin.Domain.UseCase.HomeAdmin.CreateHomeAdminUseCase
import com.sujoy.aashraysetusuperadmin.Domain.model.NewHomeAdmin
import com.sujoy.aashraysetusuperadmin.Presentation.State.HomeAdmin.CreatedAccount
import com.sujoy.aashraysetusuperadmin.Presentation.State.HomeAdmin.HomeAdminFormState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeAdminFormViewModel @Inject constructor(
    private val getCareHomesUseCase: GetCareHomesUseCase,
    private val createHomeAdminUseCase: CreateHomeAdminUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(HomeAdminFormState())
    val state: StateFlow<HomeAdminFormState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            getCareHomesUseCase().collect { result ->
                when (result) {
                    is ResultState.Loading -> Unit

                    is ResultState.Success ->
                        _state.update { it.copy(homes = result.data) }

                    is ResultState.Error ->
                        _state.update { it.copy(error = result.message) }
                }
            }
        }
    }

    fun onNameChange(value: String) =
        _state.update { it.copy(name = value.take(80), error = "") }

    fun onEmailChange(value: String) =
        _state.update { it.copy(email = value.take(100), error = "") }

    fun onPasswordChange(value: String) =
        _state.update { it.copy(password = value.take(64), error = "") }

    fun onGeneratePassword() =
        _state.update { it.copy(password = generatePassword(), error = "") }

    fun onHomeSelected(careHomeId: String) =
        _state.update { it.copy(careHomeId = careHomeId, error = "") }

    fun save() {
        val current = _state.value

        if (current.isSaving) return

        viewModelScope.launch {
            createHomeAdminUseCase(
                NewHomeAdmin(
                    name = current.name,
                    email = current.email,
                    password = current.password,
                    careHomeId = current.careHomeId
                )
            ).collect { result ->
                when (result) {
                    is ResultState.Loading ->
                        _state.update { it.copy(isSaving = true, error = "") }

                    is ResultState.Success ->
                        _state.update {
                            it.copy(
                                isSaving = false,
                                created = CreatedAccount(
                                    email = current.email.trim().lowercase(),
                                    password = current.password,
                                    homeName = current.homes
                                        .firstOrNull { h -> h.id == current.careHomeId }
                                        ?.name.orEmpty()
                                )
                            )
                        }

                    is ResultState.Error ->
                        _state.update {
                            it.copy(isSaving = false, error = result.message)
                        }
                }
            }
        }
    }
}