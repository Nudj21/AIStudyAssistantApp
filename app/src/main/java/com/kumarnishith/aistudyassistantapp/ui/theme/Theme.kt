package com.kumarnishith.aistudyassistantapp.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue

private val DarkColorScheme = darkColorScheme(
    primary = PrimaryDark,
    onPrimary = OnPrimaryDark,
    primaryContainer = PrimaryContainerDark,
    onPrimaryContainer = OnPrimaryContainerDark,
    secondary = SecondaryDark,
    onSecondary = OnSecondaryDark,
    secondaryContainer = SecondaryContainerDark,
    onSecondaryContainer = OnSecondaryContainerDark,
    tertiary = TertiaryDark,
    onTertiary = OnTertiaryDark,
    tertiaryContainer = TertiaryContainerDark,
    onTertiaryContainer = OnTertiaryContainerDark,
    background = BackgroundDark,
    surface = SurfaceDark,
    onBackground = OnBackgroundDark,
    onSurface = OnSurfaceDark
)

private val LightColorScheme = lightColorScheme(
    primary = PrimaryLight,
    onPrimary = OnPrimaryLight,
    primaryContainer = PrimaryContainerLight,
    onPrimaryContainer = OnPrimaryContainerLight,
    secondary = SecondaryLight,
    onSecondary = OnSecondaryLight,
    secondaryContainer = SecondaryContainerLight,
    onSecondaryContainer = OnSecondaryContainerLight,
    tertiary = TertiaryLight,
    onTertiary = OnTertiaryLight,
    tertiaryContainer = TertiaryContainerLight,
    onTertiaryContainer = OnTertiaryContainerLight,
    background = BackgroundLight,
    surface = SurfaceLight,
    onBackground = OnBackgroundLight,
    onSurface = OnSurfaceLight
)

@Composable
fun AIStudyAssistantAppTheme(
    darkTheme: Boolean = false,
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

    val animationSpec = tween<androidx.compose.ui.graphics.Color>(durationMillis = 500)

    val animatedBgStart by animateColorAsState(
        targetValue = if (darkTheme) DarkGlassBackgroundStart else LightGlassBackgroundStart,
        animationSpec = animationSpec,
        label = "bgStart"
    )
    val animatedBgEnd by animateColorAsState(
        targetValue = if (darkTheme) DarkGlassBackgroundEnd else LightGlassBackgroundEnd,
        animationSpec = animationSpec,
        label = "bgEnd"
    )
    val animatedSurface by animateColorAsState(
        targetValue = if (darkTheme) DarkGlassSurface else LightGlassSurface,
        animationSpec = animationSpec,
        label = "surface"
    )
    val animatedBorder by animateColorAsState(
        targetValue = if (darkTheme) DarkGlassBorder else LightGlassBorder,
        animationSpec = animationSpec,
        label = "border"
    )
    val animatedContent by animateColorAsState(
        targetValue = if (darkTheme) DarkGlassContent else LightGlassContent,
        animationSpec = animationSpec,
        label = "content"
    )

    val animatedGlassColors = GlassColors(
        backgroundStart = animatedBgStart,
        backgroundEnd = animatedBgEnd,
        surface = animatedSurface,
        border = animatedBorder,
        content = animatedContent
    )

    CompositionLocalProvider(LocalGlassColors provides animatedGlassColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}