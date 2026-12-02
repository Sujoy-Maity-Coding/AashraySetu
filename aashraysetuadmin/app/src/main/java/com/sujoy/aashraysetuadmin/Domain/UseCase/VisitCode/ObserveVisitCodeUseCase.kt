package com.sujoy.aashraysetuadmin.Domain.UseCase.VisitCode

import com.sujoy.aashraysetuadmin.Domain.repo.VisitCodeRepo
import javax.inject.Inject

class ObserveVisitCodeUseCase @Inject constructor(
    private val repo: VisitCodeRepo
) {
    operator fun invoke(careHomeId: String) = repo.observeVisitCode(careHomeId)
}