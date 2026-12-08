package com.w0afknight.wa0fknight

import android.app.Activity
import android.accounts.Account
import android.accounts.AccountManager
import android.content.Intent
import android.content.ContentValues
import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Paint
import android.graphics.Typeface
import android.provider.MediaStore
import android.util.Base64
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.compose.runtime.rememberCoroutineScope
import com.google.android.gms.auth.api.identity.AuthorizationRequest
import com.google.android.gms.auth.api.identity.Identity
import com.google.android.gms.common.api.Scope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import org.json.JSONArray
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.net.HttpURLConnection
import java.net.URL
import android.os.Build
import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.window.Dialog
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import java.security.MessageDigest
import java.net.URI
import java.io.DataInputStream
import androidx.compose.material3.OutlinedTextField
import android.content.Context


@Composable
private fun ThreatTrendChart(logs: List<ThreatLog>, modifier: Modifier = Modifier, expanded: Boolean) {
    val dayCounts = remember(logs) {
        val dayMs = 24L * 60L * 60L * 1000L
        val today = System.currentTimeMillis() / dayMs
        (6 downTo 0).map { offset ->
            val day = today - offset
            logs.count { it.timestamp > 0L && it.timestamp / dayMs == day }
        }
    }
    Canvas(modifier = modifier) {
        if (size.width <= 0f || size.height <= 0f) return@Canvas
        val left = if (expanded) 34f else 4f
        val right = size.width - 4f
        val top = if (expanded) 14f else 8f
        val bottom = size.height - if (expanded) 26f else 8f
        val chartWidth = right - left
        val chartHeight = bottom - top
        val maxValue = maxOf(1, dayCounts.maxOrNull() ?: 0)
        val gridPaintColor = KColors.Gray.copy(alpha = 0.25f)
        if (expanded) {
            for (i in 0..3) {
                val y = top + chartHeight * i / 3f
                drawLine(gridPaintColor, Offset(left, y), Offset(right, y), strokeWidth = 1f)
                drawContext.canvas.nativeCanvas.drawText("${maxValue - (maxValue * i / 3f).toInt()}", 0f, y + 4f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = android.graphics.Color.LTGRAY; textSize = 10f })
            }
        }
        val points = dayCounts.mapIndexed { index, count ->
            Offset(left + chartWidth * index / 6f, bottom - chartHeight * count / maxValue.toFloat())
        }
        for (i in 0 until points.lastIndex) drawLine(KColors.Red, points[i], points[i + 1], strokeWidth = if (expanded) 4f else 3f, cap = StrokeCap.Round)
        points.forEach { drawCircle(KColors.Red, radius = if (expanded) 4.5f else 3f, center = it) }
        if (expanded) {
            val labels = listOf("6d", "5d", "4d", "3d", "2d", "1d", "Today")
            labels.forEachIndexed { i, label ->
                drawContext.canvas.nativeCanvas.drawText(label, points[i].x - 10f, size.height - 6f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = android.graphics.Color.LTGRAY; textSize = 10f })
            }
        }
    }
}


private fun exportThreatChartToDownloads(
    context: Context,
    logs: List<ThreatLog>
): String {
    val width = 1200
    val height = 700
    val bitmap = Bitmap.createBitmap(
        width,
        height,
        Bitmap.Config.ARGB_8888
    )

    return try {
        val canvas = AndroidCanvas(bitmap)
        canvas.drawColor(android.graphics.Color.rgb(15, 15, 22))

        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.WHITE
            textSize = 34f
            typeface = Typeface.create(
                Typeface.DEFAULT,
                Typeface.BOLD
            )
        }

        canvas.drawText(
            "Wa0f Knight - Protection Activity",
            56f, 72f, textPaint
        )

        textPaint.textSize = 22f
        textPaint.typeface = Typeface.DEFAULT

        canvas.drawText(
            "Saved scan activity over the last 7 days",
            56f, 112f, textPaint
        )

        val dayMs = 24L * 60L * 60L * 1000L
        val today = System.currentTimeMillis() / dayMs

        val counts = (6 downTo 0).map { offset ->
            val day = today - offset
            logs.count {
                it.timestamp > 0L &&
                        it.timestamp / dayMs == day
            }
        }

        val left = 90f
        val right = 1135f
        val top = 170f
        val bottom = 570f

        val maxValue = maxOf(1, counts.maxOrNull() ?: 0)

        val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.DKGRAY
            strokeWidth = 2f
        }

        for (i in 0..4) {
            val y = top + (bottom - top) * i / 4f
            canvas.drawLine(left, y, right, y, gridPaint)
        }

        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.rgb(255, 76, 91)
            strokeWidth = 7f
            strokeCap = Paint.Cap.ROUND
            style = Paint.Style.STROKE
        }

        val path = android.graphics.Path()

        counts.forEachIndexed { i, count ->
            val x = left + (right - left) * i / 6f
            val y = bottom -
                    (bottom - top) * count / maxValue.toFloat()

            if (i == 0) {
                path.moveTo(x, y)
            } else {
                path.lineTo(x, y)
            }

            canvas.drawCircle(
                x,
                y,
                8f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = android.graphics.Color.rgb(255, 76, 91)
                }
            )
        }

        canvas.drawPath(path, linePaint)

        val labels = listOf(
            "6 days ago",
            "5 days",
            "4 days",
            "3 days",
            "2 days",
            "Yesterday",
            "Today"
        )

        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.LTGRAY
            textSize = 19f
        }

        labels.forEachIndexed { i, label ->
            canvas.drawText(
                label,
                left + (right - left) * i / 6f - 24f,
                615f,
                labelPaint
            )
        }

        val fileName =
            "wa0fknight_protection_activity_${System.currentTimeMillis()}.png"

        if (android.os.Build.VERSION.SDK_INT >=
            android.os.Build.VERSION_CODES.Q
        ) {
            // Android 10 and newer
            val values = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                put(MediaStore.MediaColumns.MIME_TYPE, "image/png")
                put(
                    MediaStore.MediaColumns.RELATIVE_PATH,
                    android.os.Environment.DIRECTORY_DOWNLOADS
                )
            }

            val uri = context.contentResolver.insert(
                MediaStore.Downloads.EXTERNAL_CONTENT_URI,
                values
            ) ?: throw IllegalStateException(
                "Could not create image file"
            )

            context.contentResolver.openOutputStream(uri)?.use { output ->
                if (!bitmap.compress(
                        Bitmap.CompressFormat.PNG,
                        100,
                        output
                    )
                ) {
                    throw IllegalStateException("PNG export failed")
                }
            } ?: throw IllegalStateException(
                "Could not write image file"
            )
        } else {
            // Android 8 and 9
            val downloadsDir =
                android.os.Environment.getExternalStoragePublicDirectory(
                    android.os.Environment.DIRECTORY_DOWNLOADS
                )

            if (!downloadsDir.exists() && !downloadsDir.mkdirs()) {
                throw IllegalStateException(
                    "Could not access Downloads folder"
                )
            }

            val file = java.io.File(downloadsDir, fileName)

            java.io.FileOutputStream(file).use { output ->
                if (!bitmap.compress(
                        Bitmap.CompressFormat.PNG,
                        100,
                        output
                    )
                ) {
                    throw IllegalStateException("PNG export failed")
                }
            }
        }

        "Saved to Downloads as a PNG image."
    } catch (e: Exception) {
        "Could not save image: ${e.localizedMessage ?: "storage error"}"
    } finally {
        if (!bitmap.isRecycled) {
            bitmap.recycle()
        }
    }
}

private fun statusColor(status: String): Color {
    return when (status) {
        "Phishing", "Scam" -> KColors.Red
        "Suspicious", "Spam" -> KColors.Amber
        else -> KColors.Teal
    }
}
class MainActivity : ComponentActivity() {
    @Suppress("DEPRECATION")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val drawBehindSystemBars = true
        WindowCompat.setDecorFitsSystemWindows(window, !drawBehindSystemBars)
        window.statusBarColor = AndroidColor.TRANSPARENT
        window.navigationBarColor = AndroidColor.TRANSPARENT
        window.decorView.setBackgroundColor(0xFF09090D.toInt())
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.isAppearanceLightStatusBars = false
        controller.isAppearanceLightNavigationBars = false
        setContent { ProjectKnightApp() }
    }
}


private var appDarkMode by androidx.compose.runtime.mutableStateOf(true)

private object KColors {
    val Bg get() = if (appDarkMode) Color(0xFF09090D) else Color(0xFFF6F6F8)
    val BgNav get() = if (appDarkMode) Color(0xFF0B0B10) else Color(0xFFFFFFFF)
    val Surface get() = if (appDarkMode) Color(0xFF121218) else Color(0xFFFFFFFF)
    val Border get() = if (appDarkMode) Color(0xFF23232D) else Color(0xFFE0E0E6)
    val Red = Color(0xFFF03442)
    val RedDark = Color(0xFFA3101F)
    val RedIconBg get() = if (appDarkMode) Color(0xFF301016) else Color(0xFFFFE8EB)
    val RedCardBg get() = if (appDarkMode) Color(0xFF1B0A10) else Color(0xFFFFF1F2)
    val RedCardBorder get() = if (appDarkMode) Color(0xFF5E1823) else Color(0xFFF2B7BE)
    val White get() = if (appDarkMode) Color(0xFFF4F4F7) else Color(0xFF17171C)
    val Gray = Color(0xFF8F8F9B)
    val GrayLight get() = if (appDarkMode) Color(0xFFC3C3CC) else Color(0xFF555560)
    val Green = Color(0xFF2FD67B)
    val Amber = Color(0xFFF5A623)
    val Teal = Color(0xFF22D3C5)
    val FacebookBlue = Color(0xFF1877F2)
}


private enum class Screen {
    Splash, Home, LinkScanner, EmailScanner, GmailAutoScan, EmailProtection,
    CallProtection, Notification, Vault, AlertDetails, Settings, Accounts, GmailIntegration
}

private enum class NavTab(val label: String) {
    Home("Home"),
    Vault("Vault"),
    More("More")
}

private fun tabToScreen(tab: NavTab): Screen = when (tab) {
    NavTab.Home -> Screen.Home
    NavTab.Vault -> Screen.Vault
    NavTab.More -> Screen.Settings
}

@Composable
private fun ProjectKnightApp() {
    val context = LocalContext.current
    val settingsPrefs = remember { context.getSharedPreferences("wa0f_knight_settings", android.content.Context.MODE_PRIVATE) }
    appDarkMode = settingsPrefs.getBoolean("dark_mode", true)
    MaterialTheme(colorScheme = if (appDarkMode) darkColorScheme() else androidx.compose.material3.lightColorScheme()) {
        var screen by remember { mutableStateOf(Screen.Splash) }
        var detailsOrigin by remember { mutableStateOf(Screen.Home) }

        BackHandler(enabled = screen != Screen.Splash && screen != Screen.Home) {
            screen = if (screen == Screen.AlertDetails) detailsOrigin else Screen.Home
        }

        val openAlert: () -> Unit = {
            detailsOrigin = screen
            screen = Screen.AlertDetails
        }
        val onTab: (NavTab) -> Unit = { tab -> screen = tabToScreen(tab) }

        Box(modifier = Modifier.fillMaxSize().background(KColors.Bg)) {
            when (screen) {
                Screen.Splash -> SplashScreen(onFinished = { screen = Screen.Home })
                Screen.Home -> HomeScreen(
                    onTab = onTab,
                    onOpenLinkScanner = { screen = Screen.LinkScanner },
                    onOpenEmail = { screen = Screen.EmailProtection },
                    onOpenCalls = { screen = Screen.CallProtection },
                    onOpenAlert = openAlert,
                    onViewAll = { screen = Screen.Vault },
                    onOpenSettings = { screen = Screen.Settings }
                )
                Screen.LinkScanner -> LinkScannerScreen(
                    onBack = { screen = Screen.Home },
                    onDetails = openAlert
                )
                Screen.EmailProtection -> EmailProtectionScreen(
                    onTab = onTab,
                    onBack = { screen = Screen.Home },
                    onOpenEmail = openAlert,
                    onOpenEmailScanner = { screen = Screen.EmailScanner },
                    onOpenGmailScan = { screen = Screen.GmailAutoScan }
                )
                Screen.EmailScanner -> EmailScannerScreen(
                    onBack = { screen = Screen.EmailProtection }
                )
                Screen.GmailAutoScan -> GmailAutoScanScreen(
                    onBack = { screen = Screen.EmailProtection }
                )
                Screen.Notification -> LockScreen(
                    onView = openAlert,
                    onUnlock = { screen = Screen.Home }
                )
                Screen.Vault -> VaultScreen(onTab = onTab, onOpenItem = openAlert)
                Screen.AlertDetails -> AlertDetailsScreen(onBack = { screen = detailsOrigin })
                Screen.CallProtection -> CallProtectionScreen(
                    onTab = onTab,
                    onBack = { screen = Screen.Home }
                )
                Screen.Settings -> SettingsScreen(
                    onTab = onTab,
                    onOpenCalls = { screen = Screen.CallProtection },
                    onOpenAccounts = { screen = Screen.Accounts },
                    onOpenGmailIntegration = { screen = Screen.GmailIntegration }
                )
                Screen.Accounts -> AccountsScreen(onBack = { screen = Screen.Settings })
                Screen.GmailIntegration -> GmailIntegrationScreen(
                    onBack = { screen = Screen.Settings },
                    onOpenScanner = { screen = Screen.GmailAutoScan }
                )
            }
        }
    }
}

@Suppress("ModifierParameter")
@Composable
private fun KText(
    text: String,
    size: Int = 13,
    color: Color = KColors.White,
    weight: FontWeight = FontWeight.Normal,
    modifier: Modifier = Modifier,
    align: TextAlign? = null,
    spacing: Float = 0f,
    lineHeight: TextUnit = TextUnit.Unspecified,
    maxLines: Int = Int.MAX_VALUE
) {
    Text(
        text = text,
        modifier = modifier,
        color = color,
        fontSize = size.sp,
        fontWeight = weight,
        letterSpacing = spacing.sp,
        textAlign = align,
        lineHeight = lineHeight,
        maxLines = maxLines
    )
}

private fun brandTitle() = buildAnnotatedString {
    withStyle(SpanStyle(color = KColors.White)) { append("PROJECT ") }
    withStyle(SpanStyle(color = KColors.Red)) { append("KNIGHT") }
}

@Composable
private fun KCard(
    modifier: Modifier = Modifier,
    background: Color = KColors.Surface,
    border: Color = KColors.Border,
    radius: Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(radius))
            .background(background)
            .border(1.dp, border, RoundedCornerShape(radius)),
        content = content
    )
}

@Composable
private fun KDivider() {
    Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(KColors.Border))
}

@Composable
private fun IconBadge(
    icon: KIcon,
    tint: Color,
    bg: Color,
    badgeSize: Dp = 40.dp,
    iconSize: Dp = 20.dp,
    ring: Color = Color.Transparent
) {
    Box(
        modifier = Modifier
            .size(badgeSize)
            .clip(CircleShape)
            .background(bg)
            .border(1.dp, ring, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        KIconView(icon = icon, tint = tint, iconSize = iconSize)
    }
}

@Composable
private fun RedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    buttonHeight: Dp = 46.dp
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(buttonHeight)
            .clip(RoundedCornerShape(10.dp))
            .background(KColors.Red)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        KText(text, 14, Color.White, FontWeight.SemiBold)
    }
}

