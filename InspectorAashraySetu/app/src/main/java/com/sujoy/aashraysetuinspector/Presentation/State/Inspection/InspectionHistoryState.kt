package com.sujoy.aashraysetuinspector.Presentation.State.Inspection

import com.sujoy.aashraysetuinspector.Domain.model.InspectionRecord

data class InspectionHistoryState(
    val isLoading: Boolean = true,
    val records: List<InspectionRecord> = emptyList(),
    val error: String = ""
)