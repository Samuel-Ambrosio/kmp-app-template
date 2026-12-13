package com.samuelav.app.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme.shapes
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.samuelav.presentation.common.app.AppState
import com.samuelav.presentation.common.app.rememberAppState
import com.samuelav.presentation.common.ui.theme.AppTheme.animations
import com.samuelav.presentation.common.ui.theme.AppTheme.colors
import com.samuelav.presentation.features.advert.AdvertBanner

@Composable
internal fun AppScaffold(
    modifier: Modifier,
    appState: AppState = rememberAppState(),
) {
    val isBottomBarVisible =
        appState.navBackStack.lastOrNull()?.let { it::class } in
            appState.appConfiguration.navItems.map { it.navKey::class }

    Scaffold(
        modifier = modifier,
        snackbarHost = {
            SnackbarHost(appState.snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    shape = shapes.medium,
                    containerColor = colors.primary,
                )
            }
        },
        content = { innerPadding ->
            Column(modifier = Modifier.padding(paddingValues = innerPadding)) {
                Box(modifier = Modifier.weight(1f)) {
                    AppNavHost(
                        modifier = Modifier.fillMaxSize(),
                        appState = appState,
                    )

                    FloatingBottomNavigationBar(
                        appState = appState,
                        isVisible = isBottomBarVisible,
                    )
                }

                AdvertBanner(modifier = Modifier.fillMaxWidth())
            }
        }
    )
}

@Composable
private fun BoxScope.FloatingBottomNavigationBar(appState: AppState, isVisible: Boolean) {
    AnimatedVisibility(
        modifier = Modifier.align(Alignment.BottomCenter),
        visible = isVisible,
        enter = animations.bottomBarVisibilityEnter,
        exit = animations.bottomBarVisibilityExit,
    ) {
        AppBottomNavigationBar(appState = appState)
    }
}
