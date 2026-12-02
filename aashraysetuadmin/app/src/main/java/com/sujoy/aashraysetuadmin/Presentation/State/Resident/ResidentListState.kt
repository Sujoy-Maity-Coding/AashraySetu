package com.sujoy.aashraysetuadmin.Presentation.State.Resident

import com.sujoy.aashraysetuadmin.Domain.model.Resident

data class ResidentListState(
    val isLoading: Boolean = true,
    val residents: List<Resident> = emptyList(),
    val showDischarged: Boolean = false,
    val busyId: String? = null,
    val message: String = "",
    val error: String = ""
)