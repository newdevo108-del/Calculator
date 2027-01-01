package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.ThemeMode
import com.example.ui.screens.CalculatorScreen
import com.example.ui.screens.ConverterScreen
import com.example.ui.screens.HistoryBottomSheet
import com.example.ui.screens.HistoryContent
import com.example.ui.screens.SettingsBottomSheet
import com.example.ui.theme.CalcFlowTheme
import com.example.ui.theme.CalcTheme
import com.example.viewmodel.AppDestination
import com.example.viewmodel.CalcViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: CalcViewModel = viewModel()
            val settings by vm.settings.collectAsStateWithLifecycle()
            val systemDark = isSystemInDarkTheme()
            val isDark = when (settings.themeMode) {
                ThemeMode.SYSTEM -> systemDark
                ThemeMode.DARK -> true
                ThemeMode.LIGHT -> false
            }

            SideEffect {
                val style = if (isDark) {
                    SystemBarStyle.dark(Color.Transparent.toArgb())
                } else {
                    SystemBarStyle.light(Color.Transparent.toArgb(), Color.Transparent.toArgb())
                }
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
            }

            CalcFlowTheme(darkTheme = isDark) {
                CalcFlowApp(vm = vm)
            }
        }
    }
}

@Composable
fun CalcFlowApp(vm: CalcViewModel) {
    val calcState by vm.calcState.collectAsStateWithLifecycle()
    val converterState by vm.converterState.collectAsStateWithLifecycle()
    val settings by vm.settings.collectAsStateWithLifecycle()
    val activeTab by vm.activeTab.collectAsStateWithLifecycle()
    val history by vm.history.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var showHistorySheet by remember { mutableStateOf(false) }
    var showSettingsSheet by remember { mutableStateOf(false) }

    // Return to Calculator tab when pressing back from Converter
    BackHandler(enabled = activeTab == AppDestination.CONVERTER) {
        vm.setTab(AppDestination.CALCULATOR)
    }

    val showToastMessage: (String) -> Unit = { msg ->
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(msg)
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isExpanded = maxWidth >= 840.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (!isExpanded) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 0.dp,
                    ) {
                        NavigationBarItem(
                            selected = activeTab == AppDestination.CALCULATOR,
                            onClick = { vm.setTab(AppDestination.CALCULATOR) },
                            icon = {
                                Icon(
                                    imageVector = if (activeTab == AppDestination.CALCULATOR) {
                                        Icons.Filled.Calculate
                                    } else {
                                        Icons.Outlined.Calculate
                                    },
                                    contentDescription = stringResource(R.string.nav_calculator),
                                )
                            },
                            label = { Text(stringResource(R.string.nav_calculator)) },
                            modifier = Modifier.testTag("nav_calculator"),
                        )
                        NavigationBarItem(
                            selected = activeTab == AppDestination.CONVERTER,
                            onClick = { vm.setTab(AppDestination.CONVERTER) },
                            icon = {
                                Icon(
                                    imageVector = if (activeTab == AppDestination.CONVERTER) {
                                        Icons.Filled.SwapHoriz
                                    } else {
                                        Icons.Outlined.SwapHoriz
                                    },
                                    contentDescription = stringResource(R.string.nav_converter),
                                )
                            },
                            label = { Text(stringResource(R.string.nav_converter)) },
                            modifier = Modifier.testTag("nav_converter"),
                        )
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (isExpanded) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                    ) {
                        Spacer(modifier = Modifier.weight(1f))
                        NavigationRailItem(
                            selected = activeTab == AppDestination.CALCULATOR,
                            onClick = { vm.setTab(AppDestination.CALCULATOR) },
                            icon = {
                                Icon(
                                    imageVector = if (activeTab == AppDestination.CALCULATOR) {
                                        Icons.Filled.Calculate
                                    } else {
                                        Icons.Outlined.Calculate
                                    },
                                    contentDescription = stringResource(R.string.nav_calculator),
                                )
                            },
                            label = { Text(stringResource(R.string.nav_calculator)) },
                            modifier = Modifier.testTag("rail_calculator"),
                        )
                        NavigationRailItem(
                            selected = activeTab == AppDestination.CONVERTER,
                            onClick = { vm.setTab(AppDestination.CONVERTER) },
                            icon = {
                                Icon(
                                    imageVector = if (activeTab == AppDestination.CONVERTER) {
                                        Icons.Filled.SwapHoriz
                                    } else {
                                        Icons.Outlined.SwapHoriz
                                    },
                                    contentDescription = stringResource(R.string.nav_converter),
                                )
                            },
                            label = { Text(stringResource(R.string.nav_converter)) },
                            modifier = Modifier.testTag("rail_converter"),
                        )
                        Spacer(modifier = Modifier.weight(1f))
                    }
                    VerticalDivider(color = CalcTheme.keys.subtleDivider)
                }

                Crossfade(
                    targetState = activeTab,
                    label = "tab_crossfade",
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                ) { tab ->
                    when (tab) {
                        AppDestination.CALCULATOR -> {
                            Row(modifier = Modifier.fillMaxSize()) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight(),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    CalculatorScreen(
                                        state = calcState,
                                        settings = settings,
                                        showHistoryButton = !isExpanded,
                                        onDigit = vm::onDigit,
                                        onDecimal = vm::onDecimal,
                                        onOperator = vm::onOperator,
                                        onPercent = vm::onPercent,
                                        onConstant = vm::onConstant,
                                        onFunction = vm::onFunction,
                                        onLeftParen = vm::onLeftParen,
                                        onRightParen = vm::onRightParen,
                                        onToggleSign = vm::onToggleSign,
                                        onBackspace = vm::onBackspace,
                                        onClear = vm::onClear,
                                        onEquals = vm::onEquals,
                                        onToggleAngleMode = vm::toggleAngleMode,
                                        onToggleScientific = vm::toggleScientificExpanded,
                                        onOpenHistory = { showHistorySheet = true },
                                        onOpenSettings = { showSettingsSheet = true },
                                        onShowMessage = showToastMessage,
                                        modifier = Modifier.widthIn(max = 560.dp),
                                    )
                                }

                                if (isExpanded) {
                                    VerticalDivider(color = CalcTheme.keys.subtleDivider)
                                    HistoryContent(
                                        history = history,
                                        onReuseExpression = vm::reuseExpression,
                                        onReuseResult = vm::reuseResult,
                                        onDeleteItem = vm::deleteHistoryItem,
                                        onClearAll = vm::clearHistory,
                                        modifier = Modifier
                                            .width(340.dp)
                                            .fillMaxHeight()
                                            .padding(top = 12.dp),
                                    )
                                }
                            }
                        }

                        AppDestination.CONVERTER -> {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center,
                            ) {
                                ConverterScreen(
                                    state = converterState,
                                    hapticEnabled = settings.hapticEnabled,
                                    onCategoryChange = vm::setConverterCategory,
                                    onKeyPress = vm::onConverterKey,
                                    onGstRateChange = vm::setGstRate,
                                    onGstInclusiveChange = vm::setGstInclusive,
                                    onFromUnitChange = vm::setFromUnit,
                                    onToUnitChange = vm::setToUnit,
                                    onSwapUnits = vm::swapUnits,
                                    onUseInCalculator = vm::useConverterValueInCalculator,
                                    onOpenSettings = { showSettingsSheet = true },
                                    modifier = Modifier.widthIn(max = 560.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showHistorySheet) {
        HistoryBottomSheet(
            history = history,
            onReuseExpression = vm::reuseExpression,
            onReuseResult = vm::reuseResult,
            onDeleteItem = vm::deleteHistoryItem,
            onClearAll = vm::clearHistory,
            onDismiss = { showHistorySheet = false },
        )
    }

    if (showSettingsSheet) {
        SettingsBottomSheet(
            settings = settings,
            onThemeModeChange = vm::setThemeMode,
            onHapticToggle = vm::setHapticEnabled,
            onAngleModeChange = vm::setAngleMode,
            onDismiss = { showSettingsSheet = false },
        )
    }
}
