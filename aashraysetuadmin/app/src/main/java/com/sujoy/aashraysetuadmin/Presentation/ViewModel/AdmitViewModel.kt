package com.sujoy.aashraysetuadmin.Presentation.ViewModel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.sujoy.aashraysetuadmin.Common.ResultState
import com.sujoy.aashraysetuadmin.Domain.UseCase.Enquiry.ObserveEnquiriesUseCase
import com.sujoy.aashraysetuadmin.Domain.UseCase.Resident.AdmitResidentUseCase
import com.sujoy.aashraysetuadmin.Domain.UseCase.Room.ObserveRoomsUseCase
import com.sujoy.aashraysetuadmin.Domain.model.AdmitInput
import com.sujoy.aashraysetuadmin.Domain.model.EnquiryStatus
import com.sujoy.aashraysetuadmin.Presentation.Navigation.HomeAdminRoutes
import com.sujoy.aashraysetuadmin.Presentation.State.Resident.AdmitState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AdmitViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val observeRoomsUseCase: ObserveRoomsUseCase,
    private val observeEnquiriesUseCase: ObserveEnquiriesUseCase,
    private val admitResidentUseCase: AdmitResidentUseCase
) : ViewModel() {

    private val careHomeId: String =
        savedStateHandle
            .toRoute<HomeAdminRoutes.AdmitScreen>()
            .careHomeId

    private val _state = MutableStateFlow(AdmitState())
    val state: StateFlow<AdmitState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            observeRoomsUseCase(careHomeId).collect { result ->
                when (result) {
                    is ResultState.Loading -> Unit

                    is ResultState.Success ->
                        _state.update {
                            it.copy(isLoading = false, rooms = result.data)
                        }

                    is ResultState.Error ->
                        _state.update {
                            it.copy(isLoading = false, error = result.message)
                        }
                }
            }
        }

        viewModelScope.launch {
            observeEnquiriesUseCase(careHomeId).collect { result ->
                if (result is ResultState.Success) {
                    _state.update {
                        it.copy(
                            enquiries = result.data.filter { enquiry ->
                                enquiry.status == EnquiryStatus.MEETING_SCHEDULED
                            }
                        )
                    }
                }
            }
        }
    }

    fun selectEnquiry(enquiryId: String?) {
        _state.update { current ->
            val enquiry = current.enquiries.firstOrNull { it.id == enquiryId }

            if (enquiry == null) {
                current.copy(selectedEnquiryId = null, error = "")
            } else {
                current.copy(
                    selectedEnquiryId = enquiry.id,
                    name = enquiry.parentName,
                    age = enquiry.parentAge.toString(),
                    careNeed = enquiry.careNeed,
                    error = ""
                )
            }
        }
    }

    fun onNameChange(value: String) =
        _state.update { it.copy(name = value.take(80), error = "") }

    fun onAgeChange(value: String) =
        _state.update {
            it.copy(age = value.filter { c -> c.isDigit() }.take(3), error = "")
        }

    fun onGenderChange(value: String) =
        _state.update { current ->
            val next = current.copy(gender = value, error = "")
            val stillFits = next.availableRooms().any { it.id == next.roomId }

            if (stillFits) next else next.copy(roomId = "")
        }

    fun onCareNeedChange(value: String) =
        _state.update { it.copy(careNeed = value, error = "") }

    fun onRoomChange(value: String) =
        _state.update { it.copy(roomId = value, error = "") }

    fun onNotesChange(value: String) =
        _state.update { it.copy(notes = value.take(300), error = "") }

    fun save() {
        val current = _state.value

        if (current.isSaving) return

        val enquiry = current.enquiries.firstOrNull {
            it.id == current.selectedEnquiryId
        }

        viewModelScope.launch {
            admitResidentUseCase(
                AdmitInput(
                    careHomeId = careHomeId,
                    enquiryId = enquiry?.id,
                    name = current.name,
                    age = current.age.toIntOrNull() ?: 0,
                    gender = current.gender,
                    careNeed = current.careNeed,
                    roomId = current.roomId,
                    familyUid = enquiry?.familyUid.orEmpty(),
                    familyName = enquiry?.familyName.orEmpty(),
                    familyPhone = enquiry?.familyPhone.orEmpty(),
                    notes = current.notes
                )
            ).collect { result ->
                when (result) {
                    is ResultState.Loading ->
                        _state.update { it.copy(isSaving = true, error = "") }

                    is ResultState.Success ->
                        _state.update { it.copy(isSaving = false, saved = true) }

                    is ResultState.Error ->
                        _state.update {
                            it.copy(isSaving = false, error = result.message)
                        }
                }
            }
        }
    }
}