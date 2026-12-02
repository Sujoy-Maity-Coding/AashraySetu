package com.sujoy.aashraysetuinspector.Domain.UseCase.Action

import com.sujoy.aashraysetuinspector.Common.ResultState
import com.sujoy.aashraysetuinspector.Domain.repo.CorrectiveActionRepo
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject

class VerifyActionUseCase @Inject constructor(
    private val repo: CorrectiveActionRepo
) {
    operator fun invoke(
        actionId: String,
        note: String
    ): Flow<ResultState<String>> {

        val clean = note.trim()

        if (clean.length > 300) {
            return flowOf(
                ResultState.Error("The note must be 300 characters or fewer.")
            )
        }

        return repo.verify(actionId, clean)
    }
}