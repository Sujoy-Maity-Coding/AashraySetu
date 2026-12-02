package com.sujoy.aashraysetu.Domain.UseCase.Visit

import com.sujoy.aashraysetu.Domain.repo.VisitRepo
import javax.inject.Inject

class GetMyVisitsUseCase @Inject constructor(
    private val visitRepo: VisitRepo
) {
    operator fun invoke() = visitRepo.getMyVisits()
}