package com.samuelav.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.samuelav.presentation.common.app.AppState
import com.samuelav.presentation.common.app.configuration.AppConfiguration
import com.samuelav.presentation.common.app.navigation.NavItem
import com.samuelav.presentation.common.extensions.clearAndAdd
import com.samuelav.presentation.common.ui.theme.AppTheme
import com.samuelav.presentation.common.ui.theme.AppTheme.colors
import com.samuelav.presentation.common.ui.theme.AppTheme.spacing
import org.jetbrains.compose.resources.stringResource

private val BAR_HEIGHT = 60.dp
private val ITEM_WIDTH = 64.dp
private val ITEM_HEIGHT = 48.dp
private val ITEM_ICON_SIZE = 24.dp
private const val SELECTED_BACKGROUND_ALPHA = 0.12f

@Composable
internal fun AppBottomNavigationBar(appState: AppState) {
    val navItems = appState.appConfiguration.navItems
    val lastNavItemKey =
        appState.navBackStack.lastOrNull { navKey ->
            navKey::class in navItems.map { it.navKey::class }
        }
    val currentNavItem = navItems.firstOrNull { navItem ->
        lastNavItemKey != null && navItem.navKey::class == lastNavItemKey::class
    } ?: NavItem.Home

    AppBottomNavigationBarContent(
        navItems = navItems,
        currentNavItem = currentNavItem,
        onNavItemClick = { navItem ->
            appState.navBackStack.clearAndAdd(NavItem.Home.navKey, navItem.navKey)
        },
    )
}

@Composable
private fun AppBottomNavigationBarContent(
    navItems: List<NavItem>,
    currentNavItem: NavItem,
    onNavItemClick: (NavItem) -> Unit,
) {
    // iOS paints the bar in a native glass view that Compose cannot measure, so the bar states its
    // own size instead of wrapping its items.
    val barWidth = ITEM_WIDTH * navItems.size + spacing.m * (navItems.size + 1)

    BottomNavigationBarSurface(
        modifier =
            Modifier
                .padding(horizontal = spacing.m, vertical = spacing.xs)
                .size(width = barWidth, height = BAR_HEIGHT),
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(spacing.m, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            navItems.forEach { navItem ->
                AppBottomNavigationBarItem(
                    navItem = navItem,
                    isSelected = navItem == currentNavItem,
                    onClick = { onNavItemClick(navItem) },
                )
            }
        }
    }
}

@Composable
private fun AppBottomNavigationBarItem(
    navItem: NavItem,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val selectionBackground =
        if (isSelected) {
            colors.onSurface.copy(alpha = SELECTED_BACKGROUND_ALPHA)
        } else {
            Color.Transparent
        }

    Box(
        modifier =
            Modifier
                .size(width = ITEM_WIDTH, height = ITEM_HEIGHT)
                .clip(CircleShape)
                .background(selectionBackground)
                .selectable(
                    selected = isSelected,
                    role = Role.Tab,
                    onClick = onClick,
                ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            modifier = Modifier.size(ITEM_ICON_SIZE),
            painter = navItem.icon.painter,
            contentDescription = stringResource(navItem.contentDescription),
            tint = colors.primary,
        )
    }
}

@Preview
@Composable
private fun AppBottomNavigationBarPreview() {
    AppTheme {
        Surface(color = colors.background) {
            AppBottomNavigationBarContent(
                navItems = AppConfiguration().navItems,
                currentNavItem = NavItem.Home,
                onNavItemClick = {},
            )
        }
    }
}
