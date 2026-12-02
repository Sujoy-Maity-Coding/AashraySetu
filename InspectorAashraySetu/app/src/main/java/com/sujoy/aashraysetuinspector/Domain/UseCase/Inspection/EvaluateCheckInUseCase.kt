package com.sujoy.aashraysetuinspector.Domain.UseCase.Inspection

import com.sujoy.aashraysetuinspector.Common.distanceMeters
import com.sujoy.aashraysetuinspector.Domain.model.CareHome
import com.sujoy.aashraysetuinspector.Domain.model.CheckInResult
import com.sujoy.aashraysetuinspector.Domain.model.GpsFix
import javax.inject.Inject
import kotlin.math.roundToInt

class EvaluateCheckInUseCase @Inject constructor() {

    operator fun invoke(home: CareHome, fix: GpsFix): CheckInResult {

        if (home.latitude == 0.0 && home.longitude == 0.0) {
            return CheckInResult(
                verified = false,
                distanceMeters = 0,
                message = "This home has no map location. Ask the super " +
                        "admin to add it."
            )
        }

        val distance = distanceMeters(
            fix.latitude,
            fix.longitude,
            home.latitude,
            home.longitude
        ).roundToInt()

        return when {
            fix.accuracyMeters > MAX_ACCURACY_METERS ->
                CheckInResult(
                    verified = false,
                    distanceMeters = distance,
                    message = "GPS signal is weak (accurate to only " +
                            "${fix.accuracyMeters.roundToInt()} m). Move to an " +
                            "open area and check again."
                )

            distance > MAX_DISTANCE_METERS ->
                CheckInResult(
                    verified = false,
                    distanceMeters = distance,
                    message = "You are $distance m from the home. Move " +
                            "within $MAX_DISTANCE_METERS m and check again."
                )

            else ->
                CheckInResult(
                    verified = true,
                    distanceMeters = distance,
                    message = "Check-in verified. You are $distance m from " +
                            "the home."
                )
        }
    }

    companion object {
        const val MAX_DISTANCE_METERS = 100
        const val MAX_ACCURACY_METERS = 75.0
    }
}