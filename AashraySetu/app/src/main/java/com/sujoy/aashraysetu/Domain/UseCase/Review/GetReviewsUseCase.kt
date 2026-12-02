package com.sujoy.aashraysetu.Domain.UseCase.Review

import com.sujoy.aashraysetu.Domain.repo.ReviewRepo
import javax.inject.Inject

class GetReviewsUseCase @Inject constructor(
    private val reviewRepo: ReviewRepo
) {
    operator fun invoke(careHomeId: String) =
        reviewRepo.getReviews(careHomeId)
}