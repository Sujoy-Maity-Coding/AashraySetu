package com.sujoy.aashraysetu.Domain.UseCase.Location

import com.sujoy.aashraysetu.Domain.repo.LocationRepo
import javax.inject.Inject

class GetCurrentLocationUseCase @Inject constructor(
    private val locationRepo: LocationRepo
) {
    operator fun invoke() = locationRepo.getCurrentLocation()
}