package com.sujoy.aashraysetuinspector.Presentation.State.Action

import com.sujoy.aashraysetuinspector.Domain.model.CorrectiveAction

enum class FollowUpFilter {
    TO_VERIFY,
    OPEN,
    DONE
}

data class FollowUpState(
    val isLoading: Boolean = true,
    val actions: List<CorrectiveAction> = emptyList(),
    val filter: FollowUpFilter = FollowUpFilter.TO_VERIFY,
    val busyId: String? = null,
    val message: String = "",
    val error: String = ""
)