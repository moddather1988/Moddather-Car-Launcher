package com.dawly.carlauncher.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.dawly.carlauncher.data.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "car_launcher_prefs")

class LauncherPreferences(private val context: Context) {

    private object Keys {
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        val ENVIRONMENT = stringPreferencesKey("scenic_environment")
        val SPEED_UNIT = stringPreferencesKey("speed_unit")
        val APP_STYLE = stringPreferencesKey("app_style")
        val APP_APPEARANCE = stringPreferencesKey("app_appearance")
        val LAYOUT_MODE = stringPreferencesKey("layout_mode")
        val SHOW_CARDS = booleanPreferencesKey("show_cards")
        val CARD_APPEARANCE = stringPreferencesKey("card_appearance")
        val CARD_TRANSPARENCY = stringPreferencesKey("card_transparency")
        val SHOW_BORDERS = booleanPreferencesKey("show_borders")
        val BORDER_THICKNESS = stringPreferencesKey("border_thickness")
        val SHOW_MEDIA_PLAYER = booleanPreferencesKey("show_media_player")
        val SHOW_BOTTOM_DOCK = booleanPreferencesKey("show_bottom_dock")
        val ICON_SIZE = stringPreferencesKey("icon_size")
        val PLAYER_STYLE = stringPreferencesKey("player_style")
        val SHOW_ALBUM_ART = booleanPreferencesKey("show_album_art")
        val ANIMATE_PLAYBACK = booleanPreferencesKey("animate_playback")
        val AFTER_BT_STOPS = stringPreferencesKey("after_bt_stops")
        val SPEED_LIMIT = intPreferencesKey("speed_limit")
        val SHOW_ACTUAL_SPEED_LIMIT = booleanPreferencesKey("show_actual_speed_limit")
        val ALERT_VOLUME = intPreferencesKey("alert_volume")
        val USE_FIXED_CITY = booleanPreferencesKey("use_fixed_city")
        val FIXED_CITY_NAME = stringPreferencesKey("fixed_city_name")
        val HANAFI_ASR = booleanPreferencesKey("hanafi_asr")
        val KEEP_SCREEN_ON = booleanPreferencesKey("keep_screen_on")
        val PERFORMANCE_MODE = stringPreferencesKey("performance_mode")
        val CAR_BRAND = stringPreferencesKey("car_brand")
        val CAR_BRAND_AR = stringPreferencesKey("car_brand_ar")
        val CAR_MODEL = stringPreferencesKey("car_model")
        val CAR_COLOR_AR = stringPreferencesKey("car_color_ar")
        val FUEL_RATE = floatPreferencesKey("fuel_rate")
        val ODOMETER_KM = longPreferencesKey("odometer_km")
        val DOCK_PACKAGES = stringPreferencesKey("dock_packages")
    }

    val settingsFlow: Flow<LauncherSettings> = context.dataStore.data
        .catch { e ->
            if (e is IOException) emit(emptyPreferences()) else throw e
        }
        .map { p ->
            val defaultDock = listOf(
                "com.google.android.apps.maps",
                "com.android.dialer",
                "SYSTEM_APP_DRAWER",
                "SYSTEM_MUSIC",
                "SYSTEM_SETTINGS"
            )
            val dockRaw = p[Keys.DOCK_PACKAGES]
            val dockList = if (dockRaw.isNullOrBlank()) defaultDock else dockRaw.split(",")

            LauncherSettings(
                onboardingCompleted = p[Keys.ONBOARDING_DONE] ?: false,
                activeEnvironment = enumValueOrDefault(p[Keys.ENVIRONMENT], ScenicEnvironment.DOWNTOWN_CAIRO),
                speedUnit = enumValueOrDefault(p[Keys.SPEED_UNIT], SpeedUnit.KMH),
                appStyle = enumValueOrDefault(p[Keys.APP_STYLE], AppStyle.CLASSIC),
                appAppearance = enumValueOrDefault(p[Keys.APP_APPEARANCE], AppAppearance.NIGHT),
                layoutMode = enumValueOrDefault(p[Keys.LAYOUT_MODE], LayoutMode.READY_THEMES),
                showCards = p[Keys.SHOW_CARDS] ?: true,
                cardAppearance = enumValueOrDefault(p[Keys.CARD_APPEARANCE], CardAppearance.GLASS),
                cardTransparency = enumValueOrDefault(p[Keys.CARD_TRANSPARENCY], CardTransparency.BALANCED),
                showCardBorders = p[Keys.SHOW_BORDERS] ?: true,
                borderThickness = enumValueOrDefault(p[Keys.BORDER_THICKNESS], BorderThickness.THIN),
                showMediaPlayer = p[Keys.SHOW_MEDIA_PLAYER] ?: true,
                showBottomDock = p[Keys.SHOW_BOTTOM_DOCK] ?: true,
                iconSize = enumValueOrDefault(p[Keys.ICON_SIZE], ElementSize.MEDIUM),
                playerVisualStyle = enumValueOrDefault(p[Keys.PLAYER_STYLE], PlayerVisualStyle.EXTENDED_WAVE),
                showAlbumArt = p[Keys.SHOW_ALBUM_ART] ?: true,
                animatePlayback = p[Keys.ANIMATE_PLAYBACK] ?: true,
                afterBtStops = enumValueOrDefault(p[Keys.AFTER_BT_STOPS], AfterBluetoothBehavior.RADIO),
                speedLimitAlertKmh = p[Keys.SPEED_LIMIT] ?: 100,
                showActualSpeedLimit = p[Keys.SHOW_ACTUAL_SPEED_LIMIT] ?: true,
                alertVolumePercent = p[Keys.ALERT_VOLUME] ?: 55,
                useFixedCity = p[Keys.USE_FIXED_CITY] ?: true,
                fixedCityName = p[Keys.FIXED_CITY_NAME] ?: "الجيزة",
                hanafiAsr = p[Keys.HANAFI_ASR] ?: false,
                keepScreenOn = p[Keys.KEEP_SCREEN_ON] ?: true,
                performanceMode = enumValueOrDefault(p[Keys.PERFORMANCE_MODE], PerformanceMode.AUTO),
                carProfile = CarProfile(
                    brand = p[Keys.CAR_BRAND] ?: "KIA",
                    brandAr = p[Keys.CAR_BRAND_AR] ?: "كيا",
                    model = p[Keys.CAR_MODEL] ?: "كيا شوما 98",
                    colorAr = p[Keys.CAR_COLOR_AR] ?: "أسود",
                    fuelRatePer100Km = p[Keys.FUEL_RATE] ?: 8.5f,
                    odometerKm = p[Keys.ODOMETER_KM] ?: 0L
                ),
                dockPackages = dockList
            )
        }

