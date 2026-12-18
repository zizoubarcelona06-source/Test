package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.AmberBright
import com.example.ui.theme.AmberSecondary
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.NavyPrimaryDark
import com.example.ui.theme.OrangeDeep
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.VeltronGold
import com.example.ui.theme.VeltronGoldBright
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Custom geometric VELTRON MANAGER emblem combining a metallic architectural V,
 * corporate skyline towers, a precision engineering gear, and an orbital gold/orange ring.
 */
@Composable
fun BtpBrandEmblem(
    size: Dp = 52.dp,
    onDarkBackground: Boolean = true,
    showBadgeFrame: Boolean = true,
    modifier: Modifier = Modifier
) {
    val content: @Composable () -> Unit = {
        Canvas(modifier = Modifier.padding(if (showBadgeFrame) size * 0.10f else 0.dp)) {
            val w = this.size.width
            val h = this.size.height

            val towerColor = if (onDarkBackground) Color(0xFFE2E8F0) else NavyPrimary
            val towerSlitColor = if (onDarkBackground) NavyPrimaryDark else Color.White
            val gearColor = if (onDarkBackground) Color(0xFF94A3B8) else NavyPrimary.copy(alpha = 0.72f)

            // 1. Precision Technology Gear behind the right wing of the V
            val gearCenter = Offset(w * 0.62f, h * 0.39f)
            val outerR = w * 0.25f
            val innerR = w * 0.185f
            val toothCount = 10
            val gearPath = Path()
            for (i in 0 until toothCount) {
                val baseAngle = (i * 2.0 * PI / toothCount)
                val step = (2.0 * PI / toothCount) / 4.0
                val a0 = baseAngle
                val a1 = baseAngle + step
                val a2 = baseAngle + step * 2.0
                val a3 = baseAngle + step * 3.0
                val p0 = Offset(
                    gearCenter.x + (innerR * cos(a0)).toFloat(),
                    gearCenter.y + (innerR * sin(a0)).toFloat()
                )
                val p1 = Offset(
                    gearCenter.x + (outerR * cos(a1)).toFloat(),
                    gearCenter.y + (outerR * sin(a1)).toFloat()
                )
                val p2 = Offset(
                    gearCenter.x + (outerR * cos(a2)).toFloat(),
                    gearCenter.y + (outerR * sin(a2)).toFloat()
                )
                val p3 = Offset(
                    gearCenter.x + (innerR * cos(a3)).toFloat(),
                    gearCenter.y + (innerR * sin(a3)).toFloat()
                )
                if (i == 0) gearPath.moveTo(p0.x, p0.y) else gearPath.lineTo(p0.x, p0.y)
                gearPath.lineTo(p1.x, p1.y)
                gearPath.lineTo(p2.x, p2.y)
                gearPath.lineTo(p3.x, p3.y)
            }
            gearPath.close()
            drawPath(gearPath, color = gearColor.copy(alpha = 0.85f))
            drawCircle(
                color = if (onDarkBackground) NavyPrimaryDark else Color.White,
                radius = w * 0.105f,
                center = gearCenter
            )

            // 2. Stepped Architectural Skyscrapers rising inside the V
            val leftBuilding = Path().apply {
                moveTo(w * 0.30f, h * 0.50f)
                lineTo(w * 0.30f, h * 0.21f)
                lineTo(w * 0.40f, h * 0.16f)
                lineTo(w * 0.40f, h * 0.52f)
                close()
            }
            drawPath(leftBuilding, color = towerColor)
            for (row in 0..2) {
                drawRect(
                    color = towerSlitColor,
                    topLeft = Offset(w * 0.325f, h * (0.24f + row * 0.065f)),
                    size = Size(w * 0.05f, h * 0.032f)
                )
            }

            val centerTower = Path().apply {
                moveTo(w * 0.42f, h * 0.56f)
                lineTo(w * 0.42f, h * 0.11f)
                lineTo(w * 0.53f, h * 0.15f)
                lineTo(w * 0.53f, h * 0.55f)
                close()
            }
            drawPath(centerTower, color = if (onDarkBackground) Color.White else NavyPrimaryDark)
            drawRect(
                color = towerSlitColor,
                topLeft = Offset(w * 0.455f, h * 0.17f),
                size = Size(w * 0.024f, h * 0.24f)
            )
            drawRect(
                color = towerSlitColor,
                topLeft = Offset(w * 0.49f, h * 0.19f),
                size = Size(w * 0.022f, h * 0.22f)
            )

            // 3. Orbital gold/orange precision arc sweeping around the emblem
            drawArc(
                brush = Brush.horizontalGradient(listOf(VeltronGoldBright, AmberSecondary, OrangeDeep)),
                startAngle = 158f,
                sweepAngle = 212f,
                useCenter = false,
                topLeft = Offset(w * 0.08f, h * 0.27f),
                size = Size(w * 0.84f, h * 0.40f),
                style = Stroke(width = w * 0.036f, cap = StrokeCap.Round)
            )

            // 4. Bold Geometric V (Left silver/white arm + Right orange/gold arm)
            val leftWing = Path().apply {
                moveTo(w * 0.14f, h * 0.30f)
                lineTo(w * 0.34f, h * 0.30f)
                lineTo(w * 0.51f, h * 0.78f)
                lineTo(w * 0.42f, h * 0.86f)
                close()
            }
            drawPath(
                leftWing,
                brush = Brush.verticalGradient(
                    colors = if (onDarkBackground) {
                        listOf(Color.White, Color(0xFFCBD5E1))
                    } else {
                        listOf(NavyPrimary, NavyPrimaryDark)
                    }
                )
            )

            val rightWing = Path().apply {
                moveTo(w * 0.42f, h * 0.86f)
                lineTo(w * 0.66f, h * 0.32f)
                lineTo(w * 0.84f, h * 0.32f)
                lineTo(w * 0.50f, h * 0.89f)
                close()
            }
            drawPath(
                rightWing,
                brush = Brush.linearGradient(
                    colors = listOf(VeltronGoldBright, AmberSecondary, OrangeDeep),
                    start = Offset(w * 0.66f, h * 0.32f),
                    end = Offset(w * 0.48f, h * 0.88f)
                )
            )
        }
    }

    if (showBadgeFrame) {
        Surface(
            modifier = modifier.size(size),
            shape = RoundedCornerShape(size * 0.24f),
            color = if (onDarkBackground) NavyPrimaryDark else Color.White,
            border = BorderStroke(1.25.dp, VeltronGold.copy(alpha = 0.82f)),
            shadowElevation = 4.dp
        ) {
            content()
        }
    } else {
        Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
            content()
        }
    }
}

