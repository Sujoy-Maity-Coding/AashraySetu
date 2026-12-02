package com.sujoy.aashraysetusuperadmin.Presentation.State.CareHome

import com.sujoy.aashraysetusuperadmin.Domain.model.HomeForm

data class CareHomeFormState(
    val isEdit: Boolean = false,
    val isLoadingHome: Boolean = false,
    val form: HomeForm = HomeForm(),
    val isSaving: Boolean = false,
    val error: String = "",
    val saved: Boolean = false
)