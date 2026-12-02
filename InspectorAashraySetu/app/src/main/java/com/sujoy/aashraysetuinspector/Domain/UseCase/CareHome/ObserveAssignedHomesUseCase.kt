package com.sujoy.aashraysetuinspector.Domain.UseCase.CareHome

import com.sujoy.aashraysetuinspector.Domain.repo.CareHomeRepo
import javax.inject.Inject

class ObserveAssignedHomesUseCase @Inject constructor(
    private val repo: CareHomeRepo
) {
    operator fun invoke(homeIds: List<String>) = repo.observeHomes(homeIds)
}