@Composable
private fun OutlineButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(46.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF0E1320))
            .border(1.dp, Color(0xFF2A3350), RoundedCornerShape(10.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        KText(text, 14, KColors.White, FontWeight.Medium)
    }
}

@Composable
private fun BulletLine(text: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.Top
    ) {
        KText("+", 13, KColors.Red, FontWeight.Bold)
        Spacer(modifier = Modifier.width(10.dp))
        KText(text, 12, KColors.GrayLight)
    }
}

@Composable
private fun ListRow(
    icon: KIcon,
    tint: Color,
    iconBg: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    trailing: @Composable () -> Unit = { KIconView(KIcon.Chevron, KColors.Gray, 16.dp) }
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconBadge(icon, tint, iconBg, 38.dp, 19.dp)
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            KText(title, 13, KColors.White, FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(2.dp))
            KText(subtitle, 11, KColors.Gray)
        }
        trailing()
    }
}

@Composable
private fun TopBar(
    title: String,
    onBack: () -> Unit,
    showDivider: Boolean = true,
    trailing: @Composable RowScope.() -> Unit = {}
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            KIconView(
                icon = KIcon.Back,
                tint = KColors.White,
                iconSize = 24.dp,
                modifier = Modifier.clickable(onClick = onBack)
            )
            Spacer(modifier = Modifier.width(14.dp))
            KText(title, 17, KColors.White, FontWeight.SemiBold)
            Spacer(modifier = Modifier.weight(1f))
            trailing()
        }
        if (showDivider) KDivider()
    }
}

@Composable
private fun MenuHeader(title: String, showMenuIcon: Boolean = true) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (showMenuIcon) {
            KIconView(icon = KIcon.Menu, tint = KColors.White, iconSize = 22.dp)
            Spacer(modifier = Modifier.width(12.dp))
        }
        KText(title, 17, KColors.White, FontWeight.SemiBold)
    }
}

/** Screen without bottom navigation (Link Scanner, Alert Details). */
@Composable
private fun SubScreen(
    title: String,
    onBack: () -> Unit,
    trailing: @Composable RowScope.() -> Unit = {},
    content: @Composable ColumnScope.() -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
        TopBar(title = title, onBack = onBack, showDivider = true, trailing = trailing)
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            content = content
        )
    }
}

/** Screen with bottom navigation (Home, Email Protection, Vault, Settings). */
@Composable
private fun TabScaffold(
    selected: NavTab,
    onTab: (NavTab) -> Unit,
    topBar: @Composable () -> Unit = {},
    content: @Composable ColumnScope.() -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.weight(1f).fillMaxWidth().statusBarsPadding()) {
            topBar()
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                content = content
            )
        }
        BottomNav(selected = selected, onSelect = onTab)
    }
}

@Composable
private fun BottomNav(selected: NavTab, onSelect: (NavTab) -> Unit) {
    Column(modifier = Modifier.fillMaxWidth().background(KColors.BgNav)) {
        KDivider()
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            NavTab.entries.forEach { tab ->
                NavItem(tab = tab, selected = tab == selected, onClick = { onSelect(tab) })
            }
        }
    }
}

@Composable
private fun RowScope.NavItem(tab: NavTab, selected: Boolean, onClick: () -> Unit) {
    val color = if (selected) KColors.Red else KColors.Gray
    val icon = when (tab) {
        NavTab.Home -> KIcon.Home
        NavTab.Vault -> KIcon.Shield
        NavTab.More -> if (selected) KIcon.Menu else KIcon.More
    }
    Column(
        modifier = Modifier
            .weight(1f)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            ),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        KIconView(
            icon = icon,
            tint = color,
            iconSize = 24.dp,
            filled = selected && (tab == NavTab.Home || tab == NavTab.Vault)
        )
        Spacer(modifier = Modifier.height(3.dp))
        KText(tab.label, 11, color, if (selected) FontWeight.SemiBold else FontWeight.Normal)
    }
}


@Composable
private fun SplashScreen(onFinished: () -> Unit) {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        progress.animateTo(1f, animationSpec = tween(durationMillis = 2800, easing = LinearEasing))
        onFinished()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        MountainBackground()
        Column(
            modifier = Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.weight(1.1f))
            Box(modifier = Modifier.size(250.dp), contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val c = Offset(this.size.width / 2f, this.size.height / 2f)
                    val r = this.size.width / 2f
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0x55F03442), Color.Transparent),
                            center = c,
                            radius = r
                        ),
                        radius = r,
                        center = c
                    )
                    drawCircle(color = Color(0x1FF03442), radius = r - 2f, center = c, style = Stroke(width = 1.5f))
                    drawCircle(color = Color(0x2EF03442), radius = r * 0.82f, center = c, style = Stroke(width = 1.5f))
                    drawCircle(color = Color(0x3DF03442), radius = r * 0.64f, center = c, style = Stroke(width = 1.5f))
                }
                KnightLogo(logoSize = 120.dp)
            }
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = brandTitle(),
                fontSize = 32.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(10.dp))
            KText("YOUR DIGITAL SHIELD", 11, KColors.GrayLight, FontWeight.Medium, spacing = 4f)
            Spacer(modifier = Modifier.weight(1.3f))
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.55f)
                    .height(3.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Color(0xFF2A0F15))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress.value)
                        .fillMaxHeight()
                        .background(KColors.Red)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            KText("Scanning for threats...", 11, KColors.Red)
            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}


private fun isWa0fKnightCallScreeningApp(context: android.content.Context): Boolean {
    if (android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.Q) return false
    return try {
        val manager = context.getSystemService(android.app.role.RoleManager::class.java)
        manager?.isRoleHeld(android.app.role.RoleManager.ROLE_CALL_SCREENING) == true
    } catch (_: Exception) { false }
}

private const val THREAT_LOG_PREFS = "wa0f_knight_threat_history"
private const val THREAT_LOG_KEY = "events"

private data class ThreatLog(
    val title: String, val subtitle: String, val level: String,
    val timestamp: Long, val kind: Int, val score: Int
)

private fun readThreatLogs(context: Context): List<ThreatLog> {
    val raw = context.getSharedPreferences(THREAT_LOG_PREFS, Context.MODE_PRIVATE).getString(THREAT_LOG_KEY, "[]") ?: "[]"
    return try {
        val array = JSONArray(raw)
        (0 until array.length()).mapNotNull { i ->
            val o = array.optJSONObject(i) ?: return@mapNotNull null
            ThreatLog(o.optString("title"), o.optString("subtitle"), o.optString("level", "Low"),
                o.optLong("timestamp"), o.optInt("kind"), o.optInt("score"))
        }.sortedByDescending { it.timestamp }
    } catch (_: Exception) { emptyList() }
}

private fun saveThreatLog(context: Context, title: String, subtitle: String, level: String, kind: Int, score: Int) {
    val prefs = context.getSharedPreferences(THREAT_LOG_PREFS, Context.MODE_PRIVATE)
    val existing = try { JSONArray(prefs.getString(THREAT_LOG_KEY, "[]") ?: "[]") } catch (_: Exception) { JSONArray() }
    val array = JSONArray()
    array.put(JSONObject().put("title", title.take(180)).put("subtitle", subtitle.take(240))
        .put("level", level).put("timestamp", System.currentTimeMillis()).put("kind", kind).put("score", score))
    for (i in 0 until minOf(existing.length(), 199)) existing.optJSONObject(i)?.let { array.put(it) }
    prefs.edit().putString(THREAT_LOG_KEY, array.toString()).apply()
}

private fun threatTime(timestamp: Long): String = try {
    SimpleDateFormat("MMM d, h:mm a", Locale.getDefault()).format(Date(timestamp))
} catch (_: Exception) { "Recent" }

private fun isMajorThreat(item: ThreatLog): Boolean = item.level.equals("High", true) || item.score >= 70

