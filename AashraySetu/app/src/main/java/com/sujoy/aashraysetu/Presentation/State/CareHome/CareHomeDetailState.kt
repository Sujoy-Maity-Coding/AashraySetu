package com.sujoy.aashraysetu.Presentation.State.CareHome

import com.sujoy.aashraysetu.Domain.model.CareHome
import com.sujoy.aashraysetu.Domain.model.Review
import com.sujoy.aashraysetu.Domain.model.AdmissionEnquiry

data class CareHomeDetailState(
    val isLoading: Boolean = false,
    val careHome: CareHome? = null,
    val error: String = "",

    // Visits
    val visitCode: String = "",
    val isLoggingVisit: Boolean = false,
    val visitMessage: String = "",
    val visitError: String = "",
    val myVisitCount: Int = 0,
    val lastVisitAt: Long = 0L,
    val lastVisitId: String = "",

    // Reviews
    val reviews: List<Review> = emptyList(),
    val reviewStars: Int = 0,
    val reviewComment: String = "",
    val isSubmittingReview: Boolean = false,
    val reviewMessage: String = "",
    val reviewError: String = "",

    // Admission enquiry
    val myEnquiry: AdmissionEnquiry? = null
)