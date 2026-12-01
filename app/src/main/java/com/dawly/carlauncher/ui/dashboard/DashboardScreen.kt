package com.dawly.carlauncher.ui.dashboard

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import com.dawly.carlauncher.data.model.*
import com.dawly.carlauncher.data.repository.CarMaintenanceState
import com.dawly.carlauncher.ui.components.DualSpeedometer
import com.dawly.carlauncher.ui.components.DynamicMediaPlayerBar
import com.dawly.carlauncher.ui.components.EgyptianSceneCanvas
import com.dawly.carlauncher.ui.theme.*
import com.dawly.carlauncher.viewmodel.LauncherViewModel
import java.util.Locale

@Composable
fun DashboardScreen(
    viewModel: LauncherViewModel,
    onOpenSettings: () -> Unit,
    onOpenMaintenance: () -> Unit,
    onOpenAppDrawer: () -> Unit
) {
    val context = LocalContext.current
    val settings by viewModel.settings.collectAsState()
    val telemetry by viewModel.telemetry.collectAsState()
    val maintenanceState by viewModel.maintenanceState.collectAsState()
    val prayerState by viewModel.prayerState.collectAsState()
    val mediaState by viewModel.mediaState.collectAsState()
    val clockTime by viewModel.clockTime.collectAsState()
    val clockPeriod by viewModel.clockPeriod.collectAsState()
    val dateAr by viewModel.dateAr.collectAsState()
    val installedApps by viewModel.installedApps.collectAsState()

    var isNightDimmed by remember { mutableStateOf(false) }
    var showAddDockDialog by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        EgyptianSceneCanvas(
            environment = settings.activeEnvironment,
            speedKmh = telemetry.currentSpeedKmh,
            performanceMode = settings.performanceMode
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            TopDashboardBar(
                carBrand = settings.carProfile.brand,
                activeEnv = settings.activeEnvironment,
                gpsLocked = telemetry.gpsLocked,
                isDimmed = isNightDimmed,
                onCycleEnvironment = {
                    val all = ScenicEnvironment.entries
                    val next = all[(all.indexOf(settings.activeEnvironment) + 1) % all.size]
                    viewModel.updateSettings { it.copy(activeEnvironment = next) }
                },
                onToggleDim = { isNightDimmed = !isNightDimmed },
                onOpenSettings = onOpenSettings,
                onOpenWifi = { context.startActivity(Intent(Settings.ACTION_WIFI_SETTINGS)) },
                onOpenBluetooth = { context.startActivity(Intent(Settings.ACTION_BLUETOOTH_SETTINGS)) },
                onOpenGps = { context.startActivity(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)) },
                onOpenMaps = { viewModel.launchApp("com.google.android.apps.maps") }
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (settings.showCards) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DrivingStatsMiniCard(
                            maxSpeed = telemetry.maxSpeedKmh,
                            avgSpeed = telemetry.avgSpeedKmh,
                            settings = settings
                        )
                        PrayerTimesCard(
                            prayerState = prayerState,
                            settings = settings,
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else {
                    Spacer(Modifier.weight(1f))
                }

                Box(
                    modifier = Modifier.weight(1.15f),
                    contentAlignment = Alignment.Center
                ) {
                    DualSpeedometer(
                        speedKmh = telemetry.currentSpeedKmh,
                        speedUnit = settings.speedUnit,
                        speedLimitKmh = settings.speedLimitAlertKmh,
                        carColorAr = settings.carProfile.colorAr
                    )
                }

                if (settings.showCards) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TripSummaryCard(
                            telemetry = telemetry,
                            maintenance = maintenanceState,
                            settings = settings,
                            onResetTrip = { viewModel.resetTrip() },
                            onOpenMaintenance = onOpenMaintenance,
                            modifier = Modifier.weight(1.15f)
                        )
                        DigitalClockCard(
                            time = clockTime,
                            period = clockPeriod,
                            dateAr = dateAr,
                            settings = settings,
                            modifier = Modifier.weight(0.85f)
                        )
                    }
                } else {
                    Spacer(Modifier.weight(1f))
                }
            }

            if (settings.showMediaPlayer) {
                DynamicMediaPlayerBar(
                    mediaState = mediaState,
                    settings = settings,
                    onSwitchTab = { viewModel.switchMediaTab(it) },
                    onPrevious = { viewModel.previousMedia() },
                    onPlayPause = { viewModel.togglePlayPause() },
                    onNext = { viewModel.nextMedia() }
                )
                Spacer(Modifier.height(8.dp))
            }

            if (settings.showBottomDock) {
                DynamicBottomDock(
                    dockPackages = settings.dockPackages,
                    installedApps = installedApps,
                    settings = settings,
                    onOpenAppDrawer = onOpenAppDrawer,
                    onOpenSettings = onOpenSettings,
                    onLaunchPackage = { viewModel.launchApp(it) },
                    onRemovePackage = { viewModel.removeDockPackage(it) },
                    onAddClick = { showAddDockDialog = true }
                )
            }
        }

        if (isNightDimmed) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.45f))
            )
        }

        if (showAddDockDialog) {
            AddDockAppDialog(
                installedApps = installedApps,
                currentDock = settings.dockPackages,
                onSelectApp = { pkg ->
                    viewModel.addDockPackage(pkg)
                    showAddDockDialog = false
                },
                onDismiss = { showAddDockDialog = false }
            )
        }
    }
}