@Composable
private fun HomeScreen(
    onTab: (NavTab) -> Unit,
    onOpenLinkScanner: () -> Unit,
    onOpenEmail: () -> Unit,
    onOpenCalls: () -> Unit,
    onOpenAlert: () -> Unit,
    onViewAll: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val context = LocalContext.current
    var threatLogs by remember { mutableStateOf(readThreatLogs(context)) }
    var showThreatChart by remember { mutableStateOf(false) }
    var chartExportMessage by remember { mutableStateOf<String?>(null) }
    val lifecycleOwner = context as? androidx.lifecycle.LifecycleOwner
    var callScreeningConnected by remember { mutableStateOf(isWa0fKnightCallScreeningApp(context)) }
    DisposableEffect(lifecycleOwner, context) {
        val owner = lifecycleOwner
        if (owner == null) return@DisposableEffect onDispose { }
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                callScreeningConnected = isWa0fKnightCallScreeningApp(context)
                threatLogs = readThreatLogs(context)
            }
        }
        owner.lifecycle.addObserver(observer)
        onDispose { owner.lifecycle.removeObserver(observer) }
    }
    TabScaffold(
        selected = NavTab.Home,
        onTab = onTab,
        topBar = {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                KnightLogo(logoSize = 36.dp)
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = brandTitle(),
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.weight(1f))
                KIconView(
                    icon = KIcon.Gear,
                    tint = KColors.GrayLight,
                    iconSize = 24.dp,
                    modifier = Modifier.clickable(onClick = onOpenSettings)
                )
            }
        }
    ) {
        // Protection status
        KCard(
            modifier = Modifier.fillMaxWidth(),
            background = KColors.RedCardBg,
            border = KColors.RedCardBorder,
            radius = 18.dp
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier.size(width = 104.dp, height = 92.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(KColors.Surface.copy(alpha = 0.75f))
                        .clickable { showThreatChart = true },
                    contentAlignment = Alignment.Center
                ) {
                    ThreatTrendChart(logs = threatLogs, modifier = Modifier.fillMaxSize().padding(8.dp), expanded = false)
                }
                Column(modifier = Modifier.weight(1f)) {
                    KText("Protection Status", 12, KColors.GrayLight)
                    KText(if (threatLogs.any { isMajorThreat(it) }) "THREATS DETECTED" else "${threatLogs.size} SCANS LOGGED", 18, if (threatLogs.any { isMajorThreat(it) }) KColors.Red else KColors.White, FontWeight.ExtraBold)
                    Spacer(modifier = Modifier.height(2.dp))
                    KText("${threatLogs.count { isMajorThreat(it) }} major threats in saved scan history", 11, KColors.Gray)
                    Spacer(modifier = Modifier.height(5.dp))
                    KText("Tap graph to expand", 10, KColors.GrayLight)
                }
            }
        }

        if (showThreatChart) {
            Dialog(onDismissRequest = { showThreatChart = false }) {
                KCard(modifier = Modifier.fillMaxWidth(), background = KColors.Surface, radius = 20.dp) {
                    Column(modifier = Modifier.fillMaxWidth().padding(18.dp)) {
                        KText("Protection activity", 18, KColors.White, FontWeight.Bold)
                        Spacer(modifier = Modifier.height(6.dp))
                        KText("Saved scan activity over the last 7 days", 11, KColors.GrayLight)
                        Spacer(modifier = Modifier.height(12.dp))
                        ThreatTrendChart(logs = threatLogs, modifier = Modifier.fillMaxWidth().height(220.dp), expanded = true)
                        Spacer(modifier = Modifier.height(14.dp))
                        chartExportMessage?.let {
                            KText(it, 11, if (it.startsWith("Saved")) KColors.Green else KColors.Amber)
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Box(modifier = Modifier.weight(1f).clip(RoundedCornerShape(10.dp)).background(KColors.Surface).clickable {
                                chartExportMessage = exportThreatChartToDownloads(context, threatLogs)
                            }.padding(horizontal = 12.dp, vertical = 12.dp), contentAlignment = Alignment.Center) {
                                KText("Download PNG", 12, KColors.White, FontWeight.SemiBold)
                            }
                            Box(modifier = Modifier.clip(RoundedCornerShape(10.dp)).background(KColors.RedIconBg).clickable { showThreatChart = false }.padding(horizontal = 16.dp, vertical = 12.dp), contentAlignment = Alignment.Center) {
                                KText("Close", 12, KColors.White, FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Threat dashboard (Day / Week / Year)
        KCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(14.dp)) {
                KText("LIVE THREAT DATA", 12, KColors.White, FontWeight.Bold)
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val links = threatLogs.count { it.kind == 0 }
                    val emails = threatLogs.count { it.kind == 1 }
                    val calls = threatLogs.count { it.kind == 2 }
                    listOf("Scans" to threatLogs.size, "Major" to threatLogs.count { isMajorThreat(it) }, "Links" to links, "Emails" to emails, "Calls" to calls).forEach { (label, count) ->
                        Column(modifier = Modifier.weight(1f).clip(RoundedCornerShape(10.dp)).background(KColors.Surface).padding(8.dp)) {
                            KText(count.toString(), 17, if (label == "Major" && count > 0) KColors.Red else KColors.White, FontWeight.Bold)
                            KText(label, 9, KColors.GrayLight)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                KText("Counts update from saved scans on this device.", 10, KColors.Gray)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Real-time protection
        KCard(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                KText("Real-time Protection", 14, KColors.White, FontWeight.SemiBold)
                Spacer(modifier = Modifier.weight(1f))
                Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(KColors.Green))
                Spacer(modifier = Modifier.width(5.dp))
                KText("Active", 11, KColors.Green)
            }
            KDivider()
            ListRow(
                icon = KIcon.Link,
                tint = KColors.Red,
                iconBg = KColors.RedIconBg,
                title = "Link Scanner",
                subtitle = "Scan a URL when you want to check it",
                onClick = onOpenLinkScanner
            )
            KDivider()
            ListRow(
                icon = KIcon.Mail,
                tint = KColors.Red,
                iconBg = KColors.RedIconBg,
                title = "Gmail Protection",
                subtitle = "Connect Gmail to scan recent inbox messages",
                onClick = onOpenEmail
            )
            KDivider()
            ListRow(
                icon = KIcon.Phone,
                tint = KColors.Red,
                iconBg = KColors.RedIconBg,
                title = "Call Protection",
                subtitle = if (callScreeningConnected) "Call screening connected" else "Tap to enable call screening",
                onClick = onOpenCalls
            )
        }

        Spacer(modifier = Modifier.height(12.dp))


        KCard(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                KText("Recent Alerts", 14, KColors.White, FontWeight.SemiBold)
                Spacer(modifier = Modifier.weight(1f))
                KText("View all", 11, KColors.GrayLight, modifier = Modifier.clickable(onClick = onViewAll))
            }
            KDivider()
            if (threatLogs.isEmpty()) {
                Box(modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp), contentAlignment = Alignment.Center) {
                    KText("No scans recorded yet. Scan a link or Gmail inbox to populate this list.", 12, KColors.GrayLight, align = TextAlign.Center)
                }
            } else {
                threatLogs.take(3).forEach { item ->
                    ListRow(
                        icon = when (item.kind) { 0 -> KIcon.Link; 1 -> KIcon.Mail; else -> KIcon.Phone },
                        tint = levelColor(item.level), iconBg = levelColor(item.level).copy(alpha = 0.16f),
                        title = item.title, subtitle = "${item.level} risk • ${threatTime(item.timestamp)}",
                        onClick = onViewAll
                    )
                    if (item != threatLogs.take(3).last()) KDivider()
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun LinkScannerScreen(onBack: () -> Unit, onDetails: () -> Unit) {
    val context = LocalContext.current
    var urlInput by remember { mutableStateOf("") }
    var result by remember { mutableStateOf<ScanResult?>(null) }
    var inputError by remember { mutableStateOf<String?>(null) }

    SubScreen(title = "Link Scanner", onBack = onBack) {
        KCard(
            modifier = Modifier.fillMaxWidth(),
            background = KColors.Surface,
            border = KColors.Border,
            radius = 18.dp
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                IconBadge(KIcon.Link, KColors.Red, KColors.RedIconBg, 46.dp, 26.dp, KColors.RedCardBorder)
                Spacer(modifier = Modifier.height(10.dp))
                KText("URL Risk Scanner", 22, KColors.White, FontWeight.ExtraBold)
                Spacer(modifier = Modifier.height(4.dp))
                KText(
                    "Paste a link to check for suspicious patterns and matches in the bundled reputation dataset. The scanner does not open the website.",
                    12,
                    KColors.GrayLight
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = urlInput,
                    onValueChange = {
                        urlInput = it
                        inputError = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Paste a URL") },
                    placeholder = { Text("https://example.com") },
                    minLines = 2,
                    singleLine = false
                )
                if (inputError != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    KText(inputError!!, 12, KColors.Red)
                }
                Spacer(modifier = Modifier.height(10.dp))
                RedButton(
                    text = "Scan URL",
                    onClick = {
                        if (urlInput.isBlank()) {
                            inputError = "Enter a URL first."
                            result = null
                        } else {
                            result = scanUrl(urlInput, context)
                            result?.let { scanned ->
                                saveThreatLog(context, scanned.url, "Risk score ${scanned.score}/100 • ${scanned.reasons.take(2).joinToString("; ")}", scanned.level, 0, scanned.score)
                            }
                            inputError = if (result == null) "Could not scan this input. Check the URL and try again." else null
                        }
                    }
                )
            }
        }

        result?.let { scanned ->
            Spacer(modifier = Modifier.height(14.dp))
            KCard(
                modifier = Modifier.fillMaxWidth(),
                background = if (scanned.score >= 45) KColors.RedCardBg else KColors.Surface,
                border = if (scanned.score >= 45) KColors.RedCardBorder else KColors.Border,
                radius = 18.dp
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    KText("SCAN RESULT", 11, KColors.Gray, FontWeight.Bold, spacing = 1f)
                    Spacer(modifier = Modifier.height(6.dp))
                    KText(scanned.level, 23, riskColor(scanned.level), FontWeight.ExtraBold)
                    KText("Risk score: ${scanned.score}/100", 13, KColors.White, FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    KText(scanned.url, 12, KColors.GrayLight)
                    Spacer(modifier = Modifier.height(12.dp))
                    KDivider()
                    Spacer(modifier = Modifier.height(10.dp))
                    KText("Signals found", 13, KColors.White, FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(4.dp))
                    scanned.reasons.forEach { reason ->
                        BulletLine(reason)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    KText(
                        "This score is a heuristic, not a guarantee. A low score does not prove a link is safe, and dataset matches may be historical.",
                        11,
                        KColors.Gray
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlineButton(text = "View Details", onClick = onDetails)
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        KCard(modifier = Modifier.fillMaxWidth(), radius = 18.dp) {
            Column(modifier = Modifier.padding(14.dp)) {
                KText("What this scanner checks", 13, KColors.White, FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(6.dp))
                BulletLine("Suspicious words, unusual hostnames, IP addresses, and punycode")
                BulletLine("Shortened links, HTTP links, and long or deeply nested URLs")
                BulletLine("Selected PHP-related URL patterns and query parameters")
                BulletLine("Possible matches against the local URL reputation dataset")
            }
        }
    }
}


private data class ScanResult(
    val url: String,
    val score: Int,
    val level: String,
    val reasons: List<String>
)

private fun scanUrl(raw: String, context: Context): ScanResult? {
    val trimmed = raw.trim()
    if (trimmed.isEmpty()) return null

    val candidate = if (trimmed.contains("://")) trimmed else "https://$trimmed"
    val uri = try { URI(candidate) } catch (_: Exception) { null }
    val host = uri?.host?.lowercase(Locale.ROOT)
    val reasons = mutableListOf<String>()
    var score = 0

    if (uri == null || host.isNullOrBlank()) {
        return ScanResult(
            trimmed, 70, "SUSPICIOUS",
            listOf("The URL could not be parsed as a normal web address. Check it carefully before opening.")
        )
    }

    if (uri.scheme?.lowercase(Locale.ROOT) !in listOf("http", "https")) {
        score += 35
        reasons.add("The link does not use the usual HTTP or HTTPS web scheme.")
    }
    if (uri.userInfo != null || candidate.substringAfter("://", "").substringBefore("/").contains("@")) {
        score += 25
        reasons.add("The address contains an @ sign or embedded login information that can disguise the destination.")
    }
    if (host.startsWith("xn--") || host.split(".").any { it.startsWith("xn--") }) {
        score += 25
        reasons.add("The domain contains punycode, which can be used in look-alike domains.")
    }
    if (host.matches(Regex("""\d{1,3}(\.\d{1,3}){3}"""))) {
        score += 20
        reasons.add("The destination uses an IP address instead of a regular domain.")
    }
    if (host.count { it == '.' } >= 4) {
        score += 10
        reasons.add("The domain has many subdomain levels.")
    }
    if (host.length > 45) {
        score += 10
        reasons.add("The domain name is unusually long.")
    }
    if (candidate.length > 180) {
        score += 10
        reasons.add("The full URL is unusually long.")
    }
    if (candidate.length > 200) {
        score += 10
        reasons.add("The URL exceeds 200 characters.")
    }

    val suspiciousWords = listOf(
        "verify", "login", "secure", "account", "update", "wallet", "gift", "prize",
        "urgent", "password", "payment", "signin", "confirm", "banking", "recovery",
        "paypal", "webscr", "credential", "auth", "suspend", "unlock", "validate",
        "billing", "invoice", "support"
    )
    val path = uri.rawPath.orEmpty().lowercase(Locale.ROOT)
    val query = uri.rawQuery.orEmpty().lowercase(Locale.ROOT)
    val textToCheck = "$host $path $query"
    val foundWords = suspiciousWords.filter { textToCheck.contains(it) }.distinct()
    if (foundWords.isNotEmpty()) {
        score += minOf(25, 10 + foundWords.size * 5)
        reasons.add("Contains potentially suspicious terms: ${foundWords.joinToString(", ")}. These terms can also appear on legitimate sites.")
    }

    val datasetMatch = try {
        DatasetReputation.check(context, normalizeDatasetUrl(uri), host)
    } catch (_: Exception) {
        DatasetMatch.NONE
    }
    when (datasetMatch) {
        DatasetMatch.KNOWN_BAD_URL -> {
            score += 85
            reasons.add("The URL matched the supplied historical phishing dataset. Confirm its current reputation before making a decision.")
        }
        DatasetMatch.KNOWN_BAD_HOST -> {
            score += 70
            reasons.add("The hostname matched the supplied historical phishing dataset. This does not establish its current status.")
        }
        DatasetMatch.NONE -> Unit
    }

    val phpScript = path.endsWith(".php")
    val suspiciousPhpPath =
        (path.contains("/magento/shell/") && phpScript) ||
                (path.contains("/wp-content/uploads/") && phpScript) ||
                path.contains("/vendor/phpunit/") ||
                (path.contains("/cgi-bin/") && phpScript)
    if (suspiciousPhpPath) {
        score += 25
        reasons.add("The URL matches a PHP-related path pattern that deserves review. This does not confirm a vulnerability.")
    }

    val sensitiveParameterNames = listOf("file", "path", "include", "template", "debug")
    val foundParameters = query.split("&").filter { it.isNotBlank() }
        .map { it.substringBefore("=").lowercase(Locale.ROOT) }
        .filter { it in sensitiveParameterNames }.distinct()
    if (foundParameters.isNotEmpty()) {
        score += 10
        reasons.add("The URL contains parameters associated with file handling or debugging: ${foundParameters.joinToString(", ")}. Their presence alone does not establish a vulnerability.")
    }

    if (path.split("/").count { it.isNotBlank() } >= 7) {
        score += 10
        reasons.add("The URL has many nested path segments. Review the destination carefully.")
    }
    if (host.count { it == '-' } >= 3) {
        score += 10
        reasons.add("The hostname contains several hyphens.")
    }
    if (host.count { it.isDigit() } >= 5) {
        score += 10
        reasons.add("The hostname contains an unusually high number of digits.")
    }
    if (query.split("&").count { it.isNotBlank() } >= 8) {
        score += 10
        reasons.add("The URL contains many query parameters.")
    }
    if (foundWords.size >= 3) {
        score += 10
        reasons.add("Several potentially suspicious terms appear together.")
    }

    val brandNames = listOf("paypal", "microsoft", "google", "apple", "amazon", "netflix", "facebook", "instagram", "whatsapp", "americanexpress")
    if (brandNames.any { path.contains(it) && !host.contains(it) }) {
        score += 15
        reasons.add("A well-known brand name appears in the URL path but not in the hostname. Check for possible impersonation.")
    }

    val shorteners = listOf("bit.ly", "tinyurl.com", "t.co", "is.gd", "cutt.ly", "shorturl.at", "rb.gy")
    if (shorteners.any { host == it || host.endsWith(".$it") }) {
        score += 20
        reasons.add("This is a link-shortening service, so the final destination is hidden.")
    }
    if (uri.scheme?.lowercase(Locale.ROOT) == "http") {
        score += 10
        reasons.add("The link uses HTTP rather than encrypted HTTPS.")
    }

    score = score.coerceIn(0, 100)
    if (reasons.isEmpty()) {
        reasons.add("No warning patterns from this local ruleset were found. This does not mean the site is safe.")
    }
    val level = when {
        score >= 45 -> "HIGH RISK"
        score >= 20 -> "SUSPICIOUS"
        score >= 10 -> "CAUTION"
        else -> "LOW EVIDENCE"
    }
    return ScanResult(candidate, score, level, reasons.distinct())
}

private fun normalizeDatasetUrl(uri: URI): String {
    var host = (uri.host ?: "").lowercase(Locale.ROOT)
    if (host.startsWith("www.")) host = host.removePrefix("www.")
    val path = uri.rawPath.orEmpty()
    val query = uri.rawQuery?.let { "?$it" }.orEmpty()
    return (host + path + query).lowercase(Locale.ROOT).trimEnd('/')
}

private enum class DatasetMatch { NONE, KNOWN_BAD_URL, KNOWN_BAD_HOST }

private object DatasetReputation {
    @Volatile private var urlFilter: CompactBloomFilter? = null
    @Volatile private var hostFilter: CompactBloomFilter? = null

    @Synchronized
    private fun load(context: Context) {
        if (urlFilter != null && hostFilter != null) return
        DataInputStream(context.assets.open("url_reputation.bin")).use { input ->
            val loadedUrlFilter = readFilter(input)
            val loadedHostFilter = readFilter(input)
            urlFilter = loadedUrlFilter
            hostFilter = loadedHostFilter
        }
    }

    private fun readFilter(input: DataInputStream): CompactBloomFilter {
        val bitCount = input.readInt()
        val hashCount = input.readUnsignedByte()
        val byteCount = input.readInt()
        require(bitCount > 0 && hashCount > 0 && byteCount > 0 &&
                byteCount.toLong() >= (bitCount.toLong() + 7L) / 8L) {
            "Invalid reputation asset"
        }
        val bits = ByteArray(byteCount)
        input.readFully(bits)
        return CompactBloomFilter(bitCount, hashCount, bits)
    }

    fun check(context: Context, normalizedUrl: String, host: String): DatasetMatch {
        if (urlFilter == null || hostFilter == null) load(context)
        if (normalizedUrl.isNotBlank() && urlFilter?.mightContain(normalizedUrl) == true) {
            return DatasetMatch.KNOWN_BAD_URL
        }
        val cleanHost = host.lowercase(Locale.ROOT).removePrefix("www.")
        if (cleanHost.isNotBlank() && hostFilter?.mightContain(cleanHost) == true) {
            return DatasetMatch.KNOWN_BAD_HOST
        }
        return DatasetMatch.NONE
    }
}

private class CompactBloomFilter(
    private val bitCount: Int,
    private val hashCount: Int,
    private val bits: ByteArray
) {
    fun mightContain(value: String): Boolean {
        val digest = MessageDigest.getInstance("SHA-256").digest(value.toByteArray(Charsets.UTF_8))
        val first = readLong(digest, 0)
        val second = readLong(digest, 8) or 1L
        for (i in 0 until hashCount) {
            val combined = first + i.toLong() * second
            val index = java.lang.Long.remainderUnsigned(combined, bitCount.toLong()).toInt()
            val byteIndex = index ushr 3
            val mask = 1 shl (index and 7)
            if ((bits[byteIndex].toInt() and mask) == 0) return false
        }
        return true
    }

    private fun readLong(data: ByteArray, start: Int): Long {
        var result = 0L
        for (i in start until start + 8) {
            result = (result shl 8) or (data[i].toLong() and 0xffL)
        }
        return result
    }
}

private fun riskColor(level: String): Color = when (level) {
    "HIGH RISK" -> KColors.Red
    "SUSPICIOUS" -> KColors.Amber
    "CAUTION" -> Color(0xFFFFD166)
    else -> KColors.Green
}

@Composable
private fun SpinnerRing(ringSize: Dp = 44.dp) {
    val transition = rememberInfiniteTransition()
    val angle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1100, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        )
    )
    Canvas(modifier = Modifier.size(ringSize)) {
        val sw = 3.dp.toPx()
        val d = this.size.minDimension - sw
        drawCircle(color = Color(0xFF3A1018), radius = d / 2f, style = Stroke(width = sw))
        rotate(angle) {
            drawArc(
                color = KColors.Red,
                startAngle = -90f,
                sweepAngle = 90f,
                useCenter = false,
                topLeft = Offset(sw / 2f, sw / 2f),
                size = Size(d, d),
                style = Stroke(width = sw, cap = StrokeCap.Round)
            )
        }
    }
}



private data class EmailItem(
    val sender: String,
    val subject: String,
    val time: String,
    val status: String,
    val icon: KIcon?,
    val tint: Color
)

private val emailItems: List<EmailItem> = emptyList()



/**
 * Local email-text scanner. It does not connect to Gmail or send email content
 * anywhere; the user pastes the content they want to check.
 */
@Composable
private fun EmailScannerScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var emailText by remember { mutableStateOf("") }
    var findings by remember { mutableStateOf<List<String>>(emptyList()) }
    var scanned by remember { mutableStateOf(false) }

    SubScreen(title = "Email Scanner", onBack = onBack) {
        KCard(
            modifier = Modifier.fillMaxWidth(),
            background = KColors.Surface,
            border = KColors.Border,
            radius = 18.dp
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                IconBadge(
                    KIcon.Mail,
                    KColors.Red,
                    KColors.RedIconBg,
                    46.dp,
                    26.dp,
                    KColors.RedCardBorder
                )
                Spacer(modifier = Modifier.height(10.dp))
                KText("Email Phishing Scanner", 21, KColors.White, FontWeight.ExtraBold)
                Spacer(modifier = Modifier.height(6.dp))
                KText(
                    "Paste an email's sender, subject and message text. " +
                            "Wa0f Knight checks common phishing warning signs and scans links " +
                            "with your existing URL scanner.",
                    12,
                    KColors.GrayLight
                )
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = emailText,
                    onValueChange = {
                        emailText = it
                        scanned = false
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Email content") },
                    placeholder = {
                        Text("From: ...\nSubject: ...\nMessage: ...")
                    },
                    minLines = 5
                )

                Spacer(modifier = Modifier.height(12.dp))
                RedButton(
                    text = "Scan Email",
                    onClick = {
                        findings = scanEmailText(emailText, context)
                        scanned = true
                    }
                )
            }
        }

        if (scanned) {
            Spacer(modifier = Modifier.height(14.dp))
            KCard(
                modifier = Modifier.fillMaxWidth(),
                background = KColors.Surface,
                border = KColors.Border,
                radius = 18.dp
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    val emptyInput = emailText.isBlank()
                    val hasWarning = findings.any { it.startsWith("WARNING:") }
                    KText(
                        when {
                            emptyInput -> "NO CONTENT"
                            hasWarning -> "REVIEW REQUIRED"
                            else -> "NO OBVIOUS SIGNALS FOUND"
                        },
                        17,
                        when {
                            emptyInput -> KColors.Amber
                            hasWarning -> KColors.Red
                            else -> KColors.Teal
                        },
                        FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    findings.forEach { finding ->
                        BulletLine(finding)
                        Spacer(modifier = Modifier.height(4.dp))
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    KText(
                        "This is a basic heuristic scan, not proof that an email is safe or malicious. " +
                                "A clean result can still be phishing. Avoid opening suspicious links.",
                        11,
                        KColors.Gray
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        KCard(modifier = Modifier.fillMaxWidth(), radius = 18.dp) {
            Column(modifier = Modifier.padding(14.dp)) {
                KText("What is checked", 13, KColors.White, FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(6.dp))
                BulletLine("Urgent account-verification and suspension wording")
                BulletLine("Mentions of passwords and OTPs")
                BulletLine("HTTP/HTTPS links found in the pasted text")
                BulletLine("Suspicious URL signals and local reputation dataset matches")
                Spacer(modifier = Modifier.height(8.dp))
                KText(
                    "Privacy: this screen analyzes the text locally in the app. It does not upload " +
                            "the pasted message or connect to Gmail.",
                    11,
                    KColors.Gray
                )
            }
        }
    }
}

private fun scanEmailText(
    text: String,
    context: Context
): List<String> {
    if (text.isBlank()) {
        return listOf("Paste email content before scanning.")
    }

    val findings = mutableListOf<String>()
    val lower = text.lowercase(Locale.ROOT)

    val suspiciousPhrases = listOf(
        "verify your account",
        "account will be suspended",
        "account suspended",
        "urgent action required",
        "confirm your password",
        "update your kyc",
        "click here immediately",
        "your account will be closed",
        "claim your prize",
        "unusual activity",
        "payment failed",
        "account has been locked",
        "immediate action required"
    )

    val matches = suspiciousPhrases.filter { lower.contains(it) }
    if (matches.isNotEmpty()) {
        findings.add(
            "WARNING: Urgent or account-verification wording detected: " +
                    matches.joinToString(", ")
        )
    }

    if (Regex("""(?i)\b(password|otp|one-time password|verification code)\b""")
            .containsMatchIn(text)
    ) {
        findings.add(
            "WARNING: The message mentions passwords, OTPs or verification codes. " +
                    "Never share them in response to an unexpected message."
        )
    }

    if (Regex("""(?i)\b(gift card|you have won|winner|prize claim)\b""")
            .containsMatchIn(text)
    ) {
        findings.add(
            "WARNING: Prize or gift wording detected. Unexpected rewards can be used in scams."
        )
    }

    val urlRegex = Regex("""(?i)\b(?:https?://|www\.)[^\s<>"']+""")
    val urls = urlRegex.findAll(text)
        .map { it.value.trimEnd('.', ',', ';', ')', ']', '!', '?') }
        .distinct()
        .take(10)
        .toList()

    if (urls.isEmpty()) {
        findings.add("No obvious HTTP/HTTPS links were found in the pasted text.")
    } else {
        findings.add("Found ${urls.size} link(s). Each link is checked below.")
        urls.forEach { url ->
            val result = scanUrl(url, context)
            if (result != null) {
                findings.add(
                    "Link result: ${result.level} — risk score ${result.score}/100 — ${result.url}"
                )
                result.reasons.forEach { reason ->
                    findings.add("Link signal: $reason")
                }
            } else {
                findings.add("Could not analyze this link: $url")
            }
        }
    }

    if (findings.isEmpty()) {
        findings.add("No obvious warning signs were detected by these basic checks.")
    }

    return findings
}


private data class GmailScannedEmail(
    val id: String,
    val sender: String,
    val subject: String,
    val snippet: String,
    val analysis: EmailScanResult
)

@Composable
private fun GmailAutoScanScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val activity = context as? Activity
    val scope = rememberCoroutineScope()
    val gmailScope = "https://www.googleapis.com/auth/gmail.readonly"
    val gmailPrefs = remember { context.getSharedPreferences("wa0f_knight_gmail", android.content.Context.MODE_PRIVATE) }
    var accessToken by remember { mutableStateOf(gmailPrefs.getString("access_token", null)) }
    var emails by remember { mutableStateOf<List<GmailScannedEmail>>(emptyList()) }
    var status by remember { mutableStateOf("Connect your Gmail account to scan recent inbox messages.") }
    var busy by remember { mutableStateOf(false) }
    var requestedEmailCount by remember { mutableIntStateOf(20) }

    val authLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            try {
                val authResult = Identity.getAuthorizationClient(context)
                    .getAuthorizationResultFromIntent(result.data)
                accessToken = authResult.accessToken
                gmailPrefs.edit().putString("access_token", authResult.accessToken).apply()
                status = "Gmail authorized. Tap Scan Inbox to analyze recent messages."
            } catch (e: Exception) {
                status = "Authorization failed: ${e.message ?: "Please try again."}"
            }
        } else {
            status = "Gmail access was cancelled. No emails were scanned."
        }
    }

    fun connectGmail() {
        val hostActivity = activity
        if (hostActivity == null) {
            status = "Could not open Google authorization from this screen."
            return
        }
        busy = true
        status = "Requesting Gmail permission…"
        val request = AuthorizationRequest.builder()
            .setRequestedScopes(listOf(Scope(gmailScope)))
            .build()
        Identity.getAuthorizationClient(hostActivity)
            .authorize(request)
            .addOnSuccessListener { authResult ->
                busy = false
                if (authResult.hasResolution() && authResult.pendingIntent != null) {
                    try {
                        authLauncher.launch(
                            IntentSenderRequest.Builder(authResult.pendingIntent!!.intentSender).build()
                        )
                    } catch (e: Exception) {
                        status = "Could not start Google authorization: ${e.message ?: "Unknown error"}"
                    }
                } else {
                    accessToken = authResult.accessToken
                    gmailPrefs.edit().putString("access_token", authResult.accessToken).apply()
                    status = "Gmail connected. Tap Scan Inbox to analyze recent messages."
                }
            }
            .addOnFailureListener { e ->
                busy = false
                status = "Gmail connection failed: ${e.message ?: "Check Google Play services and OAuth setup."}"
            }
    }

    fun scanInbox() {
        val token = accessToken
        if (token.isNullOrBlank()) {
            status = "Connect Gmail first. Google will ask for read-only permission."
            return
        }
        busy = true
        status = "Fetching up to ${requestedEmailCount.coerceIn(1, 50)} recent inbox messages and scanning them…"
        scope.launch {
            try {
                val result = withContext(Dispatchers.IO) { fetchAndScanGmail(token, requestedEmailCount.coerceIn(1, 50)) }
                emails = result
                result.forEach { email ->
                    saveThreatLog(context, email.subject.ifBlank { email.sender.ifBlank { "Email scan" } },
                        "From ${email.sender.ifBlank { "unknown sender" }} • score ${email.analysis.score}/100",
                        email.analysis.level, 1, email.analysis.score)
                }
                status = "Scanned ${result.size} recent inbox message(s). This is a heuristic check, not a guarantee."
            } catch (e: Exception) {
                status = "Scan failed: ${e.message ?: "Check your connection and Gmail permissions."}"
            } finally {
                busy = false
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()
            .verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        TopBar(title = "Gmail Auto Scan", onBack = onBack, showDivider = false)
        Spacer(modifier = Modifier.height(10.dp))
        KCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                KText("GMAIL READ-ONLY ACCESS", 13, KColors.White, FontWeight.Bold)
                Spacer(modifier = Modifier.height(6.dp))
                KText(
                    "Wa0f Knight reads recent inbox message content only after you authorize it. It does not send, delete, or modify emails.",
                    12, KColors.GrayLight
                )
                Spacer(modifier = Modifier.height(12.dp))
                RedButton(text = if (accessToken == null) "Connect Gmail" else "Reconnect Gmail", onClick = { if (!busy) connectGmail() })
                Spacer(modifier = Modifier.height(8.dp))
                androidx.compose.material3.OutlinedTextField(
                    value = requestedEmailCount.toString(),
                    onValueChange = { raw ->
                        val digits = raw.filter { it.isDigit() }.take(2)
                        requestedEmailCount = (digits.toIntOrNull() ?: 1).coerceIn(1, 50)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("Emails to scan (1–50, default 20)") }
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlineButton(text = "Scan Recent Emails", onClick = { if (!busy && accessToken != null) scanInbox() })
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        KCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(14.dp)) {
                KText(if (busy) "WORKING…" else "STATUS", 12, KColors.Red, FontWeight.Bold)
                Spacer(modifier = Modifier.height(5.dp))
                KText(status, 12, KColors.GrayLight)
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        emails.forEach { item ->
            KCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp)) {
                    KText(item.analysis.level, 13, if (item.analysis.score >= 40) KColors.Red else KColors.White, FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    KText("Risk score: ${item.analysis.score}/100", 12, KColors.GrayLight)
                    Spacer(modifier = Modifier.height(8.dp))
                    KText("From: ${item.sender.ifBlank { "(sender unavailable)" }}", 12, KColors.White)
                    Spacer(modifier = Modifier.height(4.dp))
                    KText("Subject: ${item.subject.ifBlank { "(no subject)" }}", 13, KColors.White, FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(5.dp))
                    KText(item.snippet, 12, KColors.GrayLight)
                    if (item.analysis.reasons.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        item.analysis.reasons.take(5).forEach { reason ->
                            KText("• $reason", 11, KColors.GrayLight)
                            Spacer(modifier = Modifier.height(3.dp))
                        }
                    }
                    if (item.analysis.extractedUrls.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        KText("Links found: ${item.analysis.extractedUrls.size}", 11, KColors.Red)
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }
        Spacer(modifier = Modifier.height(12.dp))
    }
}

private fun fetchAndScanGmail(accessToken: String, maxEmails: Int = 20): List<GmailScannedEmail> {
    fun getJson(endpoint: String): JSONObject {
        val connection = (URL(endpoint).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 15000
            readTimeout = 15000
            setRequestProperty("Authorization", "Bearer $accessToken")
            setRequestProperty("Accept", "application/json")
        }
        try {
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val text = stream.bufferedReader().use { it.readText() }
            if (code !in 200..299) throw IllegalStateException("Gmail API returned HTTP $code: ${text.take(180)}")
            return JSONObject(text)
        } finally {
            connection.disconnect()
        }
    }

    val safeLimit = maxEmails.coerceIn(1, 50)
    val list = getJson("https://gmail.googleapis.com/gmail/v1/users/me/messages?labelIds=INBOX&maxResults=$safeLimit")
    val messages = list.optJSONArray("messages") ?: org.json.JSONArray()
    val output = mutableListOf<GmailScannedEmail>()
    for (i in 0 until messages.length()) {
        val id = messages.getJSONObject(i).optString("id")
        if (id.isBlank()) continue
        val message = getJson("https://gmail.googleapis.com/gmail/v1/users/me/messages/$id?format=full")
        val payload = message.optJSONObject("payload") ?: JSONObject()
        val headers = payload.optJSONArray("headers") ?: org.json.JSONArray()
        var from = ""
        var subject = ""
        for (j in 0 until headers.length()) {
            val header = headers.getJSONObject(j)
            when (header.optString("name").lowercase()) {
                "from" -> from = header.optString("value")
                "subject" -> subject = header.optString("value")
            }
        }
        val body = StringBuilder()
        fun readParts(part: JSONObject) {
            val mime = part.optString("mimeType")
            val data = part.optJSONObject("body")?.optString("data").orEmpty()
            if (data.isNotBlank() && (mime == "text/plain" || mime == "text/html")) {
                try {
                    val decoded = Base64.decode(data, Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)
                    body.append(String(decoded, Charsets.UTF_8)).append('\n')
                } catch (_: Exception) { }
            }
            val parts = part.optJSONArray("parts")
            if (parts != null) for (k in 0 until parts.length()) readParts(parts.getJSONObject(k))
        }
        readParts(payload)
        val snippet = message.optString("snippet")
        val content = if (body.isNotBlank()) body.toString().take(12000) else snippet
        val analysis = EmailPhishingAnalyzer.scan(from, subject, content)
        output += GmailScannedEmail(id, from, subject, snippet, analysis)
    }
    return output
}

@Composable
private fun EmailProtectionScreen(
    onTab: (NavTab) -> Unit,
    onBack: () -> Unit,
    onOpenEmail: () -> Unit,
    onOpenEmailScanner: () -> Unit,
    onOpenGmailScan: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val shown = if (selectedTab == 0) emailItems else emailItems.filter { it.status != "Safe" }

    TabScaffold(
        selected = NavTab.Home,
        onTab = onTab,
        topBar = { TopBar(title = "Email Protection", onBack = onBack, showDivider = false) }
    ) {
        KCard(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth().clickable { onOpenGmailScan() }.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                GmailLogo(logoSize = 42.dp)
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    KText("Gmail Connected", 14, KColors.White, FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(2.dp))
                    KText("Monitoring your inbox", 12, KColors.Gray)
                }
                KIconView(KIcon.Chevron, KColors.GrayLight, 18.dp)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        RedButton(
            text = "Manual Email Scan",
            onClick = onOpenEmailScanner
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlineButton(
            text = "Connect Gmail & Scan Inbox",
            onClick = onOpenGmailScan
        )

        Spacer(modifier = Modifier.height(14.dp))

        SegmentedTabs(
            options = listOf("Inbox", "Threats"),
            selected = selectedTab,
            onSelect = { selectedTab = it }
        )

        Spacer(modifier = Modifier.height(12.dp))

        KCard(modifier = Modifier.fillMaxWidth()) {
            shown.forEachIndexed { index, item ->
                if (index > 0) KDivider()
                EmailRow(item = item, onClick = onOpenEmail)
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun SegmentedTabs(options: List<String>, selected: Int, onSelect: (Int) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(KColors.Surface)
            .border(1.dp, KColors.Border, RoundedCornerShape(10.dp))
            .padding(3.dp)
    ) {
        options.forEachIndexed { i, label ->
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(34.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (i == selected) KColors.RedDark else Color.Transparent)
                    .clickable { onSelect(i) },
                contentAlignment = Alignment.Center
            ) {
                KText(
                    label,
                    12,
                    if (i == selected) Color.White else KColors.Gray,
                    FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun EmailRow(item: EmailItem, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.Top
    ) {
        EmailAvatar(item)
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                KText(item.sender, 13, KColors.White, FontWeight.SemiBold, modifier = Modifier.weight(1f))
                KText(item.time, 10, KColors.Gray)
            }
            Spacer(modifier = Modifier.height(2.dp))
            KText(item.subject, 11, KColors.GrayLight)
            Spacer(modifier = Modifier.height(6.dp))
            StatusBadge(item.status)
        }
    }
}

@Composable
private fun EmailAvatar(item: EmailItem) {
    val icon = item.icon
    if (icon == null) {
        Box(
            modifier = Modifier.size(40.dp).clip(CircleShape).background(KColors.FacebookBlue),
            contentAlignment = Alignment.Center
        ) {
            KText("f", 24, Color.White, FontWeight.Bold)
        }
    } else {
        IconBadge(icon, item.tint, item.tint.copy(alpha = 0.16f), 40.dp, 20.dp, item.tint.copy(alpha = 0.55f))
    }
}

@Composable
private fun StatusBadge(status: String) {
    val bg: Color
    val fg: Color
    when (status) {
        "Phishing", "Scam" -> {
            bg = KColors.Red
            fg = Color.White
        }
        "Suspicious", "Spam" -> {
            bg = Color(0xFFF2B233)
            fg = Color(0xFF2A1B00)
        }
        else -> {
            bg = Color(0xFF26D9A8)
            fg = Color(0xFF04261D)
        }
    }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .background(bg)
            .padding(horizontal = 7.dp, vertical = 2.dp)
    ) {
        KText(status, 9, fg, FontWeight.Bold)
    }
}

@Composable
private fun GmailLogo(logoSize: Dp) {
    Box(
        modifier = Modifier.size(logoSize).clip(CircleShape).background(Color.White),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(logoSize * 0.5f)) {
            val w = this.size.width
            val h = this.size.height
            val sw = w * 0.2f
            drawLine(
                color = Color(0xFF4285F4),
                start = Offset(sw / 2f, h),
                end = Offset(sw / 2f, h * 0.18f),
                strokeWidth = sw
            )
            drawLine(
                color = Color(0xFF34A853),
                start = Offset(w - sw / 2f, h),
                end = Offset(w - sw / 2f, h * 0.18f),
                strokeWidth = sw
            )
            drawLine(
                color = Color(0xFFEA4335),
                start = Offset(sw / 2f, h * 0.2f),
                end = Offset(w / 2f, h * 0.62f),
                strokeWidth = sw,
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color(0xFFEA4335),
                start = Offset(w / 2f, h * 0.62f),
                end = Offset(w - sw / 2f, h * 0.2f),
                strokeWidth = sw,
                cap = StrokeCap.Round
            )
        }
    }
}


@Composable
private fun LockScreen(onView: () -> Unit, onUnlock: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectVerticalDragGestures { _, dragAmount ->
                    if (dragAmount < -14f) onUnlock()
                }
            }
    ) {
        MountainBackground()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(56.dp))
            KText("9:41", 76, KColors.White, FontWeight.Light, spacing = -2f)
            KText("Mon, Apr 28", 18, KColors.White, FontWeight.Medium)
            Spacer(modifier = Modifier.height(36.dp))

            // Notification card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0xE61C1C22))
                    .border(1.dp, Color(0xFF2E2E38), RoundedCornerShape(18.dp))
                    .padding(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF1A0A10)),
                        contentAlignment = Alignment.Center
                    ) {
                        KnightLogo(logoSize = 16.dp)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    KText("Project Knight", 12, KColors.White, FontWeight.SemiBold)
                    Spacer(modifier = Modifier.width(6.dp))
                    KIconView(KIcon.Warning, KColors.Red, 12.dp)
                    Spacer(modifier = Modifier.weight(1f))
                    KText("1m ago", 11, KColors.Gray)
                }
                Spacer(modifier = Modifier.height(12.dp))
                KText("Phishing Link Detected", 15, KColors.White, FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                KText(
                    "We found a suspicious link in your Gmail: https://secure-login.verify-account.com",
                    13,
                    KColors.GrayLight
                )
                Spacer(modifier = Modifier.height(12.dp))
                RedButton(text = "View", onClick = onView, buttonHeight = 38.dp)
            }

            Spacer(modifier = Modifier.weight(1f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                RoundIconButton(KIcon.Flashlight)
                KText(
                    "Swipe up to unlock",
                    12,
                    KColors.White,
                    modifier = Modifier.clickable(onClick = onUnlock)
                )
                RoundIconButton(KIcon.Camera)
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun RoundIconButton(icon: KIcon) {
    Box(
        modifier = Modifier
            .size(46.dp)
            .clip(CircleShape)
            .background(Color(0xCC15151B))
            .border(1.dp, Color(0xFF30303A), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        KIconView(icon, KColors.White, 20.dp)
    }
}


/** kind: 0 = link, 1 = email, 2 = call */
private data class VaultItem(
    val title: String,
    val subtitle: String,
    val level: String,
    val time: String,
    val kind: Int
)

private fun levelColor(level: String): Color = when (level) {
    "High" -> KColors.Red
    "Medium" -> KColors.Amber
    else -> KColors.Green
}

@Composable
private fun VaultScreen(onTab: (NavTab) -> Unit, onOpenItem: () -> Unit) {
    val context = LocalContext.current
    var logs by remember { mutableStateOf(readThreatLogs(context).filter { isMajorThreat(it) }) }
    val lifecycleOwner = context as? androidx.lifecycle.LifecycleOwner
    DisposableEffect(lifecycleOwner, context) {
        val owner = lifecycleOwner
        if (owner == null) return@DisposableEffect onDispose { }
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) logs = readThreatLogs(context).filter { isMajorThreat(it) }
        }
        owner.lifecycle.addObserver(observer)
        onDispose { owner.lifecycle.removeObserver(observer) }
    }
    var filter by remember { mutableIntStateOf(0) }
    val shownLogs = when (filter) {
        0 -> logs
        1 -> logs.filter { it.kind == 0 }
        2 -> logs.filter { it.kind == 1 }
        else -> logs.filter { it.kind == 2 }
    }

    TabScaffold(
        selected = NavTab.Vault,
        onTab = onTab,
        topBar = { MenuHeader("Security Vault • Major Threats", showMenuIcon = false) }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("All", "Links", "Emails", "Other").forEachIndexed { i, label ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(32.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (i == filter) KColors.Red else KColors.Surface)
                        .border(
                            1.dp,
                            if (i == filter) KColors.Red else KColors.Border,
                            RoundedCornerShape(16.dp)
                        )
                        .clickable { filter = i },
                    contentAlignment = Alignment.Center
                ) {
                    KText(
                        label,
                        12,
                        if (i == filter) Color.White else KColors.GrayLight,
                        FontWeight.Medium
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (shownLogs.isEmpty()) {
            Box(modifier = Modifier.fillMaxWidth().padding(vertical = 40.dp), contentAlignment = Alignment.Center) {
                KText("No major threats recorded yet", 13, KColors.Gray)
            }
        }

        shownLogs.forEach { log ->
            val item = VaultItem(log.title, log.subtitle, log.level, threatTime(log.timestamp), log.kind)
            val iconTint = levelColor(item.level)
            KCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenItem)
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconBadge(
                        icon = when (item.kind) {
                            0 -> KIcon.Link
                            1 -> KIcon.Mail
                            else -> KIcon.Phone
                        },
                        tint = iconTint,
                        bg = iconTint.copy(alpha = 0.16f),
                        badgeSize = 40.dp,
                        iconSize = 20.dp,
                        ring = iconTint.copy(alpha = 0.55f)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        KText(item.title, 13, KColors.White, FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(2.dp))
                        KText(item.subtitle, 11, KColors.Gray)
                        Spacer(modifier = Modifier.height(2.dp))
                        Row {
                            KText(item.level, 11, levelColor(item.level), FontWeight.SemiBold)
                            KText("  \u2022  " + item.time, 11, KColors.Gray)
                        }
                    }
                    KIconView(KIcon.Chevron, KColors.Gray, 16.dp)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun AlertDetailsScreen(onBack: () -> Unit) {
    SubScreen(
        title = "Alert Details",
        onBack = onBack,
        trailing = {
            KIconView(KIcon.Share, KColors.White, 22.dp)
            Spacer(modifier = Modifier.width(16.dp))
            KIconView(KIcon.MoreVert, KColors.White, 22.dp)
        }
    ) {
        KCard(
            modifier = Modifier.fillMaxWidth(),
            background = KColors.RedCardBg,
            border = Color(0xFF8A1E2C),
            radius = 14.dp
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.size(42.dp).clip(CircleShape).background(KColors.Red),
                    contentAlignment = Alignment.Center
                ) {
                    KIconView(KIcon.Mail, Color.White, 20.dp)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    KText("Phishing Email", 15, KColors.White, FontWeight.Bold)
                    Spacer(modifier = Modifier.height(2.dp))
                    KText("High Risk", 12, KColors.Red, FontWeight.SemiBold)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        KCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        KText("From", 10, KColors.Gray)
                        Spacer(modifier = Modifier.height(3.dp))
                        KText("security@apple-id.com", 14, KColors.White, FontWeight.SemiBold)
                    }
                    KIconView(KIcon.Copy, KColors.GrayLight, 20.dp)
                }
                Spacer(modifier = Modifier.height(14.dp))
                KText("Subject", 10, KColors.Gray)
                Spacer(modifier = Modifier.height(3.dp))
                KText("Verify your Apple ID", 14, KColors.White, FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(14.dp))
                KText("Received", 10, KColors.Gray)
                Spacer(modifier = Modifier.height(3.dp))
                KText("Apr 28, 2025  \u2022  10:24 AM", 14, KColors.White, FontWeight.SemiBold)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        KCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                KText("Why it's suspicious", 13, KColors.White, FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(6.dp))
                BulletLine("Sender domain doesn't match Apple")
                BulletLine("Contains a link to a lookalike domain")
                BulletLine("Uses urgent language")
            }
        }

        Spacer(modifier = Modifier.height(22.dp))
        RedButton(text = "Report Incorrect", onClick = { })
        Spacer(modifier = Modifier.height(10.dp))
        OutlineButton(text = "View Original Email", onClick = { })
        Spacer(modifier = Modifier.height(8.dp))
    }
}



@Composable
private fun AccountsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("wa0f_knight_gmail", android.content.Context.MODE_PRIVATE) }
    var selectedEmail by remember { mutableStateOf(prefs.getString("selected_email", null)) }
    var pendingEmail by remember { mutableStateOf<String?>(null) }
    var status by remember { mutableStateOf(selectedEmail?.let { "Selected Google account: $it" } ?: "No Gmail account authorized in Wa0f Knight.") }
    var busy by remember { mutableStateOf(false) }
    val scope = "https://www.googleapis.com/auth/gmail.readonly"

    val consentLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            try {
                val auth = Identity.getAuthorizationClient(context).getAuthorizationResultFromIntent(result.data)
                val token: String? = auth.accessToken
                val email: String? = pendingEmail
                if (!token.isNullOrBlank() && !email.isNullOrBlank()) {
                    prefs.edit().putString("access_token", token).putString("selected_email", email).remove("pending_selected_email").apply()
                    selectedEmail = email
                    status = "Connected to $email. Gmail read-only permission granted."
                } else status = "Google returned incomplete authorization. Please try again."
            } catch (e: Exception) { status = "Could not complete Gmail consent: ${e.message ?: "Try again."}" }
        } else status = "Gmail permission was cancelled. Your previous connection remains unchanged."
        pendingEmail = null
        prefs.edit().remove("pending_selected_email").apply()
        busy = false
    }

    val accountLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val email: String? = result.data?.getStringExtra(AccountManager.KEY_ACCOUNT_NAME)
        if (result.resultCode != Activity.RESULT_OK || email.isNullOrBlank()) {
            busy = false
            status = "Account selection was cancelled. Your previous connection remains unchanged."
        } else {
            pendingEmail = email
            prefs.edit().putString("pending_selected_email", email).apply()
            status = "Requesting Gmail read-only permission for $email…"
            val request = AuthorizationRequest.builder().setAccount(Account(email, "com.google"))
                .setRequestedScopes(listOf(Scope(scope))).build()
            Identity.getAuthorizationClient(context).authorize(request)
                .addOnSuccessListener { auth ->
                    if (auth.hasResolution() && auth.pendingIntent != null) {
                        val sender = IntentSenderRequest.Builder(auth.pendingIntent!!.intentSender).build()
                        consentLauncher.launch(sender)
                    } else {
                        val token: String? = auth.accessToken
                        if (token.isNullOrBlank()) {
                            status = "Google returned no Gmail access token. Check OAuth configuration."
                        } else {
                            prefs.edit().putString("access_token", token).putString("selected_email", email).remove("pending_selected_email").apply()
                            selectedEmail = email
                            pendingEmail = null
                            busy = false
                            status = "Connected to $email. Gmail read-only permission granted."
                        }
                    }
                }
                .addOnFailureListener { e -> status = "Gmail authorization failed: ${e.message ?: "Try again."}"; pendingEmail = null; prefs.edit().remove("pending_selected_email").apply(); busy = false }
        }
    }

    fun chooseAccount() {
        busy = true
        status = "Opening Google account picker…"
        try {
            val intent = AccountManager.newChooseAccountIntent(null, null, arrayOf("com.google"), false, null, null, null, null)
            accountLauncher.launch(intent)
        } catch (e: Exception) { busy = false; status = "Could not open account picker: ${e.message ?: "Try again."}" }
    }

    Column(Modifier.fillMaxSize().background(KColors.Bg).statusBarsPadding().padding(18.dp)) {
        MenuHeader("Accounts")
        Spacer(Modifier.height(20.dp))
        KCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                KText("Google / Gmail account", size = 17, weight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                KText(status, color = KColors.GrayLight)
                Spacer(Modifier.height(16.dp))
                OutlineButton(text = if (busy) "Waiting for Google…" else if (selectedEmail == null) "Choose Google account" else "Switch Google account", onClick = { if (!busy) chooseAccount() }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                OutlineButton(text = "Disconnect this account", onClick = {
                    prefs.edit().remove("access_token").remove("selected_email").remove("pending_selected_email").apply()
                    selectedEmail = null; pendingEmail = null; status = "Disconnected from Wa0f Knight on this device."
                }, modifier = Modifier.fillMaxWidth())
            }
        }
        Spacer(Modifier.height(16.dp))
        OutlineButton(text = "Back to Settings", onClick = onBack, modifier = Modifier.fillMaxWidth())
    }
}

@Composable
private fun GmailIntegrationScreen(onBack: () -> Unit, onOpenScanner: () -> Unit) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("wa0f_knight_gmail", android.content.Context.MODE_PRIVATE) }
    val connected = prefs.getString("access_token", null).isNullOrBlank().not()
    Column(Modifier.fillMaxSize().background(KColors.Bg).statusBarsPadding().padding(18.dp)) {
        MenuHeader("Gmail Integration")
        Spacer(Modifier.height(20.dp))
        KCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                KText("Gmail inbox scanning", size = 17, weight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                KText(if (connected) "A Gmail authorization is saved. Open the scanner to fetch and analyze recent messages." else "Gmail is not authorized yet. Visit Accounts to authorize a Google account before scanning.", color = KColors.GrayLight)
                Spacer(Modifier.height(16.dp))
                OutlineButton(text = "Open Gmail Scanner", onClick = onOpenScanner, modifier = Modifier.fillMaxWidth())
            }
        }
        Spacer(Modifier.height(16.dp))
        OutlineButton(text = "Back to Settings", onClick = onBack, modifier = Modifier.fillMaxWidth())
    }
}

private data class SettingsItem(
    val title: String,
    val subtitle: String,
    val icon: KIcon
)

@Composable
private fun SettingsScreen(
    onTab: (NavTab) -> Unit,
    onOpenCalls: () -> Unit,
    onOpenAccounts: () -> Unit,
    onOpenGmailIntegration: () -> Unit
) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("wa0f_knight_settings", android.content.Context.MODE_PRIVATE) }
    var openSection by remember { mutableStateOf<String?>(null) }
    var darkMode by remember { mutableStateOf(prefs.getBoolean("dark_mode", true)) }
    var threatNotifications by remember { mutableStateOf(prefs.getBoolean("threat_notifications", true)) }
    var scanReminders by remember { mutableStateOf(prefs.getBoolean("scan_reminders", false)) }
    val callPrefs = remember { context.getSharedPreferences(CALL_PREFS, android.content.Context.MODE_PRIVATE) }
    var callProtectionEnabled by remember { mutableStateOf(callPrefs.getBoolean("enabled", true)) }

    val items = listOf(
        SettingsItem("Accounts", "Manage your account", KIcon.Person),
        SettingsItem("Gmail Integration", "Connect or switch Gmail account", KIcon.Mail),
        SettingsItem("Call Protection", if (callProtectionEnabled) "Running" else "Not running", KIcon.Phone),
        SettingsItem("Notifications", "Threat alerts and scan reminders", KIcon.Bell),
        SettingsItem("Privacy & Security", "Data policy and terms", KIcon.ShieldLock),
        SettingsItem("Appearance", if (darkMode) "Dark mode" else "Light mode", if (darkMode) KIcon.Moon else KIcon.Info),
        SettingsItem("About", "Version 0.1.0", KIcon.Info)
    )

    TabScaffold(
        selected = NavTab.More,
        onTab = onTab,
        topBar = { MenuHeader("Settings", showMenuIcon = false) }
    ) {
        items.forEach { item ->
            KCard(modifier = Modifier.fillMaxWidth()) {
                if (item.title == "Call Protection") {
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable { onOpenCalls() }.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier.size(38.dp).clip(RoundedCornerShape(12.dp)).background(KColors.RedIconBg),
                            contentAlignment = Alignment.Center
                        ) { KIconView(KIcon.Phone, KColors.Red, 20.dp) }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            KText("Call Protection", 13, KColors.White, FontWeight.SemiBold)
                            Spacer(Modifier.height(2.dp))
                            KText(if (callProtectionEnabled) "Running" else "Not running", 11,
                                if (callProtectionEnabled) KColors.Green else KColors.GrayLight)
                        }
                        KToggle(checked = callProtectionEnabled, onChange = { enabled ->
                            callProtectionEnabled = enabled
                            callPrefs.edit().putBoolean("enabled", enabled).apply()
                        })
                    }
                } else {
                    ListRow(
                        icon = item.icon,
                        tint = KColors.Red,
                        iconBg = KColors.RedIconBg,
                        title = item.title,
                        subtitle = item.subtitle,
                        onClick = {
                            when (item.title) {
                                "Accounts" -> onOpenAccounts()
                                "Gmail Integration" -> onOpenGmailIntegration()
                                else -> openSection = item.title
                            }
                        },
                        trailing = { KIconView(KIcon.Chevron, KColors.Gray, 16.dp) }
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }

    when (openSection) {
        "Notifications" -> androidx.compose.material3.AlertDialog(
            onDismissRequest = { openSection = null },
            title = { Text("Notifications") },
            text = {
                Column {
                    Text("Choose which notification preferences to save.")
                    Spacer(Modifier.height(12.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Threat alerts", fontWeight = FontWeight.SemiBold)
                            Text("Allow alerts for detected threats", style = MaterialTheme.typography.bodySmall)
                        }
                        androidx.compose.material3.Switch(
                            checked = threatNotifications,
                            onCheckedChange = {
                                threatNotifications = it
                                prefs.edit().putBoolean("threat_notifications", it).apply()
                            }
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Scan reminders", fontWeight = FontWeight.SemiBold)
                            Text("Reminder preference for regular scans", style = MaterialTheme.typography.bodySmall)
                        }
                        androidx.compose.material3.Switch(
                            checked = scanReminders,
                            onCheckedChange = {
                                scanReminders = it
                                prefs.edit().putBoolean("scan_reminders", it).apply()
                            }
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text("Preferences are saved on this device. Android notification permission must also be enabled for alerts to appear.", style = MaterialTheme.typography.bodySmall)
                }
            },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = { openSection = null }) { Text("Done") }
            }
        )
        "Privacy & Security" -> androidx.compose.material3.AlertDialog(
            onDismissRequest = { openSection = null },
            title = { Text("Privacy & Security") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    Text("Data collection", fontWeight = FontWeight.SemiBold)
                    Text("Wa0f Knight does not collect or sell your personal data through its app interface. Gmail access is granted by you through Google authorization and is used to read messages for scanning. Do not treat this statement as a guarantee about third-party services or future versions.")
                    Spacer(Modifier.height(12.dp))
                    Text("Permissions and processing", fontWeight = FontWeight.SemiBold)
                    Text("Gmail scanning requires your permission. Review the Google consent screen before granting access. You can revoke access in your Google Account security settings.")
                    Spacer(Modifier.height(12.dp))
                    Text("Terms & Conditions", fontWeight = FontWeight.SemiBold)
                    Text("Wa0f Knight provides automated indicators to help identify potentially suspicious links and emails. Results can be incomplete or incorrect and are not a guarantee that content is safe. Verify sensitive requests independently. Use the app lawfully and at your own risk. Features may change as development continues.")
                }
            },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = { openSection = null }) { Text("Close") }
            }
        )
        "Appearance" -> androidx.compose.material3.AlertDialog(
            onDismissRequest = { openSection = null },
            title = { Text("Appearance") },
            text = {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Dark mode", Modifier.weight(1f))
                        androidx.compose.material3.RadioButton(selected = darkMode, onClick = {
                            darkMode = true; appDarkMode = true; prefs.edit().putBoolean("dark_mode", true).apply()
                        })
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Light mode", Modifier.weight(1f))
                        androidx.compose.material3.RadioButton(selected = !darkMode, onClick = {
                            darkMode = false; appDarkMode = false; prefs.edit().putBoolean("dark_mode", false).apply()
                        })
                    }
                    Text("Theme changes apply throughout the app and are saved on this device.", style = MaterialTheme.typography.bodySmall)
                }
            },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = { openSection = null }) { Text("Done") }
            }
        )
        "About" -> androidx.compose.material3.AlertDialog(
            onDismissRequest = { openSection = null },
            title = { Text("About Wa0f Knight") },
            text = { Text("Wa0f Knight\nVersion 0.1.0") },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = { openSection = null }) { Text("Close") }
            }
        )
    }
}

