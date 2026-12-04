package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.findShopItemById
import com.example.ui.theme.CoralPulse
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.StarGold
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

const val VIP_ENTRANCE_DURATION_MS = 5000

@Composable
fun VipRideEntranceOverlay(
    rideId: String,
    rideName: String,
    senderName: String,
    senderAvatarUrl: String,
    senderFrameId: String = "",
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val rideItem = remember(rideId) { findShopItemById(rideId) }
    val iconKey = rideItem?.iconKey ?: when {
        rideId.contains("car") -> "car"
        rideId.contains("motorcycle") -> "motorcycle"
        rideId.contains("cycle") -> "cycle"
        else -> "lion"
    }
    val resolvedRideName = rideName.ifBlank { rideItem?.name ?: "Royal Lion (Sher)" }

    val progress = remember(rideId, senderName) { Animatable(0f) }
    LaunchedEffect(rideId, senderName) {
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = VIP_ENTRANCE_DURATION_MS, easing = LinearEasing)
        )
    }

    val infiniteTransition = rememberInfiniteTransition(label = "vip_ride_fx")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )
    val wheelAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 550, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wheel"
    )
    val rayAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 8000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rays"
    )

    val primaryColor = when (iconKey) {
        "lion" -> StarGold
        "car" -> CyanGlow
        "motorcycle" -> CoralPulse
        "cycle" -> EmeraldLive
        else -> StarGold
    }
    val secondaryColor = when (iconKey) {
        "lion" -> Color(0xFFFF6D00)
        "car" -> ElectricViolet
        "motorcycle" -> StarGold
        "cycle" -> StarGold
        else -> ElectricViolet
    }

    val remainingSeconds = ((1f - progress.value) * 5f).coerceIn(0f, 5f)
    val remainingSecInt = kotlin.math.ceil(remainingSeconds.toDouble()).toInt().coerceIn(1, 5)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        primaryColor.copy(alpha = 0.28f),
                        Color(0xEC0E071B),
                        Color(0xF507030E)
                    )
                )
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {}
            )
            .testTag("vip_entrance_banner_card")
    ) {
        // Full-stage 5-second animated ride Canvas (Sher roar, Supercar drift, Superbike wheelie, Golden Cycle)
        Canvas(modifier = Modifier.fillMaxSize()) {
            val t = progress.value
            val cx = size.width / 2f
            val cy = size.height * 0.44f

            // Rotating spotlight rays behind the ride
            drawSpotlightRays(cx, cy, rayAngle, primaryColor, secondaryColor, pulse)

            when (iconKey) {
                "lion" -> drawSherRoarAnimation(cx, cy, t, pulse, wheelAngle)
                "car" -> drawSupercarAnimation(cx, cy, t, pulse, wheelAngle)
                "motorcycle" -> drawMotorcycleAnimation(cx, cy, t, pulse, wheelAngle)
                "cycle" -> drawCycleAnimation(cx, cy, t, pulse, wheelAngle)
                else -> drawSherRoarAnimation(cx, cy, t, pulse, wheelAngle)
            }
        }

        // Top Bar: Countdown badge + Skip button
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp)
                .align(Alignment.TopCenter)
        ) {
            Surface(
                color = primaryColor.copy(alpha = 0.22f),
                shape = RoundedCornerShape(50),
                modifier = Modifier.border(1.dp, primaryColor, RoundedCornerShape(50))
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = null,
                        tint = StarGold,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${iconKey.uppercase()} ENTRY • ${remainingSecInt}s",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            Surface(
                color = Color(0xAA1F1633),
                shape = CircleShape,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .border(1.dp, Color.White.copy(alpha = 0.4f), CircleShape)
                    .clip(CircleShape)
                    .clickable(onClick = onDismiss)
                    .testTag("vip_entrance_skip_button")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Skip entrance animation",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Skip",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Bottom Hero Plaque: Rider Frame + Name + Ride Title + 5s Progress Bar
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 48.dp)
        ) {
            Surface(
                color = Color(0xE61B102E),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(2.dp, Brush.horizontalGradient(listOf(primaryColor, secondaryColor, primaryColor)), RoundedCornerShape(24.dp))
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        UserAvatar(
                            avatarUrl = senderAvatarUrl,
                            displayName = senderName,
                            size = 56.dp,
                            online = true,
                            frameId = senderFrameId
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = when (iconKey) {
                                    "lion" -> "ROYAL SHER GRAND ENTRY"
                                    "car" -> "LUXURY SUPERCAR ARRIVAL"
                                    "motorcycle" -> "TURBO SUPERBIKE ENTRY"
                                    "cycle" -> "STARLIGHT CYCLE ENTRY"
                                    else -> "VIP GRAND ENTRANCE"
                                },
                                fontSize = 11.sp,
                                color = primaryColor,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = "$senderName entered the room!",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Riding: $resolvedRideName",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFE7D9FF),
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // 5-second animated progress rail
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Color.White.copy(alpha = 0.14f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(fraction = progress.value.coerceIn(0.02f, 1f))
                                .height(6.dp)
                                .clip(RoundedCornerShape(50))
                                .background(Brush.horizontalGradient(listOf(primaryColor, secondaryColor)))
                        )
                    }
                }
            }

            Text(
                text = "Tap Skip to enter chat immediately",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.65f),
                textAlign = TextAlign.Center
            )
        }
    }
}