/**
 * Centered vertical corporate brand lockup matching the VELTRON MANAGER identity.
 */
@Composable
fun BtpVerticalBrandLockup(
    subtitle: String? = "One Platform • Multi-Business",
    onDarkBackground: Boolean = true,
    emblemSize: Dp = 92.dp,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        BtpBrandEmblem(
            size = emblemSize,
            onDarkBackground = onDarkBackground,
            showBadgeFrame = false
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "VELTRON",
            style = MaterialTheme.typography.displaySmall.copy(
                fontSize = 32.sp,
                lineHeight = 34.sp,
                letterSpacing = 2.2.sp
            ),
            fontWeight = FontWeight.ExtraBold,
            color = if (onDarkBackground) Color.White else NavyPrimary
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth(0.74f)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(2.dp)
                    .clip(RoundedCornerShape(50))
                    .background(VeltronGold)
            )
            Text(
                text = "MANAGER",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 18.sp,
                    lineHeight = 22.sp,
                    letterSpacing = 2.6.sp
                ),
                fontWeight = FontWeight.ExtraBold,
                color = VeltronGoldBright,
                modifier = Modifier.padding(horizontal = 10.dp)
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(2.dp)
                    .clip(RoundedCornerShape(50))
                    .background(VeltronGold)
            )
        }
        if (!subtitle.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = if (onDarkBackground) Color.White.copy(alpha = 0.92f) else NavyPrimary.copy(alpha = 0.85f),
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Horizontal brand lockup displaying VELTRON MANAGER emblem and wordmark.
 */
@Composable
fun BtpBrandHeaderLockup(
    subtitle: String? = "One Platform • Multi-Business",
    onDarkBackground: Boolean = false,
    useRasterLogo: Boolean = false,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (useRasterLogo) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = NavyPrimaryDark,
                border = BorderStroke(1.5.dp, VeltronGold.copy(alpha = 0.85f)),
                shadowElevation = 6.dp,
                modifier = Modifier.size(56.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.app_icon_veltron_1797598804335),
                    contentDescription = "VELTRON MANAGER",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.clip(RoundedCornerShape(16.dp))
                )
            }
        } else {
            BtpBrandEmblem(size = 44.dp, onDarkBackground = onDarkBackground)
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(verticalArrangement = Arrangement.Center) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "VELTRON",
                    style = MaterialTheme.typography.titleLarge.copy(letterSpacing = 1.0.sp),
                    fontWeight = FontWeight.ExtraBold,
                    color = if (onDarkBackground) Color.White else NavyPrimary
                )
                Spacer(modifier = Modifier.width(6.dp))
                Surface(
                    color = AmberSecondary,
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = "MANAGER",
                        style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 0.9.sp),
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
            }
            if (!subtitle.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (onDarkBackground) Color.White.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Unified corporate icon tile for all 16 VELTRON modules, KPIs, and cards.
 */
@Composable
fun BtpUnifiedModuleIcon(
    icon: ImageVector,
    isAccentOrange: Boolean = false,
    isAlert: Boolean = false,
    size: Dp = 44.dp,
    accentColor: Color? = null,
    modifier: Modifier = Modifier
) {
    val resolvedAccent = when {
        isAlert -> StatusDanger
        accentColor != null -> accentColor
        isAccentOrange -> AmberSecondary
        else -> NavyPrimary
    }
    val surfaceBg = resolvedAccent.copy(alpha = if (isAlert) 0.14f else 0.12f)
    val borderColor = resolvedAccent.copy(alpha = if (isAlert) 0.35f else 0.24f)

    Surface(
        modifier = modifier.size(size),
        shape = RoundedCornerShape(size * 0.28f),
        color = surfaceBg,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = resolvedAccent,
                modifier = Modifier.size(size * 0.56f)
            )
        }
    }
}
