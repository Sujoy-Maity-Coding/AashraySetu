package com.sujoy.aashraysetu.Domain.UseCase.Engagement

import com.sujoy.aashraysetu.Domain.model.EngagementLevel
import com.sujoy.aashraysetu.Domain.model.EngagementScore
import com.sujoy.aashraysetu.Domain.model.Visit
import javax.inject.Inject
import kotlin.math.min

/**
 * Family Engagement Score = 0.40 x visits + 0.25 x calls
 *                         + 0.20 x support + 0.15 x events   (each 0 to 1)
 * Parts that are not tracked yet (null) are left out and the remaining
 * weights are scaled up, so today the score is based on visits only.
 */
class CalculateEngagementScoreUseCase @Inject constructor() {

    operator fun invoke(
        visits: List<Visit>,
        now: Long = System.currentTimeMillis()
    ): EngagementScore {

        if (visits.isEmpty()) {
            return EngagementScore(
                level = EngagementLevel.NOT_STARTED,
                message = "Log your first visit to start your engagement score."
            )
        }

        val lastVisitAt = visits.maxOf { it.visitedAt }
        val daysSinceLast =
            ((now - lastVisitAt) / DAY_MS).toInt().coerceAtLeast(0)

        val weekIndexes = visits
            .map { ((now - it.visitedAt).coerceAtLeast(0L) / WEEK_MS).toInt() }
            .filter { it < WINDOW_WEEKS }

        val activeWeeks = weekIndexes.toSet().size

        val consistency = min(1.0, activeWeeks / TARGET_ACTIVE_WEEKS)

        val recency =
            if (daysSinceLast <= 7) {
                1.0
            } else {
                (1.0 - (daysSinceLast - 7) / 35.0).coerceIn(0.0, 1.0)
            }

        val visitRegularity = 0.6 * consistency + 0.4 * recency

        val score = round1(5.0 * combine(visitRegularity = visitRegularity))

        val level = when {
            score >= 4.0 -> EngagementLevel.HIGH
            score >= 2.5 -> EngagementLevel.OCCASIONAL
            else -> EngagementLevel.NEEDS_REMINDER
        }

        val message = when {
            daysSinceLast > 14 ->
                "It has been $daysSinceLast days since your last visit. " +
                        "A short visit or call means a lot to your parent."

            level == EngagementLevel.HIGH ->
                "Thank you for staying close to your parent."

            else ->
                "A regular visit, even a short one, brightens your " +
                        "parent's week."
        }

        return EngagementScore(
            score = score,
            level = level,
            message = message,
            visitsInWindow = weekIndexes.size,
            activeWeeks = activeWeeks,
            windowWeeks = WINDOW_WEEKS,
            lastVisitAt = lastVisitAt,
            daysSinceLastVisit = daysSinceLast
        )
    }

    /** Weighted average (0 to 1) of the parts that have data. */
    fun combine(
        visitRegularity: Double,
        callFrequency: Double? = null,
        supportRegularity: Double? = null,
        eventParticipation: Double? = null
    ): Double {
        val parts = listOf(
            0.40 to visitRegularity,
            0.25 to callFrequency,
            0.20 to supportRegularity,
            0.15 to eventParticipation
        ).mapNotNull { (weight, value) -> value?.let { weight to it } }

        val totalWeight = parts.sumOf { it.first }

        return parts.sumOf { it.first * it.second } / totalWeight
    }

    private fun round1(value: Double): Double = Math.round(value * 10) / 10.0

    private companion object {
        const val DAY_MS = 86_400_000L
        const val WEEK_MS = 7 * DAY_MS
        const val WINDOW_WEEKS = 8
        const val TARGET_ACTIVE_WEEKS = 4.0
    }
}