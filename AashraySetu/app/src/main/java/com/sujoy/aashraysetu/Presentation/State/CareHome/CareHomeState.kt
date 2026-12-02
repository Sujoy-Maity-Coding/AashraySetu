package com.sujoy.aashraysetu.Presentation.State.CareHome

import com.sujoy.aashraysetu.Domain.model.CareHome
import com.sujoy.aashraysetu.Domain.model.HomeFilter
import com.sujoy.aashraysetu.Domain.model.UserLocation
import com.sujoy.aashraysetu.Domain.UseCase.Recommendation.SmartHomeRecommendation

data class CareHomeState(
    val isLoading: Boolean = false,
    val careHomes: List<CareHome> = emptyList(),
    val recommendations: List<SmartHomeRecommendation.Recommendation> =
        emptyList(),
    val userLocation: UserLocation? = null,
    val isLocating: Boolean = false,
    val locationError: String = "",
    val filter: HomeFilter = HomeFilter(),
    val error: String = ""
)