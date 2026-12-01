package com.dawly.carlauncher.data.repository

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.os.Looper
import com.dawly.carlauncher.data.model.TripTelemetry
import com.google.android.gms.location.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.math.roundToInt

class LocationSpeedRepository(context: Context) {

    private val fusedClient: FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(context)

    private val _telemetry = MutableStateFlow(TripTelemetry())
    val telemetry: StateFlow<TripTelemetry> = _telemetry.asStateFlow()

    private val _lastCoordinates = MutableStateFlow(Pair(30.0131, 31.2089)) // Default: Giza, Egypt
    val lastCoordinates: StateFlow<Pair<Double, Double>> = _lastCoordinates.asStateFlow()

    private var lastValidLocation: Location? = null
    private var tripStartTimeMs: Long = System.currentTimeMillis()
    private var fuelRatePer100Km: Float = 8.5f
    private var isTracking = false

    private val locationCallback = object : LocationCallback() {
        override fun onLocationResult(result: LocationResult) {
            val location = result.lastLocation ?: return
            processNewLocation(location)
        }
    }

    fun updateFuelRate(rate: Float) {
        fuelRatePer100Km = rate.coerceIn(2f, 35f)
    }

    @SuppressLint("MissingPermission")
    fun startTracking() {
        if (isTracking) return
        val request = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 1000L)
            .setMinUpdateIntervalMillis(500L)
            .setMinUpdateDistanceMeters(0f)
            .build()

        runCatching {
            fusedClient.requestLocationUpdates(request, locationCallback, Looper.getMainLooper())
            isTracking = true
        }
    }

    fun stopTracking() {
        if (!isTracking) return
        fusedClient.removeLocationUpdates(locationCallback)
        isTracking = false
    }

    fun resetTrip() {
        tripStartTimeMs = System.currentTimeMillis()
        lastValidLocation = null
        _telemetry.update {
            it.copy(
                maxSpeedKmh = 0,
                avgSpeedKmh = 0,
                distanceKm = 0.0,
                durationSeconds = 0L,
                estimatedFuelLiters = 0.0
            )
        }
    }

    fun tickTripDuration() {
        val elapsedSec = ((System.currentTimeMillis() - tripStartTimeMs) / 1000L).coerceAtLeast(0L)
        _telemetry.update { current ->
            val avg = if (elapsedSec > 5 && current.distanceKm > 0.05) {
                ((current.distanceKm / (elapsedSec / 3600.0))).roundToInt()
            } else current.avgSpeedKmh
            current.copy(durationSeconds = elapsedSec, avgSpeedKmh = avg)
        }
    }

    private fun processNewLocation(location: Location) {
        _lastCoordinates.value = Pair(location.latitude, location.longitude)

        val rawSpeedKmh = (location.speed * 3.6f).roundToInt()
        val speedKmh = if (rawSpeedKmh < 2) 0 else rawSpeedKmh

        var addedDistanceKm = 0.0
        lastValidLocation?.let { prev ->
            val meters = prev.distanceTo(location)
            if (meters in 2.5f..500f && location.accuracy <= 35f) {
                addedDistanceKm = meters / 1000.0
            }
        }
        if (location.accuracy <= 35f) {
            lastValidLocation = location
        }

        _telemetry.update { current ->
            val newDist = current.distanceKm + addedDistanceKm
            val newMax = maxOf(current.maxSpeedKmh, speedKmh)
            val estFuel = (newDist * fuelRatePer100Km) / 100.0
            current.copy(
                currentSpeedKmh = speedKmh,
                maxSpeedKmh = newMax,
                distanceKm = newDist,
                estimatedFuelLiters = estFuel,
                gpsLocked = true
            )
        }
    }
}
