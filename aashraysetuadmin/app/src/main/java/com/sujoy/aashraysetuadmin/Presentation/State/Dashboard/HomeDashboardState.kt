package com.sujoy.aashraysetuadmin.Presentation.State.Dashboard

import com.sujoy.aashraysetuadmin.Domain.model.CareHome
import com.sujoy.aashraysetuadmin.Domain.model.VisitCode

data class HomeDashboardState(
    val isLoading: Boolean = true,
    val home: CareHome? = null,
    val error: String = "",

    val visitCode: VisitCode? = null,
    val isGenerating: Boolean = false,
    val codeMessage: String = "",
    val codeError: String = ""
)