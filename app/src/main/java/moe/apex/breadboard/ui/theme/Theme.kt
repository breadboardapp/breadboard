package moe.apex.breadboard.ui.theme

import android.os.Build
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.LocalActivity
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import moe.apex.breadboard.preferences.DarkTheme
import moe.apex.breadboard.preferences.FontOption
import moe.apex.breadboard.preferences.LocalPreferences


private val DarkColorScheme = darkColorScheme(
    primary = Purple80,
    secondary = PurpleGrey80,
    tertiary = Pink80
)

private val LightColorScheme = lightColorScheme(
    primary = Purple40,
    secondary = PurpleGrey40,
    tertiary = Pink40

    /* Other default colors to override
background = Color(0xFFFFFBFE),
surface = Color(0xFFFFFBFE),
onPrimary = Color.White,
onSecondary = Color.White,
onTertiary = Color.White,
onBackground = Color(0xFF1C1B1F),
onSurface = Color(0xFF1C1B1F),
*/
)


@Immutable
data class BreadboardColors(
    val outlineStrong: Color,
    val titleBar: Color,
)


val LocalBreadboardColors = staticCompositionLocalOf {
    BreadboardColors(
        outlineStrong = Color.Unspecified,
        titleBar = Color.Unspecified,
    )
}


@Composable
fun shouldUseDarkTheme(): Boolean {
    val preferences = LocalPreferences.current

    return when (preferences.darkTheme) {
        DarkTheme.ON -> true
        DarkTheme.OFF -> false
        DarkTheme.AUTO -> isSystemInDarkTheme()
    }
}

@Composable
private fun preferredTypography(): Typography {
    val preferences = LocalPreferences.current

    return when (preferences.font) {
        FontOption.SYSTEM -> SystemTypography
        FontOption.GOOGLE_SANS_FLEX -> GoogleSansFlexTypography
    }
}

fun doesSystemSupportDarkTheme(): Boolean {
    /* Android 9 had some partial support for system dark theme,
       but older versions would have no support whatsoever. */
    return Build.VERSION.SDK_INT >= Build.VERSION_CODES.P
}


@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun BreadboardTheme(
    darkTheme: Boolean = shouldUseDarkTheme(),
    typography: Typography = preferredTypography(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    /* Ensure that the status bar and navigation bar colour scheme match the current app dark theme
       preference. This is necessary on Android 11 and lower if the app dark theme preference
       is the opposite of the system dark theme preference.

       This is not necessary for Android 12+ since we already sync the UiModeManager's app night mode
       preference to match the app dark theme preference, so the system changes the style accordingly. */
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
        val context = LocalActivity.current as ComponentActivity

        SideEffect(darkTheme) {
            val systemBarStyle = if (darkTheme) {
                SystemBarStyle.dark(
                    scrim = android.graphics.Color.TRANSPARENT
                )
            } else {
                SystemBarStyle.light(
                    scrim = android.graphics.Color.TRANSPARENT,
                    darkScrim = android.graphics.Color.TRANSPARENT
                )
            }

            context.enableEdgeToEdge(
                statusBarStyle = systemBarStyle,
                navigationBarStyle = systemBarStyle
            )
        }
    }

    var colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val extraColours = BreadboardColors(
        outlineStrong = colorScheme.outline.copy(),
        titleBar = if (darkTheme) {
            colorScheme.surfaceContainer
        } else {
            colorScheme.surfaceContainerHigh
        }.copy()
    )

    colorScheme = colorScheme.copy(
        outline = colorScheme.outlineVariant,
        background = if (darkTheme) colorScheme.surfaceContainerLow else colorScheme.surfaceContainer,
        surface = if (darkTheme) colorScheme.surfaceContainerLow else colorScheme.surfaceContainer,
        surfaceContainerLowest = if (darkTheme) colorScheme.surfaceContainerLow else colorScheme.surfaceContainerHigh,
        surfaceContainerLow = if (darkTheme) colorScheme.surfaceContainer else colorScheme.surfaceContainerLow,
        surfaceContainer = if (darkTheme) colorScheme.surfaceContainer else colorScheme.surfaceContainerLow,
        surfaceContainerHigh = if (darkTheme) colorScheme.surfaceContainerHigh else colorScheme.surfaceBright,
        surfaceContainerHighest = if (darkTheme) colorScheme.surfaceContainerHighest else colorScheme.surfaceContainerHigh
    )

    CompositionLocalProvider(LocalBreadboardColors provides extraColours) {
        MaterialExpressiveTheme(
            colorScheme = colorScheme,
            typography = typography,
            content = content
        )
    }
}


object BreadboardTheme {
    val colors: BreadboardColors
        @Composable
        get() = LocalBreadboardColors.current
}