private fun DrawScope.drawSpotlightRays(
    cx: Float,
    cy: Float,
    angle: Float,
    primary: Color,
    secondary: Color,
    pulse: Float
) {
    rotate(degrees = angle, pivot = Offset(cx, cy)) {
        val rayCount = 12
        val maxR = size.maxDimension * 0.72f
        for (i in 0 until rayCount) {
            val theta = (i * 360f / rayCount) * (PI / 180.0)
            val widthRad = 0.11
            val path = Path().apply {
                moveTo(cx, cy)
                lineTo(cx + (maxR * cos(theta - widthRad)).toFloat(), cy + (maxR * sin(theta - widthRad)).toFloat())
                lineTo(cx + (maxR * cos(theta + widthRad)).toFloat(), cy + (maxR * sin(theta + widthRad)).toFloat())
                close()
            }
            drawPath(
                path = path,
                color = (if (i % 2 == 0) primary else secondary).copy(alpha = 0.08f + pulse * 0.05f)
            )
        }
    }

    // Orbiting stardust sparkles
    for (i in 0 until 18) {
        val orbitAngle = ((angle * 1.4f) + i * 20f) * (PI / 180.0)
        val radius = size.minDimension * (0.28f + (i % 3) * 0.09f)
        val sx = cx + (radius * cos(orbitAngle)).toFloat()
        val sy = cy + (radius * sin(orbitAngle) * 0.68f).toFloat()
        drawCircle(
            color = if (i % 2 == 0) StarGold.copy(alpha = 0.8f) else Color.White.copy(alpha = 0.7f),
            radius = if (i % 3 == 0) 5f else 3f,
            center = Offset(sx, sy)
        )
    }
}

