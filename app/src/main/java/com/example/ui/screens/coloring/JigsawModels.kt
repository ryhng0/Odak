package com.example.ui.screens.coloring

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Immutable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.example.R
import kotlin.math.min
import kotlin.math.roundToInt

enum class JigsawCategory(val emoji: String, val labelTr: String, val labelEn: String) {
    ALL("✨", "Tümü", "All"),
    SCENIC("🏔️", "Manzara", "Scenic"),
    PENGUINS("🐧", "Penguen", "Penguins"),
    COZY("☕", "Sıcak Ortam", "Cozy")
}

enum class JigsawDifficulty(
    val cols: Int,
    val rows: Int,
    val tagTr: String,
    val tagEn: String
) {
    EASY_12(3, 4, "Kolay", "Easy"),
    MEDIUM_24(4, 6, "Orta", "Medium"),
    CLASSIC_50(5, 10, "Zor", "Hard"),
    EXPERT_80(8, 10, "Uzman", "Expert");

    val totalPieces: Int get() = cols * rows
}

/**
 * Definition of a high-resolution interlocking jigsaw puzzle.
 * Every puzzle can be played at 12, 24, 50, or 80 pieces.
 */
@Immutable
data class JigsawPuzzleDef(
    val id: String,
    @DrawableRes val imageRes: Int,
    val emoji: String,
    val titleTr: String,
    val titleEn: String,
    val categories: Set<JigsawCategory>,
    val cols: Int = 5,
    val rows: Int = 10,
    val seed: Int = id.hashCode()
) {
    val totalPieces: Int get() = cols * rows
}

/**
 * Aspect ratio (width / height) used for the jigsaw board so pieces remain
 * tactile and comfortable on portrait screens while matching 3:4 scenic art.
 */
const val JIGSAW_BOARD_ASPECT = 0.78f

fun buildAllJigsawPuzzles(): List<JigsawPuzzleDef> = listOf(
    // ── 4 Brand-New Photorealistic / Painterly Scenic Artworks ───────────────
    JigsawPuzzleDef(
        id = "puzzle_aurora_fjord",
        imageRes = R.drawable.img_puzzle_aurora_1797686942433,
        emoji = "🌌",
        titleTr = "Kuzey Işıkları",
        titleEn = "Aurora Fjord",
        categories = setOf(JigsawCategory.SCENIC, JigsawCategory.PENGUINS),
        seed = 1414
    ),
    JigsawPuzzleDef(
        id = "puzzle_alpine_cabin",
        imageRes = R.drawable.img_puzzle_cabin_1797686944092,
        emoji = "🏡",
        titleTr = "Karlı Dağ Kulübesi",
        titleEn = "Alpine Cabin",
        categories = setOf(JigsawCategory.SCENIC, JigsawCategory.COZY),
        seed = 1515
    ),
    JigsawPuzzleDef(
        id = "puzzle_winter_library",
        imageRes = R.drawable.img_puzzle_library_1797686943623,
        emoji = "📚",
        titleTr = "Kış Kütüphanesi",
        titleEn = "Winter Library",
        categories = setOf(JigsawCategory.COZY),
        seed = 1616
    ),
    JigsawPuzzleDef(
        id = "puzzle_winter_lake",
        imageRes = R.drawable.img_puzzle_winter_lake_1797686944614,
        emoji = "🏔️",
        titleTr = "Buzul Gölü",
        titleEn = "Glacial Lake",
        categories = setOf(JigsawCategory.SCENIC),
        seed = 1717
    ),
    // ── Existing 10 Pre-Bundled Cozy Penguin & Study Scenes ──────────────────
    JigsawPuzzleDef(
        id = "puzzle_waving_penguin",
        imageRes = R.drawable.img_penguin_mascot_sketch_1797683805694,
        emoji = "🐧",
        titleTr = "El Sallayan Penguen",
        titleEn = "Waving Penguin",
        categories = setOf(JigsawCategory.PENGUINS),
        seed = 101
    ),
    JigsawPuzzleDef(
        id = "puzzle_goals_penguin",
        imageRes = R.drawable.penguin_goals_sketch_1797684882954,
        emoji = "🎯",
        titleTr = "Hedef Pengueni",
        titleEn = "Goals Penguin",
        categories = setOf(JigsawCategory.PENGUINS),
        seed = 202
    ),
    JigsawPuzzleDef(
        id = "puzzle_journal_penguin",
        imageRes = R.drawable.penguin_journal_clean_1797684909954,
        emoji = "📔",
        titleTr = "Günlük Pengueni",
        titleEn = "Journal Penguin",
        categories = setOf(JigsawCategory.PENGUINS),
        seed = 303
    ),
    JigsawPuzzleDef(
        id = "puzzle_progress_penguin",
        imageRes = R.drawable.penguin_progress_sketch_1797684883450,
        emoji = "📈",
        titleTr = "Gelişim Pengueni",
        titleEn = "Progress Penguin",
        categories = setOf(JigsawCategory.PENGUINS),
        seed = 404
    ),
    JigsawPuzzleDef(
        id = "puzzle_music_penguin",
        imageRes = R.drawable.penguin_music_sketch_1797684883715,
        emoji = "🎧",
        titleTr = "Müzik Pengueni",
        titleEn = "Music Penguin",
        categories = setOf(JigsawCategory.PENGUINS),
        seed = 505
    ),
    JigsawPuzzleDef(
        id = "puzzle_snowy_study",
        imageRes = R.drawable.img_penguin_study_snow_1797682644879,
        emoji = "❄️",
        titleTr = "Karlı Çalışma",
        titleEn = "Snowy Study",
        categories = setOf(JigsawCategory.SCENIC, JigsawCategory.PENGUINS),
        seed = 606
    ),
    JigsawPuzzleDef(
        id = "puzzle_study_sanctuary",
        imageRes = R.drawable.img_study_sanctuary_1797681159221,
        emoji = "🕯️",
        titleTr = "Çalışma Köşesi",
        titleEn = "Study Sanctuary",
        categories = setOf(JigsawCategory.COZY),
        seed = 707
    ),
    JigsawPuzzleDef(
        id = "puzzle_forest_rain",
        imageRes = R.drawable.img_music_rain_1797681159627,
        emoji = "🌧️",
        titleTr = "Orman Yağmuru",
        titleEn = "Forest Rain",
        categories = setOf(JigsawCategory.SCENIC, JigsawCategory.COZY),
        seed = 808
    ),
    JigsawPuzzleDef(
        id = "puzzle_cozy_cafe",
        imageRes = R.drawable.img_music_cafe_1797681159861,
        emoji = "☕",
        titleTr = "Sıcak Kafe",
        titleEn = "Cozy Cafe",
        categories = setOf(JigsawCategory.COZY),
        seed = 909
    ),
    JigsawPuzzleDef(
        id = "puzzle_night_lofi",
        imageRes = R.drawable.img_music_lofi_1797681160478,
        emoji = "🌙",
        titleTr = "Gece Lofi",
        titleEn = "Night Lofi",
        categories = setOf(JigsawCategory.COZY, JigsawCategory.SCENIC),
        seed = 1010
    )
)

fun isBorderPiece(row: Int, col: Int, rows: Int, cols: Int): Boolean =
    row == 0 || row == rows - 1 || col == 0 || col == cols - 1

data class SeamSpec(
    val sign: Int,      // +1 outward, -1 inward, 0 straight edge
    val shift: Float,   // subtle organic shift along edge (-0.05..+0.05)
    val scale: Float    // subtle knob depth variation (0.88..1.14)
)

private fun horizontalSeam(seed: Int, row: Int, col: Int, cols: Int): SeamSpec {
    if (col < 0 || col >= cols - 1) return SeamSpec(0, 0f, 1f)
    val hash = (seed * 31 + row * 97 + col * 193) and 0x7FFFFFFF
    val sign = if (hash % 2 == 0) 1 else -1
    val shift = (((hash shr 3) % 9) - 4) * 0.011f
    val scale = 0.90f + ((hash shr 7) % 7) * 0.036f
    return SeamSpec(sign, shift, scale)
}

private fun verticalSeam(seed: Int, row: Int, col: Int, rows: Int): SeamSpec {
    if (row < 0 || row >= rows - 1) return SeamSpec(0, 0f, 1f)
    val hash = (seed * 17 + row * 151 + col * 53 + 11) and 0x7FFFFFFF
    val sign = if (hash % 2 == 0) 1 else -1
    val shift = (((hash shr 3) % 9) - 4) * 0.011f
    val scale = 0.90f + ((hash shr 7) % 7) * 0.036f
    return SeamSpec(sign, shift, scale)
}

/**
 * Computes exact mirrored seam specs (top, right, bottom, left) so adjacent
 * die-cut pieces share organic knob curvature and fit seamlessly together.
 */
fun pieceSeamsFor(seed: Int, row: Int, col: Int, rows: Int, cols: Int): Array<SeamSpec> {
    val topBase = verticalSeam(seed, row - 1, col, rows)
    val top = topBase.copy(sign = -topBase.sign) // reversed edge direction keeps shift mirrored
    val right = horizontalSeam(seed, row, col, cols)
    val bottom = verticalSeam(seed, row, col, rows)
    val leftBase = horizontalSeam(seed, row, col - 1, cols)
    val left = leftBase.copy(sign = -leftBase.sign)
    return arrayOf(top, right, bottom, left)
}

/**
 * Builds a realistic organic die-cut interlocking jigsaw piece Path positioned at (x, y).
 * Remember: bottom runs right->left and left runs bottom->top, so we negate shift for those two edges
 * so neighbor edges stay 100% geometrically identical.
 */
fun buildJigsawPiecePath(
    x: Float,
    y: Float,
    w: Float,
    h: Float,
    seams: Array<SeamSpec>
): Path {
    val baseDepth = min(w, h) * 0.21f
    return Path().apply {
        moveTo(x, y)
        // Top edge (left -> right), outward normal (0, -1)
        appendOrganicTabEdge(this, x, y, x + w, y, 0f, -1f, seams[0].sign, baseDepth * seams[0].scale, seams[0].shift)
        // Right edge (top -> bottom), outward normal (+1, 0)
        appendOrganicTabEdge(this, x + w, y, x + w, y + h, 1f, 0f, seams[1].sign, baseDepth * seams[1].scale, seams[1].shift)
        // Bottom edge (right -> left), outward normal (0, +1) -> negate shift for mirrored seam!
        appendOrganicTabEdge(this, x + w, y + h, x, y + h, 0f, 1f, seams[2].sign, baseDepth * seams[2].scale, -seams[2].shift)
        // Left edge (bottom -> top), outward normal (-1, 0) -> negate shift for mirrored seam!
        appendOrganicTabEdge(this, x, y + h, x, y, -1f, 0f, seams[3].sign, baseDepth * seams[3].scale, -seams[3].shift)
        close()
    }
}

private fun appendOrganicTabEdge(
    path: Path,
    x1: Float,
    y1: Float,
    x2: Float,
    y2: Float,
    nx: Float,
    ny: Float,
    tabSign: Int,
    tabDepth: Float,
    shift: Float
) {
    if (tabSign == 0) {
        path.lineTo(x2, y2)
        return
    }
    val dx = x2 - x1
    val dy = y2 - y1
    val s = tabSign.toFloat() * tabDepth

    fun px(t: Float, n: Float) = x1 + dx * (t + shift) + nx * (n * s)
    fun py(t: Float, n: Float) = y1 + dy * (t + shift) + ny * (n * s)

    // Classic rounded die-cut puzzle neck and slightly flared knob
    path.lineTo(px(0.35f, 0f), py(0.35f, 0f))
    path.cubicTo(
        px(0.41f, 0f), py(0.41f, 0f),
        px(0.39f, 0.25f), py(0.39f, 0.25f),
        px(0.33f, 0.45f), py(0.33f, 0.45f)
    )
    path.cubicTo(
        px(0.25f, 0.96f), py(0.25f, 0.96f),
        px(0.39f, 1.07f), py(0.39f, 1.07f),
        px(0.50f, 1.07f), py(0.50f, 1.07f)
    )
    path.cubicTo(
        px(0.61f, 1.07f), py(0.61f, 1.07f),
        px(0.75f, 0.96f), py(0.75f, 0.96f),
        px(0.67f, 0.45f), py(0.67f, 0.45f)
    )
    path.cubicTo(
        px(0.61f, 0.25f), py(0.61f, 0.25f),
        px(0.59f, 0f), py(0.59f, 0f),
        px(0.65f, 0f), py(0.65f, 0f)
    )
    path.lineTo(x2, y2)
}

fun computeCenterCrop(bitmap: ImageBitmap, targetAspect: Float): Pair<IntOffset, IntSize> {
    val bmpW = bitmap.width
    val bmpH = bitmap.height
    val bmpAspect = bmpW.toFloat() / bmpH.toFloat()
    return if (bmpAspect > targetAspect) {
        val cropW = (bmpH * targetAspect).roundToInt().coerceIn(1, bmpW)
        val offsetX = (bmpW - cropW) / 2
        IntOffset(offsetX, 0) to IntSize(cropW, bmpH)
    } else {
        val cropH = (bmpW / targetAspect).roundToInt().coerceIn(1, bmpH)
        val offsetY = (bmpH - cropH) / 2
        IntOffset(0, offsetY) to IntSize(bmpW, cropH)
    }
}

/**
 * Draws a realistic 3D die-cut cardboard jigsaw piece with:
 * - Soft ambient drop shadow & cardboard backing rim (for loose/dragged pieces)
 * - Seamless pixel-aligned artwork clipped to the organic Bezier contour
 * - Subtle upper-left specular bevel highlight & lower-right edge shading
 */
fun DrawScope.drawJigsawPieceSlice(
    bitmap: ImageBitmap,
    seed: Int,
    cols: Int,
    rows: Int,
    row: Int,
    col: Int,
    dstX: Float,
    dstY: Float,
    cellW: Float,
    cellH: Float,
    cropOffset: IntOffset,
    cropSize: IntSize,
    strokeColor: Color,
    strokeWidth: Float,
    alpha: Float = 1f,
    drawShadow: Boolean = false,
    drawThickness: Boolean = false,
    drawBevel: Boolean = true,
    shadowOffset: Offset = Offset(3.5f, 5f)
) {
    val seams = pieceSeamsFor(seed, row, col, rows, cols)
    val path = buildJigsawPiecePath(dstX, dstY, cellW, cellH, seams)

    // 1. Soft multi-layer ambient shadow for raised physical depth
    if (drawShadow) {
        translate(left = shadowOffset.x + 1.5f, top = shadowOffset.y + 2f) {
            drawPath(path = path, color = Color.Black.copy(alpha = 0.14f))
        }
        translate(left = shadowOffset.x * 0.7f, top = shadowOffset.y * 0.7f) {
            drawPath(path = path, color = Color.Black.copy(alpha = 0.22f))
        }
    }

    // 2. Die-cut cardboard backing edge thickness
    if (drawThickness) {
        translate(left = 1.8f, top = 2.4f) {
            drawPath(path = path, color = Color(0xFFB5A99B))
        }
        translate(left = 0.9f, top = 1.2f) {
            drawPath(path = path, color = Color(0xFFD8CEC1))
        }
    }

    // 3. Exact seamless artwork texture clipped inside piece path
    val boardLeft = dstX - col * cellW
    val boardTop = dstY - row * cellH
    val boardW = cols * cellW
    val boardH = rows * cellH

    clipPath(path) {
        drawImage(
            image = bitmap,
            srcOffset = cropOffset,
            srcSize = cropSize,
            dstOffset = IntOffset(boardLeft.roundToInt(), boardTop.roundToInt()),
            dstSize = IntSize(boardW.roundToInt(), boardH.roundToInt()),
            alpha = alpha
        )

        // 4. Inner 3D specular bevel (light top-left, shadow bottom-right)
        if (drawBevel) {
            translate(left = 1.3f, top = 1.3f) {
                drawPath(
                    path = path,
                    color = Color.White.copy(alpha = 0.36f),
                    style = Stroke(width = 2.6f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }
            translate(left = -1.3f, top = -1.3f) {
                drawPath(
                    path = path,
                    color = Color(0xFF1A1410).copy(alpha = 0.28f),
                    style = Stroke(width = 2.8f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }
        }
    }

    // 5. Crisp final die-cut contour line
    drawPath(
        path = path,
        color = strokeColor,
        style = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
}
