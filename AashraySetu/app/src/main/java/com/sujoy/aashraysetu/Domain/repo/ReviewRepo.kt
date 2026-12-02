package com.sujoy.aashraysetu.Domain.repo

import com.sujoy.aashraysetu.Common.ResultState
import com.sujoy.aashraysetu.Domain.model.Review
import kotlinx.coroutines.flow.Flow

interface ReviewRepo {

    fun getReviews(careHomeId: String): Flow<ResultState<List<Review>>>

    fun submitReview(
        careHomeId: String,
        visitId: String,
        rating: Int,
        comment: String
    ): Flow<ResultState<Review>>
}