private fun DrawScope.drawSherRoarAnimation(
    cx: Float,
    cy: Float,
    t: Float,
    pulse: Float,
    sparkAngle: Float
) {
    // Entry scale-in -> roar pounce -> steady majesty -> gentle exit
    val introScale = when {
        t < 0.16f -> 0.25f + (t / 0.16f) * 0.90f
        t < 0.26f -> 1.15f - ((t - 0.16f) / 0.10f) * 0.15f
        t > 0.90f -> 1f - ((t - 0.90f) / 0.10f) * 0.2f
        else -> 1f + pulse * 0.07f
    }

    // Expanding Sonic Roar Shockwaves
    for (wave in 0..2) {
        val phase = ((t * 4.2f) + wave * 0.33f) % 1f
        val waveRadius = size.minDimension * (0.14f + phase * 0.36f)
        drawCircle(
            color = StarGold.copy(alpha = (1f - phase) * 0.55f),
            radius = waveRadius,
            center = Offset(cx, cy),
            style = Stroke(width = (1f - phase) * 8f + 2f)
        )
    }

    scale(scale = introScale, pivot = Offset(cx, cy)) {
        val r = size.minDimension * 0.20f

        // Royal fiery mane spikes (16 triangular mane flames around head)
        rotate(degrees = sin(sparkAngle * PI / 180.0).toFloat() * 4f, pivot = Offset(cx, cy)) {
            val spikes = 16
            for (i in 0 until spikes) {
                val a0 = (i * 360f / spikes) * (PI / 180.0)
                val aMid = ((i + 0.5f) * 360f / spikes) * (PI / 180.0)
                val a1 = ((i + 1f) * 360f / spikes) * (PI / 180.0)
                val outerR = r * (1.42f + (if (i % 2 == 0) 0.16f else 0.04f) + pulse * 0.06f)
                val innerR = r * 0.94f
                val spikePath = Path().apply {
                    moveTo(cx + (innerR * cos(a0)).toFloat(), cy + (innerR * sin(a0)).toFloat())
                    lineTo(cx + (outerR * cos(aMid)).toFloat(), cy + (outerR * sin(aMid)).toFloat())
                    lineTo(cx + (innerR * cos(a1)).toFloat(), cy + (innerR * sin(a1)).toFloat())
                    close()
                }
                drawPath(
                    path = spikePath,
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFFF8F00), Color(0xFFB71C1C), Color(0xFFFFD54F)),
                        center = Offset(cx, cy),
                        radius = outerR
                    )
                )
            }
        }

        // Golden Royal Crown atop Sher's head
        val crownBaseY = cy - r * 0.96f
        val crownPath = Path().apply {
            moveTo(cx - r * 0.50f, crownBaseY)
            lineTo(cx - r * 0.58f, crownBaseY - r * 0.52f)
            lineTo(cx - r * 0.25f, crownBaseY - r * 0.22f)
            lineTo(cx, crownBaseY - r * 0.66f)
            lineTo(cx + r * 0.25f, crownBaseY - r * 0.22f)
            lineTo(cx + r * 0.58f, crownBaseY - r * 0.52f)
            lineTo(cx + r * 0.50f, crownBaseY)
            close()
        }
        drawPath(
            path = crownPath,
            brush = Brush.verticalGradient(listOf(Color(0xFFFFF176), StarGold, Color(0xFFFF8F00)))
        )
        drawPath(path = crownPath, color = Color.White, style = Stroke(width = 3f))

        // Lion face base
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFFE082), Color(0xFFFFB300), Color(0xFFE65100)),
                center = Offset(cx, cy),
                radius = r
            ),
            radius = r,
            center = Offset(cx, cy)
        )
        drawCircle(
            color = Color(0xFFFFF8E1),
            radius = r,
            center = Offset(cx, cy),
            style = Stroke(width = 4f)
        )

        // Fierce golden eyes
        val eyeY = cy - r * 0.16f
        val eyeOffset = r * 0.34f
        listOf(-1f, 1f).forEach { dir ->
            drawCircle(color = Color(0xFF1A0900), radius = r * 0.14f, center = Offset(cx + dir * eyeOffset, eyeY))
            drawCircle(color = StarGold, radius = r * 0.08f, center = Offset(cx + dir * eyeOffset, eyeY))
            drawCircle(color = Color.White, radius = r * 0.035f, center = Offset(cx + dir * eyeOffset - 4f, eyeY - 4f))
        }

        // Nose & Roaring Mouth with white fangs
        val nosePath = Path().apply {
            moveTo(cx - r * 0.14f, cy + r * 0.08f)
            lineTo(cx + r * 0.14f, cy + r * 0.08f)
            lineTo(cx, cy + r * 0.24f)
            close()
        }
        drawPath(nosePath, color = Color(0xFF5D1E00))

        val roarOpen = 0.24f + pulse * 0.10f
        drawOval(
            color = Color(0xFF3E0808),
            topLeft = Offset(cx - r * 0.28f, cy + r * 0.28f),
            size = Size(r * 0.56f, r * roarOpen)
        )
        // Left & Right White Fangs
        listOf(-1f, 1f).forEach { dir ->
            val fang = Path().apply {
                moveTo(cx + dir * r * 0.18f, cy + r * 0.28f)
                lineTo(cx + dir * r * 0.08f, cy + r * 0.28f)
                lineTo(cx + dir * r * 0.13f, cy + r * (0.28f + roarOpen * 0.65f))
                close()
            }
            drawPath(fang, color = Color.White)
        }

        // Whiskers
        listOf(-1f, 1f).forEach { dir ->
            for (w in -1..1) {
                drawLine(
                    color = Color(0xFFFFF8E1).copy(alpha = 0.85f),
                    start = Offset(cx + dir * r * 0.32f, cy + r * 0.22f + w * 10f),
                    end = Offset(cx + dir * r * 0.84f, cy + r * 0.18f + w * 18f),
                    strokeWidth = 3f,
                    cap = StrokeCap.Round
                )
            }
        }
    }
}

