package com.sujoy.aashraysetusuperadmin.Presentation.ViewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sujoy.aashraysetusuperadmin.Common.ResultState
import com.sujoy.aashraysetusuperadmin.Domain.UseCase.CareHome.GetCareHomesUseCase
import com.sujoy.aashraysetusuperadmin.Domain.UseCase.Inspector.GetInspectorsUseCase
import com.sujoy.aashraysetusuperadmin.Domain.UseCase.Inspector.SetInspectorActiveUseCase
import com.sujoy.aashraysetusuperadmin.Domain.UseCase.Inspector.UpdateInspectorHomesUseCase
import com.sujoy.aashraysetusuperadmin.Presentation.State.Inspector.InspectorListState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class InspectorListViewModel @Inject constructor(
    private val getInspectorsUseCase: GetInspectorsUseCase,
    private val getCareHomesUseCase: GetCareHomesUseCase,
    private val setInspectorActiveUseCase: SetInspectorActiveUseCase,
    private val updateInspectorHomesUseCase: UpdateInspectorHomesUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(InspectorListState())
    val state: StateFlow<InspectorListState> = _state.asStateFlow()

    private var inspectorsJob: Job? = null
    private var homesJob: Job? = null

    init {
        load()
    }

    fun load() {
        inspectorsJob?.cancel()
        homesJob?.cancel()

        inspectorsJob = viewModelScope.launch {
            getInspectorsUseCase().collect { result ->
                when (result) {
                    is ResultState.Loading ->
                        _state.update { it.copy(isLoading = true, error = "") }

                    is ResultState.Success ->
                        _state.update {
                            it.copy(
                                isLoading = false,
                                inspectors = result.data,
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

        homesJob = viewModelScope.launch {
            getCareHomesUseCase().collect { result ->
                if (result is ResultState.Success) {
                    _state.update { it.copy(homes = result.data) }
                }
            }
        }
    }

    fun setActive(uid: String, active: Boolean) {
        run(
            uid = uid,
            flow = setInspectorActiveUseCase(uid, active),
            successMessage =
            if (active) "Account enabled." else "Account disabled."
        )
    }

    fun updateHomes(uid: String, homeIds: List<String>) {
        run(
            uid = uid,
            flow = updateInspectorHomesUseCase(uid, homeIds),
            successMessage = "Homes updated. The inspector sees the new " +
                    "list after logging in again."
        )
    }

    fun clearMessage() {
        _state.update { it.copy(message = "") }
    }

    private fun <T> run(
        uid: String,
        flow: Flow<ResultState<T>>,
        successMessage: String
    ) {
        if (_state.value.busyUid != null) return

        viewModelScope.launch {
            flow.collect { result ->
                when (result) {
                    is ResultState.Loading ->
                        _state.update {
                            it.copy(busyUid = uid, message = "")
                        }

                    is ResultState.Success ->
                        _state.update {
                            it.copy(busyUid = null, message = successMessage)
                        }

                    is ResultState.Error ->
                        _state.update {
                            it.copy(busyUid = null, message = result.message)
                        }
                }
            }
        }
    }
}