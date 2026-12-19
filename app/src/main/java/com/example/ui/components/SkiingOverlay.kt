package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppStrings
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class SkierDef(
    val laneY: Float,         // normalized start Y (0.14..0.82)
    val phaseOffset: Float,   // initial cycle offset (0..1)
    val speed: Float,         // cycles per second (0.09..0.19)
    val scale: Float,         // tiny charm scale (0.68..1.25)
    val slopeDrop: Float,     // diagonal descent ratio (0.14..0.28)
    val wiggleAmp: Float,     // slalom carving wiggle (0..22 px)
    val wiggleFreq: Float,    // slalom frequency
    val coatColor: Color,
    val beanieColor: Color,
    val scarfColor: Color,
    val skiColor: Color,
    val goingRight: Boolean,  // true = top-left -> bottom-right, false = mirrored
    val hasJump: Boolean
)

private data class SnowFlake(
    val xRatio: Float,
    val yOffset: Float,
    val speed: Float,
    val radius: Float,
    val drift: Float
)

private data class TinyPine(
    val xRatio: Float,
    val yRatio: Float,
    val scale: Float,
    val shade: Color
)

/**
 * Cozy dim overlay that displays a cheerful crowd of tiny cute animated skiers
 * gliding diagonally across soft snowy hills during active focus sessions.
 * Tapping anywhere gently fades the overlay away.
 */