private fun DrawScope.drawSupercarAnimation(
    cx: Float,
    cy: Float,
    t: Float,
    pulse: Float,
    wheelAngle: Float
) {
    // Drift in from left -> showcase center -> turbo sprint out right
    val xOffset = when {
        t < 0.22f -> -size.width * 0.85f * (1f - t / 0.22f)
        t > 0.84f -> size.width * 0.95f * ((t - 0.84f) / 0.16f)
        else -> sin(t * 20f) * 8f
    }

    // Neon highway speed streaks
    for (i in 0..7) {
        val streakY = cy - 90f + i * 28f
        val shift = ((wheelAngle * 3f + i * 95f) % size.width)
        drawLine(
            color = (if (i % 2 == 0) CyanGlow else ElectricViolet).copy(alpha = 0.5f),
            start = Offset(size.width - shift, streakY),
            end = Offset(size.width - shift - 140f, streakY),
            strokeWidth = 4f,
            cap = StrokeCap.Round
        )
    }

    translate(left = xOffset, top = 0f) {
        val carW = size.minDimension * 0.62f
        val carH = carW * 0.32f
        val left = cx - carW / 2f
        val bottom = cy + carH * 0.5f

        // Neon underglow shadow
        drawOval(
            brush = Brush.horizontalGradient(listOf(Color.Transparent, CyanGlow.copy(alpha = 0.65f + pulse * 0.2f), Color.Transparent)),
            topLeft = Offset(left - 24f, bottom - 6f),
            size = Size(carW + 48f, 34f)
        )

        // Headlight beams forward (right)
        val beam = Path().apply {
            moveTo(left + carW * 0.96f, bottom - carH * 0.38f)
            lineTo(left + carW * 1.48f, bottom - carH * 0.72f)
            lineTo(left + carW * 1.48f, bottom + 14f)
            close()
        }
        drawPath(
            path = beam,
            brush = Brush.horizontalGradient(listOf(Color(0xCCFFF59D), Color.Transparent))
        )

        // Sleek Supercar Silhouette
        val body = Path().apply {
            moveTo(left + 10f, bottom - 18f)
            lineTo(left + 16f, bottom - carH * 0.62f)
            lineTo(left + carW * 0.24f, bottom - carH * 0.66f)
            lineTo(left + carW * 0.42f, bottom - carH * 1.15f)
            lineTo(left + carW * 0.68f, bottom - carH * 1.12f)
            lineTo(left + carW * 0.84f, bottom - carH * 0.56f)
            lineTo(left + carW - 8f, bottom - carH * 0.40f)
            lineTo(left + carW, bottom - 14f)
            close()
        }
        drawPath(
            path = body,
            brush = Brush.linearGradient(listOf(Color(0xFF1565C0), CyanGlow, ElectricViolet))
        )
        drawPath(path = body, color = Color.White.copy(alpha = 0.85f), style = Stroke(width = 4f, join = StrokeJoin.Round))

        // Windshield
        val glass = Path().apply {
            moveTo(left + carW * 0.30f, bottom - carH * 0.66f)
            lineTo(left + carW * 0.44f, bottom - carH * 1.02f)
            lineTo(left + carW * 0.66f, bottom - carH * 1.00f)
            lineTo(left + carW * 0.78f, bottom - carH * 0.62f)
            close()
        }
        drawPath(path = glass, color = Color(0xCC0D1B2A))

        // Two spinning alloy wheels
        val wheelR = carH * 0.38f
        listOf(left + carW * 0.23f, left + carW * 0.77f).forEach { wx ->
            drawSpinningWheel(center = Offset(wx, bottom - 8f), radius = wheelR, angle = wheelAngle, rimColor = StarGold)
        }
    }
}

