package com.sujoy.aashraysetuinspector.Presentation.ViewModel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.sujoy.aashraysetuinspector.Common.ResultState
import com.sujoy.aashraysetuinspector.Domain.UseCase.Inspection.ObserveInspectionsUseCase
import com.sujoy.aashraysetuinspector.Presentation.Navigation.InspectorRoutes
import com.sujoy.aashraysetuinspector.Presentation.State.Inspection.InspectionHistoryState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class InspectionHistoryViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val observeInspectionsUseCase: ObserveInspectionsUseCase
) : ViewModel() {

    private val careHomeId: String =
        savedStateHandle
            .toRoute<InspectorRoutes.InspectionHistoryScreen>()
            .careHomeId

    private val _state = MutableStateFlow(InspectionHistoryState())
    val state: StateFlow<InspectionHistoryState> = _state.asStateFlow()

    private var job: Job? = null

    init {
        load()
    }

    fun load() {
        job?.cancel()

        job = viewModelScope.launch {
            observeInspectionsUseCase(careHomeId).collect { result ->
                when (result) {
                    is ResultState.Loading ->
                        _state.update { it.copy(isLoading = true, error = "") }

                    is ResultState.Success ->
                        _state.update {
                            it.copy(
                                isLoading = false,
                                records = result.data,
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
}