package com.sujoy.aashraysetu.Presentation.State.CareHome

import com.sujoy.aashraysetu.Domain.model.AdmissionEnquiry
import com.sujoy.aashraysetu.Domain.model.EngagementScore
import com.sujoy.aashraysetu.Domain.model.Visit

data class MyActivityState(
    val isLoading: Boolean = false,
    val engagement: EngagementScore? = null,
    val visits: List<Visit> = emptyList(),
    val enquiries: List<AdmissionEnquiry> = emptyList(),
    val error: String = ""
)