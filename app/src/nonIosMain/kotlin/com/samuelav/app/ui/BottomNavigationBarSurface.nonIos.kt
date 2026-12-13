package com.samuelav.app.ui

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.samuelav.presentation.common.ui.theme.AppTheme.colors

private const val BAR_ALPHA = 0.92f

@Composable
internal actual fun BottomNavigationBarSurface(modifier: Modifier, content: @Composable () -> Unit) {
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = colors.surfaceContainer.copy(alpha = BAR_ALPHA),
        contentColor = colors.primary,
        content = content,
    )
}
