package br.com.smarttarget.android.airdeck

import android.app.Activity
import android.app.Application
import android.bluetooth.BluetoothAdapter
import android.content.ComponentName
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.ServiceConnection
import android.content.pm.ActivityInfo
import android.os.Bundle
import android.os.IBinder
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BluetoothConnected
import androidx.compose.material.icons.rounded.BluetoothDisabled
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DesktopWindows
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.KeyboardHide
import androidx.compose.material.icons.rounded.Mouse
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material.icons.rounded.SettingsRemote
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import br.com.smarttarget.android.airdeck.domain.AppLanguage
import br.com.smarttarget.android.airdeck.domain.ReconnectionState
import br.com.smarttarget.android.airdeck.domain.localizedName
import br.com.smarttarget.android.airdeck.hid.HidConnectionState
import br.com.smarttarget.android.airdeck.hid.HidConstants
import br.com.smarttarget.android.airdeck.hid.ShortcutPreset
import br.com.smarttarget.android.airdeck.service.BluetoothConnectionManagerService
import br.com.smarttarget.android.airdeck.ui.ControlMode
import br.com.smarttarget.android.airdeck.ui.ControllerViewModelFactory
import br.com.smarttarget.android.airdeck.ui.InputUiState
import br.com.smarttarget.android.airdeck.ui.InputViewModel
import br.com.smarttarget.android.airdeck.ui.KeyboardInputEvent
import br.com.smarttarget.android.airdeck.ui.KeyboardModifier
import br.com.smarttarget.android.airdeck.ui.KeyboardPanelMode
import br.com.smarttarget.android.airdeck.ui.LocalAppLanguage
import br.com.smarttarget.android.airdeck.ui.LocalAppResources
import br.com.smarttarget.android.airdeck.ui.LocaleHelper
import br.com.smarttarget.android.airdeck.ui.RemoteControlViewModel
import br.com.smarttarget.android.airdeck.ui.RemoteUiState
import br.com.smarttarget.android.airdeck.ui.TouchGestureEvent
import br.com.smarttarget.android.airdeck.ui.appString
import br.com.smarttarget.android.airdeck.ui.components.AboutSheet
import br.com.smarttarget.android.airdeck.ui.components.AirDeckSplashScreen
import br.com.smarttarget.android.airdeck.ui.components.AirMousePanel
import br.com.smarttarget.android.airdeck.ui.components.BrandAssets
import br.com.smarttarget.android.airdeck.ui.components.BrandSvgImage
import br.com.smarttarget.android.airdeck.ui.components.CustomActionsStrip
import br.com.smarttarget.android.airdeck.ui.components.DesktopKeyboard
import br.com.smarttarget.android.airdeck.ui.components.DeviceConnectionSheet
import br.com.smarttarget.android.airdeck.ui.components.GestureProfileEditorSheet
import br.com.smarttarget.android.airdeck.ui.components.HelpReadmeSheet
import br.com.smarttarget.android.airdeck.ui.components.HybridKeyboardPanel
import br.com.smarttarget.android.airdeck.ui.components.MediaAndTvPanel
import br.com.smarttarget.android.airdeck.ui.components.ProfileEditorSheet
import br.com.smarttarget.android.airdeck.ui.components.ProfileSwitcherBar
import br.com.smarttarget.android.airdeck.ui.components.ReadmeLanguage
import br.com.smarttarget.android.airdeck.ui.components.SettingsSheet
import br.com.smarttarget.android.airdeck.ui.components.StatusHeaderBar
import br.com.smarttarget.android.airdeck.ui.components.TrackpadSurface
import br.com.smarttarget.android.airdeck.ui.theme.AirDeckTheme
import br.com.smarttarget.android.airdeck.ui.theme.AmberWarning

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color(0xFF0B0E14).toArgb()),
            navigationBarStyle = SystemBarStyle.dark(Color(0xFF0B0E14).toArgb())
        )
        setContent {
            AirDeckTheme {
                AirDeckApp(showSplashOnLaunch = true)
            }
        }
    }
}

@Composable
fun AirDeckApp(showSplashOnLaunch: Boolean = false) {
    val context = LocalContext.current
    val factory = remember(context.applicationContext) {
        ControllerViewModelFactory(context.applicationContext as Application)
    }
    val remoteViewModel: RemoteControlViewModel = viewModel(factory = factory)
    val inputViewModel: InputViewModel = viewModel(factory = factory)
    val uiState by remoteViewModel.uiState.collectAsStateWithLifecycle()
    val localizedResources = remember(context, uiState.appLanguage) {
        LocaleHelper.localizedResources(context, uiState.appLanguage)
    }
    var showSplash by remember(showSplashOnLaunch) { mutableStateOf(showSplashOnLaunch) }

    CompositionLocalProvider(
        LocalAppLanguage provides uiState.appLanguage,
        LocalAppResources provides localizedResources
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AirDeckScreen(
                remoteViewModel = remoteViewModel,
                inputViewModel = inputViewModel
            )

            AnimatedVisibility(
                visible = showSplash,
                enter = EnterTransition.None,
                exit = if (uiState.animationsEnabled) fadeOut(tween(260)) else ExitTransition.None
            ) {
                AirDeckSplashScreen(
                    animationsEnabled = uiState.animationsEnabled,
                    onFinished = { showSplash = false }
                )
            }
        }
    }
}

