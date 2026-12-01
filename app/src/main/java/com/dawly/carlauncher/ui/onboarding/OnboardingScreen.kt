package com.dawly.carlauncher.ui.onboarding

import android.Manifest
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dawly.carlauncher.data.model.PerformanceMode
import com.dawly.carlauncher.data.model.ScenicEnvironment
import com.dawly.carlauncher.data.model.SpeedUnit
import com.dawly.carlauncher.ui.components.DualSpeedometer
import com.dawly.carlauncher.ui.components.EgyptianSceneCanvas
import com.dawly.carlauncher.ui.theme.*
import com.dawly.carlauncher.viewmodel.LauncherViewModel

private data class CarBrandOption(
    val code: String,
    val nameAr: String,
    val accent: Color,
    val models: List<String>
)

private val carBrandsCatalog = listOf(
    CarBrandOption(
        code = "KIA",
        nameAr = "كيا",
        accent = AccentSportRed,
        models = listOf("كيا شوما 98", "كيا سيراتو", "كيا أوبتيما 2014", "كيا سبورتاج", "كيا بيكانتو")
    ),
    CarBrandOption(
        code = "HYUNDAI",
        nameAr = "هيونداي",
        accent = AccentBlue,
        models = listOf("هيونداي إلنترا", "هيونداي فيرنا", "هيونداي أكسنت", "هيونداي توسان")
    ),
    CarBrandOption(
        code = "NISSAN",
        nameAr = "نيسان",
        accent = TextPrimary,
        models = listOf("نيسان صني", "نيسان سنترا", "نيسان قشقاي")
    ),
    CarBrandOption(
        code = "CHEVROLET",
        nameAr = "شيفروليه",
        accent = AccentAmber,
        models = listOf("شيفروليه لانوس", "شيفروليه أفيو", "شيفروليه أوبترا")
    ),
    CarBrandOption(
        code = "TOYOTA",
        nameAr = "تويوتا",
        accent = AccentSportRed,
        models = listOf("تويوتا كورولا", "تويوتا ياريس", "تويوتا فورتشنر")
    ),
    CarBrandOption(
        code = "MERCEDES",
        nameAr = "مرسيدس بنز",
        accent = TextPrimary,
        models = listOf("مرسيدس C180", "مرسيدس E200", "مرسيدس GLC")
    ),
    CarBrandOption(
        code = "BMW",
        nameAr = "بي إم دبليو",
        accent = AccentBlue,
        models = listOf("BMW 320i", "BMW X3", "BMW 520i")
    ),
    CarBrandOption(
        code = "HONDA",
        nameAr = "هوندا",
        accent = AccentSportRed,
        models = listOf("هوندا سيفيك", "هوندا أكورد", "هوندا CR-V")
    ),
    CarBrandOption(
        code = "AUDI",
        nameAr = "أودي",
        accent = TextPrimary,
        models = listOf("أودي A4", "أودي Q3", "أودي Q5")
    )
)

private val egyptCities = listOf(
    "موقعي الحالي (GPS تلقائي)",
    "الجيزة",
    "القاهرة",
    "الإسكندرية",
    "المنصورة",
    "طنطا",
    "الزقازيق",
    "أسيوط",
    "أسوان",
    "السويس",
    "الإسماعيلية",
    "بورسعيد"
)

