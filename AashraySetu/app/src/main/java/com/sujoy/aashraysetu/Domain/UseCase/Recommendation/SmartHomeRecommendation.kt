
package com.sujoy.aashraysetu.Domain.UseCase.Recommendation

import com.sujoy.aashraysetu.Domain.model.CareHome
import javax.inject.Inject
import kotlin.math.*

class SmartHomeRecommendation @Inject constructor() {

    data class Recommendation(
        val careHome: CareHome,
        val distanceKm: Double,
        val recommendationScore: Double
    )

    data class Preferences(
        val latitude: Double,
        val longitude: Double,
        val requiredFacilities: Set<String> = emptySet(),
        val maxMonthlyFee: Double? = null
    )

    fun rankCareHomes(
        careHomes: List<CareHome>,
        preferences: Preferences
    ): List<Recommendation> {
        if (careHomes.isEmpty()) return emptyList()

        val homesWithDistance = careHomes.map { home ->
            home to distanceKm(
                preferences.latitude,
                preferences.longitude,
                home.latitude,
                home.longitude
            )
        }

        val maxDistance = homesWithDistance
            .maxOfOrNull { it.second }
            ?.coerceAtLeast(1.0) ?: 1.0

        return homesWithDistance.map { (home, distance) ->
            val trust = (home.trustScore / 5.0).coerceIn(0.0, 1.0)

            val distanceScore =
                (1.0 - distance / maxDistance).coerceIn(0.0, 1.0)

            val facilityScore =
                if (preferences.requiredFacilities.isEmpty()) {
                    1.0
                } else {
                    val facilities = home.facilities
                        .map { it.trim().lowercase() }
                        .toSet()

                    preferences.requiredFacilities
                        .map { it.trim().lowercase() }
                        .count { it in facilities }
                        .toDouble() / preferences.requiredFacilities.size
                }

            val feeScore = preferences.maxMonthlyFee?.let { maxFee ->
                if (maxFee <= 0.0) {
                    0.0
                } else {
                    (1.0 - home.monthlyFee / maxFee)
                        .coerceIn(0.0, 1.0)
                }
            } ?: 1.0

            val score = (
                    trust * 0.40 +
                            distanceScore * 0.25 +
                            facilityScore * 0.20 +
                            feeScore * 0.15
                    ) * 100.0

            Recommendation(
                careHome = home,
                distanceKm = distance,
                recommendationScore = score
            )
        }.sortedByDescending { it.recommendationScore }
    }

    private fun distanceKm(
        lat1: Double,
        lon1: Double,
        lat2: Double,
        lon2: Double
    ): Double {
        val earthRadiusKm = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)

        val a = sin(dLat / 2).pow(2) +
                cos(Math.toRadians(lat1)) *
                cos(Math.toRadians(lat2)) *
                sin(dLon / 2).pow(2)

        return earthRadiusKm * 2 * asin(sqrt(a.coerceIn(0.0, 1.0)))
    }
}
