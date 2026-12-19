package com.example.ui.screens.coloring

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * 20 intricate, symmetrical, high-detail ("Zor / Hard") coloring templates.
 * Each contains 20–56 cleanly layered painter's-order regions with zero messy overlap.
 */
fun buildColoringCatalogHard(): List<ColoringTemplate> = listOf(
    // 55. Imperial 16-Petal Mandala
    ColoringTemplate(
        id = "hard_imperial_mandala",
        emoji = "👑",
        titleTr = "İmparator Mandala",
        titleEn = "Imperial Mandala",
        category = ColoringCategory.HARD,
        regions = buildList {
            add(bgRegion(Color(0xFFF6F2EA)))
            add(circleR("outer_frame", 0.50f, 0.50f, 0.44f))
            for (k in 0 until 16) {
                add(sectorR("ring_out_$k", 0.50f, 0.50f, 0.34f, 0.42f, k * 22.5f, 22.5f))
            }
            for (k in 0 until 16) {
                val a = k * 22.5f
                val rad = a * PI / 180.0
                add(teardropR("tp_$k", 0.50f + 0.25f * cos(rad).toFloat(), 0.50f + 0.25f * sin(rad).toFloat(), 0.042f, a, 0.095f))
            }
            for (k in 0 until 8) {
                add(sectorR("ring_mid_$k", 0.50f, 0.50f, 0.13f, 0.21f, k * 45f, 45f))
            }
            add(starR("core_star", 0.50f, 0.50f, 0.125f, 0.068f, 12))
            add(circleR("center", 0.50f, 0.50f, 0.048f))
        }
    ),
    // 56. Cathedral Rose Window
    ColoringTemplate(
        id = "hard_rose_window",
        emoji = "⛪",
        titleTr = "Katedral Gülü",
        titleEn = "Rose Window",
        category = ColoringCategory.HARD,
        regions = buildList {
            add(bgRegion(Color(0xFFF3F1EC)))
            add(circleR("stone", 0.50f, 0.50f, 0.44f))
            for (k in 0 until 12) {
                add(sectorR("pane_o_$k", 0.50f, 0.50f, 0.28f, 0.41f, k * 30f, 30f))
            }
            for (k in 0 until 12) {
                val a = (k * 30f + 15f) * PI / 180.0
                add(circleR("orb_$k", 0.50f + 0.345f * cos(a).toFloat(), 0.50f + 0.345f * sin(a).toFloat(), 0.042f))
            }
            for (k in 0 until 12) {
                add(sectorR("pane_i_$k", 0.50f, 0.50f, 0.14f, 0.26f, k * 30f, 30f))
            }
            add(circleR("hub_bg", 0.50f, 0.50f, 0.13f))
            add(starR("hub_star", 0.50f, 0.50f, 0.11f, 0.055f, 6))
            add(circleR("hub_dot", 0.50f, 0.50f, 0.04f))
        }
    ),
    // 57. Honeycomb Mosaic (19 hexagons)
    ColoringTemplate(
        id = "hard_honeycomb",
        emoji = "🍯",
        titleTr = "Bal Peteği Mozaik",
        titleEn = "Honeycomb Mosaic",
        category = ColoringCategory.HARD,
        regions = buildList {
            add(bgRegion(Color(0xFFFAF6EC)))
            val r = 0.072f
            val dx = 0.132f
            val dy = 0.115f
            val offsets = listOf(
                0f to 0f,
                dx to 0f, -dx to 0f,
                dx * 0.5f to dy, -dx * 0.5f to dy,
                dx * 0.5f to -dy, -dx * 0.5f to -dy,
                dx * 2f to 0f, -dx * 2f to 0f,
                dx * 1.5f to dy, -dx * 1.5f to dy,
                dx * 1.5f to -dy, -dx * 1.5f to -dy,
                dx to dy * 2f, -dx to dy * 2f,
                dx to -dy * 2f, -dx to -dy * 2f,
                0f to dy * 2f, 0f to -dy * 2f,
                0f to dy * 3f, 0f to -dy * 3f
            )
            offsets.forEachIndexed { idx, (ox, oy) ->
                add(hexR("hc_$idx", 0.50f + ox, 0.50f + oy, r, 30f))
            }
        }
    ),
    // 58. Peacock Fan
    ColoringTemplate(
        id = "hard_peacock_fan",
        emoji = "🦚",
        titleTr = "Tavus Yelpazesi",
        titleEn = "Peacock Fan",
        category = ColoringCategory.HARD,
        regions = buildList {
            add(bgRegion(Color(0xFFEEF4F3)))
            for (k in 0 until 11) {
                val start = 180f + k * (180f / 11f)
                add(sectorR("fan_$k", 0.50f, 0.78f, 0.16f, 0.42f, start, 180f / 11f))
            }
            for (k in 0 until 9) {
                val a = (195f + k * 18.75f) * PI / 180.0
                add(ovalR("eye_o_$k", 0.50f + 0.34f * cos(a).toFloat(), 0.78f + 0.34f * sin(a).toFloat(), 0.042f, 0.056f))
                add(circleR("eye_i_$k", 0.50f + 0.34f * cos(a).toFloat(), 0.78f + 0.34f * sin(a).toFloat(), 0.022f))
            }
            add(semiCircleTopR("inner_arch", 0.33f, 0.61f, 0.67f, 0.95f))
            add(ovalR("body", 0.50f, 0.72f, 0.088f, 0.115f))
            add(ovalR("neck", 0.50f, 0.59f, 0.036f, 0.085f))
            add(circleR("head", 0.50f, 0.50f, 0.055f))
            add(polyR("beak", listOf(0.55f to 0.49f, 0.61f to 0.51f, 0.55f to 0.53f)))
        }
    ),
    // 59. Ornate Snowflake
    ColoringTemplate(
        id = "hard_ornate_snowflake",
        emoji = "❄️",
        titleTr = "Kristal Kar Tanesi",
        titleEn = "Crystal Snowflake",
        category = ColoringCategory.HARD,
        regions = buildList {
            add(bgRegion(Color(0xFFECF3F9)))
            add(circleR("halo", 0.50f, 0.50f, 0.43f))
            for (k in 0 until 6) {
                val a = k * 60f - 90f
                val rad = a * PI / 180.0
                add(teardropR("main_$k", 0.50f + 0.30f * cos(rad).toFloat(), 0.50f + 0.30f * sin(rad).toFloat(), 0.05f, a, 0.125f))
                add(teardropR("sub_l_$k", 0.50f + 0.25f * cos(rad - 0.30).toFloat(), 0.50f + 0.25f * sin(rad - 0.30).toFloat(), 0.034f, a - 32f, 0.08f))
                add(teardropR("sub_r_$k", 0.50f + 0.25f * cos(rad + 0.30).toFloat(), 0.50f + 0.25f * sin(rad + 0.30).toFloat(), 0.034f, a + 32f, 0.08f))
                add(circleR("gem_$k", 0.50f + 0.36f * cos(rad + PI / 6.0).toFloat(), 0.50f + 0.36f * sin(rad + PI / 6.0).toFloat(), 0.038f))
            }
            add(hexR("mid_h", 0.50f, 0.50f, 0.18f, 30f))
            add(starR("inner_s", 0.50f, 0.50f, 0.145f, 0.072f, 6))
            add(hexR("core_h", 0.50f, 0.50f, 0.058f, 0f))
        }
    ),
    // 60. Sacred Lotus Crown
    ColoringTemplate(
        id = "hard_lotus_crown",
        emoji = "🪷",
        titleTr = "Kutsal Lotus",
        titleEn = "Sacred Lotus",
        category = ColoringCategory.HARD,
        regions = buildList {
            add(bgRegion(Color(0xFFF6F2F4)))
            for (k in 0 until 16) {
                val a = k * 22.5f
                val rad = a * PI / 180.0
                add(teardropR("lp1_$k", 0.50f + 0.30f * cos(rad).toFloat(), 0.50f + 0.30f * sin(rad).toFloat(), 0.048f, a, 0.125f))
            }
            for (k in 0 until 12) {
                val a = k * 30f + 15f
                val rad = a * PI / 180.0
                add(teardropR("lp2_$k", 0.50f + 0.21f * cos(rad).toFloat(), 0.50f + 0.21f * sin(rad).toFloat(), 0.052f, a, 0.11f))
            }
            for (k in 0 until 8) {
                val a = k * 45f
                val rad = a * PI / 180.0
                add(teardropR("lp3_$k", 0.50f + 0.125f * cos(rad).toFloat(), 0.50f + 0.125f * sin(rad).toFloat(), 0.048f, a, 0.09f))
            }
            add(circleR("core", 0.50f, 0.50f, 0.068f))
        }
    ),
    // 61. Checkered Diamond Quilt (25 tiles + inner diamonds)
    ColoringTemplate(
        id = "hard_diamond_tile",
        emoji = "🧩",
        titleTr = "Çini Karo Deseni",
        titleEn = "Tile Mosaic",
        category = ColoringCategory.HARD,
        regions = buildList {
            add(bgRegion(Color(0xFFF5F3EE)))
            val n = 4
            val start = 0.10f
            val step = 0.80f / n
            for (r in 0 until n) {
                for (c in 0 until n) {
                    val l = start + c * step
                    val t = start + r * step
                    val cx = l + step / 2f
                    val cy = t + step / 2f
                    add(rectR("sq_${r}_$c", l, t, l + step, t + step, 0.01f))
                    add(
                        polyR(
                            "dm_${r}_$c",
                            listOf(
                                cx to t + step * 0.12f,
                                l + step * 0.88f to cy,
                                cx to t + step * 0.88f,
                                l + step * 0.12f to cy
                            )
                        )
                    )
                }
            }
        }
    ),
    // 62. Kaleidoscope Wheel
    ColoringTemplate(
        id = "hard_kaleidoscope",
        emoji = "🎡",
        titleTr = "Kaleydoskop",
        titleEn = "Kaleidoscope",
        category = ColoringCategory.HARD,
        regions = buildList {
            add(bgRegion(Color(0xFFF4F2F7)))
            for (k in 0 until 12) {
                add(sectorR("k_out_$k", 0.50f, 0.50f, 0.30f, 0.43f, k * 30f, 30f))
            }
            for (k in 0 until 12) {
                add(sectorR("k_mid_$k", 0.50f, 0.50f, 0.18f, 0.30f, k * 30f + 15f, 30f))
            }
            for (k in 0 until 12) {
                add(sectorR("k_in_$k", 0.50f, 0.50f, 0.08f, 0.18f, k * 30f, 30f))
            }
            add(circleR("k_core", 0.50f, 0.50f, 0.08f))
        }
    ),
    // 63. Botanical Wreath
    ColoringTemplate(
        id = "hard_wreath",
        emoji = "🌿",
        titleTr = "Botanik Çelenk",
        titleEn = "Botanical Wreath",
        category = ColoringCategory.HARD,
        regions = buildList {
            add(bgRegion(Color(0xFFF3F6F0)))
            add(circleR("ring_o", 0.50f, 0.50f, 0.34f))
            add(circleR("ring_i", 0.50f, 0.50f, 0.25f, Color(0xFFF3F6F0)))
            for (k in 0 until 12) {
                val a = k * 30f
                val rad = a * PI / 180.0
                val cx = 0.50f + 0.30f * cos(rad).toFloat()
                val cy = 0.50f + 0.30f * sin(rad).toFloat()
                add(teardropR("wl_$k", cx, cy, 0.042f, a + 55f, 0.09f))
                if (k % 2 == 0) {
                    add(circleR("berry_$k", cx, cy, 0.036f))
                } else {
                    add(starR("blossom_$k", cx, cy, 0.052f, 0.025f, 5))
                }
            }
            add(heartR("center_h", 0.50f, 0.51f, 0.16f))
        }
    ),
    // 64. Celestial Astrolabe
    ColoringTemplate(
        id = "hard_astrolabe",
        emoji = "🌌",
        titleTr = "Gökyüzü Haritası",
        titleEn = "Star Astrolabe",
        category = ColoringCategory.HARD,
        regions = buildList {
            add(bgRegion(Color(0xFFECEFF6)))
            add(circleR("sky_o", 0.50f, 0.50f, 0.43f))
            for (k in 0 until 8) {
                add(sectorR("z_$k", 0.50f, 0.50f, 0.32f, 0.41f, k * 45f, 45f))
            }
            add(circleR("sky_m", 0.50f, 0.50f, 0.30f))
            for (k in 0 until 8) {
                val a = (k * 45f + 22.5f) * PI / 180.0
                add(starR("st_$k", 0.50f + 0.22f * cos(a).toFloat(), 0.50f + 0.22f * sin(a).toFloat(), 0.046f, 0.02f, 5))
            }
            add(circleR("sky_i", 0.50f, 0.50f, 0.14f))
            add(starR("sun_c", 0.50f, 0.50f, 0.115f, 0.058f, 8))
            add(circleR("earth", 0.50f, 0.50f, 0.042f))
        }
    ),
    // 65. Royal Butterfly
    ColoringTemplate(
        id = "hard_royal_butterfly",
        emoji = "🦋",
        titleTr = "Kraliyet Kelebeği",
        titleEn = "Royal Butterfly",
        category = ColoringCategory.HARD,
        regions = listOf(
            bgRegion(Color(0xFFF7F3EE)),
            ovalR("wl_out", 0.33f, 0.63f, 0.19f, 0.17f),
            ovalR("wr_out", 0.67f, 0.63f, 0.19f, 0.17f),
            ovalR("wu_out_l", 0.28f, 0.36f, 0.23f, 0.19f),
            ovalR("wu_out_r", 0.72f, 0.36f, 0.23f, 0.19f),
            ovalR("wu_m_l", 0.29f, 0.36f, 0.16f, 0.125f),
            ovalR("wu_m_r", 0.71f, 0.36f, 0.16f, 0.125f),
            teardropR("t_l1", 0.24f, 0.33f, 0.048f, 200f, 0.085f),
            teardropR("t_r1", 0.76f, 0.33f, 0.048f, -20f, 0.085f),
            teardropR("t_l2", 0.30f, 0.42f, 0.042f, 160f, 0.075f),
            teardropR("t_r2", 0.70f, 0.42f, 0.042f, 20f, 0.075f),
            circleR("sp_ul1", 0.18f, 0.26f, 0.036f),
            circleR("sp_ur1", 0.82f, 0.26f, 0.036f),
            circleR("sp_ul2", 0.13f, 0.37f, 0.032f),
            circleR("sp_ur2", 0.87f, 0.37f, 0.032f),
            circleR("sp_ll1", 0.32f, 0.62f, 0.085f),
            circleR("sp_lr1", 0.68f, 0.62f, 0.085f),
            circleR("sp_ll2", 0.32f, 0.62f, 0.042f),
            circleR("sp_lr2", 0.68f, 0.62f, 0.042f),
            circleR("dot_bl1", 0.24f, 0.73f, 0.032f),
            circleR("dot_br1", 0.76f, 0.73f, 0.032f),
            ovalR("body", 0.50f, 0.52f, 0.045f, 0.22f),
            circleR("head", 0.50f, 0.26f, 0.052f)
        ),
        details = { w, h, ink, sw ->
            drawLine(ink, Offset(w * 0.48f, h * 0.21f), Offset(w * 0.38f, h * 0.11f), strokeWidth = sw * 0.9f, cap = StrokeCap.Round)
            drawLine(ink, Offset(w * 0.52f, h * 0.21f), Offset(w * 0.62f, h * 0.11f), strokeWidth = sw * 0.9f, cap = StrokeCap.Round)
            drawCircle(ink, radius = w * 0.017f, center = Offset(w * 0.38f, h * 0.11f))
            drawCircle(ink, radius = w * 0.017f, center = Offset(w * 0.62f, h * 0.11f))
        }
    ),
    // 66. Alpine Mountain Panorama
    ColoringTemplate(
        id = "hard_alpine",
        emoji = "🏔️",
        titleTr = "Alp Dağları",
        titleEn = "Alpine Peaks",
        category = ColoringCategory.HARD,
        regions = listOf(
            bgRegion(Color(0xFFEEF4F8)),
            circleR("sun_o", 0.50f, 0.24f, 0.14f),
            circleR("sun_i", 0.50f, 0.24f, 0.085f),
            cloudR("c1", 0.20f, 0.20f, 0.08f),
            cloudR("c2", 0.80f, 0.22f, 0.085f),
            polyR("p_far_l", listOf(0.0f to 0.66f, 0.22f to 0.28f, 0.48f to 0.66f)),
            polyR("p_far_r", listOf(0.52f to 0.66f, 0.78f to 0.30f, 1.0f to 0.66f)),
            polyR("p_main", listOf(0.18f to 0.72f, 0.50f to 0.26f, 0.82f to 0.72f)),
            polyR("p_snow_cap", listOf(0.41f to 0.39f, 0.50f to 0.26f, 0.59f to 0.39f, 0.53f to 0.36f, 0.50f to 0.41f, 0.47f to 0.36f)),
            polyR("lake", listOf(0.0f to 0.66f, 1.0f to 0.66f, 1.0f to 0.82f, 0.0f to 0.82f)),
            waveHillR("shore", 0.80f, 0.75f, 0.80f),
            polyR("pine1", listOf(0.14f to 0.80f, 0.20f to 0.63f, 0.26f to 0.80f)),
            polyR("pine2", listOf(0.24f to 0.83f, 0.30f to 0.69f, 0.36f to 0.83f)),
            polyR("pine3", listOf(0.68f to 0.83f, 0.74f to 0.68f, 0.80f to 0.83f)),
            polyR("pine4", listOf(0.78f to 0.81f, 0.85f to 0.62f, 0.92f to 0.81f)),
            polyR("cabin_w", listOf(0.44f to 0.74f, 0.56f to 0.74f, 0.56f to 0.84f, 0.44f to 0.84f)),
            polyR("cabin_r", listOf(0.41f to 0.75f, 0.50f to 0.67f, 0.59f to 0.75f))
        )
    ),
    // 67. Crystal Cluster
    ColoringTemplate(
        id = "hard_crystals",
        emoji = "💎",
        titleTr = "Kristal Kümesi",
        titleEn = "Crystal Cluster",
        category = ColoringCategory.HARD,
        regions = listOf(
            bgRegion(Color(0xFFF1EFF7)),
            starR("sp1", 0.22f, 0.22f, 0.052f, 0.02f, 4),
            starR("sp2", 0.80f, 0.24f, 0.046f, 0.018f, 4),
            polyR("c1_l", listOf(0.12f to 0.76f, 0.16f to 0.46f, 0.26f to 0.42f, 0.32f to 0.76f)),
            polyR("c1_f", listOf(0.16f to 0.46f, 0.26f to 0.42f, 0.24f to 0.76f)),
            polyR("c2_r", listOf(0.68f to 0.76f, 0.74f to 0.40f, 0.86f to 0.46f, 0.88f to 0.76f)),
            polyR("c2_f", listOf(0.74f to 0.40f, 0.86f to 0.46f, 0.77f to 0.76f)),
            polyR("c3_m", listOf(0.26f to 0.80f, 0.32f to 0.28f, 0.45f to 0.20f, 0.48f to 0.80f)),
            polyR("c3_f", listOf(0.32f to 0.28f, 0.45f to 0.20f, 0.42f to 0.80f)),
            polyR("c4_m", listOf(0.50f to 0.80f, 0.56f to 0.18f, 0.69f to 0.29f, 0.72f to 0.80f)),
            polyR("c4_f", listOf(0.56f to 0.18f, 0.69f to 0.29f, 0.59f to 0.80f)),
            polyR("c5_c", listOf(0.39f to 0.84f, 0.49f to 0.36f, 0.61f to 0.44f, 0.62f to 0.84f)),
            polyR("c5_f", listOf(0.49f to 0.36f, 0.61f to 0.44f, 0.52f to 0.84f)),
            ovalR("base", 0.50f, 0.84f, 0.40f, 0.065f)
        )
    ),
    // 68. Sunburst Rosette
    ColoringTemplate(
        id = "hard_rosette",
        emoji = "🏵️",
        titleTr = "Gülbezek Roset",
        titleEn = "Sunburst Rosette",
        category = ColoringCategory.HARD,
        regions = buildList {
            add(bgRegion(Color(0xFFFAF5EC)))
            add(starR("r_back", 0.50f, 0.50f, 0.43f, 0.30f, 16))
            add(circleR("r_ring1", 0.50f, 0.50f, 0.33f))
            for (k in 0 until 12) {
                add(sectorR("rs_$k", 0.50f, 0.50f, 0.20f, 0.31f, k * 30f, 30f))
            }
            add(starR("r_mid", 0.50f, 0.50f, 0.22f, 0.14f, 12))
            add(circleR("r_in", 0.50f, 0.50f, 0.115f))
            add(starR("r_core", 0.50f, 0.50f, 0.095f, 0.048f, 8))
        }
    ),
    // 69. Labyrinth Squares
    ColoringTemplate(
        id = "hard_labyrinth",
        emoji = "🔲",
        titleTr = "Labirent Kareler",
        titleEn = "Labyrinth Grid",
        category = ColoringCategory.HARD,
        regions = buildList {
            add(bgRegion(Color(0xFFF3F2EE)))
            val sizes = listOf(0.84f, 0.72f, 0.60f, 0.48f, 0.36f, 0.24f, 0.12f)
            sizes.forEachIndexed { idx, s ->
                val pad = (1f - s) / 2f
                add(rectR("sq_$idx", pad, pad, 1f - pad, 1f - pad, 0.025f))
                if (idx % 2 == 1) {
                    add(
                        polyR(
                            "dm_$idx",
                            listOf(
                                0.50f to pad,
                                1f - pad to 0.50f,
                                0.50f to 1f - pad,
                                pad to 0.50f
                            )
                        )
                    )
                }
            }
            add(circleR("core", 0.50f, 0.50f, 0.045f))
        }
    ),
    // 70. Crescent Arch Mandala
    ColoringTemplate(
        id = "hard_moon_arch",
        emoji = "🌙",
        titleTr = "Ay Kemeri",
        titleEn = "Moon Phase Arch",
        category = ColoringCategory.HARD,
        regions = buildList {
            add(bgRegion(Color(0xFFEDF0F7)))
            add(archR("arch_o", 0.12f, 0.10f, 0.88f, 0.90f))
            add(archR("arch_m", 0.18f, 0.16f, 0.82f, 0.86f))
            add(circleR("p_top", 0.50f, 0.30f, 0.088f))
            add(circleR("p_l1", 0.32f, 0.42f, 0.06f))
            add(circleR("p_r1", 0.68f, 0.42f, 0.06f))
            add(circleR("p_l2", 0.27f, 0.58f, 0.048f))
            add(circleR("p_r2", 0.73f, 0.58f, 0.048f))
            add(starR("st_c", 0.50f, 0.54f, 0.11f, 0.048f, 8))
            add(circleR("st_dot", 0.50f, 0.54f, 0.04f))
            add(rectR("bar1", 0.22f, 0.70f, 0.48f, 0.82f, 0.015f))
            add(rectR("bar2", 0.52f, 0.70f, 0.78f, 0.82f, 0.015f))
        }
    ),
    // 71. Sacred Geometry Flower of Life
    ColoringTemplate(
        id = "hard_flower_life",
        emoji = "⚛️",
        titleTr = "Yaşam Çiçeği",
        titleEn = "Flower of Life",
        category = ColoringCategory.HARD,
        regions = buildList {
            add(bgRegion(Color(0xFFF3F6F5)))
            add(circleR("outer", 0.50f, 0.50f, 0.43f))
            for (k in 0 until 6) {
                val a = k * 60f * PI / 180.0
                add(circleR("c_o_$k", 0.50f + 0.22f * cos(a).toFloat(), 0.50f + 0.22f * sin(a).toFloat(), 0.17f))
            }
            add(circleR("c_mid", 0.50f, 0.50f, 0.19f))
            for (k in 0 until 6) {
                val a = (k * 60f + 30f) * PI / 180.0
                add(teardropR("fp_$k", 0.50f + 0.11f * cos(a).toFloat(), 0.50f + 0.11f * sin(a).toFloat(), 0.052f, k * 60f + 30f, 0.095f))
            }
            add(circleR("c_core", 0.50f, 0.50f, 0.058f))
        }
    ),
    // 72. Ornate Compass Star
    ColoringTemplate(
        id = "hard_ornate_compass",
        emoji = "🧭",
        titleTr = "Denizci Pusulası",
        titleEn = "Ornate Compass",
        category = ColoringCategory.HARD,
        regions = buildList {
            add(bgRegion(Color(0xFFF6F2E8)))
            add(circleR("bezel", 0.50f, 0.50f, 0.44f))
            for (k in 0 until 16) {
                add(sectorR("deg_$k", 0.50f, 0.50f, 0.36f, 0.42f, k * 22.5f, 22.5f))
            }
            add(circleR("dial", 0.50f, 0.50f, 0.35f))
            add(starR("rays16", 0.50f, 0.50f, 0.32f, 0.14f, 8, -22.5f))
            add(starR("rays8", 0.50f, 0.50f, 0.34f, 0.095f, 4, -45f))
            add(starR("main4", 0.50f, 0.50f, 0.36f, 0.088f, 4, -90f))
            add(circleR("hub_o", 0.50f, 0.50f, 0.072f))
            add(circleR("hub_i", 0.50f, 0.50f, 0.036f))
        }
    ),
    // 73. Layered Geometric Heart
    ColoringTemplate(
        id = "hard_geo_heart",
        emoji = "💝",
        titleTr = "Katmanlı Kalp",
        titleEn = "Layered Heart",
        category = ColoringCategory.HARD,
        regions = listOf(
            bgRegion(Color(0xFFFAF1F4)),
            starR("s1", 0.18f, 0.20f, 0.055f, 0.022f, 5),
            starR("s2", 0.82f, 0.20f, 0.055f, 0.022f, 5),
            starR("s3", 0.18f, 0.80f, 0.05f, 0.02f, 5),
            starR("s4", 0.82f, 0.80f, 0.05f, 0.02f, 5),
            heartR("h1", 0.50f, 0.52f, 0.72f),
            heartR("h2", 0.50f, 0.52f, 0.58f),
            heartR("h3", 0.50f, 0.52f, 0.44f),
            heartR("h4", 0.50f, 0.52f, 0.31f),
            heartR("h5", 0.50f, 0.52f, 0.19f),
            circleR("h_dot", 0.50f, 0.50f, 0.048f)
        )
    ),
    // 74. Radial Sun Tiles
    ColoringTemplate(
        id = "hard_radial_mosaic",
        emoji = "🌅",
        titleTr = "Güneş Mozaik",
        titleEn = "Radial Mosaic",
        category = ColoringCategory.HARD,
        regions = buildList {
            add(bgRegion(Color(0xFFFAF4EB)))
            for (k in 0 until 16) {
                add(sectorR("rm1_$k", 0.50f, 0.50f, 0.31f, 0.43f, k * 22.5f, 22.5f))
            }
            for (k in 0 until 16) {
                add(sectorR("rm2_$k", 0.50f, 0.50f, 0.19f, 0.31f, k * 22.5f + 11.25f, 22.5f))
            }
            for (k in 0 until 8) {
                add(sectorR("rm3_$k", 0.50f, 0.50f, 0.09f, 0.19f, k * 45f, 45f))
            }
            add(circleR("rm_core", 0.50f, 0.50f, 0.09f))
        }
    )
)