@Composable
private fun KnightLogo(logoSize: Dp, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(logoSize)) {
        val unit = this.size.minDimension / 100f
        scale(unit, pivot = Offset.Zero) {
            val fill = Brush.verticalGradient(
                colors = listOf(Color(0xFFFF4D5A), Color(0xFFC4141F), Color(0xFF6B0912)),
                startY = 0f,
                endY = 100f
            )
            val crest = Path().apply {
                moveTo(50f, 1.5f)
                cubicTo(59f, 7f, 62f, 15f, 59.5f, 26f)
                lineTo(40.5f, 26f)
                cubicTo(38f, 15f, 41f, 7f, 50f, 1.5f)
                close()
            }
            val dome = Path().apply {
                moveTo(50f, 14f)
                cubicTo(70f, 14f, 84f, 28f, 84f, 47f)
                lineTo(84f, 62f)
                cubicTo(84f, 76f, 70f, 88f, 50f, 97f)
                cubicTo(30f, 88f, 16f, 76f, 16f, 62f)
                lineTo(16f, 47f)
                cubicTo(16f, 28f, 30f, 14f, 50f, 14f)
                close()
            }
            drawPath(path = crest, brush = fill)
            drawPath(path = dome, brush = fill)
            drawPath(path = dome, color = Color(0x40FFFFFF), style = Stroke(width = 1f))

            val visor = Color(0xFF0A0509)
            drawPath(
                path = polyPath(21f, 44f, 79f, 44f, 74f, 55f, 26f, 55f, closed = true),
                color = visor
            )
            drawPath(
                path = polyPath(45f, 55f, 55f, 55f, 52.5f, 85f, 47.5f, 85f, closed = true),
                color = visor
            )
            drawLine(
                color = Color(0x55000000),
                start = Offset(50f, 26f),
                end = Offset(50f, 44f),
                strokeWidth = 1.6f
            )
        }
    }
}

