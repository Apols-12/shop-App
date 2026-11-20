package com.apols.shopapp.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

// Modern Luxe Indigo & Emerald Palette
val Primary_Light = Color(0xFF6366F1)       // Indigo
val OnPrimary_Light = Color(0xFFFFFFFF)
val PrimaryContainer_Light = Color(0xFFE0E7FF)
val OnPrimaryContainer_Light = Color(0xFF3730A3)

val Secondary_Light = Color(0xFF10B981)     // Emerald
val OnSecondary_Light = Color(0xFFFFFFFF)
val SecondaryContainer_Light = Color(0xFFD1FAE5)
val OnSecondaryContainer_Light = Color(0xFF065F46)

val Tertiary_Light = Color(0xFFF59E0B)      // Amber
val OnTertiary_Light = Color(0xFFFFFFFF)

val Background_Light = Color(0xFFF8FAFC)
val OnBackground_Light = Color(0xFF0F172A)
val Surface_Light = Color(0xFFFFFFFF)
val OnSurface_Light = Color(0xFF0F172A)
val SurfaceVariant_Light = Color(0xFFF1F5F9)
val OnSurfaceVariant_Light = Color(0xFF475569)

private val LightColors = lightColorScheme(
    primary = Primary_Light,
    onPrimary = OnPrimary_Light,
    primaryContainer = PrimaryContainer_Light,
    onPrimaryContainer = OnPrimaryContainer_Light,
    secondary = Secondary_Light,
    onSecondary = OnSecondary_Light,
    secondaryContainer = SecondaryContainer_Light,
    onSecondaryContainer = OnSecondaryContainer_Light,
    tertiary = Tertiary_Light,
    onTertiary = OnTertiary_Light,
    background = Background_Light,
    onBackground = OnBackground_Light,
    surface = Surface_Light,
    onSurface = OnSurface_Light,
    surfaceVariant = SurfaceVariant_Light,
    onSurfaceVariant = OnSurfaceVariant_Light
)

val Primary_Dark = Color(0xFF818CF8)        // Light Indigo
val OnPrimary_Dark = Color(0xFF1E1B4B)
val PrimaryContainer_Dark = Color(0xFF3730A3)
val OnPrimaryContainer_Dark = Color(0xFFE0E7FF)

val Secondary_Dark = Color(0xFF34D399)      // Light Emerald
val OnSecondary_Dark = Color(0xFF022C22)
val SecondaryContainer_Dark = Color(0xFF065F46)
val OnSecondaryContainer_Dark = Color(0xFFD1FAE5)

val Tertiary_Dark = Color(0xFFFBBF24)       // Light Amber
val OnTertiary_Dark = Color(0xFF451A03)

val Background_Dark = Color(0xFF0B0F19)     // Deep Obsidian
val OnBackground_Dark = Color(0xFFF1F5F9)
val Surface_Dark = Color(0xFF111827)
val OnSurface_Dark = Color(0xFFF1F5F9)
val SurfaceVariant_Dark = Color(0xFF1F2937)
val OnSurfaceVariant_Dark = Color(0xFF9CA3AF)

private val DarkColors = darkColorScheme(
    primary = Primary_Dark,
    onPrimary = OnPrimary_Dark,
    primaryContainer = PrimaryContainer_Dark,
    onPrimaryContainer = OnPrimaryContainer_Dark,
    secondary = Secondary_Dark,
    onSecondary = OnSecondary_Dark,
    secondaryContainer = SecondaryContainer_Dark,
    onSecondaryContainer = OnSecondaryContainer_Dark,
    tertiary = Tertiary_Dark,
    onTertiary = OnTertiary_Dark,
    background = Background_Dark,
    onBackground = OnBackground_Dark,
    surface = Surface_Dark,
    onSurface = OnSurface_Dark,
    surfaceVariant = SurfaceVariant_Dark,
    onSurfaceVariant = OnSurfaceVariant_Dark
)

@Composable
fun ShopManagerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Set dynamicColor to false by default so our stunning custom theme stands out consistently
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colors = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColors
        else -> LightColors
    }

    MaterialTheme(
        colorScheme = colors,
        typography = Typography,
        content = content
    )
}
