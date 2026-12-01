package com.dawly.carlauncher.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForwardIos
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dawly.carlauncher.data.model.LauncherSettings
import com.dawly.carlauncher.ui.components.DualSpeedometer
import com.dawly.carlauncher.ui.components.EgyptianSceneCanvas
import com.dawly.carlauncher.ui.theme.*

data class SettingsCategoryItem(
    val route: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector
)

private val settingsCategories = listOf(
    SettingsCategoryItem("settings_interface", "الواجهة والثيمات", "مظهر الواجهة، بطاقات الشاشة، وحجم الأزرار", Icons.Rounded.Monitor),
    SettingsCategoryItem("settings_audio", "الصوت", "المشغّل، البلوتوث، ومصادر الصوت", Icons.Rounded.VolumeUp),
    SettingsCategoryItem("settings_location", "الموقع والوقت", "الموقع، GPS، ومواقيت الصلاة", Icons.Rounded.LocationOn),
    SettingsCategoryItem("settings_maintenance", "السيارة والصيانة والوقود", "عداد السيارة، الزيت والفلتر، وبنزين 92", Icons.Rounded.DirectionsCar),
    SettingsCategoryItem("settings_alerts", "التنبيهات", "تنبيهات السرعة، حالة السيارة، و OBD2", Icons.Rounded.NotificationsActive),
    SettingsCategoryItem("settings_system", "النظام والصلاحيات", "تفاصيل المسجل، الرام، والأداء", Icons.Rounded.VerifiedUser)
)

@Composable
fun SettingsHubScreen(
    onNavigateToSub: (String) -> Unit,
    onBackHome: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(query) {
        if (query.isBlank()) settingsCategories
        else settingsCategories.filter { it.title.contains(query) || it.subtitle.contains(query) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDeepTeal)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("الضبط", color = TextPrimary, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("ابحث عن إعداد", color = TextMuted) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = AccentMint) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AccentMint,
                    unfocusedBorderColor = BorderSubtle,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                ),
                modifier = Modifier.width(310.dp)
            )

            PillNavButton(Icons.Rounded.Home, "الرئيسية", onClick = onBackHome)
        }

        Spacer(Modifier.height(18.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(filtered) { item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(BgCardDark)
                        .border(1.dp, BorderSubtle, RoundedCornerShape(18.dp))
                        .clickable { onNavigateToSub(item.route) }
                        .padding(horizontal = 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(AccentMint.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(item.icon, contentDescription = null, tint = AccentMint, modifier = Modifier.size(26.dp))
                        }
                        Column {
                            Text(item.title, color = TextPrimary, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                            Text(item.subtitle, color = TextSecondary, fontSize = 12.sp)
                        }
                    }
                    Icon(Icons.AutoMirrored.Rounded.ArrowForwardIos, contentDescription = null, tint = TextMuted, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

@Composable
fun SettingsSubTopBar(
    title: String,
    onBack: () -> Unit,
    onHome: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(title, color = TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PillNavButton(Icons.AutoMirrored.Rounded.ArrowForwardIos, "رجوع", onClick = onBack)
            PillNavButton(Icons.Rounded.Home, "الرئيسية", onClick = onHome)
        }
    }
}

@Composable
fun PillNavButton(icon: ImageVector, label: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(BgCardDark)
            .border(1.dp, BorderSubtle, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(icon, contentDescription = label, tint = AccentMint, modifier = Modifier.size(18.dp))
        Text(label, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun <T> SegmentedChoiceRow(
    title: String,
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(BgCardDark)
            .border(1.dp, BorderSubtle, RoundedCornerShape(16.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(title, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            options.forEach { (value, label) ->
                val isSelected = value == selected
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSelected) AccentMint else BgCardElevated)
                        .clickable { onSelect(value) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        color = if (isSelected) Color(0xFF04221A) else TextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun SettingsSwitchRow(
    title: String,
    subtitle: String? = null,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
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
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            if (subtitle != null) {
                Text(subtitle, color = TextSecondary, fontSize = 12.sp)
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = AccentMint,
                uncheckedTrackColor = BgCardElevated
            )
        )
    }
}

@Composable
fun LiveDashboardPreviewCard(
    title: String,
    settings: LauncherSettings,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(20.dp))
            .background(BgCardDark)
            .border(1.dp, BorderSubtle, RoundedCornerShape(20.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text(title, color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(vertical = 8.dp)
                .clip(RoundedCornerShape(14.dp))
                .border(1.dp, AccentMint.copy(alpha = 0.5f), RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center
        ) {
            EgyptianSceneCanvas(
                environment = settings.activeEnvironment,
                speedKmh = 45,
                performanceMode = settings.performanceMode
            )
            DualSpeedometer(
                speedKmh = 45,
                speedUnit = settings.speedUnit,
                speedLimitKmh = settings.speedLimitAlertKmh,
                carColorAr = settings.carProfile.colorAr,
                modifier = Modifier.size(160.dp)
            )
        }
        Text(
            text = "${settings.activeEnvironment.titleAr} • ${settings.appAppearance.labelAr}",
            color = TextSecondary,
            fontSize = 12.sp
        )
    }
}
