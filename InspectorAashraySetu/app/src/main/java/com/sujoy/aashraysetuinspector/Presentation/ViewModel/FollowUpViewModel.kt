package com.sujoy.aashraysetuinspector.Presentation.ViewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sujoy.aashraysetuinspector.Common.ResultState
import com.sujoy.aashraysetuinspector.Domain.UseCase.Action.ObserveActionsUseCase
import com.sujoy.aashraysetuinspector.Domain.UseCase.Action.SendBackActionUseCase
import com.sujoy.aashraysetuinspector.Domain.UseCase.Action.VerifyActionUseCase
import com.sujoy.aashraysetuinspector.Domain.UseCase.Auth.GetCurrentUserUseCase
import com.sujoy.aashraysetuinspector.Presentation.State.Action.FollowUpFilter
import com.sujoy.aashraysetuinspector.Presentation.State.Action.FollowUpState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FollowUpViewModel @Inject constructor(
    private val getCurrentUserUseCase: GetCurrentUserUseCase,
    private val observeActionsUseCase: ObserveActionsUseCase,
    private val verifyActionUseCase: VerifyActionUseCase,
    private val sendBackActionUseCase: SendBackActionUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(FollowUpState())
    val state: StateFlow<FollowUpState> = _state.asStateFlow()

    private var job: Job? = null

    init {
        load()
    }

    fun load() {
        job?.cancel()

        _state.update { it.copy(isLoading = true, error = "") }

        job = viewModelScope.launch {
            val userResult = getCurrentUserUseCase()
                .first { it !is ResultState.Loading }

            when (userResult) {
                is ResultState.Error -> {
                    _state.update {
                        it.copy(isLoading = false, error = userResult.message)
                    }
                    return@launch
                }

                is ResultState.Loading -> return@launch

                is ResultState.Success -> Unit
            }

            val homeIds = (userResult as ResultState.Success).data
                ?.assignedHomeIds
                .orEmpty()

            observeActionsUseCase(homeIds).collect { result ->
                when (result) {
                    is ResultState.Loading -> Unit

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

    fun setFilter(filter: FollowUpFilter) {
        _state.update { it.copy(filter = filter) }
    }

    fun verify(actionId: String, note: String) {
        run(
            actionId = actionId,
            flow = verifyActionUseCase(actionId, note),
            successMessage = "Marked as fixed."
        )
    }

    fun sendBack(actionId: String, note: String, days: Int) {
        run(
            actionId = actionId,
            flow = sendBackActionUseCase(actionId, note, days),
            successMessage = "Sent back to the home admin with a new deadline."
        )
    }

    fun clearMessage() {
        _state.update { it.copy(message = "") }
    }

    private fun run(
        actionId: String,
        flow: Flow<ResultState<String>>,
        successMessage: String
    ) {
        if (_state.value.busyId != null) return

        viewModelScope.launch {
            flow.collect { result ->
                when (result) {
                    is ResultState.Loading ->
                        _state.update {
                            it.copy(busyId = actionId, message = "")
                        }

                    is ResultState.Success ->
                        _state.update {
                            it.copy(busyId = null, message = successMessage)
                        }

                    is ResultState.Error ->
                        _state.update {
                            it.copy(busyId = null, message = result.message)
                        }
                }
            }
        }
    }
}