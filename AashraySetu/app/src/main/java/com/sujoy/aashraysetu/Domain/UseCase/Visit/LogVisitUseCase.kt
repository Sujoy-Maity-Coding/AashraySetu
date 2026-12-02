package com.sujoy.aashraysetu.Domain.UseCase.Visit

import com.sujoy.aashraysetu.Common.ResultState
import com.sujoy.aashraysetu.Domain.model.Visit
import com.sujoy.aashraysetu.Domain.repo.VisitRepo
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject

class LogVisitUseCase @Inject constructor(
    private val visitRepo: VisitRepo
) {
    operator fun invoke(
        careHomeId: String,
        careHomeName: String,
        visitCode: String
    ): Flow<ResultState<Visit>> {
        val code = visitCode.trim()

        if (!code.matches(Regex("\\d{6}"))) {
            return flowOf(ResultState.Error("Enter the 6-digit visit code."))
        }

        return visitRepo.logVisit(careHomeId, careHomeName, code)
    }
}