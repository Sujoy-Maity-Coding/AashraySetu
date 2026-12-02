package com.sujoy.aashraysetu.Presentation.State.CareHome

import com.sujoy.aashraysetu.Domain.model.CareHome
import com.sujoy.aashraysetu.Domain.model.CareNeed

data class AdmissionEnquiryState(
    val careHome: CareHome? = null,
    val parentName: String = "",
    val parentAge: String = "",
    val careNeed: String = CareNeed.INDEPENDENT,
    val monthlyBudget: String = "",
    val notes: String = "",
    val consent: Boolean = false,
    val isSubmitting: Boolean = false,
    val error: String = "",
    val submitted: Boolean = false
)