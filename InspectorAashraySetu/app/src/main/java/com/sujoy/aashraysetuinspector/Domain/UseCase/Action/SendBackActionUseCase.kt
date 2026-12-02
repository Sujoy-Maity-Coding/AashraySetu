package com.sujoy.aashraysetuinspector.Domain.UseCase.Action

import com.sujoy.aashraysetuinspector.Common.ResultState
import com.sujoy.aashraysetuinspector.Domain.repo.CorrectiveActionRepo
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject

class SendBackActionUseCase @Inject constructor(
    private val repo: CorrectiveActionRepo
) {
    operator fun invoke(
        actionId: String,
        note: String,
        days: Int,
        now: Long = System.currentTimeMillis()
    ): Flow<ResultState<String>> {

        val clean = note.trim()

        val error = when {
            clean.length !in 3..300 ->
                "Explain what is still wrong (3 to 300 characters). The " +
                        "home admin will see it."

            days !in 1..14 ->
                "Choose a new deadline between 1 and 14 days."

            else -> null
        }

        if (error != null) {
            return flowOf(ResultState.Error(error))
        }

        return repo.sendBack(
            actionId = actionId,
            note = clean,
            deadlineAt = now + days * DAY_MS
        )
    }

    private companion object {
        const val DAY_MS = 86_400_000L
    }
}