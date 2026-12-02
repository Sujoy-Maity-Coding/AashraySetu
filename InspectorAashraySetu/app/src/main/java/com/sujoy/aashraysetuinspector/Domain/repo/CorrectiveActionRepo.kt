package com.sujoy.aashraysetuinspector.Domain.repo

import com.sujoy.aashraysetuinspector.Common.ResultState
import com.sujoy.aashraysetuinspector.Domain.model.CorrectiveAction
import kotlinx.coroutines.flow.Flow

interface CorrectiveActionRepo {

    /** Live list of the corrective actions of all the given homes. */
    fun observeActions(
        homeIds: List<String>
    ): Flow<ResultState<List<CorrectiveAction>>>

    /** The fix was checked and is fine. */
    fun verify(actionId: String, note: String): Flow<ResultState<String>>

    /** The fix is not enough: back to the home admin with a new deadline. */
    fun sendBack(
        actionId: String,
        note: String,
        deadlineAt: Long
    ): Flow<ResultState<String>>
}