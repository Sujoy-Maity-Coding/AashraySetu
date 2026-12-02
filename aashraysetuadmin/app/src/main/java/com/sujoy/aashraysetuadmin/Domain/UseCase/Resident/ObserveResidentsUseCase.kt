package com.sujoy.aashraysetuadmin.Domain.UseCase.Resident

import com.sujoy.aashraysetuadmin.Domain.repo.ResidentRepo
import javax.inject.Inject

class ObserveResidentsUseCase @Inject constructor(
    private val repo: ResidentRepo
) {
    operator fun invoke(careHomeId: String) = repo.observeResidents(careHomeId)
}