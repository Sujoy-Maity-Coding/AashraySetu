package com.sujoy.aashraysetuinspector.Presentation.State.Plan

import com.sujoy.aashraysetuinspector.Domain.model.WeeklyPlan

data class PlanState(
    val isLoading: Boolean = true,
    val plan: WeeklyPlan = WeeklyPlan(),
    val fixesToVerify: Int = 0,
    val error: String = ""
)