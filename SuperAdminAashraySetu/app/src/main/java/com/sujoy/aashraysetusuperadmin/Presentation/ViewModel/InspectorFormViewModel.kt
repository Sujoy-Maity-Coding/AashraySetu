package com.sujoy.aashraysetusuperadmin.Presentation.ViewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sujoy.aashraysetusuperadmin.Common.ResultState
import com.sujoy.aashraysetusuperadmin.Common.generatePassword
import com.sujoy.aashraysetusuperadmin.Domain.UseCase.CareHome.GetCareHomesUseCase
import com.sujoy.aashraysetusuperadmin.Domain.UseCase.Inspector.CreateInspectorUseCase
import com.sujoy.aashraysetusuperadmin.Domain.model.NewInspector
import com.sujoy.aashraysetusuperadmin.Presentation.State.Inspector.CreatedInspector
import com.sujoy.aashraysetusuperadmin.Presentation.State.Inspector.InspectorFormState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class InspectorFormViewModel @Inject constructor(
    private val getCareHomesUseCase: GetCareHomesUseCase,
    private val createInspectorUseCase: CreateInspectorUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(InspectorFormState())
    val state: StateFlow<InspectorFormState> = _state.asStateFlow()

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

    fun onHomeToggled(homeId: String) =
        _state.update {
            it.copy(
                selectedHomeIds =
                if (homeId in it.selectedHomeIds) it.selectedHomeIds - homeId
                else it.selectedHomeIds + homeId,
                error = ""
            )
        }

    fun save() {
        val current = _state.value

        if (current.isSaving) return

        viewModelScope.launch {
            createInspectorUseCase(
                NewInspector(
                    name = current.name,
                    email = current.email,
                    password = current.password,
                    assignedHomeIds = current.selectedHomeIds.toList()
                )
            ).collect { result ->
                when (result) {
                    is ResultState.Loading ->
                        _state.update { it.copy(isSaving = true, error = "") }

                    is ResultState.Success ->
                        _state.update {
                            it.copy(
                                isSaving = false,
                                created = CreatedInspector(
                                    email = current.email.trim().lowercase(),
                                    password = current.password,
                                    homeNames = current.homes
                                        .filter { h -> h.id in current.selectedHomeIds }
                                        .map { h -> h.name }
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