package com.sujoy.aashraysetuinspector.Presentation.State.Inspection

import com.sujoy.aashraysetuinspector.Domain.model.CareHome
import com.sujoy.aashraysetuinspector.Domain.model.CheckInResult
import com.sujoy.aashraysetuinspector.Domain.model.GpsFix

enum class InspectionStage {
    CHECK_IN,
    CHECKLIST,
    DONE
}

data class InspectionState(
    val isLoadingHome: Boolean = true,
    val home: CareHome? = null,
    val homeError: String = "",

    val stage: InspectionStage = InspectionStage.CHECK_IN,

    val isLocating: Boolean = false,
    val fix: GpsFix? = null,
    val checkIn: CheckInResult? = null,

    val startedAt: Long = 0L,
    val scores: Map<String, Int> = emptyMap(),
    val comments: Map<String, String> = emptyMap(),
    val remarks: String = "",

    val isSubmitting: Boolean = false,
    val finalScore: Double = 0.0,
    val error: String = ""
)