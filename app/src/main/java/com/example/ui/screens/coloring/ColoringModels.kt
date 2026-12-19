package com.example.ui.screens.coloring

import android.graphics.Region
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

enum class ColoringCategory(val emoji: String, val labelTr: String, val labelEn: String) {
    ALL("✨", "Tümü", "All"),
    WINTER("🐧", "Kış", "Winter"),
    NATURE("🌿", "Doğa", "Nature"),
    ANIMALS("🦊", "Hayvan", "Animals"),
    COZY("☕", "Yaşam", "Cozy"),
    SKY("🌙", "Gökyüzü", "Sky"),
    MANDALA("🪷", "Mandala", "Mandala"),
    HARD("🔥", "Zor", "Hard")
}

data class ColoringRegion(
    val id: String,
    val buildPath: (w: Float, h: Float) -> Path,
    val defaultFill: Color = Color(0xFFFAF8F4),
    val drawOutline: Boolean = true,
    val isBackground: Boolean = false
)

data class ColoringTemplate(
    val id: String,
    val emoji: String,
    val titleTr: String,
    val titleEn: String,
    val category: ColoringCategory,
    val regions: List<ColoringRegion>,
    val details: (DrawScope.(w: Float, h: Float, ink: Color, sw: Float) -> Unit)? = null
)

data class FreehandStroke(
    val points: List<Offset>,
    val color: Color,
    val widthRatio: Float
)

val ColoringPalette = listOf(
    Color(0xFF2E5A4C), // Moss Sage
    Color(0xFF5D9E85), // Forest Mint
    Color(0xFFA8D5BA), // Soft Pistachio
    Color(0xFF1C658C), // Glacier Blue
    Color(0xFF6CB4D8), // Arctic Sky
    Color(0xFFBDE0FE), // Ice Mist
    Color(0xFFA64262), // Rosewood
    Color(0xFFE99BB1), // Sakura Pink
    Color(0xFFD46A52), // Terracotta
    Color(0xFFF2A65A), // Warm Apricot
    Color(0xFFE9C95A), // Sunlit Ochre
    Color(0xFF7B6196), // Soft Lavender
    Color(0xFFCBB2FE), // Lilac Whisper
    Color(0xFF8C6248), // Warm Cocoa
    Color(0xFF4F4640), // Charcoal Ink
    Color(0xFFFAF8F4)  // Paper White
)

val ColoringInk = Color(0xFF3F3630)

fun buildAllColoringTemplates(): List<ColoringTemplate> =
    buildColoringCatalogPart1() + buildColoringCatalogPart2() + buildColoringCatalogHard()

/**
 * Draws every region in strict painter's order (fill then outline), so foreground shapes
 * cleanly occlude background shapes with zero messy overlapping X-ray lines.
 */
