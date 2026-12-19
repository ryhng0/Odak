package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val ColorErrorDark = Color(0xFF410E0B)

enum class OdakThemePreset(
    val labelTr: String,
    val emoji: String,
    val descriptionTr: String,
    val previewPrimary: Color,
    val previewSecondary: Color,
    val previewBackground: Color
) {
    BOTANICAL(
        labelTr = "Botanik",
        emoji = "🌿",
        descriptionTr = "Sıcak fildişi ve yosun yeşili",
        previewPrimary = BotanicalSage,
        previewSecondary = WarmTerracotta,
        previewBackground = IvoryPaper
    ),
    ARCTIC(
        labelTr = "Buzul",
        emoji = "🐧",
        descriptionTr = "Kar beyazı ve serin buzul mavisi",
        previewPrimary = GlacierBlue,
        previewSecondary = ScarfCoral,
        previewBackground = SnowBg
    ),
    SAKURA(
        labelTr = "Kiraz",
        emoji = "🌸",
        descriptionTr = "Pastel krem ve gül kurusu tonları",
        previewPrimary = RosewoodPrimary,
        previewSecondary = PeachSecondary,
        previewBackground = SakuraBg
    ),
    LAVENDER(
        labelTr = "Lavanta",
        emoji = "💜",
        descriptionTr = "Sisli lila ve sakin adaçayı",
        previewPrimary = RoyalLavender,
        previewSecondary = MintSecondary,
        previewBackground = LavenderBg
    );

    companion object {
        fun fromRaw(raw: String?): OdakThemePreset =
            entries.firstOrNull { it.name == raw } ?: BOTANICAL
    }
}

private val BotanicalLight = lightColorScheme(
    primary = BotanicalSage,
    onPrimary = CreamSurface,
    primaryContainer = SageWash,
    onPrimaryContainer = DeepPine,
    secondary = WarmTerracotta,
    onSecondary = CreamSurface,
    secondaryContainer = TerracottaWash,
    onSecondaryContainer = TerracottaInk,
    tertiary = SlateBlue,
    onTertiary = CreamSurface,
    tertiaryContainer = SlateWash,
    onTertiaryContainer = SlateInk,
    background = IvoryPaper,
    onBackground = ForestInk,
    surface = IvoryPaper,
    onSurface = ForestInk,
    surfaceVariant = WarmParchment,
    onSurfaceVariant = MutedMoss,
    surfaceContainerLowest = CreamSurface,
    surfaceContainerLow = CreamSurface,
    surfaceContainer = WarmParchment,
    surfaceContainerHigh = SoftLinen,
    surfaceContainerHighest = StoneDivider,
    outline = SubtleSage,
    outlineVariant = StoneDivider,
    error = SoftRoseError,
    onError = CreamSurface,
    errorContainer = SoftRoseContainer,
    onErrorContainer = ColorErrorDark
)

private val BotanicalDark = darkColorScheme(
    primary = LuminousSage,
    onPrimary = DeepPine,
    primaryContainer = NightSageContainer,
    onPrimaryContainer = SageWash,
    secondary = LanternTerracotta,
    onSecondary = TerracottaInk,
    secondaryContainer = NightTerracottaContainer,
    onSecondaryContainer = TerracottaWash,
    tertiary = MoonlitSlate,
    onTertiary = SlateInk,
    tertiaryContainer = NightSlateContainer,
    onTertiaryContainer = SlateWash,
    background = NightForest,
    onBackground = NightInk,
    surface = NightForest,
    onSurface = NightInk,
    surfaceVariant = NightCard,
    onSurfaceVariant = NightMuted,
    surfaceContainerLowest = NightForest,
    surfaceContainerLow = NightCard,
    surfaceContainer = NightCard,
    surfaceContainerHigh = NightElevated,
    surfaceContainerHighest = NightOutline,
    outline = NightMuted,
    outlineVariant = NightOutline,
    error = NightError,
    onError = ColorErrorDark,
    errorContainer = NightErrorContainer,
    onErrorContainer = NightError
)

