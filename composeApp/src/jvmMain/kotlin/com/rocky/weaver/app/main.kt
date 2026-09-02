package com.rocky.weaver.app

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.application
import com.rocky.weaver.core.database.databaseModule
import com.rocky.weaver.core.designsystem.theme.LinearColors
import com.rocky.weaver.core.designsystem.theme.LinearTheme
import com.rocky.weaver.app.di.appModule
import org.jetbrains.jewel.foundation.theme.JewelTheme
import org.jetbrains.jewel.intui.standalone.theme.IntUiTheme
import org.jetbrains.jewel.intui.standalone.theme.darkThemeDefinition
import org.jetbrains.jewel.intui.standalone.theme.default
import org.jetbrains.jewel.intui.window.decoratedWindow
import org.jetbrains.jewel.intui.window.styling.dark
import org.jetbrains.jewel.ui.ComponentStyling
import org.jetbrains.jewel.ui.component.Text
import org.jetbrains.jewel.window.DecoratedWindow
import org.jetbrains.jewel.window.TitleBar
import org.jetbrains.jewel.window.newFullscreenControls
import org.jetbrains.jewel.window.styling.TitleBarColors
import org.jetbrains.jewel.window.styling.TitleBarStyle
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.context.startKoin

private val marketingBlackAwt = java.awt.Color(0x08, 0x09, 0x0A)

fun main() {
    System.setProperty("apple.awt.application.name", "Weaver")
    System.setProperty("apple.laf.useScreenMenuBar", "true")

    startKoin {
        modules(appModule, databaseModule)
    }

    application {
        IntUiTheme(
            theme = JewelTheme.darkThemeDefinition(),
            styling = ComponentStyling.default().decoratedWindow(
                titleBarStyle = TitleBarStyle.dark(
                    colors = TitleBarColors.dark(
                        backgroundColor = LinearColors.MarketingBlack,
                        inactiveBackground = LinearColors.MarketingBlack,
                        borderColor = LinearColors.BorderSubtle
                    )
                )
            ),
        ) {
            DecoratedWindow(
                onCloseRequest = ::exitApplication,
            ) {
                window.background = marketingBlackAwt

                window.extendedState = java.awt.Frame.MAXIMIZED_BOTH

                window.minimumSize = java.awt.Dimension(1440, 900)

                LinearTheme {
                    val viewModel = koinViewModel<MainViewModel>()
                    val state by viewModel.state.collectAsState()

                    TitleBar(Modifier.newFullscreenControls()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(end = 76.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Weaver",
                                color = LinearColors.TextQuaternary
                            )
                        }
                    }

                    App(
                        backStack = state.backStack,
                        onNavigate = { viewModel.processIntent(MainIntent.ReferenceNavigate(it)) },
                        onBack = { viewModel.processIntent(MainIntent.PopBackStack) },
                        onNavigateToSettings = { viewModel.processIntent(MainIntent.NavigateToSettings) }
                    )
                }
            }
        }
    }
}