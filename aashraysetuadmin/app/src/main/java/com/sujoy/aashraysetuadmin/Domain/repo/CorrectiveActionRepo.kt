package com.sujoy.aashraysetuadmin.Domain.repo

import com.sujoy.aashraysetuadmin.Common.ResultState
import com.sujoy.aashraysetuadmin.Domain.model.CorrectiveAction
import kotlinx.coroutines.flow.Flow

interface CorrectiveActionRepo {

    /** Live list of all corrective actions of this home. */
    fun observeActions(
        careHomeId: String
    ): Flow<ResultState<List<CorrectiveAction>>>

    fun respond(
        actionId: String,
        response: String
    ): Flow<ResultState<String>>
}