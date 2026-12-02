package com.sujoy.aashraysetu.Presentation.ViewModel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.sujoy.aashraysetu.Common.ResultState
import com.sujoy.aashraysetu.Domain.UseCase.CareHome.GetCareHomeByIdUseCase
import com.sujoy.aashraysetu.Domain.UseCase.Review.GetReviewsUseCase
import com.sujoy.aashraysetu.Domain.UseCase.Review.SubmitReviewUseCase
import com.sujoy.aashraysetu.Domain.UseCase.Visit.GetMyVisitsUseCase
import com.sujoy.aashraysetu.Domain.UseCase.Visit.LogVisitUseCase
import com.sujoy.aashraysetu.Presentation.Navigation.AashraySetuRoutes
import com.sujoy.aashraysetu.Presentation.State.CareHome.CareHomeDetailState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import com.sujoy.aashraysetu.Domain.UseCase.Enquiry.GetMyEnquiriesUseCase
import com.sujoy.aashraysetu.Domain.model.EnquiryStatus

@HiltViewModel
class CareHomeDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getCareHomeByIdUseCase: GetCareHomeByIdUseCase,
    private val logVisitUseCase: LogVisitUseCase,
    private val getMyVisitsUseCase: GetMyVisitsUseCase,
    private val getReviewsUseCase: GetReviewsUseCase,
    private val submitReviewUseCase: SubmitReviewUseCase,
    private val getMyEnquiriesUseCase: GetMyEnquiriesUseCase
) : ViewModel() {

    private val careHomeId: String =
        savedStateHandle
            .toRoute<AashraySetuRoutes.CareHomeDetailScreen>()
            .careHomeId

    private val _state = MutableStateFlow(CareHomeDetailState())
    val state: StateFlow<CareHomeDetailState> = _state.asStateFlow()

    init {
        loadCareHome()
        loadMyVisits()
        loadReviews()
    }

    fun loadCareHome() {
        viewModelScope.launch {
            getCareHomeByIdUseCase(careHomeId).collect { result ->
                when (result) {
                    is ResultState.Loading ->
                        _state.update {
                            it.copy(isLoading = true, error = "")
                        }

                    is ResultState.Success ->
                        _state.update {
                            it.copy(
                                isLoading = false,
                                careHome = result.data,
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
    }

    fun loadMyVisits() {
        viewModelScope.launch {
            getMyVisitsUseCase().collect { result ->
                if (result is ResultState.Success) {
                    val mine = result.data.filter {
                        it.careHomeId == careHomeId
                    }
                    val latest = mine.maxByOrNull { it.visitedAt }

                    _state.update {
                        it.copy(
                            myVisitCount = mine.size,
                            lastVisitAt = latest?.visitedAt ?: 0L,
                            lastVisitId = latest?.id.orEmpty()
                        )
                    }
                }
            }
        }
    }

    fun loadMyEnquiry() {
        viewModelScope.launch {
            getMyEnquiriesUseCase().collect { result ->
                if (result is ResultState.Success) {
                    val latest = result.data
                        .filter { it.careHomeId == careHomeId }
                        .maxByOrNull { it.updatedAt }
                        ?.takeIf { it.status !in EnquiryStatus.HIDDEN_FROM_FAMILY }

                    _state.update { it.copy(myEnquiry = latest) }
                }
            }
        }
    }

    fun loadReviews() {
        viewModelScope.launch {
            getReviewsUseCase(careHomeId).collect { result ->
                if (result is ResultState.Success) {
                    _state.update { it.copy(reviews = result.data) }
                }
            }
        }
    }

    fun onVisitCodeChange(value: String) {
        _state.update {
            it.copy(
                visitCode = value.filter { char -> char.isDigit() }.take(6),
                visitError = "",
                visitMessage = ""
            )
        }
    }

    fun logVisit() {
        val home = _state.value.careHome ?: return

        if (_state.value.isLoggingVisit) return

        viewModelScope.launch {
            logVisitUseCase(
                careHomeId = home.id,
                careHomeName = home.name,
                visitCode = _state.value.visitCode
            ).collect { result ->
                when (result) {
                    is ResultState.Loading ->
                        _state.update {
                            it.copy(
                                isLoggingVisit = true,
                                visitError = "",
                                visitMessage = ""
                            )
                        }

                    is ResultState.Success -> {
                        _state.update {
                            it.copy(
                                isLoggingVisit = false,
                                visitCode = "",
                                visitMessage =
                                "Visit logged. Thank you for visiting!"
                            )
                        }
                        loadMyVisits()
                    }

                    is ResultState.Error ->
                        _state.update {
                            it.copy(
                                isLoggingVisit = false,
                                visitError = result.message
                            )
                        }
                }
            }
        }
    }

    fun onStarsChange(stars: Int) {
        _state.update {
            it.copy(
                reviewStars = stars,
                reviewError = "",
                reviewMessage = ""
            )
        }
    }

    fun onReviewCommentChange(value: String) {
        _state.update {
            it.copy(
                reviewComment = value.take(500),
                reviewError = "",
                reviewMessage = ""
            )
        }
    }

    fun submitReview() {
        if (_state.value.isSubmittingReview) return

        viewModelScope.launch {
            submitReviewUseCase(
                careHomeId = careHomeId,
                visitId = _state.value.lastVisitId,
                rating = _state.value.reviewStars,
                comment = _state.value.reviewComment
            ).collect { result ->
                when (result) {
                    is ResultState.Loading ->
                        _state.update {
                            it.copy(
                                isSubmittingReview = true,
                                reviewError = "",
                                reviewMessage = ""
                            )
                        }

                    is ResultState.Success -> {
                        _state.update {
                            it.copy(
                                isSubmittingReview = false,
                                reviewMessage =
                                "Thank you! Your review has been saved."
                            )
                        }
                        loadReviews()
                    }

                    is ResultState.Error ->
                        _state.update {
                            it.copy(
                                isSubmittingReview = false,
                                reviewError = result.message
                            )
                        }
                }
            }
        }
    }
}