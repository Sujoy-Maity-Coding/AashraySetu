package com.sujoy.aashraysetu.Presentation.ViewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sujoy.aashraysetu.Common.AppConstants
import com.sujoy.aashraysetu.Common.ResultState
import com.sujoy.aashraysetu.Domain.UseCase.CareHome.FilterCareHomesUseCase
import com.sujoy.aashraysetu.Domain.UseCase.CareHome.GetCareHomesUseCase
import com.sujoy.aashraysetu.Domain.UseCase.Location.GetCurrentLocationUseCase
import com.sujoy.aashraysetu.Domain.UseCase.Recommendation.SmartHomeRecommendation
import com.sujoy.aashraysetu.Domain.model.HomeFilter
import com.sujoy.aashraysetu.Domain.model.HomeSort
import com.sujoy.aashraysetu.Presentation.State.CareHome.CareHomeState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CareHomeViewModel @Inject constructor(
    private val getCareHomesUseCase: GetCareHomesUseCase,
    private val getCurrentLocationUseCase: GetCurrentLocationUseCase,
    private val filterCareHomesUseCase: FilterCareHomesUseCase,
    private val smartHomeRecommendation: SmartHomeRecommendation
) : ViewModel() {

    private val _careHomeState = MutableStateFlow(CareHomeState())
    val careHomeState: StateFlow<CareHomeState> =
        _careHomeState.asStateFlow()

    fun getCareHomes() {
        viewModelScope.launch {
            getCareHomesUseCase().collect { result ->
                when (result) {
                    is ResultState.Loading ->
                        _careHomeState.update {
                            it.copy(isLoading = true, error = "")
                        }

                    is ResultState.Success ->
                        _careHomeState.update {
                            rebuild(
                                it.copy(
                                    isLoading = false,
                                    careHomes = result.data,
                                    error = ""
                                )
                            )
                        }

                    is ResultState.Error ->
                        _careHomeState.update {
                            it.copy(
                                isLoading = false,
                                error = result.message
                            )
                        }
                }
            }
        }
    }

    fun fetchLocation() {
        viewModelScope.launch {
            getCurrentLocationUseCase().collect { result ->
                when (result) {
                    is ResultState.Loading ->
                        _careHomeState.update {
                            it.copy(isLocating = true, locationError = "")
                        }

                    is ResultState.Success ->
                        _careHomeState.update {
                            rebuild(
                                it.copy(
                                    isLocating = false,
                                    userLocation = result.data,
                                    locationError = ""
                                )
                            )
                        }

                    is ResultState.Error ->
                        _careHomeState.update {
                            it.copy(
                                isLocating = false,
                                locationError = result.message
                            )
                        }
                }
            }
        }
    }

    fun onLocationPermissionResult(granted: Boolean) {
        if (granted) {
            fetchLocation()
        } else {
            _careHomeState.update {
                it.copy(
                    locationError = "Location permission denied. " +
                            "Showing distance from " +
                            "${AppConstants.DEFAULT_LOCATION_NAME}."
                )
            }
        }
    }

    fun updateFilter(filter: HomeFilter) {
        _careHomeState.update { rebuild(it.copy(filter = filter)) }
    }

    private fun rebuild(state: CareHomeState): CareHomeState {
        val latitude =
            state.userLocation?.latitude ?: AppConstants.DEFAULT_LATITUDE
        val longitude =
            state.userLocation?.longitude ?: AppConstants.DEFAULT_LONGITUDE

        val filtered = filterCareHomesUseCase(
            careHomes = state.careHomes,
            filter = state.filter
        )

        val ranked = smartHomeRecommendation.rankCareHomes(
            careHomes = filtered,
            preferences = SmartHomeRecommendation.Preferences(
                latitude = latitude,
                longitude = longitude
            )
        )

        val sorted = when (state.filter.sort) {
            HomeSort.BEST_MATCH -> ranked
            HomeSort.NEAREST -> ranked.sortedBy { it.distanceKm }
        }

        return state.copy(recommendations = sorted)
    }
}