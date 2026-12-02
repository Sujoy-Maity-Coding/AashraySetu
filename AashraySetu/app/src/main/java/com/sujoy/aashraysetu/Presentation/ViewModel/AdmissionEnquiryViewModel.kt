package com.sujoy.aashraysetu.Presentation.ViewModel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.sujoy.aashraysetu.Common.ResultState
import com.sujoy.aashraysetu.Domain.UseCase.CareHome.GetCareHomeByIdUseCase
import com.sujoy.aashraysetu.Domain.UseCase.Enquiry.SubmitEnquiryUseCase
import com.sujoy.aashraysetu.Domain.model.NewEnquiry
import com.sujoy.aashraysetu.Presentation.Navigation.AashraySetuRoutes
import com.sujoy.aashraysetu.Presentation.State.CareHome.AdmissionEnquiryState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AdmissionEnquiryViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getCareHomeByIdUseCase: GetCareHomeByIdUseCase,
    private val submitEnquiryUseCase: SubmitEnquiryUseCase
) : ViewModel() {

    private val careHomeId: String =
        savedStateHandle
            .toRoute<AashraySetuRoutes.AdmissionEnquiryScreen>()
            .careHomeId

    private val _state = MutableStateFlow(AdmissionEnquiryState())
    val state: StateFlow<AdmissionEnquiryState> = _state.asStateFlow()

    init {
        loadCareHome()
    }

    private fun loadCareHome() {
        viewModelScope.launch {
            getCareHomeByIdUseCase(careHomeId).collect { result ->
                when (result) {
                    is ResultState.Loading -> Unit

                    is ResultState.Success ->
                        _state.update { it.copy(careHome = result.data) }

                    is ResultState.Error ->
                        _state.update { it.copy(error = result.message) }
                }
            }
        }
    }

    fun onParentNameChange(value: String) =
        _state.update { it.copy(parentName = value.take(80), error = "") }

    fun onParentAgeChange(value: String) =
        _state.update {
            it.copy(
                parentAge = value.filter { c -> c.isDigit() }.take(3),
                error = ""
            )
        }

    fun onCareNeedChange(value: String) =
        _state.update { it.copy(careNeed = value, error = "") }

    fun onBudgetChange(value: String) =
        _state.update {
            it.copy(
                monthlyBudget = value.filter { c -> c.isDigit() }.take(7),
                error = ""
            )
        }

    fun onNotesChange(value: String) =
        _state.update { it.copy(notes = value.take(500), error = "") }

    fun onConsentChange(value: Boolean) =
        _state.update { it.copy(consent = value, error = "") }

    fun submit() {
        val current = _state.value
        val home = current.careHome

        if (home == null) {
            _state.update { it.copy(error = "Home details are still loading.") }
            return
        }

        if (current.isSubmitting) return

        viewModelScope.launch {
            submitEnquiryUseCase(
                NewEnquiry(
                    careHomeId = home.id,
                    careHomeName = home.name,
                    parentName = current.parentName,
                    parentAge = current.parentAge.toIntOrNull() ?: 0,
                    careNeed = current.careNeed,
                    monthlyBudget = current.monthlyBudget.toDoubleOrNull() ?: 0.0,
                    notes = current.notes,
                    elderConsent = current.consent
                )
            ).collect { result ->
                when (result) {
                    is ResultState.Loading ->
                        _state.update {
                            it.copy(isSubmitting = true, error = "")
                        }

                    is ResultState.Success ->
                        _state.update {
                            it.copy(isSubmitting = false, submitted = true)
                        }

                    is ResultState.Error ->
                        _state.update {
                            it.copy(
                                isSubmitting = false,
                                error = result.message
                            )
                        }
                }
            }
        }
    }
}