private val ArcticLight = lightColorScheme(
    primary = GlacierBlue,
    onPrimary = FrostCard,
    primaryContainer = GlacierWash,
    onPrimaryContainer = DeepGlacier,
    secondary = ScarfCoral,
    onSecondary = FrostCard,
    secondaryContainer = ScarfWash,
    onSecondaryContainer = ScarfInk,
    tertiary = AuroraIndigo,
    onTertiary = FrostCard,
    tertiaryContainer = AuroraWash,
    onTertiaryContainer = AuroraInk,
    background = SnowBg,
    onBackground = ArcticInk,
    surface = SnowBg,
    onSurface = ArcticInk,
    surfaceVariant = IceSurface,
    onSurfaceVariant = ArcticMuted,
    surfaceContainerLowest = FrostCard,
    surfaceContainerLow = FrostCard,
    surfaceContainer = IceSurface,
    surfaceContainerHigh = IceHigh,
    surfaceContainerHighest = IceDivider,
    outline = ArcticMuted,
    outlineVariant = IceDivider,
    error = SoftRoseError,
    onError = FrostCard,
    errorContainer = SoftRoseContainer,
    onErrorContainer = ColorErrorDark
)

private val ArcticDark = darkColorScheme(
    primary = PolarGlowBlue,
    onPrimary = DeepGlacier,
    primaryContainer = PolarGlowContainer,
    onPrimaryContainer = GlacierWash,
    secondary = PolarCoral,
    onSecondary = ScarfInk,
    secondaryContainer = PolarCoralContainer,
    onSecondaryContainer = ScarfWash,
    tertiary = PolarAurora,
    onTertiary = AuroraInk,
    tertiaryContainer = PolarAuroraContainer,
    onTertiaryContainer = AuroraWash,
    background = PolarNightBg,
    onBackground = PolarInk,
    surface = PolarNightBg,
    onSurface = PolarInk,
    surfaceVariant = PolarNightCard,
    onSurfaceVariant = PolarMuted,
    surfaceContainerLowest = PolarNightBg,
    surfaceContainerLow = PolarNightCard,
    surfaceContainer = PolarNightCard,
    surfaceContainerHigh = PolarNightElevated,
    surfaceContainerHighest = PolarNightOutline,
    outline = PolarMuted,
    outlineVariant = PolarNightOutline,
    error = NightError,
    onError = ColorErrorDark,
    errorContainer = NightErrorContainer,
    onErrorContainer = NightError
)

private val SakuraLight = lightColorScheme(
    primary = RosewoodPrimary,
    onPrimary = SakuraCard,
    primaryContainer = RosewoodWash,
    onPrimaryContainer = RosewoodDeep,
    secondary = PeachSecondary,
    onSecondary = SakuraCard,
    secondaryContainer = PeachWash,
    onSecondaryContainer = PeachInk,
    tertiary = PlumTertiary,
    onTertiary = SakuraCard,
    tertiaryContainer = PlumWash,
    onTertiaryContainer = PlumInk,
    background = SakuraBg,
    onBackground = SakuraInk,
    surface = SakuraBg,
    onSurface = SakuraInk,
    surfaceVariant = SakuraSurface,
    onSurfaceVariant = SakuraMuted,
    surfaceContainerLowest = SakuraCard,
    surfaceContainerLow = SakuraCard,
    surfaceContainer = SakuraSurface,
    surfaceContainerHigh = SakuraHigh,
    surfaceContainerHighest = SakuraDivider,
    outline = SakuraMuted,
    outlineVariant = SakuraDivider,
    error = SoftRoseError,
    onError = SakuraCard,
    errorContainer = SoftRoseContainer,
    onErrorContainer = ColorErrorDark
)

