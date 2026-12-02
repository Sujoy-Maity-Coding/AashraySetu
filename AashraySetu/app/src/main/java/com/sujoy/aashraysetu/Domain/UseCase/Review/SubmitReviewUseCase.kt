package com.sujoy.aashraysetu.Domain.UseCase.Review

import com.sujoy.aashraysetu.Common.ResultState
import com.sujoy.aashraysetu.Domain.model.Review
import com.sujoy.aashraysetu.Domain.repo.ReviewRepo
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject

class SubmitReviewUseCase @Inject constructor(
    private val reviewRepo: ReviewRepo
) {
    operator fun invoke(
        careHomeId: String,
        visitId: String,
        rating: Int,
        comment: String
    ): Flow<ResultState<Review>> {

        if (visitId.isBlank()) {
            return flowOf(
                ResultState.Error(
                    "Log a visit to this home before writing a review."
                )
            )
        }

        if (rating !in 1..5) {
            return flowOf(ResultState.Error("Please select a star rating."))
        }

        val trimmed = comment.trim()

        if (trimmed.length > 500) {
            return flowOf(
                ResultState.Error("Comment must be 500 characters or fewer.")
            )
        }

        return reviewRepo.submitReview(
            careHomeId = careHomeId,
            visitId = visitId,
            rating = rating,
            comment = trimmed
        )
    }
}