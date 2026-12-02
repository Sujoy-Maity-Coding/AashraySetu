package com.sujoy.aashraysetuadmin.Presentation.ViewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sujoy.aashraysetuadmin.Common.ResultState
import com.sujoy.aashraysetuadmin.Domain.UseCase.CareHome.ObserveCareHomeUseCase
import com.sujoy.aashraysetuadmin.Domain.UseCase.VisitCode.GenerateVisitCodeUseCase
import com.sujoy.aashraysetuadmin.Domain.UseCase.VisitCode.ObserveVisitCodeUseCase
import com.sujoy.aashraysetuadmin.Presentation.State.Dashboard.HomeDashboardState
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
    private val observeCareHomeUseCase: ObserveCareHomeUseCase,
    private val observeVisitCodeUseCase: ObserveVisitCodeUseCase,
    private val generateVisitCodeUseCase: GenerateVisitCodeUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(HomeDashboardState())
    val state: StateFlow<HomeDashboardState> = _state.asStateFlow()

    private var startedFor: String? = null
    private var homeJob: Job? = null
    private var codeJob: Job? = null

    fun start(careHomeId: String) {
        if (startedFor == careHomeId) return

        startedFor = careHomeId
        homeJob?.cancel()
        codeJob?.cancel()

        homeJob = viewModelScope.launch {
            observeCareHomeUseCase(careHomeId).collect { result ->
                when (result) {
                    is ResultState.Loading ->
                        _state.update { it.copy(isLoading = true, error = "") }

                    is ResultState.Success ->
                        _state.update {
                            it.copy(
                                isLoading = false,
                                home = result.data,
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

        codeJob = viewModelScope.launch {
            observeVisitCodeUseCase(careHomeId).collect { result ->
                when (result) {
                    is ResultState.Loading -> Unit

                    is ResultState.Success ->
                        _state.update {
                            it.copy(
                                visitCode = result.data
                                    ?.takeIf { code -> code.code.isNotBlank() },
                                codeError = ""
                            )
                        }

                    is ResultState.Error ->
                        _state.update { it.copy(codeError = result.message) }
                }
            }
        }
    }

    fun retry() {
        val id = startedFor ?: return
        startedFor = null
        start(id)
    }

    fun generateCode() {
        val id = startedFor ?: return

        if (_state.value.isGenerating) return

        viewModelScope.launch {
            generateVisitCodeUseCase(id).collect { result ->
                when (result) {
                    is ResultState.Loading ->
                        _state.update {
                            it.copy(
                                isGenerating = true,
                                codeMessage = "",
                                codeError = ""
                            )
                        }

                    is ResultState.Success ->
                        _state.update {
                            it.copy(
                                isGenerating = false,
                                codeMessage = "New visit code created."
                            )
                        }

                    is ResultState.Error ->
                        _state.update {
                            it.copy(
                                isGenerating = false,
                                codeError = result.message
                            )
                        }
                }
            }
        }
    }
}