package com.sujoy.aashraysetu.Domain.UseCase.Enquiry

import com.sujoy.aashraysetu.Domain.repo.AdmissionEnquiryRepo
import javax.inject.Inject

class GetMyEnquiriesUseCase @Inject constructor(
    private val repo: AdmissionEnquiryRepo
) {
    operator fun invoke() = repo.getMyEnquiries()
}