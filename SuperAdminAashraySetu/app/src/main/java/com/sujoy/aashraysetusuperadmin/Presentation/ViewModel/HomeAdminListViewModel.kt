package com.sujoy.aashraysetusuperadmin.Presentation.ViewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sujoy.aashraysetusuperadmin.Common.ResultState
import com.sujoy.aashraysetusuperadmin.Domain.UseCase.CareHome.GetCareHomesUseCase
import com.sujoy.aashraysetusuperadmin.Domain.UseCase.HomeAdmin.GetHomeAdminsUseCase
import com.sujoy.aashraysetusuperadmin.Domain.UseCase.HomeAdmin.SetAdminActiveUseCase
import com.sujoy.aashraysetusuperadmin.Presentation.State.HomeAdmin.HomeAdminListState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeAdminListViewModel @Inject constructor(
    private val getHomeAdminsUseCase: GetHomeAdminsUseCase,
    private val getCareHomesUseCase: GetCareHomesUseCase,
    private val setAdminActiveUseCase: SetAdminActiveUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(HomeAdminListState())
    val state: StateFlow<HomeAdminListState> = _state.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            getHomeAdminsUseCase().collect { result ->
                when (result) {
                    is ResultState.Loading ->
                        _state.update { it.copy(isLoading = true, error = "") }

                    is ResultState.Success ->
                        _state.update {
                            it.copy(
                                isLoading = false,
                                admins = result.data,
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
            getCareHomesUseCase().collect { result ->
                if (result is ResultState.Success) {
                    _state.update {
                        it.copy(
                            homeNames = result.data.associate { home ->
                                home.id to home.name
                            }
                        )
                    }
                }
            }
        }
    }

    fun setActive(uid: String, active: Boolean) {
        if (_state.value.busyUid != null) return

        viewModelScope.launch {
            setAdminActiveUseCase(uid, active).collect { result ->
                when (result) {
                    is ResultState.Loading ->
                        _state.update {
                            it.copy(busyUid = uid, actionMessage = "")
                        }

                    is ResultState.Success ->
                        _state.update {
                            it.copy(
                                busyUid = null,
                                actionMessage =
                                if (active) "Account enabled."
                                else "Account disabled."
                            )
                        }

                    is ResultState.Error ->
                        _state.update {
                            it.copy(
                                busyUid = null,
                                actionMessage = result.message
                            )
                        }
                }
            }
        }
    }

    fun clearMessage() {
        _state.update { it.copy(actionMessage = "") }
    }
}