@Composable
private fun MountainBackground(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = this.size.width
        val h = this.size.height

        drawRect(color = KColors.Bg)
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x40F03442), Color.Transparent),
                center = Offset(w / 2f, h * 0.4f),
                radius = w * 0.85f
            )
        )

        drawRidge(
            points = listOf(
                0f to 0.78f, 0.12f to 0.68f, 0.22f to 0.75f, 0.36f to 0.63f, 0.48f to 0.73f,
                0.60f to 0.61f, 0.74f to 0.74f, 0.86f to 0.66f, 1f to 0.76f
            ),
            fill = Brush.verticalGradient(
                colors = listOf(Color(0xFF1A0A0F), Color(0xFF3D0A13)),
                startY = h * 0.6f,
                endY = h
            ),
            edge = Color(0x66FF3B47)
        )
        drawRidge(
            points = listOf(
                0f to 0.88f, 0.15f to 0.80f, 0.30f to 0.86f, 0.44f to 0.78f, 0.58f to 0.87f,
                0.72f to 0.79f, 0.88f to 0.86f, 1f to 0.82f
            ),
            fill = Brush.verticalGradient(
                colors = listOf(Color(0xFF0E0508), Color(0xFF250609)),
                startY = h * 0.75f,
                endY = h
            ),
            edge = Color(0x99FF3B47)
        )

        // glowing cracks
        val crack = Color(0x88FF3B47)
        drawLine(color = crack, start = Offset(w * 0.30f, h * 0.86f), end = Offset(w * 0.34f, h * 0.93f), strokeWidth = 1.5f)
        drawLine(color = crack, start = Offset(w * 0.58f, h * 0.87f), end = Offset(w * 0.54f, h * 0.95f), strokeWidth = 1.5f)
        drawLine(color = crack, start = Offset(w * 0.72f, h * 0.79f), end = Offset(w * 0.76f, h * 0.90f), strokeWidth = 1.5f)
        drawLine(color = crack, start = Offset(w * 0.15f, h * 0.80f), end = Offset(w * 0.12f, h * 0.91f), strokeWidth = 1.5f)

        // bottom red glow
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color.Transparent, Color(0x66F03442)),
                startY = h * 0.78f,
                endY = h
            ),
            topLeft = Offset(0f, h * 0.78f),
            size = Size(w, h * 0.22f)
        )
    }
}

