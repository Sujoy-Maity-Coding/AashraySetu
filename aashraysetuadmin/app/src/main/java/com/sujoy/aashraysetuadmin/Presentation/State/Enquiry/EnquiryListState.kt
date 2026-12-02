package com.sujoy.aashraysetuadmin.Presentation.State.Enquiry

import com.sujoy.aashraysetuadmin.Domain.model.AdmissionEnquiry

data class EnquiryListState(
    val isLoading: Boolean = true,
    val enquiries: List<AdmissionEnquiry> = emptyList(),
    val showClosed: Boolean = false,
    val busyId: String? = null,
    val message: String = "",
    val error: String = ""
)