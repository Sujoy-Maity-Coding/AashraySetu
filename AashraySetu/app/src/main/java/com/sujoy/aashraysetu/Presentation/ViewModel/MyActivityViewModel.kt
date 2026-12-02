package com.sujoy.aashraysetu.Presentation.ViewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sujoy.aashraysetu.Common.ResultState
import com.sujoy.aashraysetu.Domain.UseCase.Engagement.CalculateEngagementScoreUseCase
import com.sujoy.aashraysetu.Domain.UseCase.Enquiry.GetMyEnquiriesUseCase
import com.sujoy.aashraysetu.Domain.UseCase.Visit.GetMyVisitsUseCase
import com.sujoy.aashraysetu.Domain.model.EnquiryStatus
import com.sujoy.aashraysetu.Presentation.State.CareHome.MyActivityState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MyActivityViewModel @Inject constructor(
    private val getMyVisitsUseCase: GetMyVisitsUseCase,
    private val getMyEnquiriesUseCase: GetMyEnquiriesUseCase,
    private val calculateEngagementScoreUseCase: CalculateEngagementScoreUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(MyActivityState())
    val state: StateFlow<MyActivityState> = _state.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            getMyVisitsUseCase().collect { result ->
                when (result) {
                    is ResultState.Loading ->
                        _state.update {
                            it.copy(isLoading = true, error = "")
                        }

                    is ResultState.Success ->
                        _state.update {
                            it.copy(
                                isLoading = false,
                                visits = result.data,
                                engagement =
                                calculateEngagementScoreUseCase(result.data),
                                error = ""
                            )
                        }

                    is ResultState.Error ->
                        _state.update {
                            it.copy(
                                isLoading = false,
                                error = result.message
                            )
                        }
                }
            }
        }

        viewModelScope.launch {
            getMyEnquiriesUseCase().collect { result ->
                if (result is ResultState.Success) {
                    _state.update {
                        it.copy(
                            enquiries = result.data.filter { enquiry ->
                                enquiry.status !in EnquiryStatus.HIDDEN_FROM_FAMILY
                            }
                        )
                    }
                }
            }
        }
    }
}