private fun DrawScope.drawRidge(points: List<Pair<Float, Float>>, fill: Brush, edge: Color) {
    val w = this.size.width
    val h = this.size.height
    val area = Path()
    area.moveTo(0f, h)
    points.forEach { p -> area.lineTo(p.first * w, p.second * h) }
    area.lineTo(w, h)
    area.close()
    drawPath(path = area, brush = fill)

    val line = Path()
    points.forEachIndexed { i, p ->
        if (i == 0) {
            line.moveTo(p.first * w, p.second * h)
        } else {
            line.lineTo(p.first * w, p.second * h)
        }
    }
    drawPath(path = line, color = edge, style = Stroke(width = 1.5f))
}


private enum class KIcon {
    Shield, ShieldAlert, ShieldLock, Link, Mail, Bell, Home, More, Menu, Gear,
    Warning, Person, Moon, Info, Back, Chevron, Share, Copy, Flashlight, Camera, MoreVert, Phone
}

@Suppress("ModifierParameter")
@Composable
private fun KIconView(
    icon: KIcon,
    tint: Color,
    iconSize: Dp = 24.dp,
    filled: Boolean = false,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(iconSize)) {
        val factor = this.size.minDimension / 24f
        scale(factor, pivot = Offset.Zero) {
            drawKIcon(icon, tint, filled)
        }
    }
}

private fun polyPath(vararg p: Float, closed: Boolean = false): Path {
    val path = Path()
    path.moveTo(p[0], p[1])
    var i = 2
    while (i + 1 < p.size) {
        path.lineTo(p[i], p[i + 1])
        i += 2
    }
    if (closed) path.close()
    return path
}

