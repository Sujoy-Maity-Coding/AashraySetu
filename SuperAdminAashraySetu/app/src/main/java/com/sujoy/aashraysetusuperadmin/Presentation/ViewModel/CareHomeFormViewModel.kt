package com.sujoy.aashraysetusuperadmin.Presentation.ViewModel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.sujoy.aashraysetusuperadmin.Common.ResultState
import com.sujoy.aashraysetusuperadmin.Domain.UseCase.CareHome.GetCareHomeByIdUseCase
import com.sujoy.aashraysetusuperadmin.Domain.UseCase.CareHome.SaveCareHomeUseCase
import com.sujoy.aashraysetusuperadmin.Domain.model.HomeForm
import com.sujoy.aashraysetusuperadmin.Presentation.Navigation.SuperAdminRoutes
import com.sujoy.aashraysetusuperadmin.Presentation.State.CareHome.CareHomeFormState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CareHomeFormViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getCareHomeByIdUseCase: GetCareHomeByIdUseCase,
    private val saveCareHomeUseCase: SaveCareHomeUseCase
) : ViewModel() {

    private val careHomeId: String? =
        savedStateHandle
            .toRoute<SuperAdminRoutes.CareHomeFormScreen>()
            .careHomeId

    private val _state = MutableStateFlow(
        CareHomeFormState(isEdit = careHomeId != null)
    )
    val state: StateFlow<CareHomeFormState> = _state.asStateFlow()

    init {
        if (careHomeId != null) {
            loadHome(careHomeId)
        }
    }

    private fun loadHome(id: String) {
        viewModelScope.launch {
            getCareHomeByIdUseCase(id).collect { result ->
                when (result) {
                    is ResultState.Loading ->
                        _state.update { it.copy(isLoadingHome = true) }

                    is ResultState.Success -> {
                        val home = result.data
                        _state.update {
                            it.copy(
                                isLoadingHome = false,
                                form = HomeForm(
                                    name = home.name,
                                    type = home.type,
                                    address = home.address,
                                    phone = home.phone,
                                    location = "${home.latitude}, ${home.longitude}",
                                    monthlyFee =
                                    if (home.monthlyFee <= 0.0) ""
                                    else home.monthlyFee.toLong().toString(),
                                    facilities = home.facilities.joinToString(", "),
                                    verified = home.verified
                                )
                            )
                        }
                    }

                    is ResultState.Error ->
                        _state.update {
                            it.copy(isLoadingHome = false, error = result.message)
                        }
                }
            }
        }
    }

    fun onFormChange(transform: (HomeForm) -> HomeForm) {
        _state.update { it.copy(form = transform(it.form), error = "") }
    }

    fun save() {
        if (_state.value.isSaving) return

        viewModelScope.launch {
            saveCareHomeUseCase(careHomeId, _state.value.form).collect { result ->
                when (result) {
                    is ResultState.Loading ->
                        _state.update { it.copy(isSaving = true, error = "") }

                    is ResultState.Success ->
                        _state.update { it.copy(isSaving = false, saved = true) }

                    is ResultState.Error ->
                        _state.update {
                            it.copy(isSaving = false, error = result.message)
                        }
                }
            }
        }
    }
}