package com.sujoy.aashraysetu.Domain.UseCase.CareHome

import com.sujoy.aashraysetu.Domain.model.CareHome
import com.sujoy.aashraysetu.Domain.model.HomeFilter
import javax.inject.Inject

class FilterCareHomesUseCase @Inject constructor() {

    operator fun invoke(
        careHomes: List<CareHome>,
        filter: HomeFilter
    ): List<CareHome> = careHomes.filter { home ->
        (filter.type == null || home.type == filter.type) &&
                (!filter.freeOnly || home.monthlyFee <= 0.0) &&
                (!filter.bedsAvailableOnly || home.availableBeds > 0) &&
                home.trustScore >= filter.minTrustScore
    }
}