/** All icons are authored on a 24 x 24 grid. */
private fun DrawScope.drawKIcon(icon: KIcon, tint: Color, filled: Boolean) {
    val stroke = Stroke(width = 1.9f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    val detail = if (filled) KColors.Bg else tint

    fun seg(c: Color, x1: Float, y1: Float, x2: Float, y2: Float, w: Float = 1.9f) {
        drawLine(color = c, start = Offset(x1, y1), end = Offset(x2, y2), strokeWidth = w, cap = StrokeCap.Round)
    }

    when (icon) {
        KIcon.Shield, KIcon.ShieldAlert, KIcon.ShieldLock -> {
            val outline = Path().apply {
                moveTo(12f, 2.8f)
                lineTo(4.8f, 5.6f)
                lineTo(4.8f, 11.6f)
                cubicTo(4.8f, 16.4f, 7.9f, 20.2f, 12f, 21.6f)
                cubicTo(16.1f, 20.2f, 19.2f, 16.4f, 19.2f, 11.6f)
                lineTo(19.2f, 5.6f)
                close()
            }
            if (filled) {
                drawPath(path = outline, color = tint)
            } else {
                drawPath(path = outline, color = tint, style = stroke)
            }
            when (icon) {
                KIcon.Shield -> {
                    drawPath(path = polyPath(8.6f, 12f, 11f, 14.4f, 15.6f, 9.4f), color = detail, style = stroke)
                }
                KIcon.ShieldAlert -> {
                    seg(detail, 12f, 8f, 12f, 12.6f)
                    drawCircle(color = detail, radius = 1.1f, center = Offset(12f, 15.8f))
                }
                else -> {
                    drawRoundRect(
                        color = detail,
                        topLeft = Offset(9.2f, 12.2f),
                        size = Size(5.6f, 4.6f),
                        cornerRadius = CornerRadius(1f, 1f),
                        style = stroke
                    )
                    drawArc(
                        color = detail,
                        startAngle = 180f,
                        sweepAngle = 180f,
                        useCenter = false,
                        topLeft = Offset(10.2f, 8.8f),
                        size = Size(3.6f, 3.6f),
                        style = stroke
                    )
                }
            }
        }

        KIcon.Link -> {
            rotate(-45f, pivot = Offset(12f, 12f)) {
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(1.8f, 8.6f),
                    size = Size(11.6f, 6.8f),
                    cornerRadius = CornerRadius(3.4f, 3.4f),
                    style = stroke
                )
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(10.6f, 8.6f),
                    size = Size(11.6f, 6.8f),
                    cornerRadius = CornerRadius(3.4f, 3.4f),
                    style = stroke
                )
            }
        }

        KIcon.Mail -> {
            drawRoundRect(
                color = tint,
                topLeft = Offset(3f, 5f),
                size = Size(18f, 14f),
                cornerRadius = CornerRadius(2.6f, 2.6f),
                style = stroke
            )
            drawPath(path = polyPath(3.8f, 7.2f, 12f, 13.2f, 20.2f, 7.2f), color = tint, style = stroke)
        }

        KIcon.Bell -> {
            val bell = Path().apply {
                moveTo(6f, 17f)
                lineTo(6f, 11f)
                cubicTo(6f, 7.7f, 8.7f, 5.2f, 12f, 5.2f)
                cubicTo(15.3f, 5.2f, 18f, 7.7f, 18f, 11f)
                lineTo(18f, 17f)
                lineTo(19.6f, 18.6f)
                lineTo(4.4f, 18.6f)
                close()
            }
            drawPath(path = bell, color = tint, style = stroke)
            seg(tint, 12f, 3.2f, 12f, 5.2f)
            drawArc(
                color = tint,
                startAngle = 0f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(10f, 17.8f),
                size = Size(4f, 4f),
                style = stroke
            )
        }

        KIcon.Home -> {
            if (filled) {
                drawPath(
                    path = polyPath(12f, 3.4f, 21f, 11.2f, 18.6f, 11.2f, 18.6f, 20.6f, 5.4f, 20.6f, 5.4f, 11.2f, 3f, 11.2f, closed = true),
                    color = tint
                )
                drawRect(color = detail, topLeft = Offset(10f, 14.2f), size = Size(4f, 6.4f))
            } else {
                drawPath(path = polyPath(3.2f, 11.4f, 12f, 3.6f, 20.8f, 11.4f), color = tint, style = stroke)
                drawPath(path = polyPath(5.6f, 9.8f, 5.6f, 20.4f, 18.4f, 20.4f, 18.4f, 9.8f), color = tint, style = stroke)
                drawPath(path = polyPath(10f, 20.4f, 10f, 14.6f, 14f, 14.6f, 14f, 20.4f), color = tint, style = stroke)
            }
        }

        KIcon.More -> {
            drawCircle(color = tint, radius = 1.9f, center = Offset(5.5f, 12f))
            drawCircle(color = tint, radius = 1.9f, center = Offset(12f, 12f))
            drawCircle(color = tint, radius = 1.9f, center = Offset(18.5f, 12f))
        }

        KIcon.MoreVert -> {
            drawCircle(color = tint, radius = 1.9f, center = Offset(12f, 5.5f))
            drawCircle(color = tint, radius = 1.9f, center = Offset(12f, 12f))
            drawCircle(color = tint, radius = 1.9f, center = Offset(12f, 18.5f))
        }

        KIcon.Menu -> {
            seg(tint, 4f, 7f, 20f, 7f, 2.1f)
            seg(tint, 4f, 12f, 20f, 12f, 2.1f)
            seg(tint, 4f, 17f, 20f, 17f, 2.1f)
        }

        KIcon.Gear -> {
            drawCircle(color = tint, radius = 3.2f, center = Offset(12f, 12f), style = stroke)
            drawCircle(color = tint, radius = 7f, center = Offset(12f, 12f), style = stroke)
            for (i in 0 until 8) {
                val a = i * 45f * (PI.toFloat() / 180f)
                val cx = cos(a)
                val cy = sin(a)
                seg(tint, 12f + cx * 7f, 12f + cy * 7f, 12f + cx * 9.6f, 12f + cy * 9.6f, 2.8f)
            }
        }

        KIcon.Warning -> {
            drawPath(path = polyPath(12f, 3.6f, 21.4f, 19.8f, 2.6f, 19.8f, closed = true), color = tint, style = stroke)
            seg(tint, 12f, 9.6f, 12f, 14.2f)
            drawCircle(color = tint, radius = 1.05f, center = Offset(12f, 16.9f))
        }

        KIcon.Person -> {
            drawCircle(color = tint, radius = 3.8f, center = Offset(12f, 8f), style = stroke)
            val body = Path().apply {
                moveTo(4.8f, 20.4f)
                cubicTo(4.8f, 16.2f, 8f, 14f, 12f, 14f)
                cubicTo(16f, 14f, 19.2f, 16.2f, 19.2f, 20.4f)
            }
            drawPath(path = body, color = tint, style = stroke)
        }

        KIcon.Moon -> {
            val outer = Path().apply { addOval(Rect(center = Offset(12f, 12f), radius = 8.4f)) }
            val cut = Path().apply { addOval(Rect(center = Offset(16.4f, 8.4f), radius = 7.4f)) }
            val crescent = Path()
            crescent.op(outer, cut, PathOperation.Difference)
            drawPath(path = crescent, color = tint)
        }

        KIcon.Info -> {
            drawCircle(color = tint, radius = 8.6f, center = Offset(12f, 12f), style = stroke)
            seg(tint, 12f, 11f, 12f, 16.4f)
            drawCircle(color = tint, radius = 1.05f, center = Offset(12f, 7.9f))
        }

        KIcon.Back -> {
            drawPath(path = polyPath(19.5f, 12f, 4.8f, 12f), color = tint, style = stroke)
            drawPath(path = polyPath(11f, 5.6f, 4.6f, 12f, 11f, 18.4f), color = tint, style = stroke)
        }

        KIcon.Chevron -> {
            drawPath(path = polyPath(9f, 5.2f, 15.8f, 12f, 9f, 18.8f), color = tint, style = stroke)
        }

        KIcon.Share -> {
            drawPath(path = polyPath(8f, 10f, 6f, 10f, 6f, 20.5f, 18f, 20.5f, 18f, 10f, 16f, 10f), color = tint, style = stroke)
            seg(tint, 12f, 15f, 12f, 3.6f)
            drawPath(path = polyPath(8.5f, 7f, 12f, 3.5f, 15.5f, 7f), color = tint, style = stroke)
        }

        KIcon.Copy -> {
            drawRoundRect(
                color = tint,
                topLeft = Offset(9f, 9f),
                size = Size(11f, 11f),
                cornerRadius = CornerRadius(2f, 2f),
                style = stroke
            )
            val back = Path().apply {
                moveTo(15f, 9f)
                lineTo(15f, 6.5f)
                cubicTo(15f, 5.1f, 13.9f, 4f, 12.5f, 4f)
                lineTo(6.5f, 4f)
                cubicTo(5.1f, 4f, 4f, 5.1f, 4f, 6.5f)
                lineTo(4f, 12.5f)
                cubicTo(4f, 13.9f, 5.1f, 15f, 6.5f, 15f)
                lineTo(9f, 15f)
            }
            drawPath(path = back, color = tint, style = stroke)
        }

        KIcon.Flashlight -> {
            drawPath(
                path = polyPath(9f, 3f, 15f, 3f, 15f, 7f, 14f, 9f, 14f, 21f, 10f, 21f, 10f, 9f, 9f, 7f, closed = true),
                color = tint,
                style = stroke
            )
            seg(tint, 12f, 12f, 12f, 15f)
        }

        KIcon.Camera -> {
            drawRoundRect(
                color = tint,
                topLeft = Offset(2.8f, 7.2f),
                size = Size(18.4f, 12.6f),
                cornerRadius = CornerRadius(2.6f, 2.6f),
                style = stroke
            )
            drawPath(path = polyPath(8f, 7.2f, 9.6f, 4.6f, 14.4f, 4.6f, 16f, 7.2f), color = tint, style = stroke)
            drawCircle(color = tint, radius = 3.4f, center = Offset(12f, 13.4f), style = stroke)
        }

        KIcon.Phone -> {
            val handset = Path().apply {
                moveTo(6.62f, 10.79f)
                cubicTo(8.06f, 13.62f, 10.38f, 15.93f, 13.21f, 17.38f)
                lineTo(15.41f, 15.18f)
                cubicTo(15.68f, 14.91f, 16.08f, 14.82f, 16.43f, 14.94f)
                cubicTo(17.55f, 15.31f, 18.76f, 15.51f, 20f, 15.51f)
                cubicTo(20.55f, 15.51f, 21f, 15.96f, 21f, 16.51f)
                lineTo(21f, 20f)
                cubicTo(21f, 20.55f, 20.55f, 21f, 20f, 21f)
                cubicTo(10.61f, 21f, 3f, 13.39f, 3f, 4f)
                cubicTo(3f, 3.45f, 3.45f, 3f, 4f, 3f)
                lineTo(7.5f, 3f)
                cubicTo(8.05f, 3f, 8.5f, 3.45f, 8.5f, 4f)
                cubicTo(8.5f, 5.25f, 8.7f, 6.45f, 9.07f, 7.57f)
                cubicTo(9.18f, 7.92f, 9.1f, 8.31f, 8.82f, 8.59f)
                close()
            }
            drawPath(path = handset, color = tint, style = stroke)
        }
    }
}


/* ------------------------------------------------------------------------------------------
 *  9. Threat Dashboard (Home) – Day / Week / Year
 * ------------------------------------------------------------------------------------------ */

private data class ThreatPeriod(
    val name: String,
    val caption: String,
    val compareLabel: String,
    val labels: List<String>,
    val values: List<Int>,
    val previousTotal: Int,
    val links: Int,
    val emails: Int,
    val calls: Int
)

// Demo data. Replace these numbers with your real counts (e.g. from Room / your backend).
private val threatPeriods = listOf(
    ThreatPeriod(
        name = "Day",
        caption = "Last 24 hours",
        compareLabel = "vs previous 24 hours",
        labels = listOf("12p", "3p", "6p", "9p", "12a", "3a", "6a", "9a"),
        values = listOf(2, 3, 1, 1, 0, 1, 2, 4),
        previousTotal = 12,
        links = 6,
        emails = 5,
        calls = 3
    ),
    ThreatPeriod(
        name = "Week",
        caption = "Last 7 days",
        compareLabel = "vs previous 7 days",
        labels = listOf("Tue", "Wed", "Thu", "Fri", "Sat", "Sun", "Mon"),
        values = listOf(9, 14, 11, 17, 13, 8, 12),
        previousTotal = 76,
        links = 34,
        emails = 29,
        calls = 21
    ),
    ThreatPeriod(
        name = "Year",
        caption = "Last 12 months",
        compareLabel = "vs previous 12 months",
        labels = listOf("May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec", "Jan", "Feb", "Mar", "Apr"),
        values = listOf(38, 42, 35, 51, 47, 60, 44, 39, 55, 62, 48, 70),
        previousTotal = 540,
        links = 241,
        emails = 212,
        calls = 138
    )
)

@Composable
private fun ThreatDashboard() {
    var periodIndex by remember { mutableIntStateOf(0) }
    val period = threatPeriods[periodIndex]
    var selectedBar by remember(periodIndex) { mutableIntStateOf(period.values.lastIndex) }

    val total = period.values.sum()
    val delta = ((total - period.previousTotal) * 100f / period.previousTotal).roundToInt()
    val deltaText = (if (delta >= 0) "+" else "") + delta + "% " + period.compareLabel

    KCard(modifier = Modifier.fillMaxWidth(), radius = 18.dp) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    KText("Threat Dashboard", 14, KColors.White, FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(2.dp))
                    KText(period.caption, 11, KColors.Gray)
                }
                PeriodPills(
                    options = threatPeriods.map { it.name },
                    selected = periodIndex,
                    onSelect = { periodIndex = it }
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(verticalAlignment = Alignment.Bottom) {
                KText(total.toString(), 38, KColors.White, FontWeight.ExtraBold)
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.padding(bottom = 7.dp)) {
                    KText("threats handled", 12, KColors.GrayLight, FontWeight.Medium)
                    Spacer(modifier = Modifier.height(1.dp))
                    KText(deltaText, 10, if (delta > 0) KColors.Red else KColors.Green)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            ThreatBarChart(
                labels = period.labels,
                values = period.values,
                selected = selectedBar,
                onSelect = { selectedBar = it }
            )

            Spacer(modifier = Modifier.height(16.dp))
            KDivider()
            Spacer(modifier = Modifier.height(14.dp))

            BreakdownRow("Links", KIcon.Link, period.links, total, KColors.Red)
            Spacer(modifier = Modifier.height(12.dp))
            BreakdownRow("Emails", KIcon.Mail, period.emails, total, KColors.Amber)
            Spacer(modifier = Modifier.height(12.dp))
            BreakdownRow("Calls", KIcon.Phone, period.calls, total, KColors.Teal)
        }
    }
}

@Composable
private fun PeriodPills(options: List<String>, selected: Int, onSelect: (Int) -> Unit) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(9.dp))
            .background(Color(0xFF0C0C11))
            .border(1.dp, KColors.Border, RoundedCornerShape(9.dp))
            .padding(2.dp)
    ) {
        options.forEachIndexed { i, label ->
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(7.dp))
                    .background(if (i == selected) KColors.RedDark else Color.Transparent)
                    .clickable { onSelect(i) }
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                KText(
                    label,
                    11,
                    if (i == selected) Color.White else KColors.Gray,
                    FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun ThreatBarChart(
    labels: List<String>,
    values: List<Int>,
    selected: Int,
    onSelect: (Int) -> Unit
) {
    val maxValue = (values.maxOrNull() ?: 1).coerceAtLeast(1)
    val barAreaHeight = 92f
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(if (values.size > 8) 5.dp else 8.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        values.forEachIndexed { i, v ->
            val isSelected = i == selected
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { onSelect(i) }
                    ),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                KText(
                    v.toString(),
                    10,
                    if (isSelected) KColors.White else KColors.Gray,
                    if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                )
                Spacer(modifier = Modifier.height(3.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height((barAreaHeight * v / maxValue).coerceAtLeast(3f).dp)
                        .clip(RoundedCornerShape(topStart = 5.dp, topEnd = 5.dp))
                        .background(if (isSelected) KColors.Red else Color(0xFF4A1620))
                )
                Spacer(modifier = Modifier.height(6.dp))
                KText(
                    labels[i],
                    9,
                    if (isSelected) KColors.White else KColors.Gray
                )
            }
        }
    }
}

@Composable
private fun BreakdownRow(label: String, icon: KIcon, count: Int, total: Int, color: Color) {
    val fraction = if (total == 0) 0f else (count.toFloat() / total).coerceIn(0f, 1f)
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconBadge(icon, color, color.copy(alpha = 0.16f), 30.dp, 16.dp, color.copy(alpha = 0.45f))
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                KText(label, 12, KColors.White, FontWeight.Medium, modifier = Modifier.weight(1f))
                KText(count.toString(), 12, KColors.White, FontWeight.SemiBold)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(Color(0xFF1E1E26))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fraction)
                        .fillMaxHeight()
                        .background(color)
                )
            }
        }
    }
}