private fun DrawScope.drawMotorcycleAnimation(
    cx: Float,
    cy: Float,
    t: Float,
    pulse: Float,
    wheelAngle: Float
) {
    val xOffset = when {
        t < 0.20f -> -size.width * 0.80f * (1f - t / 0.20f)
        t > 0.86f -> size.width * 0.90f * ((t - 0.86f) / 0.14f)
        else -> 0f
    }
    val wheelieTilt = if (t in 0.24f..0.78f) -11f - pulse * 5f else -3f

    translate(left = xOffset, top = 0f) {
        rotate(degrees = wheelieTilt, pivot = Offset(cx - 50f, cy + 40f)) {
            val w = size.minDimension * 0.50f
            val left = cx - w / 2f
            val baseY = cy + 44f
            val wheelR = w * 0.17f

            // Exhaust flame burst
            val flame = Path().apply {
                moveTo(left - 6f, baseY - 18f)
                lineTo(left - 68f - pulse * 26f, baseY - 26f)
                lineTo(left - 50f - pulse * 14f, baseY - 12f)
                lineTo(left - 72f - pulse * 20f, baseY)
                close()
            }
            drawPath(
                path = flame,
                brush = Brush.horizontalGradient(listOf(CoralPulse, StarGold, Color.Transparent))
            )

            // Wheels
            val backCenter = Offset(left + w * 0.20f, baseY)
            val frontCenter = Offset(left + w * 0.82f, baseY)
            drawSpinningWheel(backCenter, wheelR, wheelAngle, CoralPulse)
            drawSpinningWheel(frontCenter, wheelR, wheelAngle, CoralPulse)

            // Superbike Frame
            val bikeFrame = Path().apply {
                moveTo(backCenter.x, backCenter.y)
                lineTo(left + w * 0.42f, baseY - w * 0.28f)
                lineTo(left + w * 0.68f, baseY - w * 0.34f)
                lineTo(frontCenter.x, frontCenter.y)
            }
            drawPath(
                path = bikeFrame,
                brush = Brush.horizontalGradient(listOf(CoralPulse, StarGold)),
                style = Stroke(width = 14f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )

            // Aero Fairing
            drawRoundRect(
                brush = Brush.linearGradient(listOf(Color(0xFFFF1744), StarGold)),
                topLeft = Offset(left + w * 0.36f, baseY - w * 0.38f),
                size = Size(w * 0.40f, w * 0.16f),
                cornerRadius = CornerRadius(24f, 24f)
            )
        }
    }
}

private fun DrawScope.drawCycleAnimation(
    cx: Float,
    cy: Float,
    t: Float,
    pulse: Float,
    wheelAngle: Float
) {
    val xOffset = when {
        t < 0.22f -> -size.width * 0.78f * (1f - t / 0.22f)
        t > 0.86f -> size.width * 0.85f * ((t - 0.86f) / 0.14f)
        else -> 0f
    }

    // Sparkling stardust trail behind cycle
    for (i in 0..10) {
        val sx = cx - 40f - i * 26f + xOffset
        val sy = cy + 48f + sin(i + t * 14f) * 14f
        drawCircle(
            color = (if (i % 2 == 0) StarGold else EmeraldLive).copy(alpha = (1f - i / 11f) * 0.85f),
            radius = 7f - i * 0.4f,
            center = Offset(sx, sy)
        )
    }

    translate(left = xOffset, top = sin(t * 16f) * 5f) {
        val w = size.minDimension * 0.46f
        val left = cx - w / 2f
        val baseY = cy + 42f
        val wheelR = w * 0.19f
        val backWheel = Offset(left + w * 0.20f, baseY)
        val frontWheel = Offset(left + w * 0.82f, baseY)

        drawSpinningWheel(backWheel, wheelR, wheelAngle, StarGold)
        drawSpinningWheel(frontWheel, wheelR, wheelAngle, StarGold)

        val pedalHub = Offset(left + w * 0.46f, baseY)
        val seatPost = Offset(left + w * 0.36f, baseY - w * 0.26f)
        val handleTop = Offset(left + w * 0.70f, baseY - w * 0.30f)

        // Golden diamond frame
        val framePath = Path().apply {
            moveTo(backWheel.x, backWheel.y)
            lineTo(seatPost.x, seatPost.y)
            lineTo(handleTop.x, handleTop.y)
            lineTo(pedalHub.x, pedalHub.y)
            close()
            moveTo(seatPost.x, seatPost.y)
            lineTo(pedalHub.x, pedalHub.y)
            moveTo(frontWheel.x, frontWheel.y)
            lineTo(handleTop.x, handleTop.y)
        }
        drawPath(
            path = framePath,
            brush = Brush.linearGradient(listOf(StarGold, EmeraldLive, CyanGlow)),
            style = Stroke(width = 9f + pulse * 1.5f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        // Seat & Handlebars
        drawLine(
            color = StarGold,
            start = Offset(seatPost.x - 16f, seatPost.y - 6f),
            end = Offset(seatPost.x + 14f, seatPost.y - 6f),
            strokeWidth = 10f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = CyanGlow,
            start = Offset(handleTop.x - 6f, handleTop.y - 6f),
            end = Offset(handleTop.x + 18f, handleTop.y - 10f),
            strokeWidth = 9f,
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawSpinningWheel(
    center: Offset,
    radius: Float,
    angle: Float,
    rimColor: Color
) {
    drawCircle(color = Color(0xFF14121E), radius = radius, center = center)
    drawCircle(color = rimColor, radius = radius, center = center, style = Stroke(width = 7f))
    drawCircle(color = Color.White.copy(alpha = 0.65f), radius = radius * 0.68f, center = center, style = Stroke(width = 2.5f))
    rotate(degrees = angle, pivot = center) {
        for (s in 0 until 6) {
            val rad = (s * 60f) * (PI / 180.0)
            drawLine(
                color = rimColor.copy(alpha = 0.85f),
                start = center,
                end = Offset(center.x + (radius * 0.72f * cos(rad)).toFloat(), center.y + (radius * 0.72f * sin(rad)).toFloat()),
                strokeWidth = 3f,
                cap = StrokeCap.Round
            )
        }
    }
    drawCircle(color = Color.White, radius = radius * 0.16f, center = center)
}
