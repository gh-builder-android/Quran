package com.quran.arabic.bangla.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.hardware.display.DisplayManager
import android.location.LocationManager
import android.view.Display
import android.view.Surface as AndroidSurface
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.quran.arabic.bangla.data.IslamicData
import com.quran.arabic.bangla.data.PrayerTimesCalculator
import com.quran.arabic.bangla.data.QuranText
import com.quran.arabic.bangla.data.UserPreferences
import com.quran.arabic.bangla.notifications.PrayerAlertScheduler
import com.quran.arabic.bangla.ui.theme.LocalQuranColors
import java.util.Calendar
import kotlin.math.abs

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PrayerQiblaScreen(
    preferences: UserPreferences,
    banglaFont: FontFamily,
    onBack: () -> Unit,
    onSelectLocation: (cityId: String, label: String, lat: Double, lon: Double) -> Unit,
    onSelectMethod: (String) -> Unit,
    onToggleHanafi: (Boolean) -> Unit,
    onTogglePrayerAlert: (String) -> Unit = {},
    onOpenMonthlyCalendar: () -> Unit = {},
    onOpenPrayerWidgetConfig: () -> Unit = {},
    onToast: (String) -> Unit
) {
    val context = LocalContext.current
    val extraColors = LocalQuranColors.current

    val schedule = remember(
        preferences.prayerLat,
        preferences.prayerLon,
        preferences.prayerMethodId,
        preferences.prayerAsrHanafi
    ) {
        PrayerTimesCalculator.calculate(
            lat = preferences.prayerLat,
            lon = preferences.prayerLon,
            methodId = preferences.prayerMethodId,
            asrHanafi = preferences.prayerAsrHanafi
        )
    }

    val cal = remember { Calendar.getInstance() }
    val nowMin = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
    val (nextSlot, minsRemaining) = schedule.nextPrayer(nowMin)
    val qiblaBearing = remember(preferences.prayerLat, preferences.prayerLon) {
        PrayerTimesCalculator.qiblaBearingDegrees(preferences.prayerLat, preferences.prayerLon)
    }

    // Compass sensor with DisplayManager rotation remapping
    var azimuthDeg by remember { mutableFloatStateOf(0f) }
    var hasSensor by remember { mutableStateOf(true) }

    DisposableEffect(context) {
        val sm = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val dm = context.getSystemService(DisplayManager::class.java)
        val rotSensor = sm.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        val accel = sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val mag = sm.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)
        val gravity = FloatArray(3)
        val geomagnetic = FloatArray(3)
        val rMat = FloatArray(9)
        val remappedR = FloatArray(9)
        val orient = FloatArray(3)

        fun applyMatrix(rotationMatrix: FloatArray) {
            val rotation = dm?.getDisplay(Display.DEFAULT_DISPLAY)?.rotation ?: AndroidSurface.ROTATION_0
            val (axisX, axisY) = when (rotation) {
                AndroidSurface.ROTATION_90 -> SensorManager.AXIS_Y to SensorManager.AXIS_MINUS_X
                AndroidSurface.ROTATION_180 -> SensorManager.AXIS_MINUS_X to SensorManager.AXIS_MINUS_Y
                AndroidSurface.ROTATION_270 -> SensorManager.AXIS_MINUS_Y to SensorManager.AXIS_X
                else -> SensorManager.AXIS_X to SensorManager.AXIS_Y
            }
            SensorManager.remapCoordinateSystem(rotationMatrix, axisX, axisY, remappedR)
            SensorManager.getOrientation(remappedR, orient)
            val deg = (Math.toDegrees(orient[0].toDouble()).toFloat() + 360f) % 360f
            azimuthDeg = deg
        }

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                when (event.sensor.type) {
                    Sensor.TYPE_ROTATION_VECTOR -> {
                        SensorManager.getRotationMatrixFromVector(rMat, event.values)
                        applyMatrix(rMat)
                    }
                    Sensor.TYPE_ACCELEROMETER -> {
                        System.arraycopy(event.values, 0, gravity, 0, 3)
                        if (SensorManager.getRotationMatrix(rMat, null, gravity, geomagnetic)) {
                            applyMatrix(rMat)
                        }
                    }
                    Sensor.TYPE_MAGNETIC_FIELD -> {
                        System.arraycopy(event.values, 0, geomagnetic, 0, 3)
                        if (SensorManager.getRotationMatrix(rMat, null, gravity, geomagnetic)) {
                            applyMatrix(rMat)
                        }
                    }
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        when {
            rotSensor != null -> sm.registerListener(listener, rotSensor, SensorManager.SENSOR_DELAY_UI)
            accel != null && mag != null -> {
                sm.registerListener(listener, accel, SensorManager.SENSOR_DELAY_UI)
                sm.registerListener(listener, mag, SensorManager.SENSOR_DELAY_UI)
            }
            else -> hasSensor = false
        }

        onDispose { sm.unregisterListener(listener) }
    }

    @SuppressLint("MissingPermission")
    fun readDeviceLocation() {
        try {
            val lm = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
            val loc = lm.getLastKnownLocation(LocationManager.GPS_PROVIDER)
                ?: lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
            if (loc != null) {
                onSelectLocation("gps", "GPS অবস্থান", loc.latitude, loc.longitude)
                onToast("আপনার বর্তমান লোকেশন সেট হয়েছে")
            } else {
                onToast("লোকেশন পাওয়া যায়নি। অনুগ্রহ করে শহর নির্বাচন করুন।")
            }
        } catch (_: Exception) {
            onToast("লোকেশন পড়া যায়নি।")
        }
    }

    val locLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { granted ->
        if (granted[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            granted[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        ) {
            readDeviceLocation()
        } else {
            onToast("অনুমতি দেওয়া হয়নি — নিচের তালিকা থেকে শহর নির্বাচন করুন")
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(extraColors.headerBg)
                .windowInsetsPadding(WindowInsets.statusBars)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxWidth()
                    .align(Alignment.Center)
                    .padding(horizontal = 4.dp, vertical = 6.dp)
            ) {
                TextButton(onClick = onBack, modifier = Modifier.heightIn(min = 48.dp)) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = null, tint = extraColors.headerFg)
                    Text("ফিরুন", color = extraColors.headerFg, fontFamily = banglaFont, fontSize = 14.sp)
                }
                Text(
                    text = "নামাজের সময় ও কিবলা",
                    color = extraColors.headerFg,
                    fontFamily = banglaFont,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f).padding(start = 6.dp)
                )
                IconButton(onClick = onOpenMonthlyCalendar) {
                    Icon(
                        imageVector = Icons.Filled.CalendarMonth,
                        contentDescription = "মাসব্যাপী ক্যালেন্ডার",
                        tint = extraColors.headerFg
                    )
                }
                IconButton(onClick = onOpenPrayerWidgetConfig) {
                    Icon(
                        imageVector = Icons.Filled.Widgets,
                        contentDescription = "নামাজের উইজেট কাস্টমাইজ করুন",
                        tint = extraColors.headerAccent
                    )
                }
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxWidth()
                .weight(1f)
                .align(Alignment.CenterHorizontally)
        ) {
            // Next Prayer Summary Banner
            item {
                val hrs = minsRemaining / 60
                val mns = minsRemaining % 60
                val countdownStr = buildString {
                    if (hrs > 0) append("${QuranText.formatNum(hrs, preferences.useBanglaDigits)} ঘণ্টা ")
                    append("${QuranText.formatNum(mns, preferences.useBanglaDigits)} মিনিট বাকি")
                }
                Surface(
                    color = extraColors.playingCardBg,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "${preferences.prayerCityLabel} · পরবর্তী ওয়াক্ত",
                            fontFamily = banglaFont,
                            fontSize = 12.sp,
                            color = extraColors.subText
                        )
                        Text(
                            text = "${nextSlot.nameBn} — ${PrayerTimesCalculator.formatMinuteOfDay(nextSlot.minuteOfDay, preferences.use24HourTime, preferences.useBanglaDigits)}",
                            fontFamily = banglaFont,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = extraColors.accent
                        )
                        Text(
                            text = countdownStr,
                            fontFamily = banglaFont,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "সাহরির শেষ: ${PrayerTimesCalculator.formatMinuteOfDay(schedule.sahriEndMin, preferences.use24HourTime, preferences.useBanglaDigits)}",
                                fontFamily = banglaFont,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = extraColors.arabicAccent
                            )
                            Text(
                                text = "ইফতার: ${PrayerTimesCalculator.formatMinuteOfDay(schedule.iftarMin, preferences.use24HourTime, preferences.useBanglaDigits)}",
                                fontFamily = banglaFont,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = extraColors.arabicAccent
                            )
                        }
                    }
                }
            }

            // Prayer Times Table
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "আজকের নামাজের সময়সূচি",
                            fontFamily = banglaFont,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = extraColors.accent
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        val slots = schedule.slots()
                        slots.forEachIndexed { idx, slot ->
                            val isNext = slot.id == nextSlot.id
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        if (isNext) extraColors.playingCardBg else Color.Transparent,
                                        RoundedCornerShape(8.dp)
                                    )
                                    .padding(horizontal = 10.dp, vertical = 10.dp)
                            ) {
                                Text(
                                    text = slot.nameBn,
                                    fontFamily = banglaFont,
                                    fontSize = 15.sp,
                                    fontWeight = if (isNext) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isNext) extraColors.accent else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = PrayerTimesCalculator.formatMinuteOfDay(
                                        slot.minuteOfDay, preferences.use24HourTime, preferences.useBanglaDigits
                                    ),
                                    fontFamily = banglaFont,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isNext) extraColors.accent else MaterialTheme.colorScheme.onSurface
                                )
                            }
                            if (idx < slots.lastIndex) {
                                HorizontalDivider(color = extraColors.divider, thickness = 0.5.dp)
                            }
                        }
                    }
                }
            }

            // Per-waqt Prayer Time Alerts (battery-friendly chained alarm)
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.NotificationsActive, contentDescription = null, tint = extraColors.accent, modifier = Modifier.size(20.dp))
                            Text(
                                text = "ওয়াক্তভিত্তিক নামাজের অ্যালার্ট",
                                fontFamily = banglaFont,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = extraColors.accent
                            )
                        }
                        Text(
                            text = "যে ওয়াক্তগুলোর সময় রিমাইন্ডার চান তা চালু করুন (ব্যাটারি সাশ্রয়ী)।",
                            fontFamily = banglaFont,
                            fontSize = 12.sp,
                            color = extraColors.subText,
                            modifier = Modifier.padding(top = 2.dp, bottom = 8.dp)
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            PrayerAlertScheduler.ALERT_IDS.forEach { (id, label) ->
                                val enabled = id in preferences.enabledPrayerAlerts
                                FilterChip(
                                    selected = enabled,
                                    onClick = { onTogglePrayerAlert(id) },
                                    label = {
                                        Text(
                                            text = if (enabled) "✓ $label" else label,
                                            fontFamily = banglaFont,
                                            fontSize = 12.sp
                                        )
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // Live Qibla Compass
            item {
                val relativeQibla = ((qiblaBearing.toFloat() - azimuthDeg) + 360f) % 360f
                val aligned = relativeQibla < 8f || relativeQibla > 352f
                val accent = extraColors.accent
                val ringColor = if (aligned) Color(0xFF2E7D32) else extraColors.divider

                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = "কিবলা কম্পাস (কাবা শরীফের দিক)",
                            fontFamily = banglaFont,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = accent
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "কিবলার কোণ: ${QuranText.formatNum(qiblaBearing.toInt(), preferences.useBanglaDigits)}° · উত্তর থেকে",
                            fontFamily = banglaFont,
                            fontSize = 12.sp,
                            color = extraColors.subText
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(210.dp)) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val r = size.minDimension / 2f - 8f
                                val center = Offset(size.width / 2f, size.height / 2f)

                                drawCircle(color = ringColor, radius = r, center = center, style = Stroke(width = 8f))
                                drawCircle(color = accent.copy(alpha = 0.08f), radius = r - 6f, center = center)

                                rotate(degrees = -azimuthDeg, pivot = center) {
                                    // North marker line
                                    drawLine(
                                        color = Color(0xFFD32F2F),
                                        start = Offset(center.x, center.y - r + 14f),
                                        end = Offset(center.x, center.y - r + 38f),
                                        strokeWidth = 6f
                                    )
                                }

                                // Qibla pointer arrow
                                rotate(degrees = relativeQibla, pivot = center) {
                                    val arrowColor = if (aligned) Color(0xFF2E7D32) else accent
                                    val path = Path().apply {
                                        moveTo(center.x, center.y - r + 18f)
                                        lineTo(center.x - 18f, center.y + 12f)
                                        lineTo(center.x, center.y - 6f)
                                        lineTo(center.x + 18f, center.y + 12f)
                                        close()
                                    }
                                    drawPath(path, color = arrowColor)
                                }
                                drawCircle(color = accent, radius = 10f, center = center)
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = when {
                                !hasSensor -> "এই ডিভাইসে কম্পাস সেন্সর নেই। উত্তর থেকে ${QuranText.formatNum(qiblaBearing.toInt(), preferences.useBanglaDigits)}° দিকে মুখ করুন।"
                                aligned -> "মাশাআল্লাহ! আপনার ফোন কিবলার দিকেই আছে"
                                else -> "তীরচিহ্নটি উপরের দিকে না আসা পর্যন্ত ফোনটি সমান রেখে ঘোরান"
                            },
                            fontFamily = banglaFont,
                            fontSize = 12.sp,
                            fontWeight = if (aligned) FontWeight.Bold else FontWeight.Normal,
                            color = if (aligned) Color(0xFF2E7D32) else extraColors.subText
                        )
                    }
                }
            }

            // Location selector + GPS button
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "অবস্থান ও হিসাব পদ্ধতি",
                                fontFamily = banglaFont,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = extraColors.accent,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedButton(
                                onClick = {
                                    val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                                    val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
                                    if (fine || coarse) readDeviceLocation()
                                    else locLauncher.launch(
                                        arrayOf(
                                            Manifest.permission.ACCESS_COARSE_LOCATION,
                                            Manifest.permission.ACCESS_FINE_LOCATION
                                        )
                                    )
                                },
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Icon(Icons.Filled.MyLocation, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("GPS", fontFamily = banglaFont, fontSize = 12.sp)
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            IslamicData.BANGLADESH_CITIES.forEach { city ->
                                FilterChip(
                                    selected = city.id == preferences.prayerCityId,
                                    onClick = { onSelectLocation(city.id, city.nameBn, city.lat, city.lon) },
                                    label = { Text(city.nameBn, fontFamily = banglaFont, fontSize = 12.sp) }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = if (preferences.prayerAsrHanafi) "আসরের মাযহাব: হানাফী" else "আসরের মাযহাব: শাফেঈ / অন্যান্য",
                                fontFamily = banglaFont,
                                fontSize = 13.sp,
                                modifier = Modifier.weight(1f)
                            )
                            Switch(checked = preferences.prayerAsrHanafi, onCheckedChange = onToggleHanafi)
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        Text("হিসাব পদ্ধতি:", fontFamily = banglaFont, fontSize = 12.sp, color = extraColors.subText)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            PrayerTimesCalculator.METHODS.forEach { method ->
                                FilterChip(
                                    selected = method.id == preferences.prayerMethodId,
                                    onClick = { onSelectMethod(method.id) },
                                    label = { Text(method.nameBn, fontFamily = banglaFont, fontSize = 11.sp) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
