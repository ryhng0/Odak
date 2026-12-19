package com.example.ui.screens.coloring

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

fun buildColoringCatalogPart2(): List<ColoringTemplate> = listOf(
    // ── COZY / LIFE (9) ───────────────────────────────────────────────────────────────────
    // 28. Snowy Cabin
    ColoringTemplate(
        id = "cabin",
        emoji = "🏡",
        titleTr = "Karlı Kulübe",
        titleEn = "Snowy Cabin",
        category = ColoringCategory.COZY,
        regions = listOf(
            bgRegion(Color(0xFFEEF3F7)),
            circleR("moon", 0.79f, 0.19f, 0.075f),
            polyR("mt_l", listOf(0.02f to 0.70f, 0.28f to 0.30f, 0.58f to 0.70f)),
            polyR("mt_r", listOf(0.42f to 0.70f, 0.70f to 0.34f, 0.98f to 0.70f)),
            waveHillR("snow", 0.70f, 0.64f, 0.70f),
            rectR("chimney", 0.59f, 0.38f, 0.67f, 0.54f, 0.01f),
            rectR("wall", 0.28f, 0.56f, 0.72f, 0.84f, 0.015f),
            polyR("roof", listOf(0.21f to 0.58f, 0.50f to 0.36f, 0.79f to 0.58f)),
            archR("door", 0.44f, 0.66f, 0.56f, 0.84f),
            rectR("win_l", 0.32f, 0.63f, 0.405f, 0.73f, 0.015f),
            rectR("win_r", 0.595f, 0.63f, 0.68f, 0.73f, 0.015f)
        ),
        details = { w, h, ink, sw ->
            drawCircle(ink, radius = w * 0.011f, center = Offset(w * 0.535f, h * 0.76f))
            drawLine(ink, Offset(w * 0.362f, h * 0.63f), Offset(w * 0.362f, h * 0.73f), strokeWidth = sw * 0.6f)
            drawLine(ink, Offset(w * 0.638f, h * 0.63f), Offset(w * 0.638f, h * 0.73f), strokeWidth = sw * 0.6f)
        }
    ),
    // 29. Hot Tea Cup
    ColoringTemplate(
        id = "teacup",
        emoji = "🍵",
        titleTr = "Sıcak Çay",
        titleEn = "Hot Tea Cup",
        category = ColoringCategory.COZY,
        regions = listOf(
            bgRegion(Color(0xFFF6F2EA)),
            circleR("handle", 0.71f, 0.56f, 0.095f),
            circleR("handle_hole", 0.71f, 0.56f, 0.052f, Color(0xFFF6F2EA)),
            ovalR("saucer", 0.48f, 0.76f, 0.32f, 0.068f),
            polyR("cup", listOf(0.26f to 0.46f, 0.70f to 0.46f, 0.65f to 0.74f, 0.31f to 0.74f)),
            rectR("band", 0.285f, 0.55f, 0.675f, 0.63f, 0.01f),
            ovalR("tea_top", 0.48f, 0.46f, 0.22f, 0.05f),
            heartR("heart", 0.48f, 0.59f, 0.065f)
        ),
        details = { w, h, ink, sw ->
            for (x in listOf(0.39f, 0.48f, 0.57f)) {
                drawLine(ink, Offset(w * x, h * 0.34f), Offset(w * x, h * 0.24f), strokeWidth = sw * 0.9f, cap = StrokeCap.Round)
            }
        }
    ),
    // 30. Coffee Mug
    ColoringTemplate(
        id = "coffee",
        emoji = "☕",
        titleTr = "Kahve Fincanı",
        titleEn = "Coffee Mug",
        category = ColoringCategory.COZY,
        regions = listOf(
            bgRegion(Color(0xFFF7F2EC)),
            circleR("handle", 0.70f, 0.55f, 0.11f),
            circleR("handle_in", 0.70f, 0.55f, 0.062f, Color(0xFFF7F2EC)),
            rectR("mug", 0.26f, 0.38f, 0.68f, 0.78f, 0.06f),
            rectR("stripe", 0.26f, 0.53f, 0.68f, 0.62f, 0.01f),
            ovalR("coaster", 0.47f, 0.81f, 0.26f, 0.048f),
            cloudR("steam", 0.47f, 0.24f, 0.11f)
        )
    ),
    // 31. Stack of Books
    ColoringTemplate(
        id = "books",
        emoji = "📚",
        titleTr = "Kitap Kulesi",
        titleEn = "Book Stack",
        category = ColoringCategory.COZY,
        regions = listOf(
            bgRegion(Color(0xFFF7F4EE)),
            rectR("book1", 0.15f, 0.68f, 0.85f, 0.82f, 0.025f),
            rectR("book2", 0.20f, 0.54f, 0.80f, 0.68f, 0.025f),
            rectR("book3", 0.17f, 0.40f, 0.83f, 0.54f, 0.025f),
            rectR("book4", 0.24f, 0.27f, 0.76f, 0.40f, 0.025f),
            polyR("bookmark", listOf(0.56f to 0.40f, 0.62f to 0.40f, 0.62f to 0.60f, 0.59f to 0.56f, 0.56f to 0.60f)),
            rectR("label1", 0.34f, 0.725f, 0.66f, 0.775f, 0.015f),
            rectR("label2", 0.36f, 0.585f, 0.64f, 0.635f, 0.015f),
            circleR("apple", 0.50f, 0.20f, 0.072f)
        )
    ),
    // 32. Desk Lamp
    ColoringTemplate(
        id = "lamp",
        emoji = "🛋️",
        titleTr = "Çalışma Lambası",
        titleEn = "Desk Lamp",
        category = ColoringCategory.COZY,
        regions = listOf(
            bgRegion(Color(0xFFFAF6EC)),
            polyR("glow", listOf(0.32f to 0.44f, 0.68f to 0.44f, 0.80f to 0.76f, 0.20f to 0.76f), Color(0xFFFFF8DF)),
            rectR("pole", 0.475f, 0.43f, 0.525f, 0.77f, 0.01f),
            ovalR("base", 0.50f, 0.80f, 0.18f, 0.048f),
            polyR("shade", listOf(0.35f to 0.18f, 0.65f to 0.18f, 0.76f to 0.44f, 0.24f to 0.44f)),
            rectR("trim", 0.24f, 0.41f, 0.76f, 0.45f, 0.01f),
            circleR("pull", 0.60f, 0.54f, 0.025f)
        ),
        details = { w, h, ink, sw ->
            drawLine(ink, Offset(w * 0.60f, h * 0.45f), Offset(w * 0.60f, h * 0.515f), strokeWidth = sw * 0.75f)
        }
    ),
    // 33. Lighthouse
    ColoringTemplate(
        id = "lighthouse",
        emoji = "🗼",
        titleTr = "Deniz Feneri",
        titleEn = "Lighthouse",
        category = ColoringCategory.COZY,
        regions = listOf(
            bgRegion(Color(0xFFEEF5FA)),
            cloudR("cloud", 0.24f, 0.24f, 0.095f),
            waveHillR("sea", 0.78f, 0.72f, 0.78f),
            polyR("rock", listOf(0.24f to 0.82f, 0.34f to 0.70f, 0.66f to 0.70f, 0.76f to 0.82f)),
            polyR("tower", listOf(0.41f to 0.30f, 0.59f to 0.30f, 0.64f to 0.72f, 0.36f to 0.72f)),
            rectR("stripe1", 0.39f, 0.42f, 0.61f, 0.51f, 0.008f),
            rectR("stripe2", 0.37f, 0.59f, 0.63f, 0.67f, 0.008f),
            rectR("lantern", 0.43f, 0.20f, 0.57f, 0.30f, 0.01f),
            polyR("roof", listOf(0.40f to 0.20f, 0.50f to 0.11f, 0.60f to 0.20f)),
            archR("door", 0.46f, 0.62f, 0.54f, 0.72f)
        )
    ),
    // 34. Sailboat
    ColoringTemplate(
        id = "sailboat",
        emoji = "⛵",
        titleTr = "Yelkenli",
        titleEn = "Sailboat",
        category = ColoringCategory.COZY,
        regions = listOf(
            bgRegion(Color(0xFFEDF5FA)),
            circleR("sun", 0.22f, 0.24f, 0.085f),
            waveHillR("sea", 0.70f, 0.66f, 0.70f),
            rectR("mast", 0.485f, 0.17f, 0.515f, 0.62f, 0.008f),
            polyR("sail_l", listOf(0.48f to 0.20f, 0.24f to 0.58f, 0.48f to 0.58f)),
            polyR("sail_r", listOf(0.52f to 0.24f, 0.74f to 0.58f, 0.52f to 0.58f)),
            polyR("flag", listOf(0.50f to 0.14f, 0.62f to 0.18f, 0.50f to 0.22f)),
            polyR("hull", listOf(0.18f to 0.61f, 0.82f to 0.61f, 0.72f to 0.75f, 0.28f to 0.75f)),
            circleR("port1", 0.39f, 0.68f, 0.026f),
            circleR("port2", 0.50f, 0.68f, 0.026f),
            circleR("port3", 0.61f, 0.68f, 0.026f)
        )
    ),
    // 35. Cozy Teapot
    ColoringTemplate(
        id = "teapot",
        emoji = "🫖",
        titleTr = "Demlik",
        titleEn = "Cozy Teapot",
        category = ColoringCategory.COZY,
        regions = listOf(
            bgRegion(Color(0xFFF6F2EA)),
            circleR("handle", 0.72f, 0.56f, 0.105f),
            circleR("handle_in", 0.72f, 0.56f, 0.06f, Color(0xFFF6F2EA)),
            polyR("spout", listOf(0.28f to 0.54f, 0.13f to 0.44f, 0.16f to 0.51f, 0.28f to 0.64f)),
            ovalR("pot_body", 0.49f, 0.59f, 0.23f, 0.185f),
            rectR("base", 0.35f, 0.74f, 0.63f, 0.795f, 0.02f),
            semiCircleTopR("lid", 0.34f, 0.31f, 0.64f, 0.55f),
            circleR("knob", 0.49f, 0.285f, 0.042f),
            circleR("dot1", 0.39f, 0.59f, 0.035f),
            circleR("dot2", 0.49f, 0.59f, 0.035f),
            circleR("dot3", 0.59f, 0.59f, 0.035f)
        )
    ),
    // 36. Birthday Cake
    ColoringTemplate(
        id = "cake",
        emoji = "🎂",
        titleTr = "Pasta",
        titleEn = "Cake",
        category = ColoringCategory.COZY,
        regions = listOf(
            bgRegion(Color(0xFFFAF2F4)),
            ovalR("plate", 0.50f, 0.80f, 0.37f, 0.06f),
            rectR("tier_bot", 0.20f, 0.57f, 0.80f, 0.79f, 0.03f),
            rectR("frost_bot", 0.20f, 0.57f, 0.80f, 0.63f, 0.025f),
            rectR("tier_top", 0.30f, 0.38f, 0.70f, 0.57f, 0.03f),
            rectR("frost_top", 0.30f, 0.38f, 0.70f, 0.44f, 0.025f),
            rectR("candle_l", 0.38f, 0.26f, 0.42f, 0.38f, 0.01f),
            rectR("candle_c", 0.48f, 0.24f, 0.52f, 0.38f, 0.01f),
            rectR("candle_r", 0.58f, 0.26f, 0.62f, 0.38f, 0.01f),
            teardropR("fl_l", 0.40f, 0.22f, 0.02f, -90f, 0.045f),
            teardropR("fl_c", 0.50f, 0.20f, 0.02f, -90f, 0.045f),
            teardropR("fl_r", 0.60f, 0.22f, 0.02f, -90f, 0.045f),
            circleR("cherry1", 0.35f, 0.70f, 0.028f),
            circleR("cherry2", 0.50f, 0.70f, 0.028f),
            circleR("cherry3", 0.65f, 0.70f, 0.028f)
        )
    ),

    // ── SKY & SPACE (9) ───────────────────────────────────────────────────────────────────
    // 37. Crescent Moon & Stars
    ColoringTemplate(
        id = "moon",
        emoji = "🌙",
        titleTr = "Hilal",
        titleEn = "Crescent Moon",
        category = ColoringCategory.SKY,
        regions = listOf(
            bgRegion(Color(0xFFEEF0F7)),
            circleR("moon_full", 0.47f, 0.48f, 0.25f),
            circleR("moon_cut", 0.57f, 0.43f, 0.21f, Color(0xFFEEF0F7)),
            starR("star1", 0.66f, 0.32f, 0.075f, 0.032f, 5),
            starR("star2", 0.77f, 0.52f, 0.055f, 0.024f, 5),
            starR("star3", 0.24f, 0.24f, 0.048f, 0.020f, 5),
            cloudR("cloud", 0.50f, 0.76f, 0.145f)
        )
    ),
    // 38. Rainbow & Clouds
    ColoringTemplate(
        id = "rainbow",
        emoji = "🌈",
        titleTr = "Gökkuşağı",
        titleEn = "Rainbow",
        category = ColoringCategory.SKY,
        regions = listOf(
            bgRegion(Color(0xFFF1F7FA)),
            semiCircleTopR("band1", 0.10f, 0.26f, 0.90f, 1.06f),
            semiCircleTopR("band2", 0.18f, 0.34f, 0.82f, 0.98f),
            semiCircleTopR("band3", 0.26f, 0.42f, 0.74f, 0.90f),
            semiCircleTopR("band4", 0.34f, 0.50f, 0.66f, 0.82f),
            semiCircleTopR("inner", 0.42f, 0.58f, 0.58f, 0.74f, Color(0xFFF1F7FA)),
            cloudR("cloud_l", 0.22f, 0.69f, 0.12f),
            cloudR("cloud_r", 0.78f, 0.69f, 0.12f)
        )
    ),
    // 39. Hot Air Balloon
    ColoringTemplate(
        id = "balloon",
        emoji = "🎈",
        titleTr = "Hava Balonu",
        titleEn = "Hot Air Balloon",
        category = ColoringCategory.SKY,
        regions = listOf(
            bgRegion(Color(0xFFEDF5FA)),
            cloudR("cloud1", 0.20f, 0.24f, 0.082f),
            cloudR("cloud2", 0.80f, 0.44f, 0.082f),
            ovalR("balloon", 0.50f, 0.39f, 0.245f, 0.275f),
            ovalR("stripe_m", 0.50f, 0.39f, 0.14f, 0.272f),
            ovalR("stripe_c", 0.50f, 0.39f, 0.055f, 0.270f),
            rectR("basket", 0.42f, 0.74f, 0.58f, 0.86f, 0.02f)
        ),
        details = { w, h, ink, sw ->
            drawLine(ink, Offset(w * 0.44f, h * 0.655f), Offset(w * 0.44f, h * 0.74f), strokeWidth = sw * 0.85f)
            drawLine(ink, Offset(w * 0.56f, h * 0.655f), Offset(w * 0.56f, h * 0.74f), strokeWidth = sw * 0.85f)
        }
    ),
    // 40. Smiling Sun
    ColoringTemplate(
        id = "sun",
        emoji = "☀️",
        titleTr = "Güneş",
        titleEn = "Smiling Sun",
        category = ColoringCategory.SKY,
        regions = buildList {
            add(bgRegion(Color(0xFFFAF6E8)))
            for (k in 0 until 12) {
                val a = k * 30f
                val rad = a * PI / 180.0
                add(teardropR("ray_$k", 0.50f + 0.31f * cos(rad).toFloat(), 0.50f + 0.31f * sin(rad).toFloat(), 0.048f, a, 0.105f))
            }
            add(circleR("core", 0.50f, 0.50f, 0.22f))
            add(ovalR("blush_l", 0.40f, 0.53f, 0.036f, 0.022f))
            add(ovalR("blush_r", 0.60f, 0.53f, 0.036f, 0.022f))
        },
        details = { w, h, ink, sw ->
            drawCircle(ink, radius = w * 0.022f, center = Offset(w * 0.43f, h * 0.46f))
            drawCircle(ink, radius = w * 0.022f, center = Offset(w * 0.57f, h * 0.46f))
            drawArc(ink, 20f, 140f, false, topLeft = Offset(w * 0.43f, h * 0.52f), size = Size(w * 0.14f, h * 0.07f), style = Stroke(sw, cap = StrokeCap.Round))
        }
    ),
    // 41. Rocket Ship
    ColoringTemplate(
        id = "rocket",
        emoji = "🚀",
        titleTr = "Roket",
        titleEn = "Rocket Ship",
        category = ColoringCategory.SKY,
        regions = listOf(
            bgRegion(Color(0xFFECEFF6)),
            starR("s1", 0.22f, 0.24f, 0.048f, 0.02f, 5),
            starR("s2", 0.79f, 0.28f, 0.042f, 0.018f, 5),
            polyR("flame", listOf(0.41f to 0.73f, 0.59f to 0.73f, 0.50f to 0.90f)),
            polyR("fin_l", listOf(0.36f to 0.55f, 0.22f to 0.76f, 0.37f to 0.70f)),
            polyR("fin_r", listOf(0.64f to 0.55f, 0.78f to 0.76f, 0.63f to 0.70f)),
            ovalR("body", 0.50f, 0.49f, 0.155f, 0.27f),
            polyR("nose", listOf(0.37f to 0.34f, 0.50f to 0.14f, 0.63f to 0.34f)),
            circleR("win_frame", 0.50f, 0.47f, 0.078f),
            circleR("win_glass", 0.50f, 0.47f, 0.048f)
        )
    ),
    // 42. Ringed Planet
    ColoringTemplate(
        id = "planet",
        emoji = "🪐",
        titleTr = "Satürn",
        titleEn = "Ringed Planet",
        category = ColoringCategory.SKY,
        regions = listOf(
            bgRegion(Color(0xFFEDEAF5)),
            starR("s1", 0.20f, 0.22f, 0.052f, 0.022f, 5),
            starR("s2", 0.82f, 0.26f, 0.042f, 0.018f, 5),
            starR("s3", 0.75f, 0.78f, 0.045f, 0.019f, 5),
            ovalR("ring", 0.50f, 0.52f, 0.39f, 0.105f),
            circleR("planet", 0.50f, 0.50f, 0.215f),
            rectR("stripe1", 0.30f, 0.43f, 0.70f, 0.49f, 0.02f),
            rectR("stripe2", 0.32f, 0.55f, 0.68f, 0.605f, 0.02f)
        )
    ),
    // 43. Shooting Star
    ColoringTemplate(
        id = "shooting_star",
        emoji = "🌠",
        titleTr = "Kayan Yıldız",
        titleEn = "Shooting Star",
        category = ColoringCategory.SKY,
        regions = listOf(
            bgRegion(Color(0xFFEEF1F8)),
            polyR("tail1", listOf(0.56f to 0.38f, 0.12f to 0.66f, 0.20f to 0.72f, 0.62f to 0.45f)),
            polyR("tail2", listOf(0.58f to 0.44f, 0.18f to 0.76f, 0.29f to 0.80f, 0.64f to 0.49f)),
            starR("main_star", 0.67f, 0.35f, 0.185f, 0.08f, 5),
            starR("mini1", 0.24f, 0.28f, 0.055f, 0.024f, 5),
            starR("mini2", 0.78f, 0.70f, 0.05f, 0.022f, 5)
        )
    ),
    // 44. Kite in Wind
    ColoringTemplate(
        id = "kite",
        emoji = "🪁",
        titleTr = "Uçurtma",
        titleEn = "Kite",
        category = ColoringCategory.SKY,
        regions = listOf(
            bgRegion(Color(0xFFF0F6FA)),
            cloudR("cloud", 0.23f, 0.22f, 0.085f),
            polyR("q_tl", listOf(0.50f to 0.14f, 0.24f to 0.40f, 0.50f to 0.40f)),
            polyR("q_tr", listOf(0.50f to 0.14f, 0.76f to 0.40f, 0.50f to 0.40f)),
            polyR("q_bl", listOf(0.24f to 0.40f, 0.50f to 0.68f, 0.50f to 0.40f)),
            polyR("q_br", listOf(0.76f to 0.40f, 0.50f to 0.68f, 0.50f to 0.40f)),
            polyR("bow1", listOf(0.41f to 0.74f, 0.48f to 0.77f, 0.41f to 0.80f)),
            polyR("bow2", listOf(0.55f to 0.74f, 0.48f to 0.77f, 0.55f to 0.80f)),
            circleR("knot", 0.48f, 0.77f, 0.018f)
        ),
        details = { w, h, ink, sw ->
            drawLine(ink, Offset(w * 0.50f, h * 0.68f), Offset(w * 0.46f, h * 0.88f), strokeWidth = sw * 0.9f, cap = StrokeCap.Round)
        }
    ),
    // 45. Paper Airplane
    ColoringTemplate(
        id = "plane",
        emoji = "✈️",
        titleTr = "Kağıt Uçak",
        titleEn = "Paper Plane",
        category = ColoringCategory.SKY,
        regions = listOf(
            bgRegion(Color(0xFFEEF4F9)),
            cloudR("cloud_l", 0.22f, 0.72f, 0.11f),
            cloudR("cloud_r", 0.78f, 0.24f, 0.095f),
            polyR("wing_top", listOf(0.16f to 0.46f, 0.86f to 0.26f, 0.46f to 0.56f)),
            polyR("fold", listOf(0.46f to 0.56f, 0.86f to 0.26f, 0.56f to 0.63f)),
            polyR("wing_bot", listOf(0.56f to 0.63f, 0.86f to 0.26f, 0.72f to 0.72f))
        )
    ),

    // ── MANDALA & PATTERNS (9) ────────────────────────────────────────────────────────────
    // 46. Petal Mandala
    ColoringTemplate(
        id = "mandala_petal",
        emoji = "🪷",
        titleTr = "Yaprak Mandala",
        titleEn = "Petal Mandala",
        category = ColoringCategory.MANDALA,
        regions = buildList {
            add(bgRegion(Color(0xFFF6F3EC)))
            add(circleR("outer", 0.50f, 0.50f, 0.40f))
            for (k in 0 until 8) {
                val a = k * 45f
                val rad = a * PI / 180.0
                add(teardropR("op_$k", 0.50f + 0.25f * cos(rad).toFloat(), 0.50f + 0.25f * sin(rad).toFloat(), 0.068f, a, 0.125f))
            }
            for (k in 0 until 8) {
                val a = k * 45f + 22.5f
                val rad = a * PI / 180.0
                add(circleR("dot_$k", 0.50f + 0.30f * cos(rad).toFloat(), 0.50f + 0.30f * sin(rad).toFloat(), 0.036f))
            }
            add(circleR("mid", 0.50f, 0.50f, 0.165f))
            add(circleR("core", 0.50f, 0.50f, 0.08f))
        }
    ),
    // 47. Sunburst Mandala
    ColoringTemplate(
        id = "mandala_sun",
        emoji = "✴️",
        titleTr = "Güneş Mandala",
        titleEn = "Sunburst Mandala",
        category = ColoringCategory.MANDALA,
        regions = buildList {
            add(bgRegion(Color(0xFFFAF6EE)))
            for (k in 0 until 12) {
                add(sectorR("sec_$k", 0.50f, 0.50f, 0.18f, 0.39f, k * 30f, 30f))
            }
            for (k in 0 until 6) {
                add(sectorR("in_$k", 0.50f, 0.50f, 0.08f, 0.18f, k * 60f, 60f))
            }
            add(circleR("core", 0.50f, 0.50f, 0.08f))
        }
    ),
    // 48. Star Mandala
    ColoringTemplate(
        id = "mandala_star",
        emoji = "🌟",
        titleTr = "Yıldız Mandala",
        titleEn = "Star Mandala",
        category = ColoringCategory.MANDALA,
        regions = buildList {
            add(bgRegion(Color(0xFFF3F2F8)))
            add(circleR("bg_ring", 0.50f, 0.50f, 0.40f))
            add(starR("star_a", 0.50f, 0.50f, 0.37f, 0.17f, 8, -90f))
            add(starR("star_b", 0.50f, 0.50f, 0.23f, 0.105f, 8, -67.5f))
            add(circleR("core", 0.50f, 0.50f, 0.075f))
        }
    ),
    // 49. Heart Mosaic
    ColoringTemplate(
        id = "heart_mosaic",
        emoji = "💖",
        titleTr = "Kalp Mozaik",
        titleEn = "Heart Mosaic",
        category = ColoringCategory.MANDALA,
        regions = listOf(
            bgRegion(Color(0xFFFAF2F4)),
            heartR("h_outer", 0.50f, 0.52f, 0.58f),
            heartR("h_mid", 0.50f, 0.52f, 0.38f),
            heartR("h_inner", 0.50f, 0.52f, 0.20f),
            starR("s1", 0.20f, 0.22f, 0.055f, 0.024f, 5),
            starR("s2", 0.80f, 0.22f, 0.055f, 0.024f, 5),
            starR("s3", 0.20f, 0.80f, 0.048f, 0.021f, 5),
            starR("s4", 0.80f, 0.80f, 0.048f, 0.021f, 5)
        )
    ),
    // 50. Diamond Quilt
    ColoringTemplate(
        id = "diamond_quilt",
        emoji = "💠",
        titleTr = "Elmas Desen",
        titleEn = "Diamond Quilt",
        category = ColoringCategory.MANDALA,
        regions = listOf(
            bgRegion(Color(0xFFF4F6F8)),
            rectR("frame", 0.14f, 0.14f, 0.86f, 0.86f, 0.04f),
            polyR("d_outer", listOf(0.50f to 0.16f, 0.84f to 0.50f, 0.50f to 0.84f, 0.16f to 0.50f)),
            polyR("d_tl", listOf(0.14f to 0.14f, 0.50f to 0.14f, 0.14f to 0.50f)),
            polyR("d_tr", listOf(0.86f to 0.14f, 0.50f to 0.14f, 0.86f to 0.50f)),
            polyR("d_bl", listOf(0.14f to 0.86f, 0.50f to 0.86f, 0.14f to 0.50f)),
            polyR("d_br", listOf(0.86f to 0.86f, 0.50f to 0.86f, 0.86f to 0.50f)),
            rectR("inner_sq", 0.34f, 0.34f, 0.66f, 0.66f, 0.02f),
            polyR("d_core", listOf(0.50f to 0.35f, 0.65f to 0.50f, 0.50f to 0.65f, 0.35f to 0.50f)),
            circleR("center_dot", 0.50f, 0.50f, 0.068f)
        )
    ),
    // 51. Geometric Lotus
    ColoringTemplate(
        id = "geo_lotus",
        emoji = "🔷",
        titleTr = "Geometrik Lotus",
        titleEn = "Geometric Lotus",
        category = ColoringCategory.MANDALA,
        regions = listOf(
            bgRegion(Color(0xFFF3F6F4)),
            hexR("hex_o", 0.50f, 0.50f, 0.39f, 30f),
            hexR("hex_m", 0.50f, 0.50f, 0.29f, 0f),
            hexR("hex_i", 0.50f, 0.50f, 0.19f, 30f),
            circleR("ring", 0.50f, 0.50f, 0.115f),
            starR("core", 0.50f, 0.50f, 0.095f, 0.048f, 6)
        )
    ),
    // 52. Wave Zen
    ColoringTemplate(
        id = "wave_zen",
        emoji = "〰️",
        titleTr = "Dalga Zen",
        titleEn = "Wave Zen",
        category = ColoringCategory.MANDALA,
        regions = listOf(
            bgRegion(Color(0xFFEFF5F6)),
            circleR("sun", 0.50f, 0.30f, 0.145f),
            waveHillR("w1", 0.48f, 0.38f, 0.48f),
            waveHillR("w2", 0.58f, 0.49f, 0.58f),
            waveHillR("w3", 0.69f, 0.61f, 0.69f),
            waveHillR("w4", 0.80f, 0.72f, 0.80f)
        )
    ),
    // 53. Compass Rose
    ColoringTemplate(
        id = "compass",
        emoji = "🧭",
        titleTr = "Pusula Gülü",
        titleEn = "Compass Rose",
        category = ColoringCategory.MANDALA,
        regions = listOf(
            bgRegion(Color(0xFFF6F2E9)),
            circleR("outer", 0.50f, 0.50f, 0.39f),
            circleR("inner", 0.50f, 0.50f, 0.32f),
            starR("minor", 0.50f, 0.50f, 0.27f, 0.075f, 4, -45f),
            starR("major", 0.50f, 0.50f, 0.36f, 0.095f, 4, -90f),
            circleR("hub", 0.50f, 0.50f, 0.068f)
        )
    ),
    // 54. Stained Glass Arch
    ColoringTemplate(
        id = "stained_glass",
        emoji = "🪟",
        titleTr = "Vitray Kemer",
        titleEn = "Stained Glass",
        category = ColoringCategory.MANDALA,
        regions = listOf(
            bgRegion(Color(0xFFF4F1EB)),
            archR("frame", 0.18f, 0.12f, 0.82f, 0.88f),
            semiCircleTopR("rose", 0.24f, 0.18f, 0.76f, 0.70f),
            circleR("sun_top", 0.50f, 0.34f, 0.088f),
            rectR("pane_l", 0.24f, 0.48f, 0.48f, 0.66f, 0.01f),
            rectR("pane_r", 0.52f, 0.48f, 0.76f, 0.66f, 0.01f),
            rectR("pane_bl", 0.24f, 0.68f, 0.48f, 0.84f, 0.01f),
            rectR("pane_br", 0.52f, 0.68f, 0.76f, 0.84f, 0.01f)
        )
    )
)