@Composable
fun OnboardingScreen(
    viewModel: LauncherViewModel,
    onFinish: () -> Unit
) {
    var currentStep by remember { mutableIntStateOf(1) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDeepTeal)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Car Launcher Pro",
                color = TextPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (step in 1..5) {
                        Box(
                            modifier = Modifier
                                .width(28.dp)
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(if (step <= currentStep) AccentMint else BorderSubtle)
                        )
                    }
                }
                Text(
                    text = "$currentStep/5",
                    color = TextSecondary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(vertical = 12.dp)
        ) {
            when (currentStep) {
                1 -> StepWelcome()
                2 -> StepPermissions(onSkip = { currentStep = 3 })
                3 -> StepCitySetup(viewModel = viewModel)
                4 -> StepCarSelection(viewModel = viewModel)
                5 -> StepThemeSelection(viewModel = viewModel)
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (currentStep > 1) {
                OutlinedButton(
                    onClick = { currentStep-- },
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, BorderSubtle),
                    modifier = Modifier.height(50.dp).width(140.dp)
                ) {
                    Text("رجوع", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                }
            } else {
                Spacer(Modifier.width(140.dp))
            }

            Button(
                onClick = {
                    if (currentStep < 5) {
                        currentStep++
                    } else {
                        viewModel.updateSettings { it.copy(onboardingCompleted = true) }
                        viewModel.startGps()
                        onFinish()
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = AccentMint,
                    contentColor = Color(0xFF04221A)
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .height(50.dp)
                    .width(if (currentStep == 5) 260.dp else 180.dp)
            ) {
                Text(
                    text = if (currentStep == 5) "ابدأ الاستخدام" else "التالي",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}

@Composable
private fun StepWelcome() {
    Row(
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "أهلاً بك في واجهة سيارتك الذكية",
                color = TextPrimary,
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = "لانشر احترافي مصمم لشاشات السيارات 9 بوصة، يجمع بين العداد الدائري والديجيتال، مواقيت الصلاة أوفلاين، ملخص الرحلة وتكلفة بنزين 92، وصيانة الزيت والفلتر، مع خلفيات مصرية متحركة تتفاعل مع سرعتك الحقيقية.",
                color = TextSecondary,
                fontSize = 15.sp,
                lineHeight = 24.sp
            )
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                WelcomeFeatureChip(Icons.Rounded.Speed, "عداد GPS مزدوج")
                WelcomeFeatureChip(Icons.Rounded.Mosque, "مواقيت الصلاة")
                WelcomeFeatureChip(Icons.Rounded.Landscape, "خلفيات مصرية")
            }
        }

        Box(
            modifier = Modifier
                .weight(0.95f)
                .fillMaxHeight()
                .clip(RoundedCornerShape(22.dp))
                .border(1.dp, BorderSubtle, RoundedCornerShape(22.dp)),
            contentAlignment = Alignment.Center
        ) {
            EgyptianSceneCanvas(
                environment = ScenicEnvironment.DOWNTOWN_CAIRO,
                speedKmh = 45,
                performanceMode = PerformanceMode.NORMAL
            )
            DualSpeedometer(
                speedKmh = 60,
                speedUnit = SpeedUnit.KMH,
                speedLimitKmh = 100,
                carColorAr = "أسود",
                modifier = Modifier.size(210.dp)
            )
        }
    }
}

@Composable
private fun WelcomeFeatureChip(icon: ImageVector, label: String) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(BgCardDark)
            .border(1.dp, AccentMint.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(icon, contentDescription = null, tint = AccentMint, modifier = Modifier.size(18.dp))
        Text(label, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun StepPermissions(onSkip: () -> Unit) {
    val context = LocalContext.current
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { }

    Row(
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Column(
            modifier = Modifier
                .weight(1.25f)
                .fillMaxHeight()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("تفعيل الصلاحيات", color = TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text(
                "ليعمل التطبيق معك بسلاسة، فعّل الصلاحيات وخدمة الموقع GPS لقراءة العداد ومواقيت الصلاة.",
                color = TextSecondary,
                fontSize = 13.sp
            )

            OutlinedButton(
                onClick = onSkip,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, BorderSubtle),
                modifier = Modifier.fillMaxWidth().height(44.dp)
            ) {
                Text("تخطي", color = TextPrimary, fontSize = 15.sp)
            }

            PermissionRowCard(
                icon = Icons.Rounded.LocationOn,
                title = "الموقع (GPS)",
                subtitle = "العداد والخرائط والطقس حسب موقعك",
                buttonText = "سماح",
                onClick = {
                    permissionLauncher.launch(
                        arrayOf(
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                        )
                    )
                }
            )

            PermissionRowCard(
                icon = Icons.Rounded.Bluetooth,
                title = "الأجهزة القريبة",
                subtitle = "للاتصال بالبلوتوث وحساسات OBD2",
                buttonText = "سماح",
                onClick = {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        permissionLauncher.launch(
                            arrayOf(
                                Manifest.permission.BLUETOOTH_CONNECT,
                                Manifest.permission.BLUETOOTH_SCAN
                            )
                        )
                    }
                }
            )

            PermissionRowCard(
                icon = Icons.Rounded.MusicNote,
                title = "الملفات الصوتية",
                subtitle = "البحث في المكتبة المحلية والفلاشة",
                buttonText = "سماح",
                onClick = {
                    val audioPerm = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        Manifest.permission.READ_MEDIA_AUDIO
                    } else {
                        Manifest.permission.READ_EXTERNAL_STORAGE
                    }
                    permissionLauncher.launch(arrayOf(audioPerm))
                }
            )

            PermissionRowCard(
                icon = Icons.Rounded.Notifications,
                title = "الوصول للإشعارات",
                subtitle = "توجيه الملاحة وعنوان المقطع الصوتي",
                buttonText = "إدارة الوصول",
                onClick = {
                    context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
                }
            )

            Button(
                onClick = { context.startActivity(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)) },
                colors = ButtonDefaults.buttonColors(containerColor = AccentBlue),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(46.dp)
            ) {
                Text("مفعّل • إعدادات الموقع GPS", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }

        Box(
            modifier = Modifier
                .weight(0.95f)
                .fillMaxHeight()
                .clip(RoundedCornerShape(20.dp))
                .background(BgCardDark)
                .border(1.dp, BorderSubtle, RoundedCornerShape(20.dp)),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                    FloatingIconBadge(Icons.Rounded.Map)
                    FloatingIconBadge(Icons.Rounded.Bluetooth)
                    FloatingIconBadge(Icons.Rounded.MusicNote)
                    FloatingIconBadge(Icons.Rounded.Image)
                }

                Canvas(modifier = Modifier.size(180.dp, 120.dp)) {
                    val cx = size.width / 2f
                    val cy = size.height * 0.62f
                    val diamond = Path().apply {
                        moveTo(cx, cy - 48.dp.toPx())
                        lineTo(cx + 80.dp.toPx(), cy)
                        lineTo(cx, cy + 48.dp.toPx())
                        lineTo(cx - 80.dp.toPx(), cy)
                        close()
                    }
                    drawPath(diamond, color = AccentMint.copy(alpha = 0.16f))
                    drawPath(diamond, color = AccentMint, style = Stroke(width = 2.dp.toPx()))
                    drawCircle(AccentMint, radius = 18.dp.toPx(), center = Offset(cx, cy - 22.dp.toPx()))
                    drawCircle(BgDeepTeal, radius = 7.dp.toPx(), center = Offset(cx, cy - 22.dp.toPx()))
                }

                Text(
                    text = "فعّل الموقع و GPS، أو اختر تخطي",
                    color = TextSecondary,
                    fontSize = 13.sp
                )
            }
        }
    }
}

@Composable
private fun FloatingIconBadge(icon: ImageVector) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(BgCardElevated)
            .border(1.dp, AccentMint.copy(alpha = 0.6f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = AccentMint, modifier = Modifier.size(22.dp))
    }
}