@Composable
fun AirDeckScreen(
    remoteViewModel: RemoteControlViewModel,
    inputViewModel: InputViewModel
) {
    val uiState by remoteViewModel.uiState.collectAsStateWithLifecycle()
    val inputState by inputViewModel.inputState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val localizedResources = remember(context, uiState.appLanguage) {
        LocaleHelper.localizedResources(context, uiState.appLanguage)
    }

    CompositionLocalProvider(
        LocalAppLanguage provides uiState.appLanguage,
        LocalAppResources provides localizedResources
    ) {
        val ecoEnabledFeedback = appString(R.string.feedback_eco_enabled)
        val ecoDisabledFeedback = appString(R.string.feedback_eco_disabled)

        // Forward Air Mouse gyroscope deltas into InputViewModel
        LaunchedEffect(remoteViewModel, inputViewModel) {
            remoteViewModel.airMouseDeltas.collect { (dx, dy) ->
                inputViewModel.onAirMouseDelta(dx, dy)
            }
        }

        // Bind to BluetoothConnectionManagerService to coordinate discovery, pairing, and HID foreground lifecycle
        DisposableEffect(context) {
            val connection = object : ServiceConnection {
                override fun onServiceConnected(name: ComponentName?, service: IBinder?) = Unit
                override fun onServiceDisconnected(name: ComponentName?) = Unit
            }
            val bindIntent = BluetoothConnectionManagerService.createBindIntent(context)
            runCatching {
                context.startService(bindIntent)
                context.bindService(bindIntent, connection, Context.BIND_AUTO_CREATE)
            }
            onDispose {
                runCatching { context.unbindService(connection) }
            }
        }

        DisposableEffect(lifecycleOwner, remoteViewModel, inputViewModel) {
            val observer = LifecycleEventObserver { _, event ->
                when (event) {
                    Lifecycle.Event.ON_RESUME -> remoteViewModel.onResumeLifecycle()
                    Lifecycle.Event.ON_PAUSE -> {
                        remoteViewModel.onPauseLifecycle()
                        inputViewModel.resetTransientInput()
                    }
                    else -> Unit
                }
            }
            lifecycleOwner.lifecycle.addObserver(observer)
            onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
        }

        val permissionLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestMultiplePermissions()
        ) {
            remoteViewModel.refreshBluetoothState()
        }

        val enableBtLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.StartActivityForResult()
        ) {
            remoteViewModel.refreshBluetoothState()
        }

        val discoverableLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.StartActivityForResult()
        ) {
            remoteViewModel.refreshBluetoothState()
        }

        fun requestPermissions() {
            val required = remoteViewModel.hidTransport.requiredRuntimePermissions()
            if (required.isNotEmpty()) {
                permissionLauncher.launch(required.toTypedArray())
            } else {
                remoteViewModel.refreshBluetoothState()
            }
        }

        fun enableBluetooth() {
            runCatching {
                enableBtLauncher.launch(Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE))
            }
        }

        fun makeDiscoverable() {
            runCatching {
                val intent = Intent(BluetoothAdapter.ACTION_REQUEST_DISCOVERABLE).apply {
                    putExtra(BluetoothAdapter.EXTRA_DISCOVERABLE_DURATION, 120)
                }
                discoverableLauncher.launch(intent)
            }
        }

        fun openBluetoothSettings() {
            runCatching {
                context.startActivity(Intent(Settings.ACTION_BLUETOOTH_SETTINGS))
            }
        }

        if (uiState.keyboardMode != KeyboardPanelMode.HIDDEN) {
            BackHandler {
                remoteViewModel.closeKeyboardPanel()
            }
        }

        if (inputState.gestureProfileDraft != null) {
            BackHandler {
                inputViewModel.discardGestureProfileDraft()
            }
        }

        if (uiState.desktopLayoutActive) {
            BackHandler {
                remoteViewModel.setDesktopLayoutActive(false)
            }
        }

        if (uiState.showHelpSheet) {
            BackHandler {
                remoteViewModel.setHelpSheetVisible(false)
            }
        }

        if (uiState.showAboutSheet) {
            BackHandler {
                remoteViewModel.setAboutSheetVisible(false)
            }
        }

        DisposableEffect(context, uiState.desktopLayoutActive) {
            runCatching {
                context.findActivity()?.requestedOrientation = if (uiState.desktopLayoutActive) {
                    ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                } else {
                    ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                }
            }
            onDispose {
                if (uiState.desktopLayoutActive) {
                    runCatching {
                        context.findActivity()?.requestedOrientation =
                            ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                    }
                }
            }
        }

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            val isNaturalLandscapeDesktop = maxWidth > maxHeight && maxWidth >= 560.dp
            val isLandscapeDesktop = uiState.desktopLayoutActive || isNaturalLandscapeDesktop
            val isExpandedPortrait = !isLandscapeDesktop && maxWidth >= 720.dp

            DisposableEffect(context, isLandscapeDesktop) {
                runCatching {
                    val window = context.findActivity()?.window
                    if (window != null) {
                        val controller = WindowCompat.getInsetsController(window, window.decorView)
                        if (isLandscapeDesktop) {
                            controller.systemBarsBehavior =
                                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                            controller.hide(WindowInsetsCompat.Type.systemBars())
                        } else {
                            controller.show(WindowInsetsCompat.Type.systemBars())
                        }
                    }
                }
                onDispose {
                    if (isLandscapeDesktop) {
                        runCatching {
                            val window = context.findActivity()?.window
                            if (window != null) {
                                WindowCompat.getInsetsController(window, window.decorView)
                                    .show(WindowInsetsCompat.Type.systemBars())
                            }
                        }
                    }
                }
            }

            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets(0, 0, 0, 0)
            ) { innerPadding ->
                val animEnter = if (uiState.animationsEnabled) expandVertically() + fadeIn() else EnterTransition.None
                val animExit = if (uiState.animationsEnabled) shrinkVertically() + fadeOut() else ExitTransition.None

                if (isLandscapeDesktop) {
                    LandscapeDesktopWorkspace(
                        uiState = uiState,
                        inputState = inputState,
                        remoteViewModel = remoteViewModel,
                        inputViewModel = inputViewModel,
                        onRequestPermissions = ::requestPermissions,
                        onEnableBluetooth = ::enableBluetooth,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .windowInsetsPadding(WindowInsets.displayCutout)
                            .imePadding()
                    )
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .windowInsetsPadding(WindowInsets.safeDrawing)
                            .imePadding()
                    ) {
                        StatusHeaderBar(
                            connectionState = uiState.connectionState,
                            reconnectionState = uiState.reconnectionState,
                            packetStats = uiState.packetStats,
                            powerSaverMode = uiState.powerSaverMode,
                            animationsEnabled = uiState.animationsEnabled,
                            onTogglePowerSaver = {
                                val next = !uiState.powerSaverMode
                                remoteViewModel.setPowerSaverMode(next)
                                inputViewModel.setStatusFeedback(if (next) ecoEnabledFeedback else ecoDisabledFeedback)
                            },
                            onOpenDevices = { remoteViewModel.setDeviceSheetVisible(true) },
                            onOpenSettings = { remoteViewModel.setSettingsSheetVisible(true) },
                            onOpenHelp = { remoteViewModel.setHelpSheetVisible(true) },
                            onOpenAbout = { remoteViewModel.setAboutSheetVisible(true) }
                        )

                        AnimatedVisibility(
                            visible = uiState.reconnectionState is ReconnectionState.Reconnecting,
                            enter = animEnter,
                            exit = animExit
                        ) {
                            val reconnecting = uiState.reconnectionState as? ReconnectionState.Reconnecting
                            if (reconnecting != null) {
                                InlineReconnectingBanner(
                                    reconnecting = reconnecting,
                                    onCancel = remoteViewModel::cancelAutoReconnect
                                )
                            }
                        }

                        AnimatedVisibility(
                            visible = uiState.connectionState is HidConnectionState.PermissionRequired ||
                                uiState.connectionState is HidConnectionState.BluetoothDisabled,
                            enter = animEnter,
                            exit = animExit
                        ) {
                            InlineBluetoothBanner(
                                connectionState = uiState.connectionState,
                                onRequestPermissions = ::requestPermissions,
                                onEnableBluetooth = ::enableBluetooth
                            )
                        }

                        ProfileSwitcherBar(
                            profiles = uiState.profiles,
                            activeProfile = uiState.activeProfile,
                            onSelectProfile = { profileId ->
                                remoteViewModel.selectProfile(profileId)
                                inputViewModel.resetTransientInput()
                            },
                            onCreateProfile = remoteViewModel::openNewProfileEditor,
                            onEditActiveProfile = { remoteViewModel.openEditProfileEditor(uiState.activeProfile) }
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        ModeSwitcherBar(
                            activeMode = uiState.controlMode,
                            desktopLayoutActive = uiState.desktopLayoutActive,
                            keyboardOpen = uiState.keyboardMode != KeyboardPanelMode.HIDDEN,
                            isExpandedLayout = isExpandedPortrait,
                            isAirMouseAvailable = uiState.isAirMouseAvailable,
                            onSelectMode = remoteViewModel::setControlMode,
                            onToggleDesktopLayout = remoteViewModel::toggleDesktopLayout,
                            onToggleKeyboard = {
                                val next = if (uiState.keyboardMode == KeyboardPanelMode.HIDDEN) {
                                    KeyboardPanelMode.HYBRID_IME
                                } else {
                                    KeyboardPanelMode.HIDDEN
                                }
                                remoteViewModel.toggleKeyboardMode(next)
                            }
                        )

                        if (uiState.activeProfile.customButtons.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            CustomActionsStrip(
                                buttons = uiState.activeProfile.customButtons,
                                hapticEnabled = uiState.effectiveHapticEnabled,
                                onExecuteButton = inputViewModel::onCustomButtonPressed,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        if (isExpandedPortrait) {
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp)
                                    .padding(bottom = 12.dp),
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                PrimaryControlSurface(
                                    uiState = uiState,
                                    inputState = inputState,
                                    remoteViewModel = remoteViewModel,
                                    inputViewModel = inputViewModel,
                                    modifier = Modifier
                                        .weight(1.15f)
                                        .fillMaxHeight()
                                )
                                val activeKbMode = if (uiState.keyboardMode == KeyboardPanelMode.HIDDEN) {
                                    KeyboardPanelMode.HYBRID_IME
                                } else {
                                    uiState.keyboardMode
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(0.95f)
                                        .fillMaxHeight()
                                ) {
                                    HybridKeyboardPanel(
                                        keyboardMode = activeKbMode,
                                        keyboardLayout = uiState.activeProfile.keyboardLayout,
                                        modifiers = inputState.modifiers,
                                        imeInputText = inputState.imeInputText,
                                        lastKeyFeedback = inputState.lastInputFeedback,
                                        hapticEnabled = uiState.effectiveHapticEnabled,
                                        animationsEnabled = uiState.animationsEnabled,
                                        onSelectMode = { mode ->
                                            if (uiState.keyboardMode != mode) {
                                                remoteViewModel.toggleKeyboardMode(mode)
                                            }
                                        },
                                        onSelectKeyboardLayout = remoteViewModel::updateKeyboardLayout,
                                        onToggleCtrl = { inputViewModel.onKeyboardEvent(KeyboardInputEvent.ToggleModifier(KeyboardModifier.CTRL)) },
                                        onToggleShift = { inputViewModel.onKeyboardEvent(KeyboardInputEvent.ToggleModifier(KeyboardModifier.SHIFT)) },
                                        onToggleAlt = { inputViewModel.onKeyboardEvent(KeyboardInputEvent.ToggleModifier(KeyboardModifier.ALT)) },
                                        onToggleRightAlt = { inputViewModel.onKeyboardEvent(KeyboardInputEvent.ToggleModifier(KeyboardModifier.RIGHT_ALT)) },
                                        onToggleGui = { inputViewModel.onKeyboardEvent(KeyboardInputEvent.ToggleModifier(KeyboardModifier.GUI)) },
                                        onToggleStickyLock = { inputViewModel.onKeyboardEvent(KeyboardInputEvent.ToggleStickyLock) },
                                        onImeTextChanged = { text -> inputViewModel.onKeyboardEvent(KeyboardInputEvent.ImeTextChanged(text)) },
                                        onClearImeBuffer = { inputViewModel.onKeyboardEvent(KeyboardInputEvent.ClearImeBuffer) },
                                        onSendSpecialKey = { code, label ->
                                            inputViewModel.onKeyboardEvent(KeyboardInputEvent.SpecialKeyPressed(code, label))
                                        },
                                        onSendKeyCombo = { code, label, mods ->
                                            inputViewModel.onKeyboardEvent(KeyboardInputEvent.SpecialKeyPressed(code, label, mods))
                                        },
                                        onSendShortcutPreset = { preset ->
                                            inputViewModel.onKeyboardEvent(KeyboardInputEvent.ShortcutTriggered(preset))
                                        },
                                        onClose = null
                                    )
                                }
                            }
                        } else {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp)
                                    .padding(bottom = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                PrimaryControlSurface(
                                    uiState = uiState,
                                    inputState = inputState,
                                    remoteViewModel = remoteViewModel,
                                    inputViewModel = inputViewModel,
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth()
                                )

                                AnimatedVisibility(
                                    visible = uiState.keyboardMode != KeyboardPanelMode.HIDDEN,
                                    enter = animEnter,
                                    exit = animExit
                                ) {
                                    HybridKeyboardPanel(
                                        keyboardMode = uiState.keyboardMode,
                                        keyboardLayout = uiState.activeProfile.keyboardLayout,
                                        modifiers = inputState.modifiers,
                                        imeInputText = inputState.imeInputText,
                                        lastKeyFeedback = inputState.lastInputFeedback,
                                        hapticEnabled = uiState.effectiveHapticEnabled,
                                        animationsEnabled = uiState.animationsEnabled,
                                        onSelectMode = { mode ->
                                            if (uiState.keyboardMode != mode) {
                                                remoteViewModel.toggleKeyboardMode(mode)
                                            }
                                        },
                                        onSelectKeyboardLayout = remoteViewModel::updateKeyboardLayout,
                                        onToggleCtrl = { inputViewModel.onKeyboardEvent(KeyboardInputEvent.ToggleModifier(KeyboardModifier.CTRL)) },
                                        onToggleShift = { inputViewModel.onKeyboardEvent(KeyboardInputEvent.ToggleModifier(KeyboardModifier.SHIFT)) },
                                        onToggleAlt = { inputViewModel.onKeyboardEvent(KeyboardInputEvent.ToggleModifier(KeyboardModifier.ALT)) },
                                        onToggleRightAlt = { inputViewModel.onKeyboardEvent(KeyboardInputEvent.ToggleModifier(KeyboardModifier.RIGHT_ALT)) },
                                        onToggleGui = { inputViewModel.onKeyboardEvent(KeyboardInputEvent.ToggleModifier(KeyboardModifier.GUI)) },
                                        onToggleStickyLock = { inputViewModel.onKeyboardEvent(KeyboardInputEvent.ToggleStickyLock) },
                                        onImeTextChanged = { text -> inputViewModel.onKeyboardEvent(KeyboardInputEvent.ImeTextChanged(text)) },
                                        onClearImeBuffer = { inputViewModel.onKeyboardEvent(KeyboardInputEvent.ClearImeBuffer) },
                                        onSendSpecialKey = { code, label ->
                                            inputViewModel.onKeyboardEvent(KeyboardInputEvent.SpecialKeyPressed(code, label))
                                        },
                                        onSendKeyCombo = { code, label, mods ->
                                            inputViewModel.onKeyboardEvent(KeyboardInputEvent.SpecialKeyPressed(code, label, mods))
                                        },
                                        onSendShortcutPreset = { preset ->
                                            inputViewModel.onKeyboardEvent(KeyboardInputEvent.ShortcutTriggered(preset))
                                        },
                                        onClose = remoteViewModel::closeKeyboardPanel
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (uiState.showDeviceSheet) {
            DeviceConnectionSheet(
                connectionState = uiState.connectionState,
                discoveryState = uiState.discoveryState,
                reconnectionState = uiState.reconnectionState,
                animationsEnabled = uiState.animationsEnabled,
                onDismiss = { remoteViewModel.setDeviceSheetVisible(false) },
                onRequestPermissions = ::requestPermissions,
                onEnableBluetooth = ::enableBluetooth,
                onMakeDiscoverable = ::makeDiscoverable,
                onOpenBluetoothSettings = ::openBluetoothSettings,
                onRefresh = remoteViewModel::refreshBluetoothState,
                onStartDiscovery = remoteViewModel::startDiscovery,
                onStopDiscovery = remoteViewModel::stopDiscovery,
                onPairDevice = remoteViewModel::pairDevice,
                onConnectDevice = remoteViewModel::connectToDevice,
                onDisconnect = remoteViewModel::disconnectDevice,
                onCancelReconnect = remoteViewModel::cancelAutoReconnect
            )
        }

        if (uiState.showSettingsSheet) {
            SettingsSheet(
                activeProfile = uiState.activeProfile,
                powerSaverMode = uiState.powerSaverMode,
                selectedLanguage = uiState.appLanguage,
                isAirMouseAvailable = uiState.isAirMouseAvailable,
                onDismiss = { remoteViewModel.setSettingsSheetVisible(false) },
                onLanguageChange = remoteViewModel::setAppLanguage,
                onPowerSaverChange = remoteViewModel::setPowerSaverMode,
                onPointerSensitivityChange = remoteViewModel::updatePointerSensitivity,
                onScrollSensitivityChange = remoteViewModel::updateScrollSensitivity,
                onAirMouseSensitivityChange = remoteViewModel::updateAirMouseSensitivity,
                onNaturalScrollChange = remoteViewModel::updateNaturalScroll,
                onTapToClickChange = remoteViewModel::updateTapToClick,
                onTwoFingerRightClickChange = remoteViewModel::updateTwoFingerRightClick,
                onShowMouseButtonsChange = remoteViewModel::updateShowMouseButtons,
                onMouseButtonsPositionChange = remoteViewModel::updateMouseButtonsPosition,
                onSwapMouseButtonsChange = remoteViewModel::updateSwapMouseButtons,
                onHapticFeedbackChange = remoteViewModel::updateHapticFeedback,
                onKeyboardLayoutChange = remoteViewModel::updateKeyboardLayout,
                onOpenGestureEditor = {
                    remoteViewModel.setSettingsSheetVisible(false)
                    inputViewModel.startEditingGestureProfile(uiState.activeProfile)
                },
                onOpenAbout = {
                    remoteViewModel.setSettingsSheetVisible(false)
                    remoteViewModel.setAboutSheetVisible(true)
                }
            )
        }

        if (uiState.showHelpSheet) {
            val readmeEnglish = remember(context) {
                runCatching {
                    context.assets.open("README.md").bufferedReader().use { it.readText() }
                }.getOrDefault("# Air Deck – Virtual Keyboard and Mouse\n\n`README.md` unavailable in bundle.")
            }
            val readmePortuguese = remember(context) {
                runCatching {
                    context.assets.open("README-PT.md").bufferedReader().use { it.readText() }
                }.getOrDefault(readmeEnglish)
            }
            val initialReadmeLang = if (uiState.appLanguage == AppLanguage.EN_US) {
                ReadmeLanguage.EN
            } else {
                ReadmeLanguage.PT
            }
            HelpReadmeSheet(
                readmeEnglish = readmeEnglish,
                readmePortuguese = readmePortuguese,
                initialLanguage = initialReadmeLang,
                onDismiss = { remoteViewModel.setHelpSheetVisible(false) },
                onOpenAbout = {
                    remoteViewModel.setHelpSheetVisible(false)
                    remoteViewModel.setAboutSheetVisible(true)
                }
            )
        }

        if (uiState.showAboutSheet) {
            AboutSheet(
                onDismiss = { remoteViewModel.setAboutSheetVisible(false) },
                onOpenHelp = {
                    remoteViewModel.setAboutSheetVisible(false)
                    remoteViewModel.setHelpSheetVisible(true)
                }
            )
        }

        inputState.gestureProfileDraft?.let { draft ->
            GestureProfileEditorSheet(
                draft = draft,
                profiles = uiState.profiles,
                onSelectProfile = inputViewModel::startEditingGestureProfile,
                onCreateCustomProfile = { inputViewModel.startCreatingCustomGestureProfile(uiState.activeProfile) },
                onNameChange = inputViewModel::updateGestureProfileName,
                onBindingChange = inputViewModel::updateGestureBinding,
                onResetDefaults = inputViewModel::resetGestureProfileDraftToDefaults,
                onDismiss = inputViewModel::discardGestureProfileDraft,
                onSave = inputViewModel::saveGestureProfile
            )
        }

        uiState.editingProfile?.let { profileToEdit ->
            val isExisting = uiState.profiles.any { it.id == profileToEdit.id }
            ProfileEditorSheet(
                initialProfile = profileToEdit,
                isExistingProfile = isExisting,
                canDelete = uiState.profiles.size > 1,
                isAirMouseAvailable = uiState.isAirMouseAvailable,
                onDismiss = remoteViewModel::closeProfileEditor,
                onSave = remoteViewModel::saveProfile,
                onDuplicate = remoteViewModel::duplicateProfile,
                onDelete = remoteViewModel::deleteProfile
            )
        }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

@Composable
private fun LandscapeDesktopWorkspace(
    uiState: RemoteUiState,
    inputState: InputUiState,
    remoteViewModel: RemoteControlViewModel,
    inputViewModel: InputViewModel,
    onRequestPermissions: () -> Unit,
    onEnableBluetooth: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ecoEnabledFeedback = appString(R.string.feedback_eco_enabled)
    val ecoDisabledFeedback = appString(R.string.feedback_eco_disabled)
    val androidBackLabel = appString(R.string.kb_android_back_label)
    val androidHomeLabel = appString(R.string.kb_android_home_label)
    val androidRecentsLabel = appString(R.string.kb_android_recents_label)

    Column(
        modifier = modifier
            .padding(horizontal = 10.dp, vertical = 6.dp)
            .testTag("landscape_desktop_layout"),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        LandscapeDesktopToolbar(
            uiState = uiState,
            onOpenDevices = { remoteViewModel.setDeviceSheetVisible(true) },
            onRequestPermissions = onRequestPermissions,
            onEnableBluetooth = onEnableBluetooth,
            onCancelReconnect = remoteViewModel::cancelAutoReconnect,
            onEditProfile = { remoteViewModel.openEditProfileEditor(uiState.activeProfile) },
            onSelectMode = remoteViewModel::setControlMode,
            onToggleDesktopLayout = {
                if (uiState.desktopLayoutActive) {
                    remoteViewModel.setDesktopLayoutActive(false)
                } else {
                    remoteViewModel.toggleDesktopLayout()
                }
            },
            onTogglePowerSaver = {
                val next = !uiState.powerSaverMode
                remoteViewModel.setPowerSaverMode(next)
                inputViewModel.setStatusFeedback(if (next) ecoEnabledFeedback else ecoDisabledFeedback)
            },
            onOpenHelp = { remoteViewModel.setHelpSheetVisible(true) },
            onOpenSettings = { remoteViewModel.setSettingsSheetVisible(true) },
            onOpenAbout = { remoteViewModel.setAboutSheetVisible(true) }
        )

        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(0.62f)
                    .fillMaxHeight()
                    .testTag("landscape_qwerty_keyboard")
            ) {
                DesktopKeyboard(
                    keyboardLayout = uiState.activeProfile.keyboardLayout,
                    modifiers = inputState.modifiers,
                    capsLockEnabled = inputState.capsLockEnabled,
                    lastKeyFeedback = inputState.lastInputFeedback,
                    animationsEnabled = uiState.animationsEnabled,
                    onSelectKeyboardLayout = remoteViewModel::updateKeyboardLayout,
                    onToggleModifier = { mod ->
                        inputViewModel.onKeyboardEvent(KeyboardInputEvent.ToggleModifier(mod))
                    },
                    onToggleCapsLock = {
                        inputViewModel.onKeyboardEvent(KeyboardInputEvent.ToggleCapsLock)
                    },
                    onToggleStickyLock = {
                        inputViewModel.onKeyboardEvent(KeyboardInputEvent.ToggleStickyLock)
                    },
                    onSendKey = { code, label ->
                        inputViewModel.onKeyboardEvent(KeyboardInputEvent.SpecialKeyPressed(code, label))
                    },
                    onAndroidBack = {
                        inputViewModel.onConsumerMediaAction(HidConstants.CONSUMER_AC_BACK, androidBackLabel)
                    },
                    onAndroidHome = {
                        inputViewModel.onConsumerMediaAction(HidConstants.CONSUMER_AC_HOME, androidHomeLabel)
                    },
                    onAndroidAppSwitch = {
                        inputViewModel.onKeyboardEvent(
                            KeyboardInputEvent.ShortcutTriggered(
                                ShortcutPreset(
                                    id = "android_app_switch",
                                    title = androidRecentsLabel,
                                    badge = androidRecentsLabel,
                                    modifiers = HidConstants.MOD_LEFT_ALT,
                                    keyCode = HidConstants.KEY_TAB
                                )
                            )
                        )
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }

            Box(
                modifier = Modifier
                    .weight(0.38f)
                    .fillMaxHeight()
                    .testTag("landscape_touchpad_pane")
            ) {
                PrimaryControlSurface(
                    uiState = uiState,
                    inputState = inputState,
                    remoteViewModel = remoteViewModel,
                    inputViewModel = inputViewModel,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LandscapeDesktopToolbar(
    uiState: RemoteUiState,
    onOpenDevices: () -> Unit,
    onRequestPermissions: () -> Unit,
    onEnableBluetooth: () -> Unit,
    onCancelReconnect: () -> Unit,
    onEditProfile: () -> Unit,
    onSelectMode: (ControlMode) -> Unit,
    onToggleDesktopLayout: () -> Unit,
    onTogglePowerSaver: () -> Unit,
    onOpenHelp: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAbout: () -> Unit = {}
) {
    val lang = LocalAppLanguage.current
    val connectionState = uiState.connectionState
    val reconnectionState = uiState.reconnectionState
    val statusColor = when {
        reconnectionState is ReconnectionState.Reconnecting -> AmberWarning
        connectionState is HidConnectionState.Connected -> MaterialTheme.colorScheme.tertiary
        connectionState is HidConnectionState.PermissionRequired ||
            connectionState is HidConnectionState.BluetoothDisabled -> AmberWarning
        connectionState is HidConnectionState.Error ||
            connectionState is HidConnectionState.Unsupported -> MaterialTheme.colorScheme.error
        else -> MaterialTheme.colorScheme.primary
    }
    val statusText = when {
        reconnectionState is ReconnectionState.Reconnecting ->
            appString(R.string.status_reconnecting_short, reconnectionState.attempt, reconnectionState.maxAttempts)
        connectionState is HidConnectionState.Connected -> connectionState.device.name
        connectionState is HidConnectionState.Connecting -> appString(R.string.status_connecting)
        connectionState is HidConnectionState.Disconnected -> appString(R.string.status_tap_to_connect)
        connectionState is HidConnectionState.BluetoothDisabled -> appString(R.string.status_bt_enable_to_connect)
        connectionState is HidConnectionState.PermissionRequired -> appString(R.string.status_bt_allow)
        connectionState is HidConnectionState.Registering -> appString(R.string.status_registering)
        connectionState is HidConnectionState.Unsupported -> appString(R.string.status_unsupported)
        else -> appString(R.string.status_bt_error_short)
    }
    val statusIcon = when (connectionState) {
        is HidConnectionState.Connected -> Icons.Rounded.BluetoothConnected
        is HidConnectionState.BluetoothDisabled,
        is HidConnectionState.Unsupported -> Icons.Rounded.BluetoothDisabled
        else -> Icons.Rounded.Bluetooth
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(38.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        BrandSvgImage(
            modelUrl = BrandAssets.ASSET_TARGET_SVG,
            contentDescription = appString(R.string.cd_brand_logo),
            modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .clickable(onClick = onOpenAbout)
                .testTag("header_logo_about_button")
        )
        Text(
            text = appString(R.string.app_name),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1
        )

        Surface(
            shape = RoundedCornerShape(6.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Text(
                text = if (uiState.packetStats.totalReportsSent > 0) {
                    "HID #${uiState.packetStats.totalReportsSent}"
                } else {
                    "HID"
                },
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
            )
        }

        Row(
            modifier = Modifier
                .weight(1f)
                .height(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(10.dp))
                .clickable(onClick = onOpenDevices)
                .padding(horizontal = 8.dp)
                .testTag("connection_status_pill"),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(statusColor)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Icon(
                imageVector = statusIcon,
                contentDescription = appString(R.string.cd_devices_button),
                tint = statusColor,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = statusText,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false)
            )
        }

        if (reconnectionState is ReconnectionState.Reconnecting) {
            Surface(
                onClick = onCancelReconnect,
                shape = RoundedCornerShape(8.dp),
                color = AmberWarning.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, AmberWarning),
                modifier = Modifier
                    .height(34.dp)
                    .testTag("cancel_reconnect_button")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(horizontal = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = null,
                        tint = AmberWarning,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = appString(R.string.action_cancel),
                        style = MaterialTheme.typography.labelSmall,
                        color = AmberWarning
                    )
                }
            }
        } else if (connectionState is HidConnectionState.PermissionRequired ||
            connectionState is HidConnectionState.BluetoothDisabled
        ) {
            Surface(
                onClick = {
                    if (connectionState is HidConnectionState.PermissionRequired) onRequestPermissions()
                    else onEnableBluetooth()
                },
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                modifier = Modifier
                    .height(34.dp)
                    .testTag("banner_bt_action_button")
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
                    Text(
                        text = if (connectionState is HidConnectionState.PermissionRequired) {
                            appString(R.string.action_allow)
                        } else {
                            appString(R.string.action_turn_on)
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }

        Surface(
            onClick = onEditProfile,
            shape = RoundedCornerShape(8.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.height(34.dp)
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
                Text(
                    text = uiState.activeProfile.localizedName(lang),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }

        listOfNotNull(
            Triple(ControlMode.TRACKPAD, Icons.Rounded.Mouse, appString(R.string.mode_mouse)),
            Triple(ControlMode.MEDIA_REMOTE, Icons.Rounded.SettingsRemote, appString(R.string.mode_media)),
            if (uiState.isAirMouseAvailable) {
                Triple(ControlMode.AIR_MOUSE, Icons.Rounded.Sensors, appString(R.string.mode_air))
            } else {
                null
            }
        ).forEach { (mode, icon, label) ->
            val selected = uiState.controlMode == mode
            Surface(
                onClick = { onSelectMode(mode) },
                shape = RoundedCornerShape(8.dp),
                color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    1.dp,
                    if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                ),
                modifier = Modifier
                    .size(34.dp)
                    .testTag("landscape_mode_${mode.name.lowercase()}")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        VerticalDivider(
            thickness = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant,
            modifier = Modifier
                .height(22.dp)
                .testTag("landscape_mode_divider")
        )

        TooltipBox(
            positionProvider = TooltipDefaults.rememberPlainTooltipPositionProvider(),
            tooltip = {
                PlainTooltip(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = MaterialTheme.colorScheme.onSurface
                ) {
                    Text(
                        text = appString(R.string.cd_pc_button),
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            },
            state = rememberTooltipState()
        ) {
            val desktopSelected = uiState.desktopLayoutActive
            Surface(
                onClick = onToggleDesktopLayout,
                shape = RoundedCornerShape(8.dp),
                color = if (desktopSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    1.dp,
                    if (desktopSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                ),
                modifier = Modifier
                    .size(34.dp)
                    .testTag("mode_pc_desktop")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.DesktopWindows,
                        contentDescription = appString(R.string.cd_pc_button),
                        tint = if (desktopSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        TooltipBox(
            positionProvider = TooltipDefaults.rememberPlainTooltipPositionProvider(),
            tooltip = {
                PlainTooltip(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = MaterialTheme.colorScheme.onSurface
                ) {
                    Text(
                        text = appString(R.string.cd_eco_button),
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            },
            state = rememberTooltipState()
        ) {
            Surface(
                onClick = onTogglePowerSaver,
                shape = RoundedCornerShape(8.dp),
                color = if (uiState.powerSaverMode) {
                    MaterialTheme.colorScheme.tertiaryContainer
                } else {
                    MaterialTheme.colorScheme.surface
                },
                border = BorderStroke(
                    1.dp,
                    if (uiState.powerSaverMode) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.outline
                ),
                modifier = Modifier
                    .size(34.dp)
                    .testTag("power_saver_chip")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.BatterySaver,
                        contentDescription = appString(R.string.cd_eco_button),
                        tint = if (uiState.powerSaverMode) {
                            MaterialTheme.colorScheme.tertiary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.size(17.dp)
                    )
                }
            }
        }

        Surface(
            onClick = onOpenHelp,
            shape = RoundedCornerShape(8.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier
                .size(34.dp)
                .testTag("help_button")
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                    contentDescription = appString(R.string.cd_help_button),
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(17.dp)
                )
            }
        }

        Surface(
            onClick = onOpenSettings,
            shape = RoundedCornerShape(8.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier
                .size(34.dp)
                .testTag("settings_button")
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.Tune,
                    contentDescription = appString(R.string.cd_settings_button),
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(17.dp)
                )
            }
        }
    }
}

@Composable
private fun PrimaryControlSurface(
    uiState: RemoteUiState,
    inputState: InputUiState,
    remoteViewModel: RemoteControlViewModel,
    inputViewModel: InputViewModel,
    modifier: Modifier = Modifier
) {
    val profile = uiState.activeProfile
    Box(modifier = modifier) {
        when (uiState.controlMode) {
            ControlMode.TRACKPAD -> {
                TrackpadSurface(
                    tapToClick = profile.tapToClick,
                    twoFingerRightClick = profile.twoFingerRightClick,
                    showMouseButtons = profile.showMouseButtons,
                    mouseButtonsPosition = profile.mouseButtonsPosition,
                    swapMouseButtons = profile.swapMouseButtons,
                    hapticEnabled = uiState.effectiveHapticEnabled,
                    animationsEnabled = uiState.animationsEnabled,
                    isDragLocked = inputState.isDragLocked,
                    isLeftPressed = inputState.isLeftPressed,
                    isMiddlePressed = inputState.isMiddlePressed,
                    isRightPressed = inputState.isRightPressed,
                    activeSwipeGestures = inputState.activeSwipeGestures,
                    onTouchGesture = inputViewModel::onTouchGesture,
                    modifier = Modifier.fillMaxSize()
                )
            }
            ControlMode.MEDIA_REMOTE -> {
                MediaAndTvPanel(
                    hapticEnabled = uiState.effectiveHapticEnabled,
                    onSendKey = { code, label ->
                        inputViewModel.onKeyboardEvent(KeyboardInputEvent.SpecialKeyPressed(code, label))
                    },
                    onSendConsumer = inputViewModel::onConsumerMediaAction,
                    modifier = Modifier.fillMaxSize()
                )
            }
            ControlMode.AIR_MOUSE -> {
                AirMousePanel(
                    isAvailable = uiState.isAirMouseAvailable,
                    isStreaming = uiState.isAirMouseStreaming,
                    yawRate = uiState.airTiltYaw,
                    pitchRate = uiState.airTiltPitch,
                    swapMouseButtons = profile.swapMouseButtons,
                    mouseButtonsPosition = profile.mouseButtonsPosition,
                    hapticEnabled = uiState.effectiveHapticEnabled,
                    animationsEnabled = uiState.animationsEnabled,
                    isDragLocked = inputState.isDragLocked,
                    isLeftPressed = inputState.isLeftPressed,
                    isMiddlePressed = inputState.isMiddlePressed,
                    isRightPressed = inputState.isRightPressed,
                    onToggleStreaming = remoteViewModel::toggleAirMouseStreaming,
                    onSetHeld = remoteViewModel::setAirMouseHeld,
                    onRecenter = remoteViewModel::recenterAirMouse,
                    onTouchGesture = inputViewModel::onTouchGesture,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

@Composable
private fun InlineBluetoothBanner(
    connectionState: HidConnectionState,
    onRequestPermissions: () -> Unit,
    onEnableBluetooth: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = when (connectionState) {
                    is HidConnectionState.PermissionRequired -> appString(R.string.banner_bt_permission_desc)
                    is HidConnectionState.BluetoothDisabled -> appString(R.string.banner_bt_disabled_desc)
                    else -> ""
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = {
                    when (connectionState) {
                        is HidConnectionState.PermissionRequired -> onRequestPermissions()
                        is HidConnectionState.BluetoothDisabled -> onEnableBluetooth()
                        else -> Unit
                    }
                },
                modifier = Modifier.testTag("banner_bt_action_button")
            ) {
                Text(
                    text = when (connectionState) {
                        is HidConnectionState.PermissionRequired -> appString(R.string.action_allow)
                        is HidConnectionState.BluetoothDisabled -> appString(R.string.action_turn_on)
                        else -> appString(R.string.action_ok)
                    },
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
private fun InlineReconnectingBanner(
    reconnecting: ReconnectionState.Reconnecting,
    onCancel: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, AmberWarning.copy(alpha = 0.7f)),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .testTag("reconnecting_banner")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = appString(R.string.banner_reconnecting_title, reconnecting.device.name),
                    style = MaterialTheme.typography.labelLarge,
                    color = AmberWarning
                )
                Text(
                    text = appString(
                        R.string.banner_reconnecting_attempt,
                        reconnecting.attempt,
                        reconnecting.maxAttempts
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            OutlinedButton(
                onClick = onCancel,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("cancel_reconnect_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = appString(R.string.action_cancel),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
private fun ModeSwitcherBar(
    activeMode: ControlMode,
    desktopLayoutActive: Boolean,
    keyboardOpen: Boolean,
    isExpandedLayout: Boolean,
    isAirMouseAvailable: Boolean,
    onSelectMode: (ControlMode) -> Unit,
    onToggleDesktopLayout: () -> Unit,
    onToggleKeyboard: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.weight(1f)) {
            ModeChip(
                icon = Icons.Rounded.Mouse,
                label = appString(R.string.mode_mouse),
                selected = !desktopLayoutActive && activeMode == ControlMode.TRACKPAD,
                onClick = { onSelectMode(ControlMode.TRACKPAD) },
                buttonTag = "mode_trackpad",
                modifier = Modifier.fillMaxWidth()
            )
        }
        Box(modifier = Modifier.weight(1f)) {
            ModeChip(
                icon = Icons.Rounded.SettingsRemote,
                label = appString(R.string.mode_media),
                selected = !desktopLayoutActive && activeMode == ControlMode.MEDIA_REMOTE,
                onClick = { onSelectMode(ControlMode.MEDIA_REMOTE) },
                buttonTag = "mode_media",
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (isAirMouseAvailable) {
            Box(modifier = Modifier.weight(1f)) {
                ModeChip(
                    icon = Icons.Rounded.Sensors,
                    label = appString(R.string.mode_air),
                    selected = !desktopLayoutActive && activeMode == ControlMode.AIR_MOUSE,
                    onClick = { onSelectMode(ControlMode.AIR_MOUSE) },
                    buttonTag = "mode_air",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        VerticalDivider(
            thickness = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant,
            modifier = Modifier
                .height(28.dp)
                .testTag("mode_switcher_divider")
        )
        if (!isExpandedLayout) {
            Box(modifier = Modifier.weight(1f)) {
                ModeChip(
                    icon = if (keyboardOpen) Icons.Rounded.KeyboardHide else Icons.Rounded.Keyboard,
                    label = appString(R.string.mode_keyboard),
                    selected = keyboardOpen,
                    onClick = onToggleKeyboard,
                    buttonTag = "toggle_keyboard_button",
                    modifier = Modifier.fillMaxWidth()
                )
            }
            VerticalDivider(
                thickness = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant,
                modifier = Modifier
                    .height(28.dp)
                    .testTag("mode_keyboard_pc_divider")
            )
        }
        Box(modifier = Modifier.weight(1f)) {
            ModeChip(
                icon = Icons.Rounded.DesktopWindows,
                label = appString(R.string.cd_pc_button),
                selected = desktopLayoutActive,
                onClick = onToggleDesktopLayout,
                buttonTag = "mode_pc_desktop",
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ModeChip(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    buttonTag: String,
    modifier: Modifier = Modifier
) {
    val tooltipState = rememberTooltipState()
    TooltipBox(
        positionProvider = TooltipDefaults.rememberPlainTooltipPositionProvider(),
        tooltip = {
            PlainTooltip(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                contentColor = MaterialTheme.colorScheme.onSurface
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium
                )
            }
        },
        state = tooltipState,
        modifier = modifier
    ) {
        Surface(
            onClick = onClick,
            shape = RoundedCornerShape(12.dp),
            color = if (selected) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surface
            },
            border = BorderStroke(
                1.dp,
                if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .minimumInteractiveComponentSize()
                .testTag(buttonTag)
        ) {
            Box(
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = if (selected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}