/* ------------------------------------------------------------------------------------------
 *  10. Call Protection
 * ------------------------------------------------------------------------------------------ */

private data class CallItem(
    val number: String,
    val reason: String,
    val time: String,
    val status: String,
    val blocked: Boolean
)

private const val CALL_PREFS = "wa0f_knight_call_protection"
private const val CALL_HISTORY_KEY = "reported_numbers"

private fun loadReportedCalls(context: android.content.Context): List<CallItem> {
    val raw = context.getSharedPreferences(CALL_PREFS, android.content.Context.MODE_PRIVATE)
        .getString(CALL_HISTORY_KEY, "[]") ?: "[]"
    return try {
        val array = org.json.JSONArray(raw)
        buildList {
            for (i in 0 until array.length()) {
                val item = array.optJSONObject(i) ?: continue
                add(CallItem(
                    number = item.optString("number"),
                    reason = item.optString("reason"),
                    time = item.optString("time"),
                    status = item.optString("status", "User reported"),
                    blocked = item.optBoolean("blocked", false)
                ))
            }
        }
    } catch (_: Exception) { emptyList() }
}

private fun saveReportedCalls(context: android.content.Context, calls: List<CallItem>) {
    val array = org.json.JSONArray()
    calls.forEach { call ->
        array.put(JSONObject().apply {
            put("number", call.number)
            put("reason", call.reason)
            put("time", call.time)
            put("status", call.status)
            put("blocked", call.blocked)
        })
    }
    context.getSharedPreferences(CALL_PREFS, android.content.Context.MODE_PRIVATE)
        .edit().putString(CALL_HISTORY_KEY, array.toString()).apply()
}

private fun normalizePhoneNumber(raw: String): String = raw.filter { it.isDigit() || it == '+' }

private fun assessPhoneNumber(raw: String, reports: List<CallItem>): Pair<String, List<String>> {
    val number = normalizePhoneNumber(raw)
    val reasons = mutableListOf<String>()
    if (number.isBlank()) return "Enter a phone number" to listOf("Type the number you want to check.")
    if (number.count { it.isDigit() } < 7) {
        reasons += "The number is too short to assess reliably."
        return "INCOMPLETE NUMBER" to reasons
    }
    if (reports.any { normalizePhoneNumber(it.number).takeLast(10) == number.takeLast(10) }) {
        reasons += "This number appears in your device's user-reported list."
        return "USER-REPORTED RISK" to reasons
    }
    if (number.count { it.isDigit() } > 15) reasons += "The number is longer than the usual international numbering limit."
    if (number.startsWith("+")) reasons += "International format detected; this alone does not indicate fraud."
    if (reasons.isEmpty()) reasons += "No local user report matched this number. This is not proof that the caller is safe."
    return "NO LOCAL REPORT MATCH" to reasons
}

@Composable
private fun CallProtectionScreen(onTab: (NavTab) -> Unit, onBack: () -> Unit) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences(CALL_PREFS, android.content.Context.MODE_PRIVATE) }
    var enabled by remember { mutableStateOf(prefs.getBoolean("enabled", true)) }
    val lifecycleOwner = context as? androidx.lifecycle.LifecycleOwner
    var screeningRoleHeld by remember { mutableStateOf(isWa0fKnightCallScreeningApp(context)) }
    DisposableEffect(lifecycleOwner, context) {
        val owner = lifecycleOwner
        if (owner == null) return@DisposableEffect onDispose { }
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                screeningRoleHeld = isWa0fKnightCallScreeningApp(context)
            }
        }
        owner.lifecycle.addObserver(observer)
        onDispose { owner.lifecycle.removeObserver(observer) }
    }
    var blockSpam by remember { mutableStateOf(prefs.getBoolean("block_spam", false)) }
    var blockOnlineScam by remember { mutableStateOf(prefs.getBoolean("block_online_scam", false)) }
    var warnSuspicious by remember { mutableStateOf(prefs.getBoolean("warn_suspicious", true)) }
    var numberInput by remember { mutableStateOf("") }
    var reasonInput by remember { mutableStateOf("") }
    var result by remember { mutableStateOf<Pair<String, List<String>>?>(null) }
    var historyTab by remember { mutableIntStateOf(0) }
    var calls by remember { mutableStateOf(loadReportedCalls(context)) }

    val shownCalls = calls

    TabScaffold(
        selected = NavTab.Home,
        onTab = onTab,
        topBar = { TopBar(title = "Call Protection", onBack = onBack, showDivider = false) }
    ) {
        KCard(modifier = Modifier.fillMaxWidth()) {
            Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                IconBadge(KIcon.Phone, KColors.Red, KColors.RedIconBg, 42.dp, 21.dp, KColors.RedCardBorder)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    KText("Call Protection", 14, KColors.White, FontWeight.SemiBold)
                    Spacer(Modifier.height(2.dp))
                    KText(if (enabled) "Local number checks enabled" else "Protection checks paused", 12,
                        if (enabled) KColors.Green else KColors.Amber)
                }
                KToggle(checked = enabled, onChange = {
                    enabled = it
                    prefs.edit().putBoolean("enabled", it).apply()
                    result = null
                })
            }
        }
        Spacer(Modifier.height(12.dp))

        KCard(modifier = Modifier.fillMaxWidth(), background = KColors.RedCardBg, border = KColors.RedCardBorder, radius = 18.dp) {
            Column(Modifier.padding(14.dp)) {
                KText("Online spam and scam analysis", 14, KColors.White, FontWeight.SemiBold)
                Spacer(Modifier.height(5.dp))
                KText("Online reputation checks run directly from this phone over Wi-Fi or mobile data. No backend server or URL setup is needed. Local reports are checked too; unavailable or weak results are allowed by default.", 12, KColors.GrayLight)
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                        .background(KColors.Surface).padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        KText("Call screening", 13, KColors.White, FontWeight.SemiBold)
                        Spacer(Modifier.height(2.dp))
                        KText(
                            if (screeningRoleHeld) "Enabled in Android" else "Off — enable to screen calls",
                            11,
                            if (screeningRoleHeld) KColors.Green else KColors.GrayLight
                        )
                    }
                    KToggle(checked = screeningRoleHeld, onChange = { turnOn ->
                        if (turnOn) {
                            try {
                                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
                                    val roleManager = context.getSystemService(android.app.role.RoleManager::class.java)
                                    if (roleManager != null && roleManager.isRoleAvailable(android.app.role.RoleManager.ROLE_CALL_SCREENING)) {
                                        (context as? android.app.Activity)?.startActivityForResult(
                                            roleManager.createRequestRoleIntent(android.app.role.RoleManager.ROLE_CALL_SCREENING), 7041
                                        )
                                    } else {
                                        android.widget.Toast.makeText(context, "Call screening is not available on this device.", android.widget.Toast.LENGTH_LONG).show()
                                    }
                                } else {
                                    android.widget.Toast.makeText(context, "Open Android call-screening settings and select Wa0f Knight.", android.widget.Toast.LENGTH_LONG).show()
                                }
                            } catch (_: Exception) {
                                android.widget.Toast.makeText(context, "Could not open call-screening settings.", android.widget.Toast.LENGTH_LONG).show()
                            }
                        } else {
                            android.widget.Toast.makeText(context, "To turn this off, choose another call-screening app in Android settings.", android.widget.Toast.LENGTH_LONG).show()
                            try {
                                context.startActivity(Intent(android.provider.Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                            } catch (_: Exception) {
                                context.startActivity(Intent(android.provider.Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                            }
                        }
                    })
                }
                Spacer(Modifier.height(5.dp))
                KText("Android controls whether this app is the active call-screening app. Turning the switch on opens Android's approval prompt; turning it off opens default-app settings. Only suspicious evidence triggers an alert. Unknown or unavailable results are allowed by default.", 11, KColors.GrayLight)
            }
        }
        Spacer(Modifier.height(16.dp))

        KText("Check a phone number", 14, KColors.White, FontWeight.SemiBold)
        Spacer(Modifier.height(8.dp))
        KCard(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(14.dp)) {
                OutlinedTextField(
                    value = numberInput,
                    onValueChange = { numberInput = it; result = null },
                    modifier = Modifier.fillMaxWidth(),
                    label = { androidx.compose.material3.Text("Phone number") },
                    placeholder = { androidx.compose.material3.Text("e.g. +91 98765 43210") },
                    singleLine = true
                )
                Spacer(Modifier.height(10.dp))
                RedButton(text = "Check number", modifier = Modifier.fillMaxWidth(), onClick = {
                    result = assessPhoneNumber(numberInput, calls)
                })
                result?.let { check ->
                    Spacer(Modifier.height(12.dp))
                    KText(check.first, 16, if (check.first == "USER-REPORTED RISK") KColors.Red else KColors.Amber, FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    check.second.forEach { BulletLine(it) }
                }
                Spacer(Modifier.height(14.dp))
                OutlinedTextField(
                    value = reasonInput,
                    onValueChange = { reasonInput = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { androidx.compose.material3.Text("Why are you reporting it? (optional)") },
                    placeholder = { androidx.compose.material3.Text("e.g. caller asked for OTP or bank PIN") },
                    minLines = 2
                )
                Spacer(Modifier.height(10.dp))
                OutlineButton(text = "Report number as suspicious", modifier = Modifier.fillMaxWidth(), onClick = {
                    val normalized = normalizePhoneNumber(numberInput)
                    if (normalized.count { it.isDigit() } >= 7 && calls.none { normalizePhoneNumber(it.number) == normalized }) {
                        val report = CallItem(
                            number = normalized,
                            reason = reasonInput.trim().ifBlank { "Reported by this device's user; not independently verified." },
                            time = java.text.SimpleDateFormat("dd MMM, HH:mm", java.util.Locale.getDefault()).format(java.util.Date()),
                            status = "User reported",
                            blocked = false
                        )
                        calls = listOf(report) + calls
                        saveReportedCalls(context, calls.take(100))
                        calls = calls.take(100)
                        result = assessPhoneNumber(numberInput, calls)
                        reasonInput = ""
                    } else {
                        result = "NUMBER NOT SAVED" to listOf("Enter a valid-looking number with at least 7 digits, and avoid duplicate reports.")
                    }
                })
            }
        }

        Spacer(Modifier.height(16.dp))
        KText("Fraud warning signs", 14, KColors.White, FontWeight.SemiBold)
        Spacer(Modifier.height(8.dp))
        KCard(modifier = Modifier.fillMaxWidth(), background = KColors.Surface, border = KColors.Border, radius = 18.dp) {
            Column(Modifier.padding(14.dp)) {
                BulletLine("Caller asks for an OTP, UPI PIN, card PIN, or password.")
                BulletLine("Caller pressures you to transfer money or install a remote-access app.")
                BulletLine("Caller claims your bank account, SIM, or government ID will be blocked unless you act immediately.")
                BulletLine("Caller asks you to trust a number or caller ID without verifying it independently.")
                Spacer(Modifier.height(6.dp))
                KText("These are general safety warnings, not automatic analysis of the live call. Hang up and contact the organization using its official number if unsure.", 11, KColors.GrayLight)
            }
        }

        Spacer(Modifier.height(16.dp))
        KText("Protection preferences", 14, KColors.White, FontWeight.SemiBold)
        Spacer(Modifier.height(8.dp))
        KCard(modifier = Modifier.fillMaxWidth()) {
            ToggleRow("Flag user-reported numbers", "Show a warning when a saved report matches", warnSuspicious) {
                warnSuspicious = it; prefs.edit().putBoolean("warn_suspicious", it).apply()
            }
            KDivider()
            ToggleRow("Auto-block reported numbers", "Reject numbers reported on this device", blockSpam) {
                blockSpam = it; prefs.edit().putBoolean("block_spam", it).apply()
            }
            KDivider()
            ToggleRow("Auto-block strong online scam matches", "Opt in to reject calls with strong scam/fraud evidence", blockOnlineScam) {
                blockOnlineScam = it; prefs.edit().putBoolean("block_online_scam", it).apply()
            }
        }

        Spacer(Modifier.height(16.dp))
        KText("Reported numbers on this device", 14, KColors.White, FontWeight.SemiBold)
        Spacer(Modifier.height(8.dp))
        KText("Reports are stored locally on this device", 11, KColors.Gray)
        Spacer(Modifier.height(10.dp))
        KCard(modifier = Modifier.fillMaxWidth()) {
            if (shownCalls.isEmpty()) {
                KText("No reported numbers yet. Check a number above and report it if you have a reason to suspect fraud.", 12, KColors.GrayLight, modifier = Modifier.padding(14.dp))
            } else {
                shownCalls.forEachIndexed { index, item ->
                    if (index > 0) KDivider()
                    Column(Modifier.fillMaxWidth().padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            KText(item.number, 14, KColors.White, FontWeight.SemiBold, modifier = Modifier.weight(1f))
                            StatusBadge("Suspicious")
                        }
                        Spacer(Modifier.height(4.dp))
                        KText(item.reason, 11, KColors.GrayLight)
                        Spacer(Modifier.height(3.dp))
                        KText(item.time, 10, KColors.Gray)
                        Spacer(Modifier.height(8.dp))
                        OutlineButton(text = "Remove report", onClick = {
                            calls = calls.filterNot { it.number == item.number }
                            saveReportedCalls(context, calls)
                            result = null
                        })
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun CallStat(value: String, label: String, color: Color, modifier: Modifier = Modifier) {
    KCard(modifier = modifier) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            KText(value, 22, color, FontWeight.ExtraBold)
            Spacer(modifier = Modifier.height(2.dp))
            KText(label, 10, KColors.Gray)
        }
    }
}

@Composable
private fun ToggleRow(title: String, subtitle: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            KText(title, 13, KColors.White, FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(2.dp))
            KText(subtitle, 11, KColors.Gray)
        }
        Spacer(modifier = Modifier.width(12.dp))
        KToggle(checked = checked, onChange = onChange)
    }
}

@Composable
private fun KToggle(checked: Boolean, onChange: (Boolean) -> Unit) {
    Box(
        modifier = Modifier
            .width(46.dp)
            .height(26.dp)
            .clip(RoundedCornerShape(13.dp))
            .background(if (checked) KColors.Red else Color(0xFF2A2A33))
            .clickable { onChange(!checked) }
            .padding(3.dp),
        contentAlignment = if (checked) Alignment.CenterEnd else Alignment.CenterStart
    ) {
        Box(modifier = Modifier.size(20.dp).clip(CircleShape).background(Color.White))
    }
}



@Composable
private fun CallRow(item: CallItem) {
    val tint = statusColor(item.status)
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.Top
    ) {
        IconBadge(KIcon.Phone, tint, tint.copy(alpha = 0.16f), 40.dp, 19.dp, tint.copy(alpha = 0.55f))
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                KText(item.number, 13, KColors.White, FontWeight.SemiBold, modifier = Modifier.weight(1f))
                KText(item.time, 10, KColors.Gray)
            }
            Spacer(modifier = Modifier.height(2.dp))
            KText(item.reason, 11, KColors.GrayLight)
            Spacer(modifier = Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                StatusBadge(item.status)
                if (item.blocked) {
                    Spacer(modifier = Modifier.width(8.dp))
                    KText("Blocked", 10, KColors.Red, FontWeight.SemiBold)
                }
            }
        }
    }
}
