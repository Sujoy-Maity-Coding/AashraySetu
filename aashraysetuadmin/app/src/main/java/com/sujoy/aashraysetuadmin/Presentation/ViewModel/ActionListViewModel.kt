package com.sujoy.aashraysetuadmin.Presentation.ViewModel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.sujoy.aashraysetuadmin.Common.ResultState
import com.sujoy.aashraysetuadmin.Domain.UseCase.Action.ObserveActionsUseCase
import com.sujoy.aashraysetuadmin.Domain.UseCase.Action.RespondToActionUseCase
import com.sujoy.aashraysetuadmin.Presentation.Navigation.HomeAdminRoutes
import com.sujoy.aashraysetuadmin.Presentation.State.Action.ActionFilter
import com.sujoy.aashraysetuadmin.Presentation.State.Action.ActionListState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ActionListViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val observeActionsUseCase: ObserveActionsUseCase,
    private val respondToActionUseCase: RespondToActionUseCase
) : ViewModel() {

    private val careHomeId: String =
        savedStateHandle
            .toRoute<HomeAdminRoutes.ActionListScreen>()
            .careHomeId

    private val _state = MutableStateFlow(ActionListState())
    val state: StateFlow<ActionListState> = _state.asStateFlow()

    private var job: Job? = null

    init {
        load()
    }

    fun load() {
        job?.cancel()

        job = viewModelScope.launch {
            observeActionsUseCase(careHomeId).collect { result ->
                when (result) {
                    is ResultState.Loading ->
                        _state.update { it.copy(isLoading = true, error = "") }

                    is ResultState.Success ->
                        _state.update {
                            it.copy(
                                isLoading = false,
                                actions = result.data,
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

    fun setFilter(filter: ActionFilter) {
        _state.update { it.copy(filter = filter) }
    }

    fun respond(actionId: String, response: String) {
        if (_state.value.busyId != null) return

        viewModelScope.launch {
            respondToActionUseCase(actionId, response).collect { result ->
                when (result) {
                    is ResultState.Loading ->
                        _state.update {
                            it.copy(busyId = actionId, message = "")
                        }

                    is ResultState.Success ->
                        _state.update {
                            it.copy(
                                busyId = null,
                                message = "Response sent. The inspector will " +
                                        "check it on the next visit."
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