package com.sujoy.aashraysetuinspector.Domain.UseCase.Plan

import com.sujoy.aashraysetuinspector.Domain.model.CareHome
import com.sujoy.aashraysetuinspector.Domain.model.HomeTask
import com.sujoy.aashraysetuinspector.Domain.model.InspectionStatus
import com.sujoy.aashraysetuinspector.Domain.model.WeeklyPlan
import javax.inject.Inject

/** Every home must be inspected at least once every 7 days. */
class BuildWeeklyPlanUseCase @Inject constructor() {

    operator fun invoke(
        homes: List<CareHome>,
        now: Long = System.currentTimeMillis()
    ): WeeklyPlan {

        val tasks = homes
            .map { taskFor(it, now) }
            .sortedWith(
                compareBy<HomeTask>(
                    { priority(it.status) },
                    { it.home.lastInspectionAt },
                    { it.home.name.lowercase() }
                )
            )

        return WeeklyPlan(
            tasks = tasks,
            needNow = tasks.count {
                it.status == InspectionStatus.NEVER ||
                        it.status == InspectionStatus.OVERDUE
            },
            dueSoon = tasks.count { it.status == InspectionStatus.DUE_SOON },
            upToDate = tasks.count { it.status == InspectionStatus.OK }
        )
    }

    private fun taskFor(home: CareHome, now: Long): HomeTask {
        val last = home.lastInspectionAt

        if (last <= 0L) {
            return HomeTask(home, InspectionStatus.NEVER, null, null)
        }

        val elapsed = (now - last).coerceAtLeast(0L)
        val daysSince = (elapsed / DAY_MS).toInt()

        return when {
            elapsed > WEEK_MS ->
                HomeTask(home, InspectionStatus.OVERDUE, daysSince, null)

            elapsed >= 5 * DAY_MS ->
                HomeTask(
                    home,
                    InspectionStatus.DUE_SOON,
                    daysSince,
                    (7 - daysSince).coerceAtLeast(0)
                )

            else ->
                HomeTask(home, InspectionStatus.OK, daysSince, 7 - daysSince)
        }
    }

    private fun priority(status: InspectionStatus): Int = when (status) {
        InspectionStatus.NEVER, InspectionStatus.OVERDUE -> 0
        InspectionStatus.DUE_SOON -> 1
        InspectionStatus.OK -> 2
    }

    private companion object {
        const val DAY_MS = 86_400_000L
        const val WEEK_MS = 7 * DAY_MS
    }
}