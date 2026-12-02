package com.sujoy.aashraysetuinspector.Presentation.ViewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sujoy.aashraysetuinspector.Common.ResultState
import com.sujoy.aashraysetuinspector.Domain.UseCase.Action.ObserveActionsUseCase
import com.sujoy.aashraysetuinspector.Domain.UseCase.CareHome.ObserveAssignedHomesUseCase
import com.sujoy.aashraysetuinspector.Domain.UseCase.Plan.BuildWeeklyPlanUseCase
import com.sujoy.aashraysetuinspector.Domain.model.ActionStatus
import com.sujoy.aashraysetuinspector.Domain.model.CareHome
import com.sujoy.aashraysetuinspector.Presentation.State.Plan.PlanState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val observeAssignedHomesUseCase: ObserveAssignedHomesUseCase,
    private val buildWeeklyPlanUseCase: BuildWeeklyPlanUseCase,
    private val observeActionsUseCase: ObserveActionsUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(PlanState())
    val state: StateFlow<PlanState> = _state.asStateFlow()

    private var startedFor: List<String>? = null
    private var homes: List<CareHome> = emptyList()
    private var loaded = false
    private var job: Job? = null
    private var actionsJob: Job? = null
    private var tickJob: Job? = null

    fun start(homeIds: List<String>) {
        if (startedFor == homeIds) return

        startedFor = homeIds
        loaded = false
        job?.cancel()
        actionsJob?.cancel()
        tickJob?.cancel()

        _state.update { it.copy(isLoading = true, error = "") }

        job = viewModelScope.launch {
            observeAssignedHomesUseCase(homeIds).collect { result ->
                when (result) {
                    is ResultState.Loading -> Unit

                    is ResultState.Success -> {
                        homes = result.data
                        loaded = true
                        publish()
                    }

                    is ResultState.Error ->
                        _state.update {
                            it.copy(isLoading = false, error = result.message)
                        }
                }
            }
        }

        actionsJob = viewModelScope.launch {
            observeActionsUseCase(homeIds).collect { result ->
                if (result is ResultState.Success) {
                    _state.update {
                        it.copy(
                            fixesToVerify = result.data.count { action ->
                                action.status == ActionStatus.RESPONDED
                            }
                        )
                    }
                }
            }
        }

        // Re-check the plan every minute, so statuses change at midnight too.
        tickJob = viewModelScope.launch {
            while (true) {
                delay(60_000)
                if (loaded) publish()
            }
        }
    }

    fun retry() {
        val ids = startedFor ?: return
        startedFor = null
        start(ids)
    }

    private fun publish() {
        _state.update {
            it.copy(
                isLoading = false,
                plan = buildWeeklyPlanUseCase(homes),
                error = ""
            )
        }
    }
}