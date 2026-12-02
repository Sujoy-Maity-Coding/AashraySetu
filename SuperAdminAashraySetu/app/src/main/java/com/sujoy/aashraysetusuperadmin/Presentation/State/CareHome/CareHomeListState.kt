package com.sujoy.aashraysetusuperadmin.Presentation.State.CareHome

import com.sujoy.aashraysetusuperadmin.Domain.model.CareHome

data class CareHomeListState(
    val isLoading: Boolean = false,
    val homes: List<CareHome> = emptyList(),
    val error: String = ""
)