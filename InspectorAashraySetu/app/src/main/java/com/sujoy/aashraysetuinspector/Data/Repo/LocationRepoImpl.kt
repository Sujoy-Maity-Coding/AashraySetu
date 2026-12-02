package com.sujoy.aashraysetuinspector.Data.Repo

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.os.Build
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import com.sujoy.aashraysetuinspector.Common.ResultState
import com.sujoy.aashraysetuinspector.Domain.model.GpsFix
import com.sujoy.aashraysetuinspector.Domain.repo.LocationRepo
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import javax.inject.Inject

class LocationRepoImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : LocationRepo {

    private val client by lazy {
        LocationServices.getFusedLocationProviderClient(context)
    }

    @SuppressLint("MissingPermission")
    override fun getCurrentLocation(): Flow<ResultState<GpsFix>> =
        callbackFlow {

            trySend(ResultState.Loading)

            if (!hasPreciseLocationPermission()) {
                trySend(
                    ResultState.Error(
                        "Precise location permission is required for " +
                                "check-in. Allow \"Precise\" location."
                    )
                )
                close()
                return@callbackFlow
            }

            val cancellation = CancellationTokenSource()

            client.getCurrentLocation(
                Priority.PRIORITY_HIGH_ACCURACY,
                cancellation.token
            )
                .addOnSuccessListener { location ->
                    when {
                        location == null ->
                            trySend(
                                ResultState.Error(
                                    "Unable to get your location. Turn on " +
                                            "GPS, move near a window or " +
                                            "outside, and try again."
                                )
                            )

                        isMock(location) ->
                            trySend(
                                ResultState.Error(
                                    "A fake (mock) location was detected. " +
                                            "Turn it off and try again."
                                )
                            )

                        else ->
                            trySend(
                                ResultState.Success(
                                    GpsFix(
                                        latitude = location.latitude,
                                        longitude = location.longitude,
                                        accuracyMeters =
                                        location.accuracy.toDouble()
                                    )
                                )
                            )
                    }
                    close()
                }
                .addOnFailureListener { exception ->
                    trySend(
                        ResultState.Error(
                            exception.message ?: "Unable to get your location."
                        )
                    )
                    close()
                }

            awaitClose { cancellation.cancel() }
        }

    private fun hasPreciseLocationPermission(): Boolean =
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

    @Suppress("DEPRECATION")
    private fun isMock(location: Location): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            location.isMock
        } else {
            location.isFromMockProvider
        }
}