private val SakuraDark = darkColorScheme(
    primary = SakuraGlowRose,
    onPrimary = RosewoodDeep,
    primaryContainer = SakuraGlowContainer,
    onPrimaryContainer = RosewoodWash,
    secondary = SakuraGlowPeach,
    onSecondary = PeachInk,
    secondaryContainer = SakuraPeachContainer,
    onSecondaryContainer = PeachWash,
    tertiary = SakuraGlowPlum,
    onTertiary = PlumInk,
    tertiaryContainer = SakuraPlumContainer,
    onTertiaryContainer = PlumWash,
    background = SakuraNightBg,
    onBackground = SakuraNightInk,
    surface = SakuraNightBg,
    onSurface = SakuraNightInk,
    surfaceVariant = SakuraNightCard,
    onSurfaceVariant = SakuraNightMuted,
    surfaceContainerLowest = SakuraNightBg,
    surfaceContainerLow = SakuraNightCard,
    surfaceContainer = SakuraNightCard,
    surfaceContainerHigh = SakuraNightElevated,
    surfaceContainerHighest = SakuraNightOutline,
    outline = SakuraNightMuted,
    outlineVariant = SakuraNightOutline,
    error = NightError,
    onError = ColorErrorDark,
    errorContainer = NightErrorContainer,
    onErrorContainer = NightError
)

private val LavenderLight = lightColorScheme(
    primary = RoyalLavender,
    onPrimary = LavenderCard,
    primaryContainer = LavenderWash,
    onPrimaryContainer = DeepLavender,
    secondary = MintSecondary,
    onSecondary = LavenderCard,
    secondaryContainer = MintWash,
    onSecondaryContainer = MintInk,
    tertiary = BerryTertiary,
    onTertiary = LavenderCard,
    tertiaryContainer = BerryWash,
    onTertiaryContainer = BerryInk,
    background = LavenderBg,
    onBackground = LavenderInk,
    surface = LavenderBg,
    onSurface = LavenderInk,
    surfaceVariant = LavenderSurface,
    onSurfaceVariant = LavenderMuted,
    surfaceContainerLowest = LavenderCard,
    surfaceContainerLow = LavenderCard,
    surfaceContainer = LavenderSurface,
    surfaceContainerHigh = LavenderHigh,
    surfaceContainerHighest = LavenderDivider,
    outline = LavenderMuted,
    outlineVariant = LavenderDivider,
    error = SoftRoseError,
    onError = LavenderCard,
    errorContainer = SoftRoseContainer,
    onErrorContainer = ColorErrorDark
)

private val LavenderDark = darkColorScheme(
    primary = LavenderGlow,
    onPrimary = DeepLavender,
    primaryContainer = LavenderGlowContainer,
    onPrimaryContainer = LavenderWash,
    secondary = MintGlow,
    onSecondary = MintInk,
    secondaryContainer = MintGlowContainer,
    onSecondaryContainer = MintWash,
    tertiary = BerryGlow,
    onTertiary = BerryInk,
    tertiaryContainer = BerryGlowContainer,
    onTertiaryContainer = BerryWash,
    background = LavenderNightBg,
    onBackground = LavenderNightInk,
    surface = LavenderNightBg,
    onSurface = LavenderNightInk,
    surfaceVariant = LavenderNightCard,
    onSurfaceVariant = LavenderNightMuted,
    surfaceContainerLowest = LavenderNightBg,
    surfaceContainerLow = LavenderNightCard,
    surfaceContainer = LavenderNightCard,
    surfaceContainerHigh = LavenderNightElevated,
    surfaceContainerHighest = LavenderNightOutline,
    outline = LavenderNightMuted,
    outlineVariant = LavenderNightOutline,
    error = NightError,
    onError = ColorErrorDark,
    errorContainer = NightErrorContainer,
    onErrorContainer = NightError
)

private fun colorSchemeFor(preset: OdakThemePreset, darkTheme: Boolean): ColorScheme = when (preset) {
    OdakThemePreset.BOTANICAL -> if (darkTheme) BotanicalDark else BotanicalLight
    OdakThemePreset.ARCTIC -> if (darkTheme) ArcticDark else ArcticLight
    OdakThemePreset.SAKURA -> if (darkTheme) SakuraDark else SakuraLight
    OdakThemePreset.LAVENDER -> if (darkTheme) LavenderDark else LavenderLight
}

val OdakShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun OdakTheme(
    darkTheme: Boolean = false,
    preset: OdakThemePreset = OdakThemePreset.BOTANICAL,
    content: @Composable () -> Unit
) {
    val colorScheme = colorSchemeFor(preset, darkTheme)
    MaterialTheme(
        colorScheme = colorScheme,
        typography = OdakTypography,
        shapes = OdakShapes,
        content = content
    )
}
