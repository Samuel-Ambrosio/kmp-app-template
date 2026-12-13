package com.samuelav.app.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.UIKitInteropInteractionMode
import androidx.compose.ui.viewinterop.UIKitInteropProperties
import androidx.compose.ui.viewinterop.UIKitViewController
import androidx.compose.ui.window.ComposeUIViewController
import com.samuelav.presentation.common.ui.theme.AppTheme
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.useContents
import platform.Foundation.NSProcessInfo
import platform.UIKit.UIBlurEffect
import platform.UIKit.UIBlurEffectStyle
import platform.UIKit.UIGlassEffect
import platform.UIKit.UIGlassEffectStyle
import platform.UIKit.UIViewController
import platform.UIKit.UIVisualEffect
import platform.UIKit.UIVisualEffectView
import platform.UIKit.addChildViewController
import platform.UIKit.didMoveToParentViewController

private const val GLASS_IOS_MAJOR_VERSION = 26

// The glass material samples what is painted behind it, so the effect view is placed above the Metal
// canvas. Compose cannot draw over an overlay interop view: the bar's items render in a nested
// Compose scene hosted inside the effect view instead of in the surrounding scene.
@OptIn(ExperimentalComposeUiApi::class)
@Composable
internal actual fun BottomNavigationBarSurface(modifier: Modifier, content: @Composable () -> Unit) {
    val currentContent by rememberUpdatedState(content)

    Box(modifier = modifier) {
        UIKitViewController(
            factory = {
                GlassBarViewController(
                    contentViewController =
                        ComposeUIViewController(configure = { opaque = false }) {
                            AppTheme { currentContent() }
                        },
                )
            },
            modifier = Modifier.matchParentSize(),
            properties =
                UIKitInteropProperties(
                    interactionMode = UIKitInteropInteractionMode.NonCooperative,
                    placedAsOverlay = true,
                ),
        )
    }
}

private class GlassBarViewController(
    private val contentViewController: UIViewController,
) : UIViewController(nibName = null, bundle = null) {

    private val effectView = UIVisualEffectView(effect = bottomBarEffect())

    override fun loadView() {
        setView(effectView)
    }

    override fun viewDidLoad() {
        super.viewDidLoad()
        effectView.clipsToBounds = true
        addChildViewController(contentViewController)
        effectView.contentView.addSubview(contentViewController.view)
        contentViewController.didMoveToParentViewController(this)
    }

    @OptIn(ExperimentalForeignApi::class)
    override fun viewDidLayoutSubviews() {
        super.viewDidLayoutSubviews()
        val bounds = effectView.bounds
        contentViewController.view.setFrame(bounds)
        effectView.layer.cornerRadius = bounds.useContents { size.height } / 2
    }
}

private fun bottomBarEffect(): UIVisualEffect =
    if (isGlassAvailable()) {
        UIGlassEffect.effectWithStyle(UIGlassEffectStyle.UIGlassEffectStyleRegular)
    } else {
        UIBlurEffect.effectWithStyle(UIBlurEffectStyle.UIBlurEffectStyleSystemThinMaterial)
    }

@OptIn(ExperimentalForeignApi::class)
private fun isGlassAvailable(): Boolean =
    NSProcessInfo.processInfo.operatingSystemVersion.useContents { majorVersion >= GLASS_IOS_MAJOR_VERSION }
