package com.sujoy.aashraysetuadmin.Domain.UseCase.Enquiry

import com.sujoy.aashraysetuadmin.Domain.repo.EnquiryRepo
import javax.inject.Inject

class ObserveEnquiriesUseCase @Inject constructor(
    private val repo: EnquiryRepo
) {
    operator fun invoke(careHomeId: String) = repo.observeEnquiries(careHomeId)
}