@Composable
private fun TopDashboardBar(
    carBrand: String,
    activeEnv: ScenicEnvironment,
    gpsLocked: Boolean,
    isDimmed: Boolean,
    onCycleEnvironment: () -> Unit,
    onToggleDim: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenWifi: () -> Unit,
    onOpenBluetooth: () -> Unit,
    onOpenGps: () -> Unit,
    onOpenMaps: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(14.dp))
                .background(BgCardDark.copy(alpha = 0.78f))
                .border(1.5.dp, AccentSportRed.copy(alpha = 0.8f), RoundedCornerShape(14.dp))
                .padding(horizontal = 16.dp, vertical = 6.dp)
        ) {
            Text(
                text = carBrand.uppercase(),
                color = AccentSportRed,
                fontSize = 18.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 2.sp
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(BgCardDark.copy(alpha = 0.75f))
                    .border(1.dp, BorderSubtle, RoundedCornerShape(14.dp))
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Rounded.Cloud, contentDescription = null, tint = AccentMint, modifier = Modifier.size(18.dp))
                Text("22°", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(BgCardDark.copy(alpha = 0.75f))
                    .border(1.dp, AccentMint.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                    .clickable(onClick = onCycleEnvironment)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Rounded.Landscape, contentDescription = null, tint = AccentMint, modifier = Modifier.size(18.dp))
                Text(activeEnv.titleAr, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            TopQuickIcon(Icons.Rounded.Map, "خرائط", onClick = onOpenMaps)
            TopQuickIcon(Icons.Rounded.LocationOn, "GPS", tint = if (gpsLocked) AccentMint else TextSecondary, onClick = onOpenGps)
            TopQuickIcon(Icons.Rounded.Bluetooth, "بلوتوث", tint = AccentCyan, onClick = onOpenBluetooth)
            TopQuickIcon(Icons.Rounded.Wifi, "واي فاي", tint = AccentMint, onClick = onOpenWifi)
            TopQuickIcon(
                if (isDimmed) Icons.Rounded.Brightness7 else Icons.Rounded.Brightness4,
                "تعتيم",
                tint = if (isDimmed) AccentAmber else TextPrimary,
                onClick = onToggleDim
            )
            TopQuickIcon(Icons.Rounded.Settings, "الإعدادات", onClick = onOpenSettings)
        }
    }
}

@Composable
private fun TopQuickIcon(
    icon: ImageVector,
    contentDesc: String,
    tint: Color = TextPrimary,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(42.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(BgCardDark.copy(alpha = 0.72f))
            .border(1.dp, BorderSubtle, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = contentDesc, tint = tint, modifier = Modifier.size(22.dp))
    }
}

