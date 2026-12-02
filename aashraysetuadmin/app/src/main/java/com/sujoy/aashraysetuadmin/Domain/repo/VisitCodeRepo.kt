package com.sujoy.aashraysetuadmin.Domain.repo

import com.sujoy.aashraysetuadmin.Common.ResultState
import com.sujoy.aashraysetuadmin.Domain.model.VisitCode
import kotlinx.coroutines.flow.Flow

interface VisitCodeRepo {

    /** Live updates. Success(null) means no code has been made yet. */
    fun observeVisitCode(careHomeId: String): Flow<ResultState<VisitCode?>>

    fun saveVisitCode(
        careHomeId: String,
        visitCode: VisitCode
    ): Flow<ResultState<VisitCode>>
}