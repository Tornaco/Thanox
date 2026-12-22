package github.tornaco.android.thanos.module.compose.common.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.SideEffect
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import top.yukonga.miuix.kmp.theme.ColorSchemeMode
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.ThemeController

/**
 * Miuix (HyperOS/MIUI 风格) 主题入口。
 *
 * 与 [ThanoxExpressiveTheme] 平行存在：页面可按需切换，默认仍是 Material Expressive。
 *
 * 兼容策略：Thanox 现有控件都是 Material3 组件，而 [MiuixTheme] 只提供 miuix 自己的
 * LocalColors/LocalTextStyles，不提供 Material3 的 LocalColorScheme。因此这里在
 * MiuixTheme 内部再包一层 MaterialTheme，把 miuix 调色板映射成 Material3 ColorScheme，
 * 这样无需改写任何现有控件即可看到 miuix 配色；同时 miuix 原生控件也能读到自己的 locals。
 *
 * 另外保留 Thanox 自研 widget 依赖的 CompositionLocal（LocalThanoxColorSchema /
 * LocalGradientColors），值同样取自 miuix 调色板。
 */
@Composable
fun ThanoxMiuixTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val controller = remember(darkTheme) {
        ThemeController(
            colorSchemeMode = if (darkTheme) ColorSchemeMode.Dark else ColorSchemeMode.Light,
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            window?.let {
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
            }
        }
    }

    MiuixTheme(controller = controller) {
        // MiuixTheme.colorScheme 是 @Composable 属性，必须在 MiuixTheme content 内读取。
        val miuix = MiuixTheme.colorScheme

        val materialColorScheme = if (darkTheme) {
            darkColorScheme(
                primary = miuix.primary,
                onPrimary = miuix.onPrimary,
                primaryContainer = miuix.primaryContainer,
                onPrimaryContainer = miuix.onPrimaryContainer,
                secondary = miuix.secondary,
                onSecondary = miuix.onSecondary,
                secondaryContainer = miuix.secondaryContainer,
                onSecondaryContainer = miuix.onSecondaryContainer,
                tertiary = miuix.primaryVariant,
                onTertiary = miuix.onPrimaryVariant,
                tertiaryContainer = miuix.tertiaryContainer,
                onTertiaryContainer = miuix.onTertiaryContainer,
                background = miuix.background,
                onBackground = miuix.onBackground,
                surface = miuix.surface,
                onSurface = miuix.onSurface,
                surfaceVariant = miuix.surfaceVariant,
                onSurfaceVariant = miuix.onSurfaceVariantSummary,
                error = miuix.error,
                onError = miuix.onError,
                errorContainer = miuix.errorContainer,
                onErrorContainer = miuix.onErrorContainer,
                outline = miuix.outline,
                surfaceContainer = miuix.surfaceContainer,
                surfaceContainerLow = miuix.surfaceContainer,
                surfaceContainerHigh = miuix.surfaceContainerHigh,
                surfaceContainerHighest = miuix.surfaceContainerHighest,
            )
        } else {
            lightColorScheme(
                primary = miuix.primary,
                onPrimary = miuix.onPrimary,
                primaryContainer = miuix.primaryContainer,
                onPrimaryContainer = miuix.onPrimaryContainer,
                secondary = miuix.secondary,
                onSecondary = miuix.onSecondary,
                secondaryContainer = miuix.secondaryContainer,
                onSecondaryContainer = miuix.onSecondaryContainer,
                tertiary = miuix.primaryVariant,
                onTertiary = miuix.onPrimaryVariant,
                tertiaryContainer = miuix.tertiaryContainer,
                onTertiaryContainer = miuix.onTertiaryContainer,
                background = miuix.background,
                onBackground = miuix.onBackground,
                surface = miuix.surface,
                onSurface = miuix.onSurface,
                surfaceVariant = miuix.surfaceVariant,
                onSurfaceVariant = miuix.onSurfaceVariantSummary,
                error = miuix.error,
                onError = miuix.onError,
                errorContainer = miuix.errorContainer,
                onErrorContainer = miuix.onErrorContainer,
                outline = miuix.outline,
                surfaceContainer = miuix.surfaceContainer,
                surfaceContainerLow = miuix.surfaceContainer,
                surfaceContainerHigh = miuix.surfaceContainerHigh,
                surfaceContainerHighest = miuix.surfaceContainerHighest,
            )
        }

        val thanoxColorScheme = ThanoxColorScheme(
            cardBgColor = miuix.surfaceContainer,
            isDarkTheme = darkTheme,
        )
        val gradientColors = GradientColors(
            top = miuix.surfaceContainerHigh,
            bottom = miuix.primaryContainer,
            container = miuix.background,
        )

        CompositionLocalProvider(
            LocalThanoxColorSchema provides thanoxColorScheme,
            LocalGradientColors provides gradientColors,
        ) {
            MaterialTheme(
                colorScheme = materialColorScheme,
                typography = Typography,
                shapes = Shapes(largeIncreased = RoundedCornerShape(36.dp)),
            ) {
                content()
            }
        }
    }
}
