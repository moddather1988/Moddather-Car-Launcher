package com.dawly.carlauncher.data.model

import android.graphics.drawable.Drawable

enum class ScenicEnvironment(val titleAr: String, val subtitleAr: String) {
    DOWNTOWN_CAIRO("قلب القاهرة", "شوارع وسط البلد والمباني الكلاسيكية"),
    EGYPTIAN_DELTA("الريف المصري", "طريق زراعي وسط الغيطان والنخيل"),
    CAIRO_RING_ROAD("الدائري المصري", "طريق سريع مرتفع وحركة مرور حية"),
    COASTAL_NIGHT("الكورنيش ليلاً", "طريق ساحلي هادئ وإضاءة ليلية"),
    AUTO("تلقائي", "يتغير حسب الوقت والنهار والليل")
}

enum class SpeedUnit(val labelAr: String) { KMH("كم/س"), MPH("ميل/س") }
enum class AppStyle(val labelAr: String) { CLASSIC("كلاسيك"), IPHONE("آيفون") }
enum class AppAppearance(val labelAr: String) { NIGHT("ليلي"), DAY("نهاري"), AUTO("تلقائي") }
enum class LayoutMode(val labelAr: String) {
    SPORT("الرياضي"),
    FOCUS("التركيز"),
    READY_THEMES("ثيمات جاهزة"),
    FREE_CUSTOM("تخصيص حر")
}

enum class CardAppearance(val labelAr: String) {
    NORMAL("عادي"),
    GLASS("زجاجي"),
    IPHONE_GLASS("زجاج آيفون")
}

enum class CardTransparency(val labelAr: String) {
    LIGHT("خفيفة"),
    BALANCED("متوازنة"),
    DARK("داكنة")
}

enum class BorderThickness(val labelAr: String, val dpValue: Float) {
    THIN("رفيع", 1f),
    MEDIUM("متوسط", 1.8f),
    THICK("عريض", 2.8f)
}

enum class ElementSize(val labelAr: String, val scale: Float) {
    SMALL("صغير", 0.85f),
    MEDIUM("متوسط", 1.0f),
    LARGE("كبير", 1.18f)
}

enum class PerformanceMode(val labelAr: String) {
    AUTO("تلقائي"),
    NORMAL("عادي"),
    LITE("خفيف")
}

enum class PlayerVisualStyle(val labelAr: String) {
    EXTENDED_WAVE("الموجة الممتدة"),
    ALBUM_RING("حلقة الألبوم"),
    RHYTHM_BARS("أعمدة الإيقاع"),
    DISC("القرص"),
    LIGHT_TRACK("المسار الضوئي"),
    CAPSULE("الكبسولة"),
    COVER_GLOW("وهج الغلاف"),
    TIMELINE_BAR("الشريط الزمني")
}

enum class AfterBluetoothBehavior(val labelAr: String) {
    RADIO("الراديو"),
    PREVIOUS_SOURCE("المصدر السابق"),
    MUTE("صمت")
}

data class CarProfile(
    val brand: String = "KIA",
    val brandAr: String = "كيا",
    val model: String = "كيا شوما 98",
    val colorAr: String = "أسود",
    val fuelRatePer100Km: Float = 8.5f,
    val odometerKm: Long = 0L
)

data class TripTelemetry(
    val currentSpeedKmh: Int = 0,
    val maxSpeedKmh: Int = 0,
    val avgSpeedKmh: Int = 0,
    val distanceKm: Double = 0.0,
    val durationSeconds: Long = 0L,
    val estimatedFuelLiters: Double = 0.0,
    val gpsLocked: Boolean = false,
    val satelliteCount: Int = 0
)

data class PrayerTimeItem(
    val nameAr: String,
    val timeFormatted: String,
    val timestampMillis: Long
)

data class PrayerDashboardState(
    val cityAr: String = "الجيزة",
    val duaAr: String = "رَبِّ زِدْنِي عِلْمًا",
    val nextPrayerName: String = "الفجر",
    val nextPrayerTime: String = "05:02",
    val nextPrayerCountdown: String = "01:14:39",
    val previousPrayerName: String = "العشاء",
    val previousPrayerTime: String = "06:17",
    val previousPrayerElapsed: String = "09:30:21",
    val allPrayers: List<PrayerTimeItem> = emptyList()
)

enum class MediaSourceTab { RADIO, LIBRARY }

data class MediaPlayerState(
    val activeTab: MediaSourceTab = MediaSourceTab.LIBRARY,
    val title: String = "(001) الفاتحة.MP3",
    val subtitle: String = "ملفات الجهاز / USB",
    val isPlaying: Boolean = false
)

data class MaintenanceReminder(
    val id: String,
    val title: String,
    val targetKm: Long?,
    val targetDate: String?,
    val category: String
)

data class InstalledApp(
    val packageName: String,
    val label: String,
    val icon: Drawable? = null
)

data class LauncherSettings(
    val onboardingCompleted: Boolean = false,
    val activeEnvironment: ScenicEnvironment = ScenicEnvironment.DOWNTOWN_CAIRO,
    val speedUnit: SpeedUnit = SpeedUnit.KMH,
    val appStyle: AppStyle = AppStyle.CLASSIC,
    val appAppearance: AppAppearance = AppAppearance.NIGHT,
    val layoutMode: LayoutMode = LayoutMode.READY_THEMES,
    val showCards: Boolean = true,
    val cardAppearance: CardAppearance = CardAppearance.GLASS,
    val cardTransparency: CardTransparency = CardTransparency.BALANCED,
    val showCardBorders: Boolean = true,
    val borderThickness: BorderThickness = BorderThickness.THIN,
    val showMediaPlayer: Boolean = true,
    val showBottomDock: Boolean = true,
    val iconSize: ElementSize = ElementSize.MEDIUM,
    val playerVisualStyle: PlayerVisualStyle = PlayerVisualStyle.EXTENDED_WAVE,
    val showAlbumArt: Boolean = true,
    val animatePlayback: Boolean = true,
    val afterBtStops: AfterBluetoothBehavior = AfterBluetoothBehavior.RADIO,
    val speedLimitAlertKmh: Int = 100,
    val showActualSpeedLimit: Boolean = true,
    val alertVolumePercent: Int = 55,
    val useFixedCity: Boolean = true,
    val fixedCityName: String = "الجيزة",
    val hanafiAsr: Boolean = false,
    val keepScreenOn: Boolean = true,
    val performanceMode: PerformanceMode = PerformanceMode.AUTO,
    val carProfile: CarProfile = CarProfile(),
    val dockPackages: List<String> = listOf(
        "com.google.android.apps.maps",
        "com.android.dialer",
        "SYSTEM_APP_DRAWER",
        "SYSTEM_MUSIC",
        "SYSTEM_SETTINGS"
    )
)
