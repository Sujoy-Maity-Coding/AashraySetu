package com.sujoy.aashraysetuinspector.Domain.UseCase.Location

import com.sujoy.aashraysetuinspector.Domain.repo.LocationRepo
import javax.inject.Inject

class GetCurrentLocationUseCase @Inject constructor(
    private val repo: LocationRepo
) {
    operator fun invoke() = repo.getCurrentLocation()
}