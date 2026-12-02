package com.sujoy.aashraysetusuperadmin.Presentation.State.Inspector

import com.sujoy.aashraysetusuperadmin.Domain.model.CareHome

data class CreatedInspector(
    val email: String,
    val password: String,
    val homeNames: List<String>
)

data class InspectorFormState(
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val selectedHomeIds: Set<String> = emptySet(),
    val homes: List<CareHome> = emptyList(),
    val isSaving: Boolean = false,
    val error: String = "",
    val created: CreatedInspector? = null
)