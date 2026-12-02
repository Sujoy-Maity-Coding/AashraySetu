package com.sujoy.aashraysetu.Presentation.State.CareHome

import com.sujoy.aashraysetu.Domain.model.AdmissionEnquiry

data class MeetingReminderState(
    val meetings: List<AdmissionEnquiry> = emptyList()
)