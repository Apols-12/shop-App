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

val Primary_Light = Color(0xFF2E6B47)
val Secondary_Light = Color(0xFF6B538C)
val PrimaryContainer_Light = Color(0xFFD0F0DB)
val OnPrimary_Light = Color(0xFFFFFFFF)
val OnPrimaryContainer_Light = Color(0xFF00210E)
val OnSecondary_Light = Color(0xFFFFFFFF)
val SecondaryContainer_Light = Color(0xFFEEDCFF)
val OnSecondaryContainer_Light = Color(0xFF250F44)
val BackGround_Light = Color(0xFFF7F9FA)
val OnBackGround_Light = Color(0xFF191C1B)

private val LightColors = lightColorScheme(
    primary = Primary_Light,
    secondary = Secondary_Light,
    primaryContainer = PrimaryContainer_Light,
    onPrimary = OnPrimary_Light,
    onPrimaryContainer = OnPrimaryContainer_Light,
    onSecondary = OnSecondary_Light,
    secondaryContainer = SecondaryContainer_Light,
    onSecondaryContainer = OnSecondaryContainer_Light,
    background = BackGround_Light,
    onBackground = OnBackGround_Light
)

val Primary_Dark = Color(0xFF82D79E)
val Secondary_Dark = Color(0xFFD6BAFF)
val PrimaryContainer_Dark = Color(0xFF0F522E)
val OnPrimary_Dark = Color(0xFF00391A)
val OnPrimaryContainer_Dark = Color(0xFFD0F0DB)
val OnSecondary_Dark = Color(0xFF3B255A)
val SecondaryContainer_Dark = Color(0xFF523B73)
val OnSecondaryContainer_Dark = Color(0xFFEEDCFF)
val BackGround_Dark = Color(0xFF191C1B)
val OnBackGround_Dark = Color(0xFFE1E3E0)

private val DarkColors = darkColorScheme(
    primary = Primary_Dark,
    secondary = Secondary_Dark,
    primaryContainer = PrimaryContainer_Dark,
    onPrimary = OnPrimary_Dark,
    onPrimaryContainer = OnPrimaryContainer_Dark,
    onSecondary = OnSecondary_Dark,
    secondaryContainer = SecondaryContainer_Dark,
    onSecondaryContainer = OnSecondaryContainer_Dark,
    background = BackGround_Dark,
    onBackground = OnBackGround_Dark
)

@Composable
fun ShopManagerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = true,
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

    MaterialTheme(colorScheme = colors, content = content)
}
