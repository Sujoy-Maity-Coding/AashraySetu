package com.sujoy.aashraysetuadmin.Presentation.State.Action

import com.sujoy.aashraysetuadmin.Domain.model.CorrectiveAction

enum class ActionFilter {
    TODO,
    WAITING,
    DONE
}

data class ActionListState(
    val isLoading: Boolean = true,
    val actions: List<CorrectiveAction> = emptyList(),
    val filter: ActionFilter = ActionFilter.TODO,
    val busyId: String? = null,
    val message: String = "",
    val error: String = ""
)