@Composable
private fun PermissionRowCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    buttonText: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(BgCardDark)
            .border(1.dp, BorderSubtle, RoundedCornerShape(16.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            Icon(icon, contentDescription = null, tint = AccentMint, modifier = Modifier.size(26.dp))
            Column {
                Text(title, color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text(subtitle, color = TextSecondary, fontSize = 12.sp)
            }
        }
        OutlinedButton(
            onClick = onClick,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, AccentMint.copy(alpha = 0.6f))
        ) {
            Text(buttonText, color = TextPrimary, fontSize = 13.sp)
        }
    }
}

@Composable
private fun StepCitySetup(viewModel: LauncherViewModel) {
    val settings by viewModel.settings.collectAsState()
    var showCityDialog by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("تحديد المدينة والموقع", color = TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text(
                "يتم استخدام المدينة لحساب مواقيت الصلاة والطقس بدقة حتى بدون اتصال بالإنترنت.",
                color = TextSecondary,
                fontSize = 14.sp
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(BgCardDark)
                    .border(1.dp, AccentMint.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
                    .clickable { showCityDialog = true }
                    .padding(horizontal = 18.dp, vertical = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Rounded.LocationCity, contentDescription = null, tint = AccentMint)
                    Text("المدينة", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
                Text(
                    text = if (settings.useFixedCity) settings.fixedCityName else "موقعي الحالي",
                    color = AccentMint,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .clip(RoundedCornerShape(20.dp))
                .border(1.dp, BorderSubtle, RoundedCornerShape(20.dp)),
            contentAlignment = Alignment.Center
        ) {
            EgyptianSceneCanvas(
                environment = ScenicEnvironment.EGYPTIAN_DELTA,
                speedKmh = 20,
                performanceMode = settings.performanceMode
            )
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("معاينة الإعداد", color = TextSecondary, fontSize = 12.sp)
                DualSpeedometer(
                    speedKmh = 0,
                    speedUnit = settings.speedUnit,
                    speedLimitKmh = settings.speedLimitAlertKmh,
                    carColorAr = settings.carProfile.colorAr,
                    modifier = Modifier.size(190.dp)
                )
            }
        }
    }

    if (showCityDialog) {
        AlertDialog(
            onDismissRequest = { showCityDialog = false },
            containerColor = BgCardDark,
            title = { Text("اختر المدينة", color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                LazyColumn(
                    modifier = Modifier.height(250.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(egyptCities) { city ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(BgCardElevated)
                                .clickable {
                                    if (city.startsWith("موقعي")) {
                                        viewModel.updateSettings { it.copy(useFixedCity = false) }
                                    } else {
                                        viewModel.updateSettings { it.copy(useFixedCity = true, fixedCityName = city) }
                                    }
                                    showCityDialog = false
                                }
                                .padding(14.dp)
                        ) {
                            Text(city, color = TextPrimary, fontSize = 15.sp)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showCityDialog = false }) {
                    Text("إلغاء", color = AccentMint)
                }
            }
        )
    }
}

@Composable
private fun StepCarSelection(viewModel: LauncherViewModel) {
    val settings by viewModel.settings.collectAsState()
    val car = settings.carProfile
    var searchQuery by remember { mutableStateOf("") }
    var showBrandModal by remember { mutableStateOf(false) }
    var showModelModal by remember { mutableStateOf(false) }

    val selectedBrandObj = remember(car.brand) {
        carBrandsCatalog.find { it.code == car.brand } ?: carBrandsCatalog.first()
    }

    val filteredModels = remember(searchQuery, selectedBrandObj) {
        if (searchQuery.isBlank()) selectedBrandObj.models
        else carBrandsCatalog.flatMap { it.models }.filter { it.contains(searchQuery, ignoreCase = true) }
    }

    Row(
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1.1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("اختر سيارتك", color = TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold)

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("ابحث عن شركة أو موديل (مثل: شوما)", color = TextMuted) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = AccentMint) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AccentMint,
                    unfocusedBorderColor = BorderSubtle,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(BgCardDark)
                    .border(1.dp, BorderSubtle, RoundedCornerShape(14.dp))
                    .clickable { showBrandModal = true }
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.DirectionsCar, contentDescription = null, tint = AccentMint)
                    Text("الشركة", color = TextPrimary, fontWeight = FontWeight.Bold)
                }
                Text(car.brandAr, color = AccentMint, fontWeight = FontWeight.Bold)
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(BgCardDark)
                    .border(1.dp, BorderSubtle, RoundedCornerShape(14.dp))
                    .clickable { showModelModal = true }
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Category, contentDescription = null, tint = AccentMint)
                    Text("الموديل", color = TextPrimary, fontWeight = FontWeight.Bold)
                }
                Text(car.model, color = TextPrimary, fontWeight = FontWeight.SemiBold)
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                listOf("أبيض", "أسود").forEach { colorOption ->
                    val selected = car.colorAr == colorOption
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (selected) AccentMint.copy(alpha = 0.22f) else BgCardDark)
                            .border(1.dp, if (selected) AccentMint else BorderSubtle, RoundedCornerShape(14.dp))
                            .clickable {
                                viewModel.updateSettings { it.copy(carProfile = it.carProfile.copy(colorAr = colorOption)) }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = colorOption,
                            color = if (selected) AccentMint else TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .weight(0.95f)
                .fillMaxHeight()
                .clip(RoundedCornerShape(20.dp))
                .background(BgCardDark)
                .border(1.dp, BorderSubtle, RoundedCornerShape(20.dp))
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceEvenly
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(BgDeepTeal)
                    .border(2.dp, selectedBrandObj.accent, RoundedCornerShape(16.dp))
                    .padding(horizontal = 24.dp, vertical = 10.dp)
            ) {
                Text(
                    text = car.brand,
                    color = selectedBrandObj.accent,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 3.sp
                )
            }

            val bodyColor = if (car.colorAr == "أبيض") Color(0xFFE8EFF0) else Color(0xFF1F262A)
            Canvas(modifier = Modifier.size(200.dp, 110.dp)) {
                val w = size.width
                val h = size.height
                drawRoundRect(bodyColor.copy(alpha = 0.85f), Offset(w * 0.16f, h * 0.08f), Size(w * 0.68f, h * 0.44f), CornerRadius(24f, 24f))
                drawRoundRect(bodyColor, Offset(w * 0.05f, h * 0.36f), Size(w * 0.90f, h * 0.50f), CornerRadius(18f, 18f))
                drawRoundRect(AccentSportRed, Offset(w * 0.09f, h * 0.46f), Size(w * 0.22f, h * 0.15f), CornerRadius(6f, 6f))
                drawRoundRect(AccentSportRed, Offset(w * 0.69f, h * 0.46f), Size(w * 0.22f, h * 0.15f), CornerRadius(6f, 6f))
                drawRoundRect(Color.White.copy(alpha = 0.9f), Offset(w * 0.38f, h * 0.58f), Size(w * 0.24f, h * 0.15f), CornerRadius(4f, 4f))
            }

            Text("${car.model} • ${car.colorAr}", color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Text("معاينة السيارة والشعار", color = TextSecondary, fontSize = 12.sp)
        }
    }

    if (showBrandModal) {
        AlertDialog(
            onDismissRequest = { showBrandModal = false },
            containerColor = BgCardDark,
            title = { Text("شركة السيارة", color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.height(260.dp)
                ) {
                    items(carBrandsCatalog) { brand ->
                        Column(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(BgCardElevated)
                                .border(1.dp, if (brand.code == car.brand) AccentMint else BorderSubtle, RoundedCornerShape(14.dp))
                                .clickable {
                                    viewModel.updateSettings {
                                        it.copy(
                                            carProfile = it.carProfile.copy(
                                                brand = brand.code,
                                                brandAr = brand.nameAr,
                                                model = brand.models.first()
                                            )
                                        )
                                    }
                                    showBrandModal = false
                                }
                                .padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(brand.code, color = brand.accent, fontWeight = FontWeight.Black, fontSize = 13.sp)
                            Spacer(Modifier.height(4.dp))
                            Text(brand.nameAr, color = TextPrimary, fontSize = 12.sp, textAlign = TextAlign.Center)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showBrandModal = false }) {
                    Text("إلغاء", color = AccentMint)
                }
            }
        )
    }

    if (showModelModal) {
        AlertDialog(
            onDismissRequest = { showModelModal = false },
            containerColor = BgCardDark,
            title = { Text("اختر الموديل (${selectedBrandObj.nameAr})", color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(filteredModels) { modelName ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(BgCardElevated)
                                .clickable {
                                    viewModel.updateSettings {
                                        it.copy(carProfile = it.carProfile.copy(model = modelName))
                                    }
                                    showModelModal = false
                                }
                                .padding(14.dp)
                        ) {
                            Text(modelName, color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showModelModal = false }) {
                    Text("إلغاء", color = AccentMint)
                }
            }
        )
    }
}

@Composable
private fun StepThemeSelection(viewModel: LauncherViewModel) {
    val settings by viewModel.settings.collectAsState()
    val selectableEnvs = listOf(
        ScenicEnvironment.DOWNTOWN_CAIRO,
        ScenicEnvironment.EGYPTIAN_DELTA,
        ScenicEnvironment.CAIRO_RING_ROAD,
        ScenicEnvironment.COASTAL_NIGHT
    )

    Row(
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1.1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("اختر ثيمك وابدأ", color = TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text("اختر الخلفية المتحركة المفضلة، ويمكنك تغييرها لاحقاً بلمسة واحدة من الشاشة الرئيسية.", color = TextSecondary, fontSize = 13.sp)

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.height(160.dp)
            ) {
                items(selectableEnvs) { env ->
                    val selected = settings.activeEnvironment == env
                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (selected) AccentMint.copy(alpha = 0.2f) else BgCardDark)
                            .border(1.5.dp, if (selected) AccentMint else BorderSubtle, RoundedCornerShape(14.dp))
                            .clickable {
                                viewModel.updateSettings { it.copy(activeEnvironment = env) }
                            }
                            .padding(12.dp)
                    ) {
                        Text(env.titleAr, color = if (selected) AccentMint else TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(env.subtitleAr, color = TextSecondary, fontSize = 11.sp, maxLines = 1)
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(BgCardDark)
                    .border(1.dp, BorderSubtle, RoundedCornerShape(14.dp))
                    .padding(12.dp)
            ) {
                Text("بداية جاهزة بالمميزات", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text("الساعة والتاريخ • الطقس • الدعاء والصلاة القادمة • ملخص الرحلة", color = TextSecondary, fontSize = 12.sp)
            }
        }

        Box(
            modifier = Modifier
                .weight(0.95f)
                .fillMaxHeight()
                .clip(RoundedCornerShape(20.dp))
                .border(1.dp, AccentMint.copy(alpha = 0.6f), RoundedCornerShape(20.dp)),
            contentAlignment = Alignment.Center
        ) {
            EgyptianSceneCanvas(
                environment = settings.activeEnvironment,
                speedKmh = 55,
                performanceMode = settings.performanceMode
            )
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("معاينة الثيم المختار", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                DualSpeedometer(
                    speedKmh = 55,
                    speedUnit = settings.speedUnit,
                    speedLimitKmh = settings.speedLimitAlertKmh,
                    carColorAr = settings.carProfile.colorAr,
                    modifier = Modifier.size(190.dp)
                )
            }
        }
    }
}