fun DrawScope.drawColoringTemplate(
    template: ColoringTemplate,
    fills: Map<String, Color>,
    strokes: List<FreehandStroke> = emptyList(),
    activeStrokePoints: List<Offset> = emptyList(),
    activeStrokeColor: Color = ColoringInk,
    activeStrokeWidthRatio: Float = 0.028f,
    isThumbnail: Boolean = false
) {
    val w = size.width
    val h = size.height
    val sw = if (isThumbnail) (w * 0.015f).coerceAtLeast(1.3f) else (w * 0.0085f).coerceAtLeast(2.6f)
    val outlineStyle = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round)

    template.regions.forEach { region ->
        val path = region.buildPath(w, h)
        val fill = fills[region.id] ?: region.defaultFill
        drawPath(path = path, color = fill)
        if (region.drawOutline && !region.isBackground) {
            drawPath(path = path, color = ColoringInk, style = outlineStyle)
        }
    }

    if (strokes.isNotEmpty() || activeStrokePoints.size > 1) {
        val boardClip = Path().apply { addRect(Rect(0f, 0f, w, h)) }
        clipPath(boardClip) {
            strokes.forEach { stroke ->
                if (stroke.points.size > 1) {
                    val path = Path().apply {
                        stroke.points.forEachIndexed { idx, pt ->
                            if (idx == 0) moveTo(pt.x * w, pt.y * h) else lineTo(pt.x * w, pt.y * h)
                        }
                    }
                    drawPath(
                        path = path,
                        color = stroke.color.copy(alpha = 0.86f),
                        style = Stroke(width = w * stroke.widthRatio, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                }
            }
            if (activeStrokePoints.size > 1) {
                val path = Path().apply {
                    activeStrokePoints.forEachIndexed { idx, pt ->
                        if (idx == 0) moveTo(pt.x * w, pt.y * h) else lineTo(pt.x * w, pt.y * h)
                    }
                }
                drawPath(
                    path = path,
                    color = activeStrokeColor.copy(alpha = 0.86f),
                    style = Stroke(width = w * activeStrokeWidthRatio, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }
        }
    }

    template.details?.invoke(this, w, h, ColoringInk, sw)
}

/**
 * Pixel-accurate region hit test using android.graphics.Region in reverse painter's order.
 */
fun findTappedRegion(
    template: ColoringTemplate,
    tapX: Float,
    tapY: Float,
    width: Float,
    height: Float
): ColoringRegion? {
    val tx = tapX.roundToInt().coerceIn(0, width.roundToInt().coerceAtLeast(1) - 1)
    val ty = tapY.roundToInt().coerceIn(0, height.roundToInt().coerceAtLeast(1) - 1)
    val clip = Region(0, 0, width.roundToInt().coerceAtLeast(1), height.roundToInt().coerceAtLeast(1))
    val region = Region()
    for (i in template.regions.lastIndex downTo 0) {
        val r = template.regions[i]
        if (r.isBackground) return r
        region.setPath(r.buildPath(width, height).asAndroidPath(), clip)
        if (region.contains(tx, ty)) return r
    }
    return template.regions.firstOrNull()
}

// ── Clean Geometry Builders (Normalized 0..1 coordinates) ───────────────────────────────

fun bgRegion(color: Color = Color(0xFFF6F2EA)): ColoringRegion = ColoringRegion(
    id = "bg",
    buildPath = { w, h -> Path().apply { addRect(Rect(0f, 0f, w, h)) } },
    defaultFill = color,
    drawOutline = false,
    isBackground = true
)

fun ovalR(id: String, cx: Float, cy: Float, rx: Float, ry: Float, fill: Color = Color(0xFFFAF8F4)) =
    ColoringRegion(id, { w, h -> ovalPath(w * cx, h * cy, w * rx, h * ry) }, fill)

fun circleR(id: String, cx: Float, cy: Float, r: Float, fill: Color = Color(0xFFFAF8F4)) =
    ovalR(id, cx, cy, r, r, fill)

fun rectR(id: String, l: Float, t: Float, r: Float, b: Float, cr: Float = 0.02f, fill: Color = Color(0xFFFAF8F4)) =
    ColoringRegion(
        id,
        { w, h ->
            Path().apply {
                addRoundRect(RoundRect(w * l, h * t, w * r, h * b, CornerRadius(w * cr, h * cr)))
            }
        },
        fill
    )

fun polyR(id: String, pts: List<Pair<Float, Float>>, fill: Color = Color(0xFFFAF8F4)) =
    ColoringRegion(id, { w, h -> polyPath(pts.map { (x, y) -> w * x to h * y }) }, fill)

fun starR(id: String, cx: Float, cy: Float, outerR: Float, innerR: Float, points: Int = 5, rotDeg: Float = -90f, fill: Color = Color(0xFFFAF8F4)) =
    ColoringRegion(id, { w, h -> starPath(w * cx, h * cy, w * outerR, w * innerR, points, rotDeg) }, fill)

fun heartR(id: String, cx: Float, cy: Float, size: Float, fill: Color = Color(0xFFFAF8F4)) =
    ColoringRegion(id, { w, h -> heartPath(w * cx, h * cy, w * size) }, fill)

fun archR(id: String, l: Float, t: Float, r: Float, b: Float, fill: Color = Color(0xFFFAF8F4)) =
    ColoringRegion(
        id,
        { w, h ->
            val rx = (r - l) * w / 2f
            val cx = (l + r) * w / 2f
            Path().apply {
                moveTo(w * l, h * b)
                lineTo(w * l, h * t + rx)
                arcTo(Rect(cx - rx, h * t, cx + rx, h * t + rx * 2f), 180f, 180f, false)
                lineTo(w * r, h * b)
                close()
            }
        },
        fill
    )

fun semiCircleTopR(id: String, l: Float, t: Float, r: Float, b: Float, fill: Color = Color(0xFFFAF8F4)) =
    ColoringRegion(
        id,
        { w, h ->
            Path().apply {
                addArc(Rect(w * l, h * t, w * r, h * b), 180f, 180f)
                close()
            }
        },
        fill
    )

fun sectorR(id: String, cx: Float, cy: Float, innerR: Float, outerR: Float, startDeg: Float, sweepDeg: Float, fill: Color = Color(0xFFFAF8F4)) =
    ColoringRegion(
        id,
        { w, h ->
            val mx = w * cx
            val my = h * cy
            val orx = w * outerR
            val irx = w * innerR
            Path().apply {
                if (innerR <= 0.001f) {
                    moveTo(mx, my)
                    arcTo(Rect(mx - orx, my - orx, mx + orx, my + orx), startDeg, sweepDeg, false)
                    close()
                } else {
                    arcTo(Rect(mx - orx, my - orx, mx + orx, my + orx), startDeg, sweepDeg, false)
                    arcTo(Rect(mx - irx, my - irx, mx + irx, my + irx), startDeg + sweepDeg, -sweepDeg, false)
                    close()
                }
            }
        },
        fill
    )

fun hexR(id: String, cx: Float, cy: Float, r: Float, rotDeg: Float = 0f, fill: Color = Color(0xFFFAF8F4)) =
    ColoringRegion(
        id,
        { w, h ->
            val pts = (0 until 6).map { i ->
                val a = (rotDeg + i * 60f) * PI / 180.0
                (w * cx + w * r * cos(a).toFloat()) to (h * cy + h * r * sin(a).toFloat())
            }
            polyPath(pts)
        },
        fill
    )

fun teardropR(id: String, cx: Float, cy: Float, r: Float, angleDeg: Float, tipDist: Float, fill: Color = Color(0xFFFAF8F4)) =
    ColoringRegion(
        id,
        { w, h ->
            val a = angleDeg * PI / 180.0
            val perp = a + PI / 2.0
            val mx = w * cx
            val my = h * cy
            val tx = mx + w * tipDist * cos(a).toFloat()
            val ty = my + h * tipDist * sin(a).toFloat()
            val bx = mx + w * r * cos(perp).toFloat()
            val by = my + h * r * sin(perp).toFloat()
            val lx = mx - w * r * cos(perp).toFloat()
            val ly = my - h * r * sin(perp).toFloat()
            val cfx = mx - w * r * 1.1f * cos(a).toFloat()
            val cfy = my - h * r * 1.1f * sin(a).toFloat()
            Path().apply {
                moveTo(tx, ty)
                quadraticTo(bx, by, cfx, cfy)
                quadraticTo(lx, ly, tx, ty)
                close()
            }
        },
        fill
    )

fun cloudR(id: String, cx: Float, cy: Float, scale: Float, fill: Color = Color(0xFFFAF8F4)) =
    ColoringRegion(
        id,
        { w, h ->
            val mx = w * cx
            val my = h * cy
            val s = w * scale
            Path().apply {
                moveTo(mx - s * 1.2f, my + s * 0.35f)
                cubicTo(mx - s * 1.45f, my + s * 0.35f, mx - s * 1.45f, my - s * 0.35f, mx - s * 0.85f, my - s * 0.32f)
                cubicTo(mx - s * 0.78f, my - s * 0.88f, mx - s * 0.08f, my - s * 0.92f, mx + s * 0.1f, my - s * 0.48f)
                cubicTo(mx + s * 0.35f, my - s * 0.82f, mx + s * 0.95f, my - s * 0.65f, mx + s * 0.92f, my - s * 0.18f)
                cubicTo(mx + s * 1.42f, my - s * 0.15f, mx + s * 1.42f, my + s * 0.35f, mx + s * 1.12f, my + s * 0.35f)
                close()
            }
        },
        fill
    )

fun ovalPath(cx: Float, cy: Float, rx: Float, ry: Float): Path = Path().apply {
    addOval(Rect(cx - rx, cy - ry, cx + rx, cy + ry))
}

fun polyPath(pts: List<Pair<Float, Float>>): Path = Path().apply {
    if (pts.isEmpty()) return@apply
    moveTo(pts.first().first, pts.first().second)
    for (i in 1 until pts.size) {
        lineTo(pts[i].first, pts[i].second)
    }
    close()
}

fun starPath(cx: Float, cy: Float, outerR: Float, innerR: Float, points: Int, rotDeg: Float): Path {
    val pts = ArrayList<Pair<Float, Float>>(points * 2)
    for (i in 0 until points * 2) {
        val r = if (i % 2 == 0) outerR else innerR
        val a = (rotDeg + i * (180f / points)) * PI / 180.0
        pts.add((cx + r * cos(a).toFloat()) to (cy + r * sin(a).toFloat()))
    }
    return polyPath(pts)
}

fun heartPath(cx: Float, cy: Float, s: Float): Path = Path().apply {
    moveTo(cx, cy + s * 0.48f)
    cubicTo(cx - s * 0.82f, cy + s * 0.02f, cx - s * 0.72f, cy - s * 0.66f, cx, cy - s * 0.18f)
    cubicTo(cx + s * 0.72f, cy - s * 0.66f, cx + s * 0.82f, cy + s * 0.02f, cx, cy + s * 0.48f)
    close()
}

fun waveHillR(id: String, yLeft: Float, yPeak: Float, yRight: Float, fill: Color = Color(0xFFFAF8F4)) =
    ColoringRegion(
        id,
        { w, h ->
            Path().apply {
                moveTo(0f, h * yLeft)
                quadraticTo(w * 0.5f, h * yPeak, w, h * yRight)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
        },
        fill
    )
