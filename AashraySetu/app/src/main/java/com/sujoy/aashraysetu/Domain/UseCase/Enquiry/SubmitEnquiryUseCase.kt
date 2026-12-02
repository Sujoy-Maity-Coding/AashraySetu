package com.sujoy.aashraysetu.Domain.UseCase.Enquiry

import com.sujoy.aashraysetu.Common.ResultState
import com.sujoy.aashraysetu.Domain.model.AdmissionEnquiry
import com.sujoy.aashraysetu.Domain.model.CareNeed
import com.sujoy.aashraysetu.Domain.model.NewEnquiry
import com.sujoy.aashraysetu.Domain.repo.AdmissionEnquiryRepo
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject

class SubmitEnquiryUseCase @Inject constructor(
    private val repo: AdmissionEnquiryRepo
) {
    operator fun invoke(
        request: NewEnquiry
    ): Flow<ResultState<AdmissionEnquiry>> {

        val name = request.parentName.trim()
        val notes = request.notes.trim()

        val error = when {
            name.length !in 2..80 ->
                "Enter your parent's name."

            request.parentAge !in 40..120 ->
                "Enter a valid age between 40 and 120."

            request.careNeed !in CareNeed.ALL ->
                "Select the care your parent needs."

            request.monthlyBudget < 0.0 ->
                "Budget cannot be negative."

            notes.length > 500 ->
                "Notes must be 500 characters or fewer."

            !request.elderConsent ->
                "Please confirm that your parent agrees to this enquiry."

            else -> null
        }

        if (error != null) {
            return flowOf(ResultState.Error(error))
        }

        return repo.submitEnquiry(
            request.copy(parentName = name, notes = notes)
        )
    }
}