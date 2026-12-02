package com.sujoy.aashraysetuadmin.Presentation.ViewModel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.sujoy.aashraysetuadmin.Common.ResultState
import com.sujoy.aashraysetuadmin.Domain.UseCase.Resident.DischargeResidentUseCase
import com.sujoy.aashraysetuadmin.Domain.UseCase.Resident.ObserveResidentsUseCase
import com.sujoy.aashraysetuadmin.Presentation.Navigation.HomeAdminRoutes
import com.sujoy.aashraysetuadmin.Presentation.State.Resident.ResidentListState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ResidentListViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val observeResidentsUseCase: ObserveResidentsUseCase,
    private val dischargeResidentUseCase: DischargeResidentUseCase
) : ViewModel() {

    private val careHomeId: String =
        savedStateHandle
            .toRoute<HomeAdminRoutes.ResidentListScreen>()
            .careHomeId

    private val _state = MutableStateFlow(ResidentListState())
    val state: StateFlow<ResidentListState> = _state.asStateFlow()

    private var job: Job? = null

    init {
        load()
    }

    fun load() {
        job?.cancel()

        job = viewModelScope.launch {
            observeResidentsUseCase(careHomeId).collect { result ->
                when (result) {
                    is ResultState.Loading ->
                        _state.update { it.copy(isLoading = true, error = "") }

                    is ResultState.Success ->
                        _state.update {
                            it.copy(
                                isLoading = false,
                                residents = result.data,
                                error = ""
                            )
                        }

                    is ResultState.Error ->
                        _state.update {
                            it.copy(isLoading = false, error = result.message)
                        }
                }
            }
        }
    }

    fun setShowDischarged(value: Boolean) {
        _state.update { it.copy(showDischarged = value) }
    }

    fun discharge(residentId: String, note: String) {
        if (_state.value.busyId != null) return

        viewModelScope.launch {
            dischargeResidentUseCase(careHomeId, residentId, note)
                .collect { result ->
                    when (result) {
                        is ResultState.Loading ->
                            _state.update {
                                it.copy(busyId = residentId, message = "")
                            }

                        is ResultState.Success ->
                            _state.update {
                                it.copy(
                                    busyId = null,
                                    message = "Resident discharged. The bed is free again."
                                )
                            }

                        is ResultState.Error ->
                            _state.update {
                                it.copy(busyId = null, message = result.message)
                            }
                    }
                }
        }
    }

    fun clearMessage() {
        _state.update { it.copy(message = "") }
    }
}