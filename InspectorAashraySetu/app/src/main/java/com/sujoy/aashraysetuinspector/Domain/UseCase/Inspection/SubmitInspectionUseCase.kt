package com.sujoy.aashraysetuinspector.Domain.UseCase.Inspection

import com.sujoy.aashraysetuinspector.Common.ResultState
import com.sujoy.aashraysetuinspector.Domain.model.InspectionChecklist
import com.sujoy.aashraysetuinspector.Domain.model.InspectionInput
import com.sujoy.aashraysetuinspector.Domain.repo.InspectionRepo
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject

class SubmitInspectionUseCase @Inject constructor(
    private val repo: InspectionRepo
) {
    operator fun invoke(
        input: InspectionInput,
        now: Long = System.currentTimeMillis()
    ): Flow<ResultState<Double>> {

        val allScored = InspectionChecklist.CODES.all { code ->
            val score = input.scores[code]
            score != null && score in 1..5
        }

        if (!allScored) {
            return fail("Score every area from 1 to 5.")
        }

        val needsComment = InspectionChecklist.CATEGORIES.firstOrNull { category ->
            val score = input.scores[category.code] ?: 0

            score <= InspectionChecklist.LOW_SCORE &&
                    input.comments[category.code].orEmpty().trim().length < 3
        }

        if (needsComment != null) {
            return fail(
                "Write a short comment for ${needsComment.title}. A comment " +
                        "is needed for scores of ${InspectionChecklist.LOW_SCORE} " +
                        "or below."
            )
        }

        if (input.comments.values.any { it.length > 200 }) {
            return fail("Each comment must be 200 characters or fewer.")
        }

        val remarks = input.remarks.trim()

        if (remarks.length > 500) {
            return fail("Remarks must be 500 characters or fewer.")
        }

        if (input.distanceMeters > EvaluateCheckInUseCase.MAX_DISTANCE_METERS) {
            return fail("Check in again. You were too far from the home.")
        }

        val elapsed = now - input.startedAt

        if (elapsed < MIN_DURATION_MS) {
            return fail(
                "Take your time. An inspection should take at least a " +
                        "minute. Check each area properly."
            )
        }

        if (elapsed > MAX_DURATION_MS) {
            return fail(
                "This check-in is too old. Go back and check in again."
            )
        }

        val cleanComments = input.comments
            .filterKeys { it in InspectionChecklist.CODES }
            .mapValues { it.value.trim() }
            .filterValues { it.isNotEmpty() }

        return repo.submitInspection(
            input = input.copy(comments = cleanComments, remarks = remarks),
            submittedAt = now
        )
    }

    private fun fail(message: String): Flow<ResultState<Double>> =
        flowOf(ResultState.Error(message))

    private companion object {
        const val MIN_DURATION_MS = 60_000L
        const val MAX_DURATION_MS = 4 * 3_600_000L
    }
}