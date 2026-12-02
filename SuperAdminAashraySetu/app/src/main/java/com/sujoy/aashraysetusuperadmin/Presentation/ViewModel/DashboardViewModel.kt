package com.sujoy.aashraysetusuperadmin.Presentation.ViewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sujoy.aashraysetusuperadmin.Common.ResultState
import com.sujoy.aashraysetusuperadmin.Domain.UseCase.CareHome.GetCareHomesUseCase
import com.sujoy.aashraysetusuperadmin.Domain.UseCase.Dashboard.CalculateDashboardStatsUseCase
import com.sujoy.aashraysetusuperadmin.Domain.UseCase.HomeAdmin.GetHomeAdminsUseCase
import com.sujoy.aashraysetusuperadmin.Domain.UseCase.Inspector.GetInspectorsUseCase
import com.sujoy.aashraysetusuperadmin.Presentation.State.Dashboard.DashboardState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val getCareHomesUseCase: GetCareHomesUseCase,
    private val getHomeAdminsUseCase: GetHomeAdminsUseCase,
    private val getInspectorsUseCase: GetInspectorsUseCase,
    private val calculateDashboardStatsUseCase: CalculateDashboardStatsUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(DashboardState())
    val state: StateFlow<DashboardState> = _state.asStateFlow()

    private var homesJob: Job? = null
    private var adminsJob: Job? = null
    private var inspectorsJob: Job? = null

    init {
        load()
    }

    fun load() {
        homesJob?.cancel()
        adminsJob?.cancel()
        inspectorsJob?.cancel()

        _state.update {
            it.copy(
                isLoading = true,
                homesLoaded = false,
                adminsLoaded = false,
                inspectorsLoaded = false,
                error = ""
            )
        }

        homesJob = viewModelScope.launch {
            getCareHomesUseCase().collect { result ->
                when (result) {
                    is ResultState.Loading -> Unit

                    is ResultState.Success ->
                        _state.update {
                            rebuild(
                                it.copy(
                                    homes = result.data,
                                    homesLoaded = true,
                                    error = ""
                                )
                            )
                        }

                    is ResultState.Error ->
                        _state.update {
                            it.copy(isLoading = false, error = result.message)
                        }
                }
            }
        }

        adminsJob = viewModelScope.launch {
            getHomeAdminsUseCase().collect { result ->
                when (result) {
                    is ResultState.Loading -> Unit

                    is ResultState.Success ->
                        _state.update {
                            rebuild(
                                it.copy(
                                    admins = result.data,
                                    adminsLoaded = true,
                                    error = ""
                                )
                            )
                        }

                    is ResultState.Error ->
                        _state.update {
                            it.copy(isLoading = false, error = result.message)
                        }
                }
            }
        }

        inspectorsJob = viewModelScope.launch {
            getInspectorsUseCase().collect { result ->
                when (result) {
                    is ResultState.Loading -> Unit

                    is ResultState.Success ->
                        _state.update {
                            rebuild(
                                it.copy(
                                    inspectors = result.data,
                                    inspectorsLoaded = true,
                                    error = ""
                                )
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

    private fun rebuild(state: DashboardState): DashboardState =
        state.copy(
            stats = calculateDashboardStatsUseCase(
                state.homes,
                state.admins,
                state.inspectors
            ),
            isLoading = !(state.homesLoaded &&
                    state.adminsLoaded &&
                    state.inspectorsLoaded)
        )
}