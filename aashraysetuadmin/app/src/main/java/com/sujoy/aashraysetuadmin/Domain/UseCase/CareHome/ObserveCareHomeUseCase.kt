package com.sujoy.aashraysetuadmin.Domain.UseCase.CareHome

import com.sujoy.aashraysetuadmin.Domain.repo.CareHomeRepo
import javax.inject.Inject

class ObserveCareHomeUseCase @Inject constructor(
    private val repo: CareHomeRepo
) {
    operator fun invoke(careHomeId: String) = repo.observeCareHome(careHomeId)
}