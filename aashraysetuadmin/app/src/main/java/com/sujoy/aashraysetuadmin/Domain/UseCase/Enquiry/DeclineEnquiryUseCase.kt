package com.sujoy.aashraysetuadmin.Domain.UseCase.Enquiry

import com.sujoy.aashraysetuadmin.Common.ResultState
import com.sujoy.aashraysetuadmin.Domain.repo.EnquiryRepo
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject

class DeclineEnquiryUseCase @Inject constructor(
    private val repo: EnquiryRepo
) {
    operator fun invoke(
        enquiryId: String,
        reason: String
    ): Flow<ResultState<String>> {

        val cleanReason = reason.trim()

        if (cleanReason.length !in 3..300) {
            return flowOf(
                ResultState.Error(
                    "Write a short reason (3 to 300 characters). " +
                            "The family will see it."
                )
            )
        }

        return repo.declineEnquiry(enquiryId, cleanReason)
    }
}