package com.sujoy.aashraysetu.Data.Repo

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import com.sujoy.aashraysetu.Common.ResultState
import com.sujoy.aashraysetu.Domain.model.UserLocation
import com.sujoy.aashraysetu.Domain.repo.LocationRepo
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
    override fun getCurrentLocation(): Flow<ResultState<UserLocation>> =
        callbackFlow {

            trySend(ResultState.Loading)

            if (!hasLocationPermission()) {
                trySend(ResultState.Error("Location permission is required."))
                close()
                return@callbackFlow
            }

            val cancellation = CancellationTokenSource()

            client.getCurrentLocation(
                Priority.PRIORITY_BALANCED_POWER_ACCURACY,
                cancellation.token
            )
                .addOnSuccessListener { location ->
                    if (location != null) {
                        trySend(
                            ResultState.Success(
                                UserLocation(
                                    latitude = location.latitude,
                                    longitude = location.longitude
                                )
                            )
                        )
                        close()
                    } else {
                        // Fall back to the last known location.
                        client.lastLocation
                            .addOnSuccessListener { last ->
                                if (last != null) {
                                    trySend(
                                        ResultState.Success(
                                            UserLocation(
                                                latitude = last.latitude,
                                                longitude = last.longitude
                                            )
                                        )
                                    )
                                } else {
                                    trySend(
                                        ResultState.Error(
                                            "Unable to get your location. " +
                                                    "Turn on GPS and try again."
                                        )
                                    )
                                }
                                close()
                            }
                            .addOnFailureListener { exception ->
                                trySend(
                                    ResultState.Error(
                                        exception.message
                                            ?: "Unable to get your location."
                                    )
                                )
                                close()
                            }
                    }
                }
                .addOnFailureListener { exception ->
                    trySend(
                        ResultState.Error(
                            exception.message
                                ?: "Unable to get your location."
                        )
                    )
                    close()
                }

            awaitClose { cancellation.cancel() }
        }

    private fun hasLocationPermission(): Boolean =
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED
}