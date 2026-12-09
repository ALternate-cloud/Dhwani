package com.example.spotifly.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Design tokens for the Deep Descent UI theme.
 */
object DeepDescentTokens {
    // Depth gradient stops (top to bottom)
    val Depth0 = Color(0xFF0E5C86)
    val Depth12 = Color(0xFF0B3A5B)
    val Depth30 = Color(0xFF082447)
    val Depth55 = Color(0xFF050F2C)
    val Depth80 = Color(0xFF03061A)
    val Depth100 = Color(0xFF02030F)

    val DepthGradientBrush: Brush
        @Composable
        get() = when (LocalSecretPalette.current) {
            "BIOLUMINESCENT" -> Brush.verticalGradient(
                0.00f to Color(0xFF066E75),
                0.22f to Color(0xFF04445B),
                0.55f to Color(0xFF021C38),
                1.00f to Color(0xFF010814)
            )
            "VOID_OLED" -> Brush.verticalGradient(
                0.00f to Color(0xFF071A2E),
                0.35f to Color(0xFF020710),
                0.70f to Color(0xFF000000),
                1.00f to Color(0xFF000000)
            )
            "SOLAR_CRIMSON" -> Brush.verticalGradient(
                0.00f to Color(0xFF6B1539),
                0.22f to Color(0xFF420D2D),
                0.55f to Color(0xFF1D071E),
                1.00f to Color(0xFF06020C)
            )
            else -> Brush.verticalGradient(
                0.00f to Depth0,
                0.12f to Depth12,
                0.30f to Depth30,
                0.55f to Depth55,
                0.80f to Depth80,
                1.00f to Depth100
            )
        }

    // Accents & Ink (reactive to user-selected AccentTheme; defaults to Deep Teal #5CF2D6)
    val AccentTeal: Color @Composable get() = LocalAccentTheme.current.primary
    val AccentViolet = Color(0xFFB58CFF)
    val HomePlayViolet = Color(0xFFA07BFF)
    val PlayIconDark = Color(0xFF0B1030)

    val TextPrimary = Color(0xFFF2FBFF)
    val TextSubtext = Color(0xFFBFE3F2)
    val ChipText = Color(0xFFE6F7FF)
    val DepthLabelColor = Color(0xFF7FE7F5)

    // Glass & Surfaces
    val GlassFill = Color(0x12FFFFFF) // white at ~7%
    val GlassCardFill = Color(0x0FFFFFFF) // white at ~6%
    val GlassBorder = Color(0x597FE7F5) // #7FE7F5 at ~35%
    val GlassBorderSubtle = Color(0x407FE7F5) // #7FE7F5 at 25%
    val GlassBorderStrong = Color(0x807FE7F5) // #7FE7F5 at 50%

    val ChipSelectedFill: Color @Composable get() = LocalAccentTheme.current.primary.copy(alpha = 0.20f)
    val ChipSelectedGlow: Color @Composable get() = LocalAccentTheme.current.primary.copy(alpha = 0.40f)
    val MiniPlayerBackground = Color(0xFF081430) // 100% opaque to prevent text bleed-through
    val SearchBarBackground = Color(0xE6081430) // rgba(8,20,48,.9)
    val BottomNavBackground = Color(0xFF02030F)

    // Porthole & Bubble colors
    val PortholeRim = Color(0xFF4B6D86)
    val PortholeInnerRing = Color(0xFF0B1030)
    val BubbleBorder = Color(0xB3BEF0FF) // rgba(190,240,255,.7)
    val BubbleFill = Color(0x1FBEF0FF) // rgba(190,240,255,.12)
    val RankBubbleBorder = Color(0x99BEF0FF) // rgba(190,240,255,.6)

    // Radii
    val ChipRadius = 20.dp
    val RowPillRadius = 28.dp
    val CardRadius = 24.dp
    val HeroDomeTopRadius = 175.dp
    val HeroDomeBottomRadius = 28.dp

    // Typography styles
    val HeadingStyle = TextStyle(
        fontFamily = SpaceGroteskFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 18.5.sp,
        color = TextPrimary
    )

    val ScreenTitleStyle = TextStyle(
        fontFamily = SpaceGroteskFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        color = TextPrimary
    )

    val SectionTitleStyle = TextStyle(
        fontFamily = SpaceGroteskFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        color = TextPrimary
    )

    val DepthLabelStyle = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 10.sp,
        letterSpacing = 1.4.sp, // 0.14em at 10sp
        color = DepthLabelColor
    )

    val ItemTitleStyle = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        color = TextPrimary
    )

    val ItemSubtitleStyle = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        color = TextSubtext
    )

    // Fallback card gradients matching the reference aesthetic
    val CoverGradients: List<List<Color>> = listOf(
        listOf(Color(0xFFC9A27A), Color(0xFF5B3F2A)),
        listOf(Color(0xFF6FC3A3), Color(0xFF1E4D4A)),
        listOf(Color(0xFFE9B44C), Color(0xFF7A2E1D)),
        listOf(Color(0xFFD8D8E8), Color(0xFF444058)),
        listOf(Color(0xFFE5544B), Color(0xFF2B1A4A)),
        listOf(Color(0xFFC23B5E), Color(0xFF3B1030)),
        listOf(Color(0xFF3B6DFF), Color(0xFF0B1030)),
        listOf(Color(0xFFF2C14E), Color(0xFFB3345A))
    )
}
