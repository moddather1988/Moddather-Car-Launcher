package com.dawly.carlauncher.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.dawly.carlauncher.data.model.*
import com.dawly.carlauncher.data.prefs.LauncherPreferences
import com.dawly.carlauncher.data.repository.CarMaintenanceRepository
import com.dawly.carlauncher.data.repository.CarMaintenanceState
import com.dawly.carlauncher.data.repository.LocationSpeedRepository
import com.dawly.carlauncher.data.repository.MediaRepository
import com.dawly.carlauncher.data.repository.PrayerTimesRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class LauncherViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = LauncherPreferences(application)
    private val locationRepo = LocationSpeedRepository(application)
    private val prayerRepo = PrayerTimesRepository()
    private val mediaRepo = MediaRepository(application)
    private val maintenanceRepo = CarMaintenanceRepository(application)

    private val _isPrefsLoaded = MutableStateFlow(false)
    val isPrefsLoaded: StateFlow<Boolean> = _isPrefsLoaded.asStateFlow()

    val settings: StateFlow<LauncherSettings> = prefs.settingsFlow
        .onEach { _isPrefsLoaded.value = true }
        .stateIn(viewModelScope, SharingStarted.Eagerly, LauncherSettings())

    val maintenanceState: StateFlow<CarMaintenanceState> = maintenanceRepo.stateFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, CarMaintenanceState())

    val telemetry: StateFlow<TripTelemetry> = locationRepo.telemetry
    val mediaState: StateFlow<MediaPlayerState> = mediaRepo.mediaState

    private val _prayerState = MutableStateFlow(PrayerDashboardState())
    val prayerState: StateFlow<PrayerDashboardState> = _prayerState.asStateFlow()

    private val _clockTime = MutableStateFlow("00:00")
    val clockTime: StateFlow<String> = _clockTime.asStateFlow()

    private val _clockPeriod = MutableStateFlow("ص")
    val clockPeriod: StateFlow<String> = _clockPeriod.asStateFlow()

    private val _dateAr = MutableStateFlow("")
    val dateAr: StateFlow<String> = _dateAr.asStateFlow()

    private val _installedApps = MutableStateFlow<List<InstalledApp>>(emptyList())
    val installedApps: StateFlow<List<InstalledApp>> = _installedApps.asStateFlow()

    private val _reminders = MutableStateFlow<List<MaintenanceReminder>>(emptyList())
    val reminders: StateFlow<List<MaintenanceReminder>> = _reminders.asStateFlow()

    private var lastSyncedTripKm = 0.0

    init {
        startClockAndPrayerTicker()
        loadAppsAndAudio()
        syncOdometerWithTrip()
    }

    private fun startClockAndPrayerTicker() {
        val timeFmt = SimpleDateFormat("h:mm", Locale.US)
        val dateFmt = SimpleDateFormat("EEEE، d MMMM yyyy م", Locale("ar", "EG"))

        viewModelScope.launch {
            while (true) {
                val now = Calendar.getInstance()
                _clockTime.value = timeFmt.format(now.time)
                _clockPeriod.value = if (now.get(Calendar.AM_PM) == Calendar.AM) "ص" else "م"
                _dateAr.value = dateFmt.format(now.time)

                val s = settings.value
                val (lat, lng) = locationRepo.lastCoordinates.value
                _prayerState.value = prayerRepo.computeDashboardState(
                    lat = lat,
                    lng = lng,
                    cityAr = s.fixedCityName,
                    hanafiAsr = s.hanafiAsr
                )
                locationRepo.tickTripDuration()
                delay(1000L)
            }
        }
    }

    private fun syncOdometerWithTrip() {
        viewModelScope.launch {
            telemetry.collect { t ->
                if (t.distanceKm < lastSyncedTripKm) {
                    lastSyncedTripKm = t.distanceKm
                } else {
                    val delta = t.distanceKm - lastSyncedTripKm
                    if (delta >= 0.05) {
                        lastSyncedTripKm = t.distanceKm
                        maintenanceRepo.addDrivenDistanceKm(delta)
                    }
                }
            }
        }
    }

    fun loadAppsAndAudio() {
        viewModelScope.launch(Dispatchers.IO) {
            _installedApps.value = mediaRepo.loadInstalledApps()
            mediaRepo.scanLocalAudio()
        }
    }

    fun startGps() {
        locationRepo.updateFuelRate(maintenanceState.value.fuelRatePer100Km.toFloat())
        locationRepo.startTracking()
    }

    fun resetTrip() = locationRepo.resetTrip()

    fun updateSettings(transform: (LauncherSettings) -> LauncherSettings) {
        val updated = transform(settings.value)
        locationRepo.updateFuelRate(updated.carProfile.fuelRatePer100Km)
        viewModelScope.launch {
            prefs.saveSettings(updated)
        }
    }

    fun setCarOdometerKm(km: Double) = viewModelScope.launch {
        maintenanceRepo.setOdometerKm(km)
    }

    fun updateFuelSettings(priceEgp: Double, ratePer100Km: Double) = viewModelScope.launch {
        maintenanceRepo.updateFuelSettings(priceEgp, ratePer100Km)
        locationRepo.updateFuelRate(ratePer100Km.toFloat())
    }

    fun updateMaintenanceIntervals(oilKm: Int, filterEveryN: Int) = viewModelScope.launch {
        maintenanceRepo.updateIntervals(oilKm, filterEveryN)
    }

    fun recordOilChange(withFilter: Boolean) = viewModelScope.launch {
        maintenanceRepo.recordOilChangeNow(withFilter)
    }

    fun recordFilterChange() = viewModelScope.launch {
        maintenanceRepo.recordFilterChangeNow()
    }

    fun addDockPackage(packageName: String) {
        updateSettings { current ->
            if (packageName in current.dockPackages) current
            else current.copy(dockPackages = current.dockPackages + packageName)
        }
    }

    fun removeDockPackage(packageName: String) {
        updateSettings { current ->
            current.copy(dockPackages = current.dockPackages - packageName)
        }
    }

    fun switchMediaTab(tab: MediaSourceTab) = mediaRepo.switchTab(tab)
    fun togglePlayPause() = mediaRepo.togglePlayPause()
    fun nextMedia() = mediaRepo.next()
    fun previousMedia() = mediaRepo.previous()
    fun launchApp(packageName: String) = mediaRepo.launchApp(packageName)

    fun addMaintenanceReminder(title: String, targetKm: Long?, targetDate: String?, category: String) {
        val item = MaintenanceReminder(
            id = UUID.randomUUID().toString(),
            title = title,
            targetKm = targetKm,
            targetDate = targetDate,
            category = category
        )
        _reminders.update { it + item }
    }

    override fun onCleared() {
        super.onCleared()
        locationRepo.stopTracking()
        mediaRepo.stopPlayer()
    }
}