@Composable
fun SkiingStudyOverlay(
    visible: Boolean,
    formattedTime: String,
    subject: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalAppStrings.current
    val isTr = s.language == AppLanguage.TR

    val skiers = remember {
        val coats = listOf(
            Color(0xFFE96A5E), // cozy coral
            Color(0xFF4CA8A1), // arctic teal
            Color(0xFFF2B84B), // sunny mustard
            Color(0xFF6B8FD4), // denim sky
            Color(0xFFA87FC7), // soft lavender
            Color(0xFFE07A9F), // berry rose
            Color(0xFF72B07D), // pine sage
            Color(0xFFED8E54)  // warm tangerine
        )
        val beanies = listOf(
            Color(0xFFFDF7EC),
            Color(0xFF2F4054),
            Color(0xFFD9534F),
            Color(0xFF3E7B76),
            Color(0xFFF5C96B),
            Color(0xFF8A5FA8)
        )
        val scarves = listOf(
            Color(0xFFFFD166),
            Color(0xFFFFFFFF),
            Color(0xFFFF9AA2),
            Color(0xFF9BF6FF),
            Color(0xFFCDB4DB)
        )
        val rng = Random(2026)
        List(16) { idx ->
            val goingRight = idx % 3 != 1
            SkierDef(
                laneY = 0.14f + (idx / 15f) * 0.68f + (rng.nextFloat() - 0.5f) * 0.04f,
                phaseOffset = rng.nextFloat(),
                speed = 0.085f + rng.nextFloat() * 0.095f,
                scale = 0.70f + (idx / 15f) * 0.52f, // subtle depth perspective (bigger closer to bottom!)
                slopeDrop = 0.13f + rng.nextFloat() * 0.12f,
                wiggleAmp = if (idx % 2 == 0) 10f + rng.nextFloat() * 14f else 4f + rng.nextFloat() * 6f,
                wiggleFreq = 2.0f + rng.nextFloat() * 2.5f,
                coatColor = coats[idx % coats.size],
                beanieColor = beanies[(idx * 3) % beanies.size],
                scarfColor = scarves[(idx * 2 + 1) % scarves.size],
                skiColor = Color(0xFF2E3845),
                goingRight = goingRight,
                hasJump = idx == 4 || idx == 11
            )
        }.sortedBy { it.scale } // draw distant tiny skiers behind closer ones
    }

    val flakes = remember {
        val rng = Random(77)
        List(38) {
            SnowFlake(
                xRatio = rng.nextFloat(),
                yOffset = rng.nextFloat(),
                speed = 0.03f + rng.nextFloat() * 0.055f,
                radius = 1.6f + rng.nextFloat() * 2.8f,
                drift = 0.5f + rng.nextFloat() * 1.4f
            )
        }
    }

    val pines = remember {
        listOf(
            TinyPine(0.08f, 0.25f, 0.72f, Color(0xFF2A4A4F)),
            TinyPine(0.14f, 0.29f, 0.55f, Color(0xFF355C61)),
            TinyPine(0.89f, 0.22f, 0.68f, Color(0xFF27454A)),
            TinyPine(0.94f, 0.26f, 0.52f, Color(0xFF33575C)),
            TinyPine(0.06f, 0.62f, 0.90f, Color(0xFF213C40)),
            TinyPine(0.92f, 0.69f, 0.95f, Color(0xFF1F383C))
        )
    }

    var timeSec by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(visible) {
        if (!visible) return@LaunchedEffect
        var startNanos = 0L
        while (true) {
            withFrameNanos { nanos ->
                if (startNanos == 0L) startNanos = nanos
                timeSec = (nanos - startNanos) / 1_000_000_000f
            }
        }
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = tween(450)),
        exit = fadeOut(animationSpec = tween(360)),
        modifier = modifier.fillMaxSize()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF102136).copy(alpha = 0.58f),
                            Color(0xFF1D3652).copy(alpha = 0.48f),
                            Color(0xFF243B55).copy(alpha = 0.56f)
                        )
                    )
                )
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
                .testTag("skiing_study_overlay")
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                // Soft dreamy moon glow near top
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFFEAF5FF).copy(alpha = 0.24f),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.78f, h * 0.16f),
                        radius = w * 0.34f
                    ),
                    center = Offset(w * 0.78f, h * 0.16f),
                    radius = w * 0.34f
                )

                // Soft layered translucent snowy ski slopes
                val hill1 = Path().apply {
                    moveTo(0f, h * 0.24f)
                    cubicTo(w * 0.35f, h * 0.18f, w * 0.65f, h * 0.36f, w, h * 0.31f)
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }
                drawPath(hill1, color = Color(0xFFDDEAF7).copy(alpha = 0.13f))

                val hill2 = Path().apply {
                    moveTo(0f, h * 0.46f)
                    cubicTo(w * 0.32f, h * 0.56f, w * 0.68f, h * 0.38f, w, h * 0.50f)
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }
                drawPath(hill2, color = Color(0xFFEBF3FA).copy(alpha = 0.16f))

                val hill3 = Path().apply {
                    moveTo(0f, h * 0.72f)
                    cubicTo(w * 0.36f, h * 0.65f, w * 0.70f, h * 0.80f, w, h * 0.73f)
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }
                drawPath(hill3, color = Color(0xFFF5F9FD).copy(alpha = 0.20f))

                // Tiny snow-dusted pine trees framing the slopes
                pines.forEach { pine ->
                    drawSnowyPine(
                        cx = pine.xRatio * w,
                        baseY = pine.yRatio * h,
                        scale = pine.scale * density * 0.46f,
                        shade = pine.shade
                    )
                }

                // Draw each adorable miniature skier with fading ski tracks & snow puff
                skiers.forEach { skier ->
                    val progress = ((timeSec * skier.speed) + skier.phaseOffset) % 1f
                    val pad = 80f * skier.scale
                    val startX = if (skier.goingRight) -pad else w + pad
                    val endX = if (skier.goingRight) w + pad else -pad
                    val curX = startX + (endX - startX) * progress

                    val baseSlopeY = (skier.laneY + progress * skier.slopeDrop) * h
                    val wiggle = sin(progress * PI * 2.0 * skier.wiggleFreq).toFloat() * skier.wiggleAmp
                    val jumpArc = if (skier.hasJump && progress in 0.44f..0.58f) {
                        val jp = (progress - 0.44f) / 0.14f
                        -sin(jp * PI).toFloat() * 34f * skier.scale
                    } else 0f
                    val curY = baseSlopeY + wiggle + jumpArc

                    // Trailing soft twin ski tracks on snow behind the skier
                    val trackSteps = 7
                    for (k in 1..trackSteps) {
                        val tp = (progress - k * 0.015f)
                        if (tp >= 0f) {
                            val tx = startX + (endX - startX) * tp
                            val ty = (skier.laneY + tp * skier.slopeDrop) * h +
                                sin(tp * PI * 2.0 * skier.wiggleFreq).toFloat() * skier.wiggleAmp +
                                14f * skier.scale
                            val alpha = (1f - k.toFloat() / (trackSteps + 1)) * 0.42f
                            drawCircle(
                                color = Color.White.copy(alpha = alpha),
                                radius = (2.8f + (1f - alpha) * 2.2f) * skier.scale,
                                center = Offset(tx, ty)
                            )
                        }
                    }

                    // Sparkly powder puff right at the tail of the skis
                    val puffOffsetX = if (skier.goingRight) -16f * skier.scale else 16f * skier.scale
                    val puffPulse = 0.6f + 0.4f * sin(timeSec * 12f + skier.phaseOffset * 10f)
                    if (jumpArc == 0f) {
                        drawCircle(
                            color = Color.White.copy(alpha = 0.52f * puffPulse),
                            radius = 5.5f * skier.scale * puffPulse,
                            center = Offset(curX + puffOffsetX, curY + 13f * skier.scale)
                        )
                    }

                    // Draw the tiny skier silhouette + cozy winter details
                    drawCuteSkier(
                        cx = curX,
                        cy = curY,
                        scale = skier.scale * density * 0.46f,
                        skier = skier,
                        timeSec = timeSec,
                        isJumping = jumpArc < -2f
                    )
                }

                // Soft drifting foreground snowflakes
                flakes.forEach { flake ->
                    val fy = ((flake.yOffset + timeSec * flake.speed) % 1f) * h
                    val fx = (flake.xRatio * w + sin(timeSec * flake.drift + flake.yOffset * 12f) * 18f + w) % w
                    drawCircle(
                        color = Color.White.copy(alpha = 0.65f),
                        radius = flake.radius * density * 0.35f,
                        center = Offset(fx, fy)
                    )
                }
            }

            // Minimal frosted top badge showing live focus timer
            Surface(
                color = Color(0xFF0E1D33).copy(alpha = 0.52f),
                shape = RoundedCornerShape(50.dp),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(top = 18.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AcUnit,
                        contentDescription = null,
                        tint = Color(0xFFBFE4FF),
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (subject.isNotBlank()) "$formattedTime • $subject" else "$formattedTime • ${s.modeFocus}",
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // Gentle bottom dismiss pill
            Surface(
                color = Color(0xFF0E1D33).copy(alpha = 0.48f),
                shape = RoundedCornerShape(50.dp),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 28.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.TouchApp,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.9f),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (isTr) "Dokunarak kapat" else "Tap to dismiss",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White.copy(alpha = 0.94f),
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawSnowyPine(
    cx: Float,
    baseY: Float,
    scale: Float,
    shade: Color
) {
    translate(left = cx, top = baseY) {
        // Tiny trunk
        drawRect(
            color = Color(0xFF4A372B).copy(alpha = 0.72f),
            topLeft = Offset(-3f * scale, -8f * scale),
            size = Size(6f * scale, 10f * scale)
        )
        // Three layered soft snow-tipped boughs
        listOf(
            Triple(-6f, -26f, 18f),
            Triple(-16f, -38f, 14f),
            Triple(-26f, -50f, 10f)
        ).forEach { (botY, topY, halfW) ->
            val p = Path().apply {
                moveTo(0f, topY * scale)
                lineTo(halfW * scale, botY * scale)
                lineTo(-halfW * scale, botY * scale)
                close()
            }
            drawPath(p, color = shade.copy(alpha = 0.65f))
            // Soft snow cap
            val snow = Path().apply {
                moveTo(0f, topY * scale)
                lineTo(halfW * 0.62f * scale, (topY + (botY - topY) * 0.45f) * scale)
                lineTo(-halfW * 0.62f * scale, (topY + (botY - topY) * 0.45f) * scale)
                close()
            }
            drawPath(snow, color = Color(0xFFF0F7FF).copy(alpha = 0.62f))
        }
    }
}

private fun DrawScope.drawCuteSkier(
    cx: Float,
    cy: Float,
    scale: Float,
    skier: SkierDef,
    timeSec: Float,
    isJumping: Boolean
) {
    val dir = if (skier.goingRight) 1f else -1f
    val leanDeg = (if (isJumping) -16f else 11f) * dir
    val scarfWave = sin(timeSec * 14f + skier.phaseOffset * 18f) * 4.5f

    translate(left = cx, top = cy) {
        // Soft ground shadow directly under the skier (shifts down gently if jumping!)
        drawOval(
            color = Color.Black.copy(alpha = if (isJumping) 0.14f else 0.24f),
            topLeft = Offset(-13f * scale, (if (isJumping) 28f else 11f) * scale),
            size = Size(26f * scale, 6f * scale)
        )

        rotate(degrees = leanDeg, pivot = Offset.Zero) {
            // Twin curved skis
            val skiPath = Path().apply {
                moveTo(-18f * dir * scale, 13f * scale)
                lineTo(14f * dir * scale, 13f * scale)
                quadraticTo(21f * dir * scale, 13f * scale, 22f * dir * scale, 6.5f * scale)
            }
            drawPath(
                path = skiPath,
                color = skier.skiColor,
                style = Stroke(width = 3.2f * scale, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            // Back ski slightly offset
            val backSki = Path().apply {
                moveTo(-15f * dir * scale, 15.5f * scale)
                lineTo(16f * dir * scale, 15.5f * scale)
                quadraticTo(22f * dir * scale, 15.5f * scale, 23f * dir * scale, 9.5f * scale)
            }
            drawPath(
                path = backSki,
                color = Color(0xFF475668),
                style = Stroke(width = 2.6f * scale, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )

            // Cute crouched legs
            drawLine(
                color = Color(0xFF2B3542),
                start = Offset(-2f * dir * scale, 2f * scale),
                end = Offset(1f * dir * scale, 12.5f * scale),
                strokeWidth = 4.2f * scale,
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color(0xFF394657),
                start = Offset(-5f * dir * scale, 2f * scale),
                end = Offset(-4f * dir * scale, 12.5f * scale),
                strokeWidth = 4.0f * scale,
                cap = StrokeCap.Round
            )

            // Fluttering cozy scarf behind neck
            val scarfPath = Path().apply {
                moveTo(-2f * dir * scale, -8f * scale)
                quadraticTo(
                    -13f * dir * scale, (-9f + scarfWave) * scale,
                    -22f * dir * scale, (-5f + scarfWave * 1.4f) * scale
                )
            }
            drawPath(
                path = scarfPath,
                color = skier.scarfColor,
                style = Stroke(width = 4.2f * scale, cap = StrokeCap.Round)
            )

            // Puffy winter jacket body
            drawRoundRect(
                color = skier.coatColor,
                topLeft = Offset(-8.5f * scale, -10f * scale),
                size = Size(16.5f * scale, 15f * scale),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(7.5f * scale, 7.5f * scale)
            )

            // Ski pole angling behind
            drawLine(
                color = Color(0xFFCDD8E3),
                start = Offset(5f * dir * scale, -4f * scale),
                end = Offset(-15f * dir * scale, 8f * scale),
                strokeWidth = 1.9f * scale,
                cap = StrokeCap.Round
            )

            // Cute tiny gloved arm
            drawLine(
                color = skier.coatColor,
                start = Offset(2f * dir * scale, -5f * scale),
                end = Offset(7f * dir * scale, -2f * scale),
                strokeWidth = 4.0f * scale,
                cap = StrokeCap.Round
            )
            drawCircle(
                color = Color(0xFF2B3542),
                radius = 2.6f * scale,
                center = Offset(7.5f * dir * scale, -1.8f * scale)
            )

            // Cute round head
            drawCircle(
                color = Color(0xFFFFDFC4),
                radius = 7.4f * scale,
                center = Offset(1f * dir * scale, -15.5f * scale)
            )
            // Tiny happy eye & rosy cheek
            drawCircle(
                color = Color(0xFF2B221E),
                radius = 1.2f * scale,
                center = Offset(4.4f * dir * scale, -16f * scale)
            )
            drawCircle(
                color = Color(0xFFF39C9C).copy(alpha = 0.72f),
                radius = 1.7f * scale,
                center = Offset(3.5f * dir * scale, -13.3f * scale)
            )

            // Cozy knitted beanie + cute fluffy pom-pom!
            drawArc(
                color = skier.beanieColor,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset((1f * dir - 7.8f) * scale, -23.5f * scale),
                size = Size(15.6f * scale, 13.5f * scale)
            )
            drawCircle(
                color = skier.scarfColor,
                radius = 3.0f * scale,
                center = Offset(-1.5f * dir * scale, -24.5f * scale)
            )
        }
    }
}