    suspend fun saveSettings(settings: LauncherSettings) {
        context.dataStore.edit { p ->
            p[Keys.ONBOARDING_DONE] = settings.onboardingCompleted
            p[Keys.ENVIRONMENT] = settings.activeEnvironment.name
            p[Keys.SPEED_UNIT] = settings.speedUnit.name
            p[Keys.APP_STYLE] = settings.appStyle.name
            p[Keys.APP_APPEARANCE] = settings.appAppearance.name
            p[Keys.LAYOUT_MODE] = settings.layoutMode.name
            p[Keys.SHOW_CARDS] = settings.showCards
            p[Keys.CARD_APPEARANCE] = settings.cardAppearance.name
            p[Keys.CARD_TRANSPARENCY] = settings.cardTransparency.name
            p[Keys.SHOW_BORDERS] = settings.showCardBorders
            p[Keys.BORDER_THICKNESS] = settings.borderThickness.name
            p[Keys.SHOW_MEDIA_PLAYER] = settings.showMediaPlayer
            p[Keys.SHOW_BOTTOM_DOCK] = settings.showBottomDock
            p[Keys.ICON_SIZE] = settings.iconSize.name
            p[Keys.PLAYER_STYLE] = settings.playerVisualStyle.name
            p[Keys.SHOW_ALBUM_ART] = settings.showAlbumArt
            p[Keys.ANIMATE_PLAYBACK] = settings.animatePlayback
            p[Keys.AFTER_BT_STOPS] = settings.afterBtStops.name
            p[Keys.SPEED_LIMIT] = settings.speedLimitAlertKmh
            p[Keys.SHOW_ACTUAL_SPEED_LIMIT] = settings.showActualSpeedLimit
            p[Keys.ALERT_VOLUME] = settings.alertVolumePercent
            p[Keys.USE_FIXED_CITY] = settings.useFixedCity
            p[Keys.FIXED_CITY_NAME] = settings.fixedCityName
            p[Keys.HANAFI_ASR] = settings.hanafiAsr
            p[Keys.KEEP_SCREEN_ON] = settings.keepScreenOn
            p[Keys.PERFORMANCE_MODE] = settings.performanceMode.name
            p[Keys.CAR_BRAND] = settings.carProfile.brand
            p[Keys.CAR_BRAND_AR] = settings.carProfile.brandAr
            p[Keys.CAR_MODEL] = settings.carProfile.model
            p[Keys.CAR_COLOR_AR] = settings.carProfile.colorAr
            p[Keys.FUEL_RATE] = settings.carProfile.fuelRatePer100Km
            p[Keys.ODOMETER_KM] = settings.carProfile.odometerKm
            p[Keys.DOCK_PACKAGES] = settings.dockPackages.joinToString(",")
        }
    }

    private inline fun <reified T : Enum<T>> enumValueOrDefault(name: String?, default: T): T {
        if (name == null) return default
        return runCatching { enumValueOf<T>(name) }.getOrDefault(default)
    }
}
