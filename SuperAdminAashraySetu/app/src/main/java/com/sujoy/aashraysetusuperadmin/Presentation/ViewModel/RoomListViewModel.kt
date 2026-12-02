package com.sujoy.aashraysetusuperadmin.Presentation.ViewModel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.sujoy.aashraysetusuperadmin.Common.ResultState
import com.sujoy.aashraysetusuperadmin.Domain.UseCase.CareHome.GetCareHomeByIdUseCase
import com.sujoy.aashraysetusuperadmin.Domain.UseCase.Room.DeleteRoomUseCase
import com.sujoy.aashraysetusuperadmin.Domain.UseCase.Room.GetRoomsUseCase
import com.sujoy.aashraysetusuperadmin.Presentation.Navigation.SuperAdminRoutes
import com.sujoy.aashraysetusuperadmin.Presentation.State.Room.RoomListState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RoomListViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getRoomsUseCase: GetRoomsUseCase,
    private val getCareHomeByIdUseCase: GetCareHomeByIdUseCase,
    private val deleteRoomUseCase: DeleteRoomUseCase
) : ViewModel() {

    private val careHomeId: String =
        savedStateHandle
            .toRoute<SuperAdminRoutes.RoomListScreen>()
            .careHomeId

    private val _state = MutableStateFlow(RoomListState())
    val state: StateFlow<RoomListState> = _state.asStateFlow()

    private var roomsJob: Job? = null

    init {
        load()
    }

    fun load() {
        roomsJob?.cancel()

        roomsJob = viewModelScope.launch {
            getRoomsUseCase(careHomeId).collect { result ->
                when (result) {
                    is ResultState.Loading ->
                        _state.update { it.copy(isLoading = true, error = "") }

                    is ResultState.Success ->
                        _state.update {
                            it.copy(
                                isLoading = false,
                                rooms = result.data,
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

        viewModelScope.launch {
            getCareHomeByIdUseCase(careHomeId).collect { result ->
                if (result is ResultState.Success) {
                    _state.update { it.copy(homeName = result.data.name) }
                }
            }
        }
    }

    fun deleteRoom(roomId: String) {
        if (_state.value.busyRoomId != null) return

        viewModelScope.launch {
            deleteRoomUseCase(careHomeId, roomId).collect { result ->
                when (result) {
                    is ResultState.Loading ->
                        _state.update {
                            it.copy(busyRoomId = roomId, message = "")
                        }

                    is ResultState.Success ->
                        _state.update {
                            it.copy(busyRoomId = null, message = "Room deleted.")
                        }

                    is ResultState.Error ->
                        _state.update {
                            it.copy(busyRoomId = null, message = result.message)
                        }
                }
            }
        }
    }

    fun clearMessage() {
        _state.update { it.copy(message = "") }
    }
}