@Composable
private fun DrivingStatsMiniCard(
    maxSpeed: Int,
    avgSpeed: Int,
    settings: LauncherSettings
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .launcherCard(
                appearance = settings.cardAppearance,
                transparency = settings.cardTransparency,
                showBorder = settings.showCardBorders,
                borderWidth = settings.borderThickness.dpValue.dp,
                cornerRadius = 16.dp
            )
            .padding(horizontal = 14.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("المتوسط", color = TextSecondary, fontSize = 11.sp)
            Text("$avgSpeed", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
        Text("بيانات القيادة", color = AccentMint, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("الأعلى", color = TextSecondary, fontSize = 11.sp)
            Text("$maxSpeed", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun PrayerTimesCard(
    prayerState: PrayerDashboardState,
    settings: LauncherSettings,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .launcherCard(
                appearance = settings.cardAppearance,
                transparency = settings.cardTransparency,
                showBorder = settings.showCardBorders,
                borderWidth = settings.borderThickness.dpValue.dp,
                cornerRadius = 18.dp
            )
            .padding(12.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("أوقات الصلاة", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Text(prayerState.cityAr, color = TextSecondary, fontSize = 12.sp)
        }

        Text(
            text = prayerState.duaAr,
            color = AccentMint,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("الصلاة القادمة", color = TextSecondary, fontSize = 10.sp)
                Text(prayerState.nextPrayerName, color = AccentMint, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
                Text(prayerState.nextPrayerTime, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Text(prayerState.nextPrayerCountdown, color = AccentMint.copy(alpha = 0.85f), fontSize = 11.sp)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("الصلاة السابقة", color = TextSecondary, fontSize = 10.sp)
                Text(prayerState.previousPrayerName, color = TextPrimary, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Text(prayerState.previousPrayerTime, color = TextSecondary, fontSize = 13.sp)
                Text("مضى ${prayerState.previousPrayerElapsed}", color = TextMuted, fontSize = 10.sp)
            }
        }
    }
}

@Composable
private fun TripSummaryCard(
    telemetry: TripTelemetry,
    maintenance: CarMaintenanceState,
    settings: LauncherSettings,
    onResetTrip: () -> Unit,
    onOpenMaintenance: () -> Unit,
    modifier: Modifier = Modifier
) {
    val h = telemetry.durationSeconds / 3600
    val m = (telemetry.durationSeconds % 3600) / 60
    val s = telemetry.durationSeconds % 60
    val durationStr = String.format(Locale.US, "%02d:%02d:%02d", h, m, s)
    val distStr = String.format(Locale.US, "%.1f كم", telemetry.distanceKm)
    val fuelLiters = maintenance.calculateTripFuelLiters(telemetry.distanceKm)
    val fuelCost = maintenance.calculateTripFuelCostEgp(telemetry.distanceKm)
    val fuelStr = String.format(Locale.US, "%.1f لتر • %.1f ج", fuelLiters, fuelCost)
    val odoStr = String.format(Locale.US, "%,.1f كم", maintenance.currentOdometerKm)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .launcherCard(
                appearance = settings.cardAppearance,
                transparency = settings.cardTransparency,
                showBorder = settings.showCardBorders,
                borderWidth = settings.borderThickness.dpValue.dp,
                cornerRadius = 18.dp,
                accentBorder = if (maintenance.isOilDueSoon) AccentAmber else BorderSubtle
            )
            .clickable(onClick = onOpenMaintenance)
            .padding(11.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                Icon(Icons.Rounded.Route, contentDescription = null, tint = AccentMint, modifier = Modifier.size(17.dp))
                Text("ملخص الرحلة والوقود", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
            IconButton(onClick = onResetTrip, modifier = Modifier.size(26.dp)) {
                Icon(Icons.Rounded.Refresh, contentDescription = "تصفير", tint = TextSecondary, modifier = Modifier.size(17.dp))
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text("المسافة", color = TextSecondary, fontSize = 10.sp)
                Text(distStr, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
            Column {
                Text("المدة", color = TextSecondary, fontSize = 10.sp)
                Text(durationStr, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
            Column {
                Text("بنزين 92", color = TextSecondary, fontSize = 10.sp)
                Text(fuelStr, color = AccentAmber, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("عداد السيارة: $odoStr", color = AccentCyan, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            if (maintenance.isOilDueSoon) {
                Text(
                    text = if (maintenance.isOilOverdue) "تغيير الزيت الآن!" else "زيت: ${maintenance.remainingOilKm} كم",
                    color = AccentAmber,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun DigitalClockCard(
    time: String,
    period: String,
    dateAr: String,
    settings: LauncherSettings,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .launcherCard(
                appearance = settings.cardAppearance,
                transparency = settings.cardTransparency,
                showBorder = settings.showCardBorders,
                borderWidth = settings.borderThickness.dpValue.dp,
                cornerRadius = 18.dp
            )
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(time, color = TextPrimary, fontSize = 34.sp, fontWeight = FontWeight.ExtraBold)
            Text(period, color = AccentMint, fontSize = 15.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 5.dp))
        }
        Text(
            text = dateAr,
            color = TextSecondary,
            fontSize = 11.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DynamicBottomDock(
    dockPackages: List<String>,
    installedApps: List<InstalledApp>,
    settings: LauncherSettings,
    onOpenAppDrawer: () -> Unit,
    onOpenSettings: () -> Unit,
    onLaunchPackage: (String) -> Unit,
    onRemovePackage: (String) -> Unit,
    onAddClick: () -> Unit
) {
    val iconScale = settings.iconSize.scale

    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .height((62 * iconScale).dp)
            .launcherCard(
                appearance = settings.cardAppearance,
                transparency = settings.cardTransparency,
                showBorder = settings.showCardBorders,
                borderWidth = settings.borderThickness.dpValue.dp,
                cornerRadius = 24.dp
            )
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        items(dockPackages, key = { it }) { pkg ->
            val (label, fallbackIcon) = when (pkg) {
                "com.google.android.apps.maps" -> "خرائط" to Icons.Rounded.Map
                "com.android.dialer" -> "الهاتف" to Icons.Rounded.Call
                "SYSTEM_APP_DRAWER" -> "التطبيقات" to Icons.Rounded.Apps
                "SYSTEM_MUSIC" -> "الموسيقى" to Icons.Rounded.MusicNote
                "SYSTEM_SETTINGS" -> "الإعدادات" to Icons.Rounded.Settings
                else -> {
                    val found = installedApps.find { it.packageName == pkg }
                    (found?.label ?: "تطبيق") to Icons.Rounded.Android
                }
            }

            Column(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .combinedClickable(
                        onClick = {
                            when (pkg) {
                                "SYSTEM_APP_DRAWER" -> onOpenAppDrawer()
                                "SYSTEM_SETTINGS" -> onOpenSettings()
                                "SYSTEM_MUSIC" -> onOpenAppDrawer()
                                else -> onLaunchPackage(pkg)
                            }
                        },
                        onLongClick = {
                            if (!pkg.startsWith("SYSTEM_")) {
                                onRemovePackage(pkg)
                            }
                        }
                    )
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = fallbackIcon,
                    contentDescription = label,
                    tint = if (pkg == "SYSTEM_APP_DRAWER") AccentMint else TextPrimary,
                    modifier = Modifier.size((24 * iconScale).dp)
                )
                Text(
                    text = label,
                    color = TextSecondary,
                    fontSize = (11 * iconScale).sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        item {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(AccentMint.copy(alpha = 0.16f))
                    .border(1.dp, AccentMint.copy(alpha = 0.7f), CircleShape)
                    .clickable(onClick = onAddClick),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "إضافة تطبيق", tint = AccentMint)
            }
        }
    }
}

@Composable
private fun AddDockAppDialog(
    installedApps: List<InstalledApp>,
    currentDock: List<String>,
    onSelectApp: (String) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = BgCardDark,
        title = { Text("إضافة تطبيق لشريط التطبيقات", color = TextPrimary, fontWeight = FontWeight.Bold) },
        text = {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(installedApps.filter { it.packageName !in currentDock }) { app ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(BgCardElevated)
                            .clickable { onSelectApp(app.packageName) }
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        app.icon?.let { drawable ->
                            Image(
                                bitmap = drawable.toBitmap(48, 48).asImageBitmap(),
                                contentDescription = app.label,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                        Text(app.label, color = TextPrimary, fontSize = 14.sp)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("إغلاق", color = AccentMint)
            }
        }
    )
}
