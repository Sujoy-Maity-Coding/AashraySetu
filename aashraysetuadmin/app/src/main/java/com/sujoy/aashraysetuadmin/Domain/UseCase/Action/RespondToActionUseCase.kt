package com.sujoy.aashraysetuadmin.Domain.UseCase.Action

import com.sujoy.aashraysetuadmin.Common.ResultState
import com.sujoy.aashraysetuadmin.Domain.repo.CorrectiveActionRepo
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject

class RespondToActionUseCase @Inject constructor(
    private val repo: CorrectiveActionRepo
) {
    operator fun invoke(
        actionId: String,
        response: String
    ): Flow<ResultState<String>> {

        val clean = response.trim()

        if (clean.length !in 3..500) {
            return flowOf(
                ResultState.Error(
                    "Describe what you did to fix this (3 to 500 characters). " +
                            "The inspector will check it on the next visit."
                )
            )
        }

        return repo.respond(actionId, clean)
    }
}