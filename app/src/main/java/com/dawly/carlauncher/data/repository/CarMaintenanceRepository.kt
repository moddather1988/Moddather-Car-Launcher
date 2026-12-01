package com.dawly.carlauncher.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.*

private val Context.maintenanceStore: DataStore<Preferences> by preferencesDataStore(name = "car_maintenance_prefs")

data class CarMaintenanceState(
    val currentOdometerKm: Double = 0.0,
    val fuelPrice92Egp: Double = 22.25,
    val fuelRatePer100Km: Double = 8.5,
    val oilIntervalKm: Int = 2000,
    val lastOilChangeKm: Long = 0L,
    val lastOilChangeDate: String = "لم يُسجّل بعد",
    val filterEveryNOilChanges: Int = 2,
    val oilChangesSinceFilter: Int = 0,
    val lastFilterChangeKm: Long = 0L,
    val lastFilterChangeDate: String = "لم يُسجّل بعد"
) {
    val nextOilChangeKm: Long get() = lastOilChangeKm + oilIntervalKm
    val remainingOilKm: Long get() = (nextOilChangeKm - currentOdometerKm.toLong())
    val nextFilterChangeKm: Long get() = lastFilterChangeKm + (oilIntervalKm * filterEveryNOilChanges)
    val remainingFilterKm: Long get() = (nextFilterChangeKm - currentOdometerKm.toLong())
    val isFilterDueNextOil: Boolean get() = oilChangesSinceFilter >= (filterEveryNOilChanges - 1)
    val isOilDueSoon: Boolean get() = lastOilChangeKm > 0 && remainingOilKm <= 200
    val isOilOverdue: Boolean get() = lastOilChangeKm > 0 && remainingOilKm <= 0

    fun calculateTripFuelLiters(tripDistanceKm: Double): Double =
        (tripDistanceKm * fuelRatePer100Km) / 100.0

    fun calculateTripFuelCostEgp(tripDistanceKm: Double): Double =
        calculateTripFuelLiters(tripDistanceKm) * fuelPrice92Egp
}

class CarMaintenanceRepository(private val context: Context) {

    private object Keys {
        val ODOMETER = doublePreferencesKey("odometer_km")
        val FUEL_PRICE = doublePreferencesKey("fuel_price_92_egp")
        val FUEL_RATE = doublePreferencesKey("fuel_rate_per_100km")
        val OIL_INTERVAL = intPreferencesKey("oil_interval_km")
        val LAST_OIL_KM = longPreferencesKey("last_oil_change_km")
        val LAST_OIL_DATE = stringPreferencesKey("last_oil_change_date")
        val FILTER_EVERY_N = intPreferencesKey("filter_every_n_oil")
        val OIL_SINCE_FILTER = intPreferencesKey("oil_changes_since_filter")
        val LAST_FILTER_KM = longPreferencesKey("last_filter_change_km")
        val LAST_FILTER_DATE = stringPreferencesKey("last_filter_change_date")
    }

    val stateFlow: Flow<CarMaintenanceState> = context.maintenanceStore.data
        .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
        .map { p ->
            CarMaintenanceState(
                currentOdometerKm = p[Keys.ODOMETER] ?: 0.0,
                fuelPrice92Egp = p[Keys.FUEL_PRICE] ?: 22.25,
                fuelRatePer100Km = p[Keys.FUEL_RATE] ?: 8.5,
                oilIntervalKm = p[Keys.OIL_INTERVAL] ?: 2000,
                lastOilChangeKm = p[Keys.LAST_OIL_KM] ?: 0L,
                lastOilChangeDate = p[Keys.LAST_OIL_DATE] ?: "لم يُسجّل بعد",
                filterEveryNOilChanges = p[Keys.FILTER_EVERY_N] ?: 2,
                oilChangesSinceFilter = p[Keys.OIL_SINCE_FILTER] ?: 0,
                lastFilterChangeKm = p[Keys.LAST_FILTER_KM] ?: 0L,
                lastFilterChangeDate = p[Keys.LAST_FILTER_DATE] ?: "لم يُسجّل بعد"
            )
        }

    suspend fun setOdometerKm(newKm: Double) {
        context.maintenanceStore.edit { p ->
            p[Keys.ODOMETER] = newKm.coerceAtLeast(0.0)
            if ((p[Keys.LAST_OIL_KM] ?: 0L) == 0L && newKm > 0) {
                p[Keys.LAST_OIL_KM] = newKm.toLong()
                p[Keys.LAST_FILTER_KM] = newKm.toLong()
            }
        }
    }

    suspend fun addDrivenDistanceKm(deltaKm: Double) {
        if (deltaKm <= 0.0) return
        context.maintenanceStore.edit { p ->
            val current = p[Keys.ODOMETER] ?: 0.0
            p[Keys.ODOMETER] = current + deltaKm
        }
    }

    suspend fun updateFuelSettings(priceEgp: Double, ratePer100Km: Double) {
        context.maintenanceStore.edit { p ->
            p[Keys.FUEL_PRICE] = priceEgp.coerceIn(1.0, 200.0)
            p[Keys.FUEL_RATE] = ratePer100Km.coerceIn(1.0, 40.0)
        }
    }

    suspend fun updateIntervals(oilIntervalKm: Int, filterEveryNOilChanges: Int) {
        context.maintenanceStore.edit { p ->
            p[Keys.OIL_INTERVAL] = oilIntervalKm.coerceIn(500, 20000)
            p[Keys.FILTER_EVERY_N] = filterEveryNOilChanges.coerceIn(1, 5)
        }
    }

    suspend fun recordOilChangeNow(withFilter: Boolean) {
        val today = SimpleDateFormat("dd/MM/yyyy", Locale.US).format(Date())
        context.maintenanceStore.edit { p ->
            val odo = (p[Keys.ODOMETER] ?: 0.0).toLong()
            p[Keys.LAST_OIL_KM] = odo
            p[Keys.LAST_OIL_DATE] = today
            if (withFilter) {
                p[Keys.LAST_FILTER_KM] = odo
                p[Keys.LAST_FILTER_DATE] = today
                p[Keys.OIL_SINCE_FILTER] = 0
            } else {
                p[Keys.OIL_SINCE_FILTER] = (p[Keys.OIL_SINCE_FILTER] ?: 0) + 1
            }
        }
    }

    suspend fun recordFilterChangeNow() {
        val today = SimpleDateFormat("dd/MM/yyyy", Locale.US).format(Date())
        context.maintenanceStore.edit { p ->
            val odo = (p[Keys.ODOMETER] ?: 0.0).toLong()
            p[Keys.LAST_FILTER_KM] = odo
            p[Keys.LAST_FILTER_DATE] = today
            p[Keys.OIL_SINCE_FILTER] = 0
        }
    }
}
