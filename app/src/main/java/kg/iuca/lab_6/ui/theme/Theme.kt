package kg.iuca.lab_6.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val LightColorScheme = lightColorScheme(
    primary = EmeraldTeal,
    onPrimary = OnEmeraldTeal,
    primaryContainer = EmeraldTealContainer,
    onPrimaryContainer = OnEmeraldTealContainer,
    secondary = SlateMint,
    onSecondary = OnSlateMint,
    secondaryContainer = SlateMintContainer,
    onSecondaryContainer = OnSlateMintContainer,
    tertiary = CoolFinancialSlate,
    onTertiary = OnCoolFinancialSlate,
    tertiaryContainer = CoolFinancialSlateContainer,
    onTertiaryContainer = OnCoolFinancialSlateContainer,
    background = SlateBackgroundLight,
    onBackground = OnSlateBackgroundLight,
    surface = SlateSurfaceLight,
    onSurface = OnSlateSurfaceLight,
    surfaceVariant = SlateSurfaceVariantLight,
    onSurfaceVariant = OnSlateSurfaceVariantLight,
    surfaceContainer = SlateSurfaceContainerLight,
    surfaceContainerLow = SlateSurfaceContainerLowLight,
    surfaceContainerHigh = SlateSurfaceContainerHighLight,
    outline = SlateOutlineLight,
    outlineVariant = SlateOutlineVariantLight
)

private val DarkColorScheme = darkColorScheme(
    primary = EmeraldTealDark,
    onPrimary = OnEmeraldTealDark,
    primaryContainer = EmeraldTealContainerDark,
    onPrimaryContainer = OnEmeraldTealContainerDark,
    secondary = SlateMintDark,
    onSecondary = OnSlateMintDark,
    secondaryContainer = SlateMintContainerDark,
    onSecondaryContainer = OnSlateMintContainerDark,
    tertiary = CoolFinancialSlateDark,
    onTertiary = OnCoolFinancialSlateDark,
    tertiaryContainer = CoolFinancialSlateContainerDark,
    onTertiaryContainer = OnCoolFinancialSlateContainerDark,
    background = SlateBackgroundDark,
    onBackground = OnSlateBackgroundDark,
    surface = SlateSurfaceDark,
    onSurface = OnSlateSurfaceDark,
    surfaceVariant = SlateSurfaceVariantDark,
    onSurfaceVariant = OnSlateSurfaceVariantDark,
    surfaceContainer = SlateSurfaceContainerDark,
    surfaceContainerLow = SlateSurfaceContainerLowDark,
    surfaceContainerHigh = SlateSurfaceContainerHighDark,
    outline = SlateOutlineDark,
    outlineVariant = SlateOutlineVariantDark
)

@Composable
fun Lab_6Theme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
