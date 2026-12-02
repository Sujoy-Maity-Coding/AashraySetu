package com.sujoy.aashraysetusuperadmin.Domain.repo

import com.sujoy.aashraysetusuperadmin.Common.ResultState
import com.sujoy.aashraysetusuperadmin.Domain.model.CareHome
import com.sujoy.aashraysetusuperadmin.Domain.model.HomeInput
import kotlinx.coroutines.flow.Flow

interface CareHomeRepo {

    /** Live list: updates by itself when a home is added or edited. */
    fun getCareHomes(): Flow<ResultState<List<CareHome>>>

    fun getCareHomeById(careHomeId: String): Flow<ResultState<CareHome>>

    /** Returns the new home's id. */
    fun addCareHome(input: HomeInput): Flow<ResultState<String>>

    /** Returns the home's id. */
    fun updateCareHome(
        careHomeId: String,
        input: HomeInput
    ): Flow<ResultState<String>>
}