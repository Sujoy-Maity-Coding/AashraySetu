package com.sujoy.aashraysetu.Presentation.ViewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sujoy.aashraysetu.Common.ResultState
import com.sujoy.aashraysetu.Domain.UseCase.Enquiry.GetMyEnquiriesUseCase
import com.sujoy.aashraysetu.Domain.model.EnquiryStatus
import com.sujoy.aashraysetu.Presentation.State.CareHome.MeetingReminderState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MeetingReminderViewModel @Inject constructor(
    private val getMyEnquiriesUseCase: GetMyEnquiriesUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(MeetingReminderState())
    val state: StateFlow<MeetingReminderState> = _state.asStateFlow()

    init {
        // Checks for new or changed meetings every minute.
        viewModelScope.launch {
            while (true) {
                getMyEnquiriesUseCase().collect { result ->
                    if (result is ResultState.Success) {
                        _state.update {
                            it.copy(
                                meetings = result.data.filter { enquiry ->
                                    enquiry.status == EnquiryStatus.MEETING_SCHEDULED &&
                                            enquiry.meetingAt > 0L
                                }
                            )
                        }
                    }
                }
                delay(60_000)
            }
        }
    }
}