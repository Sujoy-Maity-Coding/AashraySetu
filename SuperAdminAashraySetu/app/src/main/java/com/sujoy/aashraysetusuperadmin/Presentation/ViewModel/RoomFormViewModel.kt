package com.sujoy.aashraysetusuperadmin.Presentation.ViewModel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.sujoy.aashraysetusuperadmin.Common.ResultState
import com.sujoy.aashraysetusuperadmin.Domain.UseCase.Room.AddRoomsUseCase
import com.sujoy.aashraysetusuperadmin.Domain.UseCase.Room.GetRoomsUseCase
import com.sujoy.aashraysetusuperadmin.Domain.UseCase.Room.UpdateRoomUseCase
import com.sujoy.aashraysetusuperadmin.Domain.model.RoomForm
import com.sujoy.aashraysetusuperadmin.Presentation.Navigation.SuperAdminRoutes
import com.sujoy.aashraysetusuperadmin.Presentation.State.Room.RoomFormState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RoomFormViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getRoomsUseCase: GetRoomsUseCase,
    private val addRoomsUseCase: AddRoomsUseCase,
    private val updateRoomUseCase: UpdateRoomUseCase
) : ViewModel() {

    private val route =
        savedStateHandle.toRoute<SuperAdminRoutes.RoomFormScreen>()

    private val careHomeId: String = route.careHomeId
    private val roomId: String? = route.roomId

    private var prefilled = false
    private var currentOccupied = 0

    private val _state = MutableStateFlow(
        RoomFormState(
            isEdit = roomId != null,
            isLoadingRoom = roomId != null
        )
    )
    val state: StateFlow<RoomFormState> = _state.asStateFlow()

    init {
        observeRooms()
    }

    private fun observeRooms() {
        viewModelScope.launch {
            getRoomsUseCase(careHomeId).collect { result ->
                when (result) {
                    is ResultState.Loading -> Unit

                    is ResultState.Success -> {
                        val rooms = result.data

                        _state.update {
                            it.copy(
                                existingNumbers =
                                rooms.map { room -> room.roomNumber }.toSet()
                            )
                        }

                        if (roomId != null && !prefilled) {
                            val room = rooms.firstOrNull { it.id == roomId }

                            if (room != null) {
                                prefilled = true
                                currentOccupied = room.occupied

                                _state.update {
                                    it.copy(
                                        isLoadingRoom = false,
                                        form = RoomForm(
                                            roomNumber = room.roomNumber,
                                            floor = room.floor.toString(),
                                            capacity = room.capacity.toString(),
                                            gender = room.gender
                                        )
                                    )
                                }
                            }
                        }
                    }

                    is ResultState.Error ->
                        _state.update {
                            it.copy(isLoadingRoom = false, error = result.message)
                        }
                }
            }
        }
    }

    fun onFormChange(transform: (RoomForm) -> RoomForm) {
        _state.update { it.copy(form = transform(it.form), error = "") }
    }

    fun save() {
        val current = _state.value

        if (current.isSaving) return

        if (roomId == null) {
            collectSave(
                addRoomsUseCase(careHomeId, current.form, current.existingNumbers)
            )
        } else {
            collectSave(
                updateRoomUseCase(careHomeId, roomId, current.form, currentOccupied)
            )
        }
    }

    private fun collectSave(flow: Flow<ResultState<Any>>) {
        viewModelScope.launch {
            flow.collect { result ->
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