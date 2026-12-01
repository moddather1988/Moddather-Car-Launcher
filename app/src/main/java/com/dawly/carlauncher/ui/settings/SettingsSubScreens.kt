package com.dawly.carlauncher.ui.settings

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dawly.carlauncher.data.model.*
import com.dawly.carlauncher.ui.theme.*
import com.dawly.carlauncher.viewmodel.LauncherViewModel
import java.util.Locale

@Composable
fun InterfaceSettingsScreen(
    viewModel: LauncherViewModel,
    onBack: () -> Unit,
    onHome: () -> Unit
) {
    val settings by viewModel.settings.collectAsState()
    var activeTab by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDeepTeal)
            .padding(16.dp)
    ) {
        SettingsSubTopBar("الواجهة والثيمات", onBack, onHome)

        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .weight(1.35f)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SegmentedChoiceRow(
                    title = "أقسام التخصيص",
                    options = listOf(0 to "النمط والثيم", 1 to "البطاقات", 2 to "الأزرار والنص"),
                    selected = activeTab,
                    onSelect = { activeTab = it }
                )

                when (activeTab) {
                    0 -> {
                        SegmentedChoiceRow(
                            title = "الخلفية المتحركة (البيئات المصرية)",
                            options = listOf(
                                ScenicEnvironment.DOWNTOWN_CAIRO to "القاهرة",
                                ScenicEnvironment.EGYPTIAN_DELTA to "الريف",
                                ScenicEnvironment.CAIRO_RING_ROAD to "الدائري",
                                ScenicEnvironment.AUTO to "تلقائي"
                            ),
                            selected = settings.activeEnvironment,
                            onSelect = { env -> viewModel.updateSettings { it.copy(activeEnvironment = env) } }
                        )
                        SegmentedChoiceRow(
                            title = "وحدة السرعة",
                            options = SpeedUnit.entries.map { it to it.labelAr },
                            selected = settings.speedUnit,
                            onSelect = { u -> viewModel.updateSettings { it.copy(speedUnit = u) } }
                        )
                        SegmentedChoiceRow(
                            title = "شكل التطبيق",
                            options = AppStyle.entries.map { it to it.labelAr },
                            selected = settings.appStyle,
                            onSelect = { st -> viewModel.updateSettings { it.copy(appStyle = st) } }
                        )
                        SegmentedChoiceRow(
                            title = "مظهر التطبيق",
                            options = AppAppearance.entries.map { it to it.labelAr },
                            selected = settings.appAppearance,
                            onSelect = { ap -> viewModel.updateSettings { it.copy(appAppearance = ap) } }
                        )
                        SegmentedChoiceRow(
                            title = "نمط الواجهة",
                            options = LayoutMode.entries.map { it to it.labelAr },
                            selected = settings.layoutMode,
                            onSelect = { lm -> viewModel.updateSettings { it.copy(layoutMode = lm) } }
                        )
                    }
                    1 -> {
                        SettingsSwitchRow(
                            title = "عرض البطاقات على الشاشة الرئيسية",
                            checked = settings.showCards,
                            onCheckedChange = { c -> viewModel.updateSettings { it.copy(showCards = c) } }
                        )
                        SegmentedChoiceRow(
                            title = "مظهر البطاقات",
                            options = CardAppearance.entries.map { it to it.labelAr },
                            selected = settings.cardAppearance,
                            onSelect = { ca -> viewModel.updateSettings { it.copy(cardAppearance = ca) } }
                        )
                        SettingsSwitchRow(
                            title = "إطار البطاقات",
                            checked = settings.showCardBorders,
                            onCheckedChange = { b -> viewModel.updateSettings { it.copy(showCardBorders = b) } }
                        )
                        SegmentedChoiceRow(
                            title = "سماكة الإطار",
                            options = BorderThickness.entries.map { it to it.labelAr },
                            selected = settings.borderThickness,
                            onSelect = { bt -> viewModel.updateSettings { it.copy(borderThickness = bt) } }
                        )
                        SegmentedChoiceRow(
                            title = "شفافية البطاقات",
                            options = CardTransparency.entries.map { it to it.labelAr },
                            selected = settings.cardTransparency,
                            onSelect = { tr -> viewModel.updateSettings { it.copy(cardTransparency = tr) } }
                        )
                    }
                    2 -> {
                        SettingsSwitchRow(
                            title = "إظهار المشغّل",
                            checked = settings.showMediaPlayer,
                            onCheckedChange = { v -> viewModel.updateSettings { it.copy(showMediaPlayer = v) } }
                        )
                        SettingsSwitchRow(
                            title = "إظهار شريط التطبيقات السفلي",
                            checked = settings.showBottomDock,
                            onCheckedChange = { v -> viewModel.updateSettings { it.copy(showBottomDock = v) } }
                        )
                        SegmentedChoiceRow(
                            title = "حجم الأيقونات",
                            options = ElementSize.entries.map { it to it.labelAr },
                            selected = settings.iconSize,
                            onSelect = { sz -> viewModel.updateSettings { it.copy(iconSize = sz) } }
                        )
                    }
                }
            }

            LiveDashboardPreviewCard(
                title = "معاينة الواجهة",
                settings = settings,
                modifier = Modifier.weight(0.95f)
            )
        }
    }
}

@Composable
fun AudioSettingsScreen(
    viewModel: LauncherViewModel,
    onBack: () -> Unit,
    onHome: () -> Unit
) {
    val settings by viewModel.settings.collectAsState()
    val context = LocalContext.current
    var activeTab by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDeepTeal)
            .padding(16.dp)
    ) {
        SettingsSubTopBar("الصوت", onBack, onHome)

        Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Column(
                modifier = Modifier
                    .weight(1.35f)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SegmentedChoiceRow(
                    title = "إعدادات الصوت",
                    options = listOf(0 to "المشغّل", 1 to "مصادر الصوت", 2 to "تنزيل المحتوى"),
                    selected = activeTab,
                    onSelect = { activeTab = it }
                )

                when (activeTab) {
                    0 -> {
                        SettingsSwitchRow(
                            title = "إظهار مشغّل الصوت",
                            checked = settings.showMediaPlayer,
                            onCheckedChange = { v -> viewModel.updateSettings { it.copy(showMediaPlayer = v) } }
                        )
                        Text("شكل المشغّل (8 أنماط)", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.height(210.dp)
                        ) {
                            items(PlayerVisualStyle.entries) { style ->
                                val selected = settings.playerVisualStyle == style
                                Box(
                                    modifier = Modifier
                                        .height(44.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (selected) AccentMint.copy(alpha = 0.22f) else BgCardDark)
                                        .border(1.dp, if (selected) AccentMint else BorderSubtle, RoundedCornerShape(12.dp))
                                        .clickable { viewModel.updateSettings { it.copy(playerVisualStyle = style) } },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(style.labelAr, color = if (selected) AccentMint else TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        SettingsSwitchRow(
                            title = "عرض غلاف الألبوم",
                            checked = settings.showAlbumArt,
                            onCheckedChange = { v -> viewModel.updateSettings { it.copy(showAlbumArt = v) } }
                        )
                        SettingsSwitchRow(
                            title = "حركة أثناء التشغيل",
                            checked = settings.animatePlayback,
                            onCheckedChange = { v -> viewModel.updateSettings { it.copy(animatePlayback = v) } }
                        )
                    }
                    1 -> {
                        SegmentedChoiceRow(
                            title = "بعد توقف صوت البلوتوث",
                            options = AfterBluetoothBehavior.entries.map { it to it.labelAr },
                            selected = settings.afterBtStops,
                            onSelect = { b -> viewModel.updateSettings { it.copy(afterBtStops = b) } }
                        )
                        Button(
                            onClick = { context.startActivity(Intent(Settings.ACTION_BLUETOOTH_SETTINGS)) },
                            colors = ButtonDefaults.buttonColors(containerColor = BgCardDark),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().height(50.dp)
                        ) {
                            Text("البلوتوث والاقتران — إعدادات الجهاز", color = AccentMint, fontWeight = FontWeight.Bold)
                        }
                    }
                    2 -> {
                        listOf("القرآن الكريم", "الأحاديث", "القصص", "إضافة من الفلاشة (USB)").forEach { cat ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(BgCardDark)
                                    .border(1.dp, BorderSubtle, RoundedCornerShape(14.dp))
                                    .clickable { viewModel.loadAppsAndAudio() }
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(cat, color = TextPrimary, fontWeight = FontWeight.Bold)
                                Icon(Icons.Rounded.Download, contentDescription = null, tint = AccentMint)
                            }
                        }
                    }
                }
            }

            LiveDashboardPreviewCard("معاينة المشغّل", settings, modifier = Modifier.weight(0.95f))
        }
    }
}

@Composable
fun LocationSettingsScreen(
    viewModel: LauncherViewModel,
    onBack: () -> Unit,
    onHome: () -> Unit
) {
    val settings by viewModel.settings.collectAsState()
    val telemetry by viewModel.telemetry.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDeepTeal)
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SettingsSubTopBar("الموقع والوقت", onBack, onHome)

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(if (telemetry.gpsLocked) AccentMint.copy(alpha = 0.2f) else BgCardDark)
                .border(1.dp, AccentMint, RoundedCornerShape(14.dp))
                .padding(14.dp)
        ) {
            Text(
                text = if (telemetry.gpsLocked) "إشارة GPS متصلة ونشطة" else "بانتظار إشارة GPS...",
                color = AccentMint,
                fontWeight = FontWeight.Bold
            )
        }

        SegmentedChoiceRow(
            title = "مصدر الموقع",
            options = listOf(false to "موقعي الحالي (GPS)", true to "مدينة ثابتة (${settings.fixedCityName})"),
            selected = settings.useFixedCity,
            onSelect = { fixed -> viewModel.updateSettings { it.copy(useFixedCity = fixed) } }
        )

        SegmentedChoiceRow(
            title = "حساب صلاة العصر",
            options = listOf(false to "الجمهور (الهيئة المصرية)", true to "حنفي"),
            selected = settings.hanafiAsr,
            onSelect = { h -> viewModel.updateSettings { it.copy(hanafiAsr = h) } }
        )
    }
}

@Composable
fun AlertsAndMaintenanceScreen(
    viewModel: LauncherViewModel,
    initialTab: Int = 0,
    onBack: () -> Unit,
    onHome: () -> Unit
) {
    val settings by viewModel.settings.collectAsState()
    val maint by viewModel.maintenanceState.collectAsState()
    var activeTab by remember { mutableIntStateOf(initialTab) }

    var odoInput by remember(maint.currentOdometerKm) { mutableStateOf(maint.currentOdometerKm.toLong().toString()) }
    var fuelPriceInput by remember(maint.fuelPrice92Egp) { mutableStateOf(maint.fuelPrice92Egp.toString()) }
    var fuelRateInput by remember(maint.fuelRatePer100Km) { mutableStateOf(maint.fuelRatePer100Km.toString()) }
    var oilIntervalInput by remember(maint.oilIntervalKm) { mutableStateOf(maint.oilIntervalKm.toString()) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = AccentMint,
        unfocusedBorderColor = BorderSubtle,
        focusedTextColor = TextPrimary,
        unfocusedTextColor = TextPrimary
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDeepTeal)
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SettingsSubTopBar("السيارة، الصيانة، والتنبيهات (${settings.carProfile.model})", onBack, onHome)

        SegmentedChoiceRow(
            title = "الأقسام",
            options = listOf(0 to "العداد، الصيانة، والوقود", 1 to "القيادة والحساسات OBD2"),
            selected = activeTab,
            onSelect = { activeTab = it }
        )

        if (activeTab == 0) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(BgCardDark)
                    .border(1.dp, AccentMint.copy(alpha = 0.6f), RoundedCornerShape(18.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("ممشى سيارتي (متزامن تلقائياً مع الـ GPS)", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text(
                        text = String.format(Locale.US, "%,.1f كم", maint.currentOdometerKm),
                        color = AccentMint,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = odoInput,
                        onValueChange = { odoInput = it.filter { ch -> ch.isDigit() } },
                        label = { Text("قراءة عداد السيارة الحالية (كم)", color = TextSecondary) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = { odoInput.toDoubleOrNull()?.let { viewModel.setCarOdometerKm(it) } },
                        colors = ButtonDefaults.buttonColors(containerColor = AccentMint, contentColor = Color(0xFF04221A)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.height(54.dp)
                    ) {
                        Text("تحديث العداد", fontWeight = FontWeight.Bold)
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(BgCardDark)
                    .border(1.dp, if (maint.isOilDueSoon) AccentAmber else BorderSubtle, RoundedCornerShape(18.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("جدول صيانة الزيت والفلتر", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(BgCardElevated)
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text("تغيير الزيت (كل ${maint.oilIntervalKm} كم)", color = AccentMint, fontWeight = FontWeight.Bold)
                        Text("آخر تغيير: ${maint.lastOilChangeKm} كم (${maint.lastOilChangeDate})", color = TextSecondary, fontSize = 12.sp)
                        Text(
                            text = if (maint.isOilOverdue) "تجاوزت الموعد بـ ${-maint.remainingOilKm} كم!"
                            else "متبقي: ${maint.remainingOilKm} كم (عند ${maint.nextOilChangeKm} كم)",
                            color = if (maint.isOilDueSoon) AccentAmber else TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(BgCardElevated)
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text("فلتر الزيت (كل ${maint.filterEveryNOilChanges} غيار زيت)", color = AccentCyan, fontWeight = FontWeight.Bold)
                        Text("آخر تغيير: ${maint.lastFilterChangeKm} كم (${maint.lastFilterChangeDate})", color = TextSecondary, fontSize = 12.sp)
                        Text(
                            text = if (maint.isFilterDueNextOil) "تنبيه: غيار الزيت القادم يشمل الفلتر!"
                            else "متبقي: ${maint.remainingFilterKm} كم",
                            color = if (maint.isFilterDueNextOil) AccentAmber else TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = { viewModel.recordOilChange(withFilter = false) },
                        colors = ButtonDefaults.buttonColors(containerColor = AccentMint, contentColor = Color(0xFF04221A)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).height(46.dp)
                    ) {
                        Text("تسجيل تغيير زيت فقط", fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = { viewModel.recordOilChange(withFilter = true) },
                        colors = ButtonDefaults.buttonColors(containerColor = AccentCyan, contentColor = Color(0xFF04221A)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).height(46.dp)
                    ) {
                        Text("تغيير زيت + فلتر معاً", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = { viewModel.recordFilterChange() },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.height(46.dp)
                    ) {
                        Text("تغيير الفلتر فقط", color = TextPrimary)
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = oilIntervalInput,
                        onValueChange = { oilIntervalInput = it.filter { ch -> ch.isDigit() } },
                        label = { Text("مسافة تغيير الزيت (كم)", color = TextSecondary) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedButton(
                        onClick = {
                            oilIntervalInput.toIntOrNull()?.let { viewModel.updateMaintenanceIntervals(it, 2) }
                        },
                        modifier = Modifier.height(54.dp)
                    ) {
                        Text("حفظ المسافة", color = AccentMint)
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(BgCardDark)
                    .border(1.dp, BorderSubtle, RoundedCornerShape(18.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("إعدادات الوقود وتكلفة الرحلة (بنزين 92)", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = fuelPriceInput,
                        onValueChange = { fuelPriceInput = it },
                        label = { Text("سعر اللتر (ج.م)", color = TextSecondary) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = fuelRateInput,
                        onValueChange = { fuelRateInput = it },
                        label = { Text("الاستهلاك (لتر / 100 كم)", color = TextSecondary) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = {
                            val p = fuelPriceInput.toDoubleOrNull() ?: 22.25
                            val r = fuelRateInput.toDoubleOrNull() ?: 8.5
                            viewModel.updateFuelSettings(p, r)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AccentAmber, contentColor = Color.Black),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.height(54.dp)
                    ) {
                        Text("حفظ الوقود", fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else {
            SegmentedChoiceRow(
                title = "نبهني عند تجاوز السرعة (كم/س)",
                options = listOf(80 to "80", 100 to "100", 120 to "120", 140 to "140"),
                selected = settings.speedLimitAlertKmh,
                onSelect = { lim -> viewModel.updateSettings { it.copy(speedLimitAlertKmh = lim) } }
            )
            SettingsSwitchRow(
                title = "عرض حد السرعة الفعلي (OpenStreetMap)",
                subtitle = "تظهر لوحة السرعة تلقائياً عند توفر بيانات الطريق",
                checked = settings.showActualSpeedLimit,
                onCheckedChange = { v -> viewModel.updateSettings { it.copy(showActualSpeedLimit = v) } }
            )
            listOf(
                "حرارة المحرك (OBD2)" to "تنبيه مرئي وصوتي عند ارتفاع الحرارة",
                "فولت البطارية (OBD2)" to "مراقبة ضعف البطارية أو الدينامو",
                "أعطال السيارة (DTC)" to "قراءة لمبة الأعطال فوراً",
                "ضغط وحرارة الكفرات (TPMS)" to "متابعة ضغط الإطارات"
            ).forEach { (title, sub) ->
                SettingsSwitchRow(title = title, subtitle = sub, checked = true, onCheckedChange = {})
            }
        }
    }
}

@Composable
fun SystemSettingsScreen(
    viewModel: LauncherViewModel,
    onBack: () -> Unit,
    onHome: () -> Unit
) {
    val context = LocalContext.current
    val settings by viewModel.settings.collectAsState()

    val ramInfo = remember {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val mi = ActivityManager.MemoryInfo()
        am.getMemoryInfo(mi)
        val totalGb = mi.totalMem / (1024.0 * 1024.0 * 1024.0)
        val availGb = mi.availMem / (1024.0 * 1024.0 * 1024.0)
        Pair(totalGb, (totalGb - availGb).coerceAtLeast(0.0))
    }

    val storageInfo = remember {
        val stat = StatFs(Environment.getDataDirectory().path)
        val totalGb = (stat.blockCountLong * stat.blockSizeLong) / (1024.0 * 1024.0 * 1024.0)
        val availGb = (stat.availableBlocksLong * stat.blockSizeLong) / (1024.0 * 1024.0 * 1024.0)
        Pair(totalGb, (totalGb - availGb).coerceAtLeast(0.0))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDeepTeal)
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SettingsSubTopBar("النظام والصلاحيات", onBack, onHome)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(BgCardDark)
                .border(1.dp, BorderSubtle, RoundedCornerShape(16.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text("تفاصيل المسجل / الجهاز", color = AccentMint, fontWeight = FontWeight.Bold)
            Text("الشركة: ${Build.MANUFACTURER} • الموديل: ${Build.MODEL}", color = TextPrimary, fontSize = 14.sp)
            Text("النظام: Android ${Build.VERSION.RELEASE}", color = TextSecondary, fontSize = 13.sp)
        }

        TelemetryProgressCard("الذاكرة المؤقتة (RAM)", ramInfo.second, ramInfo.first)
        TelemetryProgressCard("التخزين الداخلي", storageInfo.second, storageInfo.first)

        SegmentedChoiceRow(
            title = "أداء الواجهة (للمسجلات الاقتصادية)",
            options = PerformanceMode.entries.map { it to it.labelAr },
            selected = settings.performanceMode,
            onSelect = { pm -> viewModel.updateSettings { it.copy(performanceMode = pm) } }
        )

        SettingsSwitchRow(
            title = "إبقاء الشاشة مضاءة أثناء القيادة",
            checked = settings.keepScreenOn,
            onCheckedChange = { k -> viewModel.updateSettings { it.copy(keepScreenOn = k) } }
        )

        Button(
            onClick = { context.startActivity(Intent(Settings.ACTION_HOME_SETTINGS)) },
            colors = ButtonDefaults.buttonColors(containerColor = AccentMint, contentColor = Color(0xFF04221A)),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) {
            Text("تعيين كواجهة رئيسية افتراضية للسيارة", fontWeight = FontWeight.ExtraBold)
        }
    }
}

@Composable
private fun TelemetryProgressCard(title: String, usedGb: Double, totalGb: Double) {
    val ratio = if (totalGb > 0) (usedGb / totalGb).toFloat().coerceIn(0f, 1f) else 0f
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(BgCardDark)
            .border(1.dp, BorderSubtle, RoundedCornerShape(16.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(title, color = TextPrimary, fontWeight = FontWeight.Bold)
            Text(
                String.format(Locale.US, "المستخدم: %.1f / %.1f ج.ب", usedGb, totalGb),
                color = AccentMint,
                fontSize = 13.sp
            )
        }
        LinearProgressIndicator(
            progress = { ratio },
            color = AccentMint,
            trackColor = BgCardElevated,
            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp))
        )
    }
}
