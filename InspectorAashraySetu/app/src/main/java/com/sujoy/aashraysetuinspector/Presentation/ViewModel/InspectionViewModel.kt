package com.sujoy.aashraysetuinspector.Presentation.ViewModel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.sujoy.aashraysetuinspector.Common.ResultState
import com.sujoy.aashraysetuinspector.Domain.UseCase.CareHome.ObserveAssignedHomesUseCase
import com.sujoy.aashraysetuinspector.Domain.UseCase.Inspection.EvaluateCheckInUseCase
import com.sujoy.aashraysetuinspector.Domain.UseCase.Inspection.SubmitInspectionUseCase
import com.sujoy.aashraysetuinspector.Domain.UseCase.Location.GetCurrentLocationUseCase
import com.sujoy.aashraysetuinspector.Domain.model.InspectionInput
import com.sujoy.aashraysetuinspector.Presentation.Navigation.InspectorRoutes
import com.sujoy.aashraysetuinspector.Presentation.State.Inspection.InspectionStage
import com.sujoy.aashraysetuinspector.Presentation.State.Inspection.InspectionState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class InspectionViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val observeAssignedHomesUseCase: ObserveAssignedHomesUseCase,
    private val getCurrentLocationUseCase: GetCurrentLocationUseCase,
    private val evaluateCheckInUseCase: EvaluateCheckInUseCase,
    private val submitInspectionUseCase: SubmitInspectionUseCase
) : ViewModel() {

    private val careHomeId: String =
        savedStateHandle
            .toRoute<InspectorRoutes.InspectionScreen>()
            .careHomeId

    private val _state = MutableStateFlow(InspectionState())
    val state: StateFlow<InspectionState> = _state.asStateFlow()

    init {
        loadHome()
    }

    private fun loadHome() {
        viewModelScope.launch {
            observeAssignedHomesUseCase(listOf(careHomeId)).collect { result ->
                when (result) {
                    is ResultState.Loading -> Unit

                    is ResultState.Success ->
                        _state.update {
                            it.copy(
                                isLoadingHome = false,
                                home = result.data.firstOrNull(),
                                homeError =
                                if (result.data.isEmpty()) {
                                    "This home was not found."
                                } else {
                                    ""
                                }
                            )
                        }

                    is ResultState.Error ->
                        _state.update {
                            it.copy(
                                isLoadingHome = false,
                                homeError = result.message
                            )
                        }
                }
            }
        }
    }

    fun onLocationPermissionDenied() {
        _state.update {
            it.copy(
                isLocating = false,
                error = "Location permission is needed to check in at the " +
                        "home. Allow \"Precise\" location and try again."
            )
        }
    }

    fun checkLocation() {
        val home = _state.value.home ?: return

        if (_state.value.isLocating) return

        viewModelScope.launch {
            getCurrentLocationUseCase().collect { result ->
                when (result) {
                    is ResultState.Loading ->
                        _state.update {
                            it.copy(isLocating = true, error = "", checkIn = null)
                        }

                    is ResultState.Success -> {
                        val check = evaluateCheckInUseCase(home, result.data)

                        _state.update {
                            it.copy(
                                isLocating = false,
                                fix = result.data,
                                checkIn = check
                            )
                        }
                    }

                    is ResultState.Error ->
                        _state.update {
                            it.copy(isLocating = false, error = result.message)
                        }
                }
            }
        }
    }

    fun startInspection() {
        val current = _state.value

        if (current.checkIn?.verified != true || current.fix == null) return

        _state.update {
            it.copy(
                stage = InspectionStage.CHECKLIST,
                startedAt = System.currentTimeMillis(),
                error = ""
            )
        }
    }

    fun onScoreChange(code: String, score: Int) {
        _state.update {
            it.copy(scores = it.scores + (code to score), error = "")
        }
    }

    fun onCommentChange(code: String, text: String) {
        _state.update {
            it.copy(comments = it.comments + (code to text.take(200)), error = "")
        }
    }

    fun onRemarksChange(text: String) {
        _state.update { it.copy(remarks = text.take(500), error = "") }
    }

    fun submit() {
        val current = _state.value
        val home = current.home
        val fix = current.fix
        val check = current.checkIn

        if (home == null || fix == null || check == null || current.isSubmitting) {
            return
        }

        viewModelScope.launch {
            submitInspectionUseCase(
                InspectionInput(
                    careHomeId = home.id,
                    careHomeName = home.name,
                    gpsLat = fix.latitude,
                    gpsLng = fix.longitude,
                    gpsAccuracy = fix.accuracyMeters,
                    distanceMeters = check.distanceMeters,
                    startedAt = current.startedAt,
                    scores = current.scores,
                    comments = current.comments,
                    remarks = current.remarks
                )
            ).collect { result ->
                when (result) {
                    is ResultState.Loading ->
                        _state.update {
                            it.copy(isSubmitting = true, error = "")
                        }

                    is ResultState.Success ->
                        _state.update {
                            it.copy(
                                isSubmitting = false,
                                stage = InspectionStage.DONE,
                                finalScore = result.data
                            )
                        }

                    is ResultState.Error ->
                        _state.update {
                            it.copy(isSubmitting = false, error = result.message)
                        }
                }
            }
        }
    }
}