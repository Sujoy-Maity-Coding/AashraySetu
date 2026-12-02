package com.sujoy.aashraysetusuperadmin.Domain.UseCase.Dashboard

import com.sujoy.aashraysetusuperadmin.Domain.model.AttentionItem
import com.sujoy.aashraysetusuperadmin.Domain.model.CareHome
import com.sujoy.aashraysetusuperadmin.Domain.model.DashboardStats
import com.sujoy.aashraysetusuperadmin.Domain.model.HomeType
import com.sujoy.aashraysetusuperadmin.Domain.model.StaffUser
import javax.inject.Inject

class CalculateDashboardStatsUseCase @Inject constructor() {

    operator fun invoke(
        homes: List<CareHome>,
        admins: List<StaffUser>,
        inspectors: List<StaffUser>,
        now: Long = System.currentTimeMillis()
    ): DashboardStats {

        val activeAdminHomeIds = admins
            .filter { it.active && it.careHomeId.isNotBlank() }
            .map { it.careHomeId }
            .toSet()

        val inspectedHomeIds = inspectors
            .filter { it.active }
            .flatMap { it.assignedHomeIds }
            .toSet()

        val totalBeds = homes.sumOf { it.totalBeds.coerceAtLeast(0) }
        val freeBeds = homes.sumOf { freeBedsOf(it) }

        val occupancyPercent =
            if (totalBeds > 0) ((totalBeds - freeBeds) * 100) / totalBeds else 0

        val attention = homes
            .mapNotNull { home ->
                val issues = buildList {
                    if (home.id !in activeAdminHomeIds) {
                        add("No active home admin")
                    }
                    if (home.id !in inspectedHomeIds) {
                        add("No active inspector assigned")
                    }
                    if (home.totalBeds <= 0) {
                        add("No rooms or beds set up")
                    }
                    if (!home.verified) {
                        add("Not verified")
                    }
                    if (isOverdue(home, now)) {
                        add("Inspection overdue")
                    }
                }

                if (issues.isEmpty()) {
                    null
                } else {
                    AttentionItem(
                        homeId = home.id,
                        homeName = home.name.ifBlank { "Unnamed home" },
                        issues = issues
                    )
                }
            }
            .sortedByDescending { it.issues.size }

        return DashboardStats(
            totalHomes = homes.size,
            verifiedHomes = homes.count { it.verified },
            oldAgeHomes = homes.count { it.type == HomeType.OLD_AGE },
            orphanHomes = homes.count { it.type == HomeType.ORPHAN },
            totalBeds = totalBeds,
            freeBeds = freeBeds,
            occupancyPercent = occupancyPercent,
            totalAdmins = admins.size,
            activeAdmins = admins.count { it.active },
            disabledAdmins = admins.count { !it.active },
            activeInspectors = inspectors.count { it.active },
            homesWithoutInspector = homes.count { it.id !in inspectedHomeIds },
            overdueInspections = homes.count { isOverdue(it, now) },
            neverInspected = homes.count { it.lastInspectionAt <= 0L },
            attention = attention
        )
    }

    private fun freeBedsOf(home: CareHome): Int =
        home.availableBeds
            .coerceAtLeast(0)
            .coerceAtMost(home.totalBeds.coerceAtLeast(0))

    /** Overdue = inspected before, but more than 7 days ago. */
    private fun isOverdue(home: CareHome, now: Long): Boolean =
        home.lastInspectionAt > 0L &&
                now - home.lastInspectionAt > OVERDUE_MS

    private companion object {
        const val OVERDUE_MS = 7 * 86_400_000L
    }
}