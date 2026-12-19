package com.example.ui.screens.coloring

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

fun buildColoringCatalogPart1(): List<ColoringTemplate> = listOf(
    // ── WINTER (9) ────────────────────────────────────────────────────────────────────────
    // 1. Cozy Penguin
    ColoringTemplate(
        id = "penguin",
        emoji = "🐧",
        titleTr = "Penguen",
        titleEn = "Penguin",
        category = ColoringCategory.WINTER,
        regions = listOf(
            bgRegion(Color(0xFFF3F6F9)),
            waveHillR("snow_hill", 0.78f, 0.70f, 0.78f),
            ovalR("foot_l", 0.39f, 0.80f, 0.08f, 0.042f),
            ovalR("foot_r", 0.61f, 0.80f, 0.08f, 0.042f),
            ovalR("flipper_l", 0.25f, 0.59f, 0.085f, 0.14f),
            ovalR("flipper_r", 0.75f, 0.59f, 0.085f, 0.14f),
            ovalR("body", 0.50f, 0.55f, 0.24f, 0.26f),
            ovalR("belly", 0.50f, 0.62f, 0.165f, 0.16f),
            ovalR("face", 0.50f, 0.39f, 0.16f, 0.105f),
            ovalR("cheek_l", 0.39f, 0.42f, 0.036f, 0.022f),
            ovalR("cheek_r", 0.61f, 0.42f, 0.036f, 0.022f),
            polyR("beak", listOf(0.45f to 0.40f, 0.55f to 0.40f, 0.50f to 0.46f)),
            rectR("scarf_tail", 0.56f, 0.51f, 0.65f, 0.68f, 0.025f),
            rectR("scarf", 0.31f, 0.47f, 0.69f, 0.54f, 0.035f),
            semiCircleTopR("beanie", 0.31f, 0.15f, 0.69f, 0.43f),
            rectR("beanie_brim", 0.29f, 0.26f, 0.71f, 0.31f, 0.025f),
            circleR("pom", 0.50f, 0.135f, 0.048f)
        ),
        details = { w, h, ink, _ ->
            drawCircle(ink, radius = w * 0.022f, center = Offset(w * 0.425f, h * 0.375f))
            drawCircle(ink, radius = w * 0.022f, center = Offset(w * 0.575f, h * 0.375f))
            drawCircle(Color.White, radius = w * 0.008f, center = Offset(w * 0.432f, h * 0.368f))
            drawCircle(Color.White, radius = w * 0.008f, center = Offset(w * 0.582f, h * 0.368f))
        }
    ),
    // 2. Baby Penguin
    ColoringTemplate(
        id = "baby_penguin",
        emoji = "🐣",
        titleTr = "Yavru Penguen",
        titleEn = "Baby Penguin",
        category = ColoringCategory.WINTER,
        regions = listOf(
            bgRegion(Color(0xFFF6F4EE)),
            waveHillR("ground", 0.80f, 0.76f, 0.80f),
            ovalR("foot_l", 0.41f, 0.80f, 0.065f, 0.035f),
            ovalR("foot_r", 0.59f, 0.80f, 0.065f, 0.035f),
            ovalR("wing_l", 0.31f, 0.57f, 0.07f, 0.11f),
            ovalR("wing_r", 0.69f, 0.53f, 0.07f, 0.11f),
            ovalR("body", 0.50f, 0.60f, 0.19f, 0.20f),
            ovalR("belly", 0.50f, 0.64f, 0.13f, 0.13f),
            circleR("head", 0.50f, 0.36f, 0.165f),
            ovalR("face", 0.50f, 0.39f, 0.12f, 0.095f),
            polyR("beak", listOf(0.46f to 0.39f, 0.54f to 0.39f, 0.50f to 0.44f)),
            circleR("bowtie_l", 0.45f, 0.495f, 0.036f),
            circleR("bowtie_r", 0.55f, 0.495f, 0.036f),
            circleR("bowtie_c", 0.50f, 0.495f, 0.022f),
            starR("star", 0.78f, 0.22f, 0.065f, 0.028f, 5)
        ),
        details = { w, h, ink, _ ->
            drawCircle(ink, radius = w * 0.02f, center = Offset(w * 0.44f, h * 0.36f))
            drawCircle(ink, radius = w * 0.02f, center = Offset(w * 0.56f, h * 0.36f))
            drawCircle(Color.White, radius = w * 0.007f, center = Offset(w * 0.446f, h * 0.354f))
            drawCircle(Color.White, radius = w * 0.007f, center = Offset(w * 0.566f, h * 0.354f))
        }
    ),
    // 3. Igloo
    ColoringTemplate(
        id = "igloo",
        emoji = "🧊",
        titleTr = "İglo",
        titleEn = "Igloo",
        category = ColoringCategory.WINTER,
        regions = listOf(
            bgRegion(Color(0xFFEEF4F9)),
            circleR("moon", 0.78f, 0.22f, 0.085f),
            starR("star1", 0.22f, 0.20f, 0.042f, 0.018f, 5),
            starR("star2", 0.35f, 0.14f, 0.028f, 0.012f, 5),
            waveHillR("snow", 0.72f, 0.65f, 0.72f),
            semiCircleTopR("dome", 0.16f, 0.32f, 0.84f, 1.00f),
            archR("tunnel", 0.39f, 0.53f, 0.61f, 0.73f),
            archR("door", 0.43f, 0.57f, 0.57f, 0.73f)
        ),
        details = { w, h, ink, sw ->
            // Clean brick lines only inside dome surface
            listOf(0.45f, 0.56f).forEach { y ->
                val dx = when {
                    y < 0.46f -> 0.26f
                    else -> 0.32f
                }
                drawLine(ink, Offset(w * (0.5f - dx), h * y), Offset(w * (0.5f + dx), h * y), strokeWidth = sw * 0.75f, cap = StrokeCap.Round)
            }
            drawLine(ink, Offset(w * 0.50f, h * 0.32f), Offset(w * 0.50f, h * 0.45f), strokeWidth = sw * 0.75f)
            drawLine(ink, Offset(w * 0.36f, h * 0.45f), Offset(w * 0.36f, h * 0.56f), strokeWidth = sw * 0.75f)
            drawLine(ink, Offset(w * 0.64f, h * 0.45f), Offset(w * 0.64f, h * 0.56f), strokeWidth = sw * 0.75f)
        }
    ),
    // 4. Snowman
    ColoringTemplate(
        id = "snowman",
        emoji = "⛄",
        titleTr = "Kardan Adam",
        titleEn = "Snowman",
        category = ColoringCategory.WINTER,
        regions = listOf(
            bgRegion(Color(0xFFF1F5F8)),
            waveHillR("ground", 0.82f, 0.78f, 0.82f),
            circleR("bottom", 0.50f, 0.71f, 0.165f),
            circleR("middle", 0.50f, 0.50f, 0.125f),
            rectR("scarf_tail", 0.54f, 0.40f, 0.62f, 0.57f, 0.025f),
            rectR("scarf", 0.36f, 0.38f, 0.64f, 0.44f, 0.03f),
            circleR("head", 0.50f, 0.31f, 0.10f),
            rectR("hat_brim", 0.35f, 0.21f, 0.65f, 0.245f, 0.015f),
            rectR("hat_band", 0.40f, 0.18f, 0.60f, 0.215f, 0.008f),
            rectR("hat_top", 0.40f, 0.09f, 0.60f, 0.185f, 0.015f),
            polyR("nose", listOf(0.50f to 0.305f, 0.63f to 0.32f, 0.50f to 0.338f)),
            circleR("btn1", 0.50f, 0.485f, 0.018f),
            circleR("btn2", 0.50f, 0.545f, 0.018f),
            circleR("btn3", 0.50f, 0.68f, 0.020f),
            circleR("btn4", 0.50f, 0.745f, 0.020f)
        ),
        details = { w, h, ink, sw ->
            drawCircle(ink, radius = w * 0.015f, center = Offset(w * 0.46f, h * 0.29f))
            drawCircle(ink, radius = w * 0.015f, center = Offset(w * 0.54f, h * 0.29f))
            // Twig arms
            drawLine(ink, Offset(w * 0.375f, h * 0.50f), Offset(w * 0.22f, h * 0.42f), strokeWidth = sw * 1.1f, cap = StrokeCap.Round)
            drawLine(ink, Offset(w * 0.27f, h * 0.45f), Offset(w * 0.24f, h * 0.39f), strokeWidth = sw * 0.85f, cap = StrokeCap.Round)
            drawLine(ink, Offset(w * 0.625f, h * 0.50f), Offset(w * 0.78f, h * 0.42f), strokeWidth = sw * 1.1f, cap = StrokeCap.Round)
            drawLine(ink, Offset(w * 0.73f, h * 0.45f), Offset(w * 0.76f, h * 0.39f), strokeWidth = sw * 0.85f, cap = StrokeCap.Round)
        }
    ),
    // 5. Snowflake Crystal
    ColoringTemplate(
        id = "snowflake",
        emoji = "❄️",
        titleTr = "Kar Tanesi",
        titleEn = "Snowflake",
        category = ColoringCategory.WINTER,
        regions = buildList {
            add(bgRegion(Color(0xFFEDF3F8)))
            for (i in 0 until 6) {
                val a = i * 60f - 90f
                val rad = a * PI / 180.0
                add(teardropR("tip_$i", 0.5f + 0.30f * cos(rad).toFloat(), 0.5f + 0.30f * sin(rad).toFloat(), 0.055f, a, 0.11f))
                add(teardropR("arm_$i", 0.5f + 0.18f * cos(rad).toFloat(), 0.5f + 0.18f * sin(rad).toFloat(), 0.048f, a + 180f, 0.085f))
            }
            add(hexR("hex_mid", 0.5f, 0.5f, 0.145f, 30f))
            add(hexR("hex_core", 0.5f, 0.5f, 0.075f, 0f))
        }
    ),
    // 6. Winter Mitten
    ColoringTemplate(
        id = "mitten",
        emoji = "🧤",
        titleTr = "Kış Eldiveni",
        titleEn = "Winter Mitten",
        category = ColoringCategory.WINTER,
        regions = listOf(
            bgRegion(Color(0xFFF7F2EC)),
            ovalR("thumb", 0.65f, 0.53f, 0.095f, 0.135f),
            archR("body", 0.27f, 0.16f, 0.67f, 0.72f),
            rectR("stripe_top", 0.27f, 0.38f, 0.67f, 0.46f, 0.01f),
            rectR("stripe_bot", 0.27f, 0.52f, 0.67f, 0.59f, 0.01f),
            rectR("cuff", 0.25f, 0.70f, 0.69f, 0.85f, 0.035f),
            heartR("heart", 0.47f, 0.29f, 0.095f)
        ),
        details = { w, h, ink, sw ->
            for (x in listOf(0.33f, 0.40f, 0.47f, 0.54f, 0.61f)) {
                drawLine(ink, Offset(w * x, h * 0.715f), Offset(w * x, h * 0.835f), strokeWidth = sw * 0.75f, cap = StrokeCap.Round)
            }
        }
    ),
    // 7. Knit Beanie
    ColoringTemplate(
        id = "beanie",
        emoji = "🧶",
        titleTr = "Örgü Bere",
        titleEn = "Knit Beanie",
        category = ColoringCategory.WINTER,
        regions = listOf(
            bgRegion(Color(0xFFF5F1EB)),
            circleR("pom", 0.50f, 0.18f, 0.09f),
            semiCircleTopR("crown", 0.19f, 0.23f, 0.81f, 1.00f),
            rectR("band1", 0.22f, 0.43f, 0.78f, 0.52f, 0.01f),
            rectR("band2", 0.20f, 0.52f, 0.80f, 0.62f, 0.01f),
            rectR("cuff", 0.15f, 0.62f, 0.85f, 0.80f, 0.045f),
            starR("star", 0.50f, 0.34f, 0.055f, 0.025f, 5)
        ),
        details = { w, h, ink, sw ->
            for (i in 0 until 7) {
                val x = 0.22f + i * 0.093f
                drawLine(ink, Offset(w * x, h * 0.64f), Offset(w * x, h * 0.78f), strokeWidth = sw * 0.75f, cap = StrokeCap.Round)
            }
        }
    ),
    // 8. Snowy Pine Tree
    ColoringTemplate(
        id = "pine_tree",
        emoji = "🌲",
        titleTr = "Karlı Çam",
        titleEn = "Snowy Pine",
        category = ColoringCategory.WINTER,
        regions = listOf(
            bgRegion(Color(0xFFF0F5F4)),
            waveHillR("ground", 0.82f, 0.77f, 0.82f),
            rectR("trunk", 0.43f, 0.69f, 0.57f, 0.84f, 0.015f),
            polyR("tier3", listOf(0.50f to 0.40f, 0.19f to 0.72f, 0.81f to 0.72f)),
            polyR("tier2", listOf(0.50f to 0.27f, 0.25f to 0.55f, 0.75f to 0.55f)),
            polyR("tier1", listOf(0.50f to 0.15f, 0.32f to 0.39f, 0.68f to 0.39f)),
            starR("star", 0.50f, 0.13f, 0.068f, 0.03f, 5),
            circleR("orn1", 0.41f, 0.48f, 0.032f),
            circleR("orn2", 0.59f, 0.48f, 0.032f),
            circleR("orn3", 0.34f, 0.65f, 0.035f),
            circleR("orn4", 0.50f, 0.61f, 0.035f),
            circleR("orn5", 0.66f, 0.65f, 0.035f)
        )
    ),
    // 9. Penguin on Ice Floe
    ColoringTemplate(
        id = "ice_floe",
        emoji = "🌊",
        titleTr = "Buzda Penguen",
        titleEn = "Ice Floe",
        category = ColoringCategory.WINTER,
        regions = listOf(
            bgRegion(Color(0xFFEAF3FA)),
            circleR("sun", 0.22f, 0.22f, 0.095f),
            cloudR("cloud", 0.70f, 0.24f, 0.095f),
            waveHillR("sea", 0.68f, 0.64f, 0.68f),
            ovalR("floe", 0.50f, 0.70f, 0.34f, 0.075f),
            ovalR("p_body", 0.50f, 0.53f, 0.13f, 0.17f),
            ovalR("p_belly", 0.50f, 0.57f, 0.088f, 0.11f),
            circleR("p_head", 0.50f, 0.37f, 0.095f),
            polyR("p_beak", listOf(0.47f to 0.38f, 0.53f to 0.38f, 0.50f to 0.42f)),
            ovalR("p_flag_pole", 0.70f, 0.54f, 0.012f, 0.16f),
            polyR("p_flag", listOf(0.71f to 0.39f, 0.84f to 0.43f, 0.71f to 0.48f))
        ),
        details = { w, h, ink, _ ->
            drawCircle(ink, radius = w * 0.014f, center = Offset(w * 0.468f, h * 0.355f))
            drawCircle(ink, radius = w * 0.014f, center = Offset(w * 0.532f, h * 0.355f))
        }
    ),

    // ── NATURE (9) ────────────────────────────────────────────────────────────────────────
    // 10. Potted Daisy
    ColoringTemplate(
        id = "flower",
        emoji = "🌼",
        titleTr = "Saksıda Papatya",
        titleEn = "Potted Daisy",
        category = ColoringCategory.NATURE,
        regions = buildList {
            add(bgRegion(Color(0xFFF6F3EB)))
            add(rectR("stem", 0.475f, 0.42f, 0.525f, 0.68f, 0.015f))
            add(teardropR("leaf_l", 0.39f, 0.56f, 0.052f, 200f, 0.12f))
            add(teardropR("leaf_r", 0.61f, 0.53f, 0.052f, -20f, 0.12f))
            for (k in 0 until 8) {
                val a = k * 45f
                val rad = a * PI / 180.0
                add(ovalR("petal_$k", 0.50f + 0.155f * cos(rad).toFloat(), 0.31f + 0.155f * sin(rad).toFloat(), 0.072f, 0.072f))
            }
            add(circleR("center", 0.50f, 0.31f, 0.095f))
            add(polyR("pot", listOf(0.33f to 0.68f, 0.67f to 0.68f, 0.61f to 0.89f, 0.39f to 0.89f)))
            add(rectR("pot_rim", 0.29f, 0.64f, 0.71f, 0.70f, 0.025f))
        }
    ),
    // 11. Tulip Trio
    ColoringTemplate(
        id = "tulips",
        emoji = "🌷",
        titleTr = "Üçlü Lale",
        titleEn = "Tulip Trio",
        category = ColoringCategory.NATURE,
        regions = listOf(
            bgRegion(Color(0xFFF8F4EE)),
            rectR("stem_l", 0.29f, 0.44f, 0.33f, 0.83f, 0.015f),
            rectR("stem_c", 0.48f, 0.36f, 0.52f, 0.83f, 0.015f),
            rectR("stem_r", 0.67f, 0.44f, 0.71f, 0.83f, 0.015f),
            teardropR("leaf_l", 0.22f, 0.69f, 0.055f, -55f, 0.16f),
            teardropR("leaf_r", 0.78f, 0.69f, 0.055f, 235f, 0.16f),
            polyR("tulip_l", listOf(0.22f to 0.33f, 0.27f to 0.40f, 0.31f to 0.31f, 0.35f to 0.40f, 0.40f to 0.33f, 0.38f to 0.48f, 0.24f to 0.48f)),
            polyR("tulip_c", listOf(0.40f to 0.22f, 0.46f to 0.30f, 0.50f to 0.19f, 0.54f to 0.30f, 0.60f to 0.22f, 0.58f to 0.39f, 0.42f to 0.39f)),
            polyR("tulip_r", listOf(0.60f to 0.33f, 0.65f to 0.40f, 0.69f to 0.31f, 0.73f to 0.40f, 0.78f to 0.33f, 0.76f to 0.48f, 0.62f to 0.48f)),
            rectR("ribbon", 0.33f, 0.71f, 0.67f, 0.77f, 0.025f)
        )
    ),
    // 12. Sunflower
    ColoringTemplate(
        id = "sunflower",
        emoji = "🌻",
        titleTr = "Ayçiçeği",
        titleEn = "Sunflower",
        category = ColoringCategory.NATURE,
        regions = buildList {
            add(bgRegion(Color(0xFFFAF6E8)))
            add(rectR("stem", 0.47f, 0.62f, 0.53f, 0.91f, 0.015f))
            add(teardropR("leaf_l", 0.37f, 0.78f, 0.055f, 195f, 0.13f))
            add(teardropR("leaf_r", 0.63f, 0.75f, 0.055f, -15f, 0.13f))
            for (k in 0 until 12) {
                val a = k * 30f
                val rad = a * PI / 180.0
                add(teardropR("sp_$k", 0.50f + 0.21f * cos(rad).toFloat(), 0.41f + 0.21f * sin(rad).toFloat(), 0.055f, a, 0.115f))
            }
            add(circleR("seed_ring", 0.50f, 0.41f, 0.175f))
            add(circleR("seed_inner", 0.50f, 0.41f, 0.115f))
        }
    ),
    // 13. Cactus in Pot
    ColoringTemplate(
        id = "cactus",
        emoji = "🌵",
        titleTr = "Saksıda Kaktüs",
        titleEn = "Potted Cactus",
        category = ColoringCategory.NATURE,
        regions = listOf(
            bgRegion(Color(0xFFF6F2E9)),
            archR("arm_l", 0.23f, 0.33f, 0.35f, 0.53f),
            rectR("arm_l_bridge", 0.27f, 0.47f, 0.44f, 0.55f, 0.02f),
            archR("arm_r", 0.65f, 0.28f, 0.77f, 0.49f),
            rectR("arm_r_bridge", 0.56f, 0.43f, 0.73f, 0.51f, 0.02f),
            archR("trunk", 0.40f, 0.18f, 0.60f, 0.65f),
            circleR("blossom", 0.50f, 0.17f, 0.052f),
            polyR("pot", listOf(0.30f to 0.67f, 0.70f to 0.67f, 0.63f to 0.89f, 0.37f to 0.89f)),
            rectR("pot_rim", 0.26f, 0.62f, 0.74f, 0.69f, 0.025f),
            rectR("pot_band", 0.325f, 0.75f, 0.675f, 0.81f, 0.01f)
        ),
        details = { w, h, ink, sw ->
            for (y in listOf(0.30f, 0.40f, 0.50f)) {
                drawLine(ink, Offset(w * 0.46f, h * y), Offset(w * 0.46f, h * (y + 0.03f)), strokeWidth = sw * 0.7f, cap = StrokeCap.Round)
                drawLine(ink, Offset(w * 0.54f, h * y), Offset(w * 0.54f, h * (y + 0.03f)), strokeWidth = sw * 0.7f, cap = StrokeCap.Round)
            }
        }
    ),
    // 14. Mushroom House
    ColoringTemplate(
        id = "mushroom",
        emoji = "🍄",
        titleTr = "Mantar Ev",
        titleEn = "Mushroom House",
        category = ColoringCategory.NATURE,
        regions = listOf(
            bgRegion(Color(0xFFF3F6F0)),
            waveHillR("grass", 0.81f, 0.76f, 0.81f),
            rectR("stalk", 0.31f, 0.48f, 0.69f, 0.82f, 0.06f),
            archR("door", 0.43f, 0.63f, 0.57f, 0.82f),
            circleR("window", 0.50f, 0.56f, 0.048f),
            semiCircleTopR("cap", 0.14f, 0.16f, 0.86f, 0.84f),
            circleR("spot1", 0.32f, 0.36f, 0.058f),
            circleR("spot2", 0.51f, 0.28f, 0.068f),
            circleR("spot3", 0.69f, 0.38f, 0.052f),
            circleR("spot4", 0.58f, 0.43f, 0.038f),
            circleR("spot5", 0.39f, 0.44f, 0.032f)
        )
    ),
    // 15. Botanical Leaf
    ColoringTemplate(
        id = "leaf",
        emoji = "🍃",
        titleTr = "Yaprak",
        titleEn = "Botanical Leaf",
        category = ColoringCategory.NATURE,
        regions = listOf(
            bgRegion(Color(0xFFF2F6F2)),
            rectR("stem", 0.485f, 0.72f, 0.515f, 0.90f, 0.01f),
            teardropR("leaf_outer", 0.50f, 0.52f, 0.25f, -90f, 0.38f),
            teardropR("leaf_inner", 0.50f, 0.55f, 0.145f, -90f, 0.24f),
            circleR("dew1", 0.37f, 0.45f, 0.032f),
            circleR("dew2", 0.64f, 0.53f, 0.025f)
        ),
        details = { w, h, ink, sw ->
            drawLine(ink, Offset(w * 0.50f, h * 0.23f), Offset(w * 0.50f, h * 0.76f), strokeWidth = sw * 0.9f, cap = StrokeCap.Round)
            listOf(0.38f, 0.48f, 0.58f).forEach { y ->
                drawLine(ink, Offset(w * 0.50f, h * y), Offset(w * 0.37f, h * (y - 0.05f)), strokeWidth = sw * 0.75f, cap = StrokeCap.Round)
                drawLine(ink, Offset(w * 0.50f, h * y), Offset(w * 0.63f, h * (y - 0.05f)), strokeWidth = sw * 0.75f, cap = StrokeCap.Round)
            }
        }
    ),
    // 16. Lotus Flower
    ColoringTemplate(
        id = "lotus",
        emoji = "🪷",
        titleTr = "Nilüfer",
        titleEn = "Lotus Flower",
        category = ColoringCategory.NATURE,
        regions = listOf(
            bgRegion(Color(0xFFEEF5F6)),
            ovalR("pad", 0.50f, 0.74f, 0.35f, 0.095f),
            teardropR("p_far_l", 0.31f, 0.57f, 0.075f, 198f, 0.19f),
            teardropR("p_far_r", 0.69f, 0.57f, 0.075f, -18f, 0.19f),
            teardropR("p_mid_l", 0.38f, 0.52f, 0.088f, 228f, 0.22f),
            teardropR("p_mid_r", 0.62f, 0.52f, 0.088f, -48f, 0.22f),
            teardropR("p_center", 0.50f, 0.47f, 0.115f, -90f, 0.26f),
            ovalR("base_l", 0.42f, 0.64f, 0.095f, 0.055f),
            ovalR("base_r", 0.58f, 0.64f, 0.095f, 0.055f)
        )
    ),
    // 17. Bonsai Tree
    ColoringTemplate(
        id = "bonsai",
        emoji = "🌳",
        titleTr = "Bonsai Ağacı",
        titleEn = "Bonsai Tree",
        category = ColoringCategory.NATURE,
        regions = listOf(
            bgRegion(Color(0xFFF6F4EE)),
            polyR("trunk", listOf(0.45f to 0.70f, 0.55f to 0.70f, 0.58f to 0.52f, 0.64f to 0.42f, 0.57f to 0.38f, 0.50f to 0.49f, 0.39f to 0.44f, 0.35f to 0.49f, 0.47f to 0.56f)),
            cloudR("canopy_top", 0.56f, 0.28f, 0.16f),
            cloudR("canopy_l", 0.30f, 0.40f, 0.125f),
            cloudR("canopy_r", 0.72f, 0.40f, 0.115f),
            polyR("tray", listOf(0.24f to 0.71f, 0.76f to 0.71f, 0.70f to 0.85f, 0.30f to 0.85f)),
            rectR("tray_rim", 0.20f, 0.67f, 0.80f, 0.725f, 0.02f),
            rectR("foot_l", 0.33f, 0.85f, 0.41f, 0.89f, 0.01f),
            rectR("foot_r", 0.59f, 0.85f, 0.67f, 0.89f, 0.01f)
        )
    ),
    // 18. Cherry Blossom
    ColoringTemplate(
        id = "sakura",
        emoji = "🌸",
        titleTr = "Kiraz Çiçeği",
        titleEn = "Cherry Blossom",
        category = ColoringCategory.NATURE,
        regions = buildList {
            add(bgRegion(Color(0xFFFAF1F3)))
            // Clean 5-petal sakura bloom centered
            for (k in 0 until 5) {
                val a = k * 72f - 90f
                val rad = a * PI / 180.0
                add(ovalR("sak_$k", 0.50f + 0.18f * cos(rad).toFloat(), 0.48f + 0.18f * sin(rad).toFloat(), 0.125f, 0.125f))
            }
            add(circleR("core", 0.50f, 0.48f, 0.088f))
            // Tiny floating buds in corners
            add(circleR("bud1", 0.20f, 0.22f, 0.048f))
            add(circleR("bud2", 0.80f, 0.26f, 0.042f))
            add(circleR("bud3", 0.22f, 0.78f, 0.042f))
            add(circleR("bud4", 0.80f, 0.77f, 0.048f))
        },
        details = { w, h, ink, sw ->
            for (k in 0 until 5) {
                val a = (k * 72f - 90f) * PI / 180.0
                drawLine(
                    ink,
                    Offset(w * 0.50f, h * 0.48f),
                    Offset(w * (0.50f + 0.11f * cos(a).toFloat()), h * (0.48f + 0.11f * sin(a).toFloat())),
                    strokeWidth = sw * 0.6f,
                    cap = StrokeCap.Round
                )
            }
        }
    ),

    // ── ANIMALS (9) ───────────────────────────────────────────────────────────────────────
    // 19. Gentle Butterfly
    ColoringTemplate(
        id = "butterfly",
        emoji = "🦋",
        titleTr = "Kelebek",
        titleEn = "Butterfly",
        category = ColoringCategory.ANIMALS,
        regions = listOf(
            bgRegion(Color(0xFFF7F4EE)),
            ovalR("wing_ll", 0.34f, 0.62f, 0.155f, 0.145f),
            ovalR("wing_lr", 0.66f, 0.62f, 0.155f, 0.145f),
            ovalR("wing_ul", 0.30f, 0.37f, 0.205f, 0.165f),
            ovalR("wing_ur", 0.70f, 0.37f, 0.205f, 0.165f),
            circleR("spot_ul", 0.26f, 0.35f, 0.068f),
            circleR("spot_ur", 0.74f, 0.35f, 0.068f),
            circleR("spot_ll", 0.32f, 0.64f, 0.052f),
            circleR("spot_lr", 0.68f, 0.64f, 0.052f),
            ovalR("body", 0.50f, 0.53f, 0.048f, 0.205f),
            circleR("head", 0.50f, 0.28f, 0.055f)
        ),
        details = { w, h, ink, sw ->
            drawLine(ink, Offset(w * 0.48f, h * 0.23f), Offset(w * 0.40f, h * 0.13f), strokeWidth = sw * 0.9f, cap = StrokeCap.Round)
            drawLine(ink, Offset(w * 0.52f, h * 0.23f), Offset(w * 0.60f, h * 0.13f), strokeWidth = sw * 0.9f, cap = StrokeCap.Round)
            drawCircle(ink, radius = w * 0.017f, center = Offset(w * 0.40f, h * 0.13f))
            drawCircle(ink, radius = w * 0.017f, center = Offset(w * 0.60f, h * 0.13f))
        }
    ),
    // 20. Cozy Cat
    ColoringTemplate(
        id = "cat",
        emoji = "🐱",
        titleTr = "Sevimli Kedi",
        titleEn = "Cozy Cat",
        category = ColoringCategory.ANIMALS,
        regions = listOf(
            bgRegion(Color(0xFFF9F4EC)),
            ovalR("tail", 0.73f, 0.69f, 0.11f, 0.055f),
            ovalR("body", 0.50f, 0.68f, 0.19f, 0.19f),
            ovalR("tummy", 0.50f, 0.72f, 0.11f, 0.115f),
            polyR("ear_l", listOf(0.32f to 0.34f, 0.34f to 0.14f, 0.46f to 0.25f)),
            polyR("ear_r", listOf(0.68f to 0.34f, 0.66f to 0.14f, 0.54f to 0.25f)),
            ovalR("head", 0.50f, 0.39f, 0.21f, 0.165f),
            ovalR("collar", 0.50f, 0.545f, 0.12f, 0.032f),
            circleR("bell", 0.50f, 0.58f, 0.032f),
            polyR("nose", listOf(0.47f to 0.40f, 0.53f to 0.40f, 0.50f to 0.435f))
        ),
        details = { w, h, ink, sw ->
            drawCircle(ink, radius = w * 0.020f, center = Offset(w * 0.42f, h * 0.37f))
            drawCircle(ink, radius = w * 0.020f, center = Offset(w * 0.58f, h * 0.37f))
            // Whiskers
            drawLine(ink, Offset(w * 0.35f, h * 0.42f), Offset(w * 0.22f, h * 0.40f), strokeWidth = sw * 0.75f, cap = StrokeCap.Round)
            drawLine(ink, Offset(w * 0.35f, h * 0.45f), Offset(w * 0.22f, h * 0.47f), strokeWidth = sw * 0.75f, cap = StrokeCap.Round)
            drawLine(ink, Offset(w * 0.65f, h * 0.42f), Offset(w * 0.78f, h * 0.40f), strokeWidth = sw * 0.75f, cap = StrokeCap.Round)
            drawLine(ink, Offset(w * 0.65f, h * 0.45f), Offset(w * 0.78f, h * 0.47f), strokeWidth = sw * 0.75f, cap = StrokeCap.Round)
        }
    ),
    // 21. Sleepy Owl
    ColoringTemplate(
        id = "owl",
        emoji = "🦉",
        titleTr = "Uykucu Baykuş",
        titleEn = "Sleepy Owl",
        category = ColoringCategory.ANIMALS,
        regions = listOf(
            bgRegion(Color(0xFFF1F0F6)),
            rectR("branch", 0.10f, 0.79f, 0.90f, 0.855f, 0.03f),
            ovalR("wing_l", 0.28f, 0.56f, 0.088f, 0.165f),
            ovalR("wing_r", 0.72f, 0.56f, 0.088f, 0.165f),
            ovalR("body", 0.50f, 0.54f, 0.22f, 0.26f),
            ovalR("belly", 0.50f, 0.62f, 0.145f, 0.155f),
            polyR("tuft_l", listOf(0.32f to 0.33f, 0.30f to 0.17f, 0.43f to 0.27f)),
            polyR("tuft_r", listOf(0.68f to 0.33f, 0.70f to 0.17f, 0.57f to 0.27f)),
            circleR("eye_l", 0.405f, 0.39f, 0.088f),
            circleR("eye_r", 0.595f, 0.39f, 0.088f),
            polyR("beak", listOf(0.46f to 0.435f, 0.54f to 0.435f, 0.50f to 0.51f)),
            ovalR("foot_l", 0.41f, 0.80f, 0.048f, 0.03f),
            ovalR("foot_r", 0.59f, 0.80f, 0.048f, 0.03f)
        ),
        details = { w, h, ink, sw ->
            drawArc(ink, 0f, 180f, false, topLeft = Offset(w * 0.36f, h * 0.365f), size = androidx.compose.ui.geometry.Size(w * 0.09f, h * 0.05f), style = Stroke(sw, cap = StrokeCap.Round))
            drawArc(ink, 0f, 180f, false, topLeft = Offset(w * 0.55f, h * 0.365f), size = androidx.compose.ui.geometry.Size(w * 0.09f, h * 0.05f), style = Stroke(sw, cap = StrokeCap.Round))
        }
    ),
    // 22. Little Fox
    ColoringTemplate(
        id = "fox",
        emoji = "🦊",
        titleTr = "Küçük Tilki",
        titleEn = "Little Fox",
        category = ColoringCategory.ANIMALS,
        regions = listOf(
            bgRegion(Color(0xFFFAF2EB)),
            ovalR("tail", 0.73f, 0.68f, 0.125f, 0.068f),
            ovalR("tail_tip", 0.81f, 0.68f, 0.052f, 0.045f),
            ovalR("body", 0.49f, 0.68f, 0.17f, 0.18f),
            ovalR("chest", 0.49f, 0.68f, 0.105f, 0.135f),
            polyR("ear_l", listOf(0.27f to 0.35f, 0.25f to 0.12f, 0.43f to 0.25f)),
            polyR("ear_r", listOf(0.71f to 0.35f, 0.73f to 0.12f, 0.55f to 0.25f)),
            polyR("head", listOf(0.49f to 0.22f, 0.24f to 0.39f, 0.49f to 0.55f, 0.74f to 0.39f)),
            polyR("cheek_l", listOf(0.24f to 0.39f, 0.49f to 0.55f, 0.38f to 0.43f)),
            polyR("cheek_r", listOf(0.74f to 0.39f, 0.49f to 0.55f, 0.60f to 0.43f)),
            circleR("nose", 0.49f, 0.535f, 0.032f)
        ),
        details = { w, h, ink, _ ->
            drawCircle(ink, radius = w * 0.019f, center = Offset(w * 0.39f, h * 0.37f))
            drawCircle(ink, radius = w * 0.019f, center = Offset(w * 0.59f, h * 0.37f))
        }
    ),
    // 23. Happy Whale
    ColoringTemplate(
        id = "whale",
        emoji = "🐳",
        titleTr = "Mutlu Balina",
        titleEn = "Happy Whale",
        category = ColoringCategory.ANIMALS,
        regions = listOf(
            bgRegion(Color(0xFFEAF4F9)),
            waveHillR("waves", 0.70f, 0.65f, 0.70f),
            teardropR("spout_l", 0.45f, 0.24f, 0.038f, 225f, 0.09f),
            teardropR("spout_r", 0.55f, 0.24f, 0.038f, -45f, 0.09f),
            polyR("tail_l", listOf(0.76f to 0.54f, 0.87f to 0.42f, 0.84f to 0.54f)),
            polyR("tail_r", listOf(0.76f to 0.54f, 0.90f to 0.59f, 0.82f to 0.63f)),
            ovalR("body", 0.48f, 0.55f, 0.31f, 0.185f),
            ovalR("belly", 0.42f, 0.635f, 0.21f, 0.088f),
            ovalR("fin", 0.49f, 0.645f, 0.078f, 0.045f)
        ),
        details = { w, h, ink, sw ->
            drawCircle(ink, radius = w * 0.019f, center = Offset(w * 0.30f, h * 0.52f))
            drawArc(ink, 20f, 140f, false, topLeft = Offset(w * 0.23f, h * 0.57f), size = androidx.compose.ui.geometry.Size(w * 0.13f, h * 0.055f), style = Stroke(sw * 0.85f, cap = StrokeCap.Round))
        }
    ),
    // 24. Cute Turtle
    ColoringTemplate(
        id = "turtle",
        emoji = "🐢",
        titleTr = "Kaplumbağa",
        titleEn = "Cute Turtle",
        category = ColoringCategory.ANIMALS,
        regions = listOf(
            bgRegion(Color(0xFFF0F6F1)),
            waveHillR("sand", 0.78f, 0.74f, 0.78f),
            circleR("head", 0.77f, 0.56f, 0.085f),
            rectR("leg_l", 0.28f, 0.63f, 0.39f, 0.78f, 0.045f),
            rectR("leg_r", 0.57f, 0.63f, 0.68f, 0.78f, 0.045f),
            polyR("tail", listOf(0.22f to 0.62f, 0.13f to 0.67f, 0.24f to 0.67f)),
            semiCircleTopR("shell", 0.20f, 0.30f, 0.74f, 0.96f),
            hexR("hex_c", 0.47f, 0.48f, 0.095f, 0f),
            rectR("shell_rim", 0.18f, 0.61f, 0.76f, 0.67f, 0.03f)
        ),
        details = { w, h, ink, _ ->
            drawCircle(ink, radius = w * 0.015f, center = Offset(w * 0.79f, h * 0.54f))
        }
    ),
    // 25. Honey Bee
    ColoringTemplate(
        id = "bee",
        emoji = "🐝",
        titleTr = "Bal Arısı",
        titleEn = "Honey Bee",
        category = ColoringCategory.ANIMALS,
        regions = listOf(
            bgRegion(Color(0xFFFAF6E6)),
            ovalR("wing_l", 0.42f, 0.31f, 0.11f, 0.145f),
            ovalR("wing_r", 0.58f, 0.31f, 0.11f, 0.145f),
            ovalR("body", 0.50f, 0.56f, 0.24f, 0.165f),
            rectR("stripe1", 0.40f, 0.415f, 0.46f, 0.705f, 0.02f),
            rectR("stripe2", 0.52f, 0.40f, 0.58f, 0.72f, 0.02f),
            rectR("stripe3", 0.64f, 0.435f, 0.695f, 0.685f, 0.02f),
            polyR("stinger", listOf(0.73f to 0.53f, 0.85f to 0.56f, 0.73f to 0.59f))
        ),
        details = { w, h, ink, sw ->
            drawCircle(ink, radius = w * 0.022f, center = Offset(w * 0.33f, h * 0.52f))
            drawLine(ink, Offset(w * 0.30f, h * 0.43f), Offset(w * 0.22f, h * 0.32f), strokeWidth = sw * 0.9f, cap = StrokeCap.Round)
            drawCircle(ink, radius = w * 0.017f, center = Offset(w * 0.22f, h * 0.32f))
        }
    ),
    // 26. Friendly Snail
    ColoringTemplate(
        id = "snail",
        emoji = "🐌",
        titleTr = "Salyangoz",
        titleEn = "Friendly Snail",
        category = ColoringCategory.ANIMALS,
        regions = listOf(
            bgRegion(Color(0xFFF3F6EE)),
            waveHillR("ground", 0.77f, 0.74f, 0.77f),
            rectR("body", 0.16f, 0.64f, 0.80f, 0.78f, 0.06f),
            circleR("head", 0.75f, 0.62f, 0.088f),
            circleR("shell_outer", 0.44f, 0.47f, 0.215f),
            circleR("shell_mid", 0.44f, 0.47f, 0.145f),
            circleR("shell_inner", 0.44f, 0.47f, 0.075f)
        ),
        details = { w, h, ink, sw ->
            drawLine(ink, Offset(w * 0.75f, h * 0.53f), Offset(w * 0.72f, h * 0.40f), strokeWidth = sw * 0.9f, cap = StrokeCap.Round)
            drawLine(ink, Offset(w * 0.80f, h * 0.54f), Offset(w * 0.84f, h * 0.42f), strokeWidth = sw * 0.9f, cap = StrokeCap.Round)
            drawCircle(ink, radius = w * 0.022f, center = Offset(w * 0.72f, h * 0.40f))
            drawCircle(ink, radius = w * 0.022f, center = Offset(w * 0.84f, h * 0.42f))
        }
    ),
    // 27. Little Bird
    ColoringTemplate(
        id = "bird",
        emoji = "🐦",
        titleTr = "Minik Kuş",
        titleEn = "Little Bird",
        category = ColoringCategory.ANIMALS,
        regions = listOf(
            bgRegion(Color(0xFFF2F6FA)),
            rectR("branch", 0.12f, 0.76f, 0.88f, 0.82f, 0.03f),
            polyR("tail", listOf(0.28f to 0.52f, 0.12f to 0.42f, 0.14f to 0.56f, 0.30f to 0.60f)),
            polyR("beak", listOf(0.71f to 0.39f, 0.85f to 0.43f, 0.71f to 0.48f)),
            ovalR("body", 0.50f, 0.53f, 0.24f, 0.195f),
            ovalR("belly", 0.54f, 0.585f, 0.145f, 0.115f),
            ovalR("wing", 0.44f, 0.52f, 0.135f, 0.088f),
            circleR("crest", 0.52f, 0.30f, 0.042f)
        ),
        details = { w, h, ink, sw ->
            drawCircle(ink, radius = w * 0.020f, center = Offset(w * 0.63f, h * 0.43f))
            drawLine(ink, Offset(w * 0.45f, h * 0.72f), Offset(w * 0.45f, h * 0.78f), strokeWidth = sw, cap = StrokeCap.Round)
            drawLine(ink, Offset(w * 0.55f, h * 0.72f), Offset(w * 0.55f, h * 0.78f), strokeWidth = sw, cap = StrokeCap.Round)
        }
    )
)
