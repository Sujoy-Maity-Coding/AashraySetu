
package com.sujoy.aashraysetu.Domain.repo

import com.sujoy.aashraysetu.Common.ResultState
import com.sujoy.aashraysetu.Domain.model.CareHome
import kotlinx.coroutines.flow.Flow

interface CareHomeRepo {

    fun getCareHomes(): Flow<ResultState<List<CareHome>>>

    fun getCareHomeById(
        careHomeId: String
    ): Flow<ResultState<CareHome>>
}
