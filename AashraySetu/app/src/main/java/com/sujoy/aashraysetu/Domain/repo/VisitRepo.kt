package com.sujoy.aashraysetu.Domain.repo

import com.sujoy.aashraysetu.Common.ResultState
import com.sujoy.aashraysetu.Domain.model.Visit
import kotlinx.coroutines.flow.Flow

interface VisitRepo {

    fun logVisit(
        careHomeId: String,
        careHomeName: String,
        visitCode: String
    ): Flow<ResultState<Visit>>

    fun getMyVisits(): Flow<ResultState<List<Visit>>>
}