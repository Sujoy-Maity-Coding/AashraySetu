package com.sujoy.aashraysetuadmin.Presentation.ViewModel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.sujoy.aashraysetuadmin.Common.ResultState
import com.sujoy.aashraysetuadmin.Domain.UseCase.Enquiry.DeclineEnquiryUseCase
import com.sujoy.aashraysetuadmin.Domain.UseCase.Enquiry.ObserveEnquiriesUseCase
import com.sujoy.aashraysetuadmin.Domain.UseCase.Enquiry.ScheduleMeetingUseCase
import com.sujoy.aashraysetuadmin.Presentation.Navigation.HomeAdminRoutes
import com.sujoy.aashraysetuadmin.Presentation.State.Enquiry.EnquiryListState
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
class EnquiryListViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val observeEnquiriesUseCase: ObserveEnquiriesUseCase,
    private val scheduleMeetingUseCase: ScheduleMeetingUseCase,
    private val declineEnquiryUseCase: DeclineEnquiryUseCase
) : ViewModel() {

    private val careHomeId: String =
        savedStateHandle
            .toRoute<HomeAdminRoutes.EnquiryListScreen>()
            .careHomeId

    private val _state = MutableStateFlow(EnquiryListState())
    val state: StateFlow<EnquiryListState> = _state.asStateFlow()

    private var job: Job? = null

    init {
        load()
    }

    fun load() {
        job?.cancel()

        job = viewModelScope.launch {
            observeEnquiriesUseCase(careHomeId).collect { result ->
                when (result) {
                    is ResultState.Loading ->
                        _state.update { it.copy(isLoading = true, error = "") }

                    is ResultState.Success ->
                        _state.update {
                            it.copy(
                                isLoading = false,
                                enquiries = result.data,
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

    fun setShowClosed(value: Boolean) {
        _state.update { it.copy(showClosed = value) }
    }

    fun scheduleMeeting(enquiryId: String, meetingAt: Long, note: String) {
        run(
            enquiryId = enquiryId,
            flow = scheduleMeetingUseCase(enquiryId, meetingAt, note),
            successMessage = "Meeting scheduled. The family can see it."
        )
    }

    fun decline(enquiryId: String, reason: String) {
        run(
            enquiryId = enquiryId,
            flow = declineEnquiryUseCase(enquiryId, reason),
            successMessage = "Enquiry declined. The family can see the reason."
        )
    }

    fun clearMessage() {
        _state.update { it.copy(message = "") }
    }

    private fun run(
        enquiryId: String,
        flow: Flow<ResultState<String>>,
        successMessage: String
    ) {
        if (_state.value.busyId != null) return

        viewModelScope.launch {
            flow.collect { result ->
                when (result) {
                    is ResultState.Loading ->
                        _state.update {
                            it.copy(busyId = enquiryId, message = "")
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