# Air Deck – Virtual Keyboard and Mouse

> **Application:** `Air Deck`  
> **Package Namespace & Application ID:** `br.com.smarttarget.android.airdeck`  
> **Language:** **English (README.md)** · [Português (README-PT.md)](README-PT.md)  
> **Summary:** **Air Deck** turns an Android smartphone into a native low-latency **Bluetooth HID (Human Interface Device)** peripheral, emulating a multi-touch mouse/trackpad, hybrid keyboard (**Português** `ABNT2` / **Internacional** `US_INTL`), full-screen desktop **US International** QWERTY landscape keyboard, Media/Smart TV remote, and gyroscope Air Mouse on PCs, laptops, tablets, and Smart TVs without requiring any server software on the target host.

---

## About

![Smart Target Logo](https://assets.smarttarget.com.br/brand/target.svg) ![Smart Target](https://assets.smarttarget.com.br/brand/title2.svg) ![Air Deck](https://assets.smarttarget.com.br/brand/airdeck.svg)

Built by **Smart Target**, **Air Deck** (`br.com.smarttarget.android.airdeck`) embeds the official brand vector assets (`target.svg`, `title1.svg` for **landscape** screens, `title2.svg` for **portrait** screens, and `airdeck.svg`) directly inside the app package (`assets/brand/` + `coil-svg` and adaptive launcher icon), guaranteeing instant offline rendering across both the **About** screen (`AboutSheet`) and this documentation.

---

## Confirmed Decisions & Adopted Standards

> Merged continuously from the AI Studio incremental plan (`v0.1.0 – v1.0.0`).

- **Official Identity, Branding & Package:** Official app name **Air Deck**, official `target.svg` logo, adaptive `title1.svg` (landscape) / `title2.svg` (portrait) wordmark, and `namespace` = `applicationId` = `br.com.smarttarget.android.airdeck` (synchronized across AndroidManifest, `strings.xml`, `build.gradle.kts`, `settings.gradle.kts`, HID SDP, launcher icon, and `metadata.json`; evolved from *Smarties Controller* in `v0.2.0` and `br.com.smarttarget.android.controller` in `v0.4.0`).
- **Smart Target Brand Splash Screen (`v0.9.14`):** Launch screen (`AirDeckSplashScreen`) displaying a large centered `target.svg` emblem above `title2.svg`, smoothly transitioning into the main controller (or tap to skip).
- **Full Localization (`pt-BR` / `en-US`) & Language Combo (`v0.9.13`):** All UI strings, tooltips, accessibility descriptions, preset profiles/gestures (`AppLanguage`), ViewModel feedback, and Bluetooth service notifications are localized in **Português (Brasil)** (`pt-BR`) and **English (US)** (`en-US`). The **Language** combo inside `SettingsSheet` displays the `BR.svg` and `US.svg` flag assets bundled under `assets/flags/` and applies live switching via `LocaleHelper` and `PreferencesRepository` (`app_language`), while also syncing the initial `HelpReadmeSheet` language.
- **Primary Control Surface, Mode Bar & Mouse Silhouette (`v0.9.4 – v0.9.10`):** Wide trackpad as the dominant surface alongside Media & TV, Air Mouse, and retractable hybrid keyboard panels toggled via a compact icon-only mode bar with Material 3 tooltips (**Mouse**, **Mídia**, **Air**, **PC**, and **Teclado** via `TooltipBox` + `PlainTooltip`). Below the trackpad, virtual mouse buttons form a unified continuous sculpted `VectorDrawable` silhouette (`ic_mouse_zone_left`, `ic_mouse_zone_middle`, `ic_mouse_zone_right`) split into three zones with a central scroll wheel, tooltip-only labels, active cyan highlight, and fixed left/right physical order in left-handed mode.
- **Icon-Only ECO Button (`v0.9.9`) & Power Saver Mode:** The quick **ECO** toggle (`power_saver_chip`) in both `StatusHeaderBar` and `LandscapeDesktopToolbar` displays only its icon (`Icons.Rounded.BatterySaver`) with an `"ECO"` Material 3 tooltip. When enabled, it disables UI animations (`tween(0)` / `EnterTransition.None`) and `Canvas` glows, suppresses **all** `Vibrator` haptics, throttles HID reporting (`12 ms` / ~83 Hz → `45 ms` / ~22 Hz with delta coalescing), switches gyroscope sampling (`SENSOR_DELAY_GAME` → `SENSOR_DELAY_NORMAL`), batches telemetry (every 5 packets), and optimizes Bluetooth QoS (`800 B/s` / `11.25 ms` → `400 B/s` / `22.50 ms`).
- **PC Button & Full-Screen Landscape Desktop Layout (`v0.9.8 / v0.9.10`):** Tapping the **PC** icon (`Icons.Rounded.DesktopWindows` / `mode_pc_desktop`) in the mode row (**Mouse**, **Mídia**, **Air**, and **PC**) or rotating the window to landscape (`maxWidth > maxHeight && maxWidth >= 560.dp`) syncs orientation (`SCREEN_ORIENTATION_SENSOR_LANDSCAPE` when triggered via the **PC** button, returning via the **PC** button or Android *Back*), hides system bars (`WindowCompat.getInsetsController` + `BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE`, respecting `WindowInsets.displayCutout`), and displays `LandscapeDesktopWorkspace` with a **6-row desktop US International (ANSI) QWERTY keyboard** on the left (62% width: `F1–F12`, `Esc`, `Prt`, `Del`, dual `Shift` + `AltGr` legends, `Caps` LED, `Ctrl`, `Win`, `Alt`, spacebar, and arrow keys) paired with the **Touchpad** on the right (38% width).
- **Standardized Cancelar & Salvar Buttons (`v0.9.11`):** Every **Cancelar** button displays the icon (`Icons.Rounded.Close`) positioned **before** the `"Cancelar"` label; every save confirmation button (`ProfileEditorSheet` and `GestureProfileEditorSheet`) displays the icon (`Icons.Rounded.Save`) before the simplified label **"Salvar"**.
- **Embedded Brand SVGs & Orientation-Aware About Screen (`v0.9.12`):** The `target.svg`, `title1.svg`, and `title2.svg` vector assets (plus `BR.svg` and `US.svg` flags in `v0.9.13`) are bundled inside the APK under `assets/brand/` and `assets/flags/` (`BrandAssets` + `coil-svg`) and rendered in `AboutSheet`, which switches dynamically between `title1.svg` in **landscape** and `title2.svg` in **portrait**, while also powering Markdown images (`![alt](url)`) inside the help viewer.
- **Dedicated `InputViewModel` + Custom Swipe Gestures + System `Vibrator` Haptics:** Translates immutable multi-touch events (`TouchGestureEvent`, including pointer movement, clicks, scrolling, *pinch-to-zoom* via `Ctrl+Scroll`, and custom `SwipeGesture` actions), gyroscope deltas (`onAirMouseDelta`), and keyboard events (`KeyboardInputEvent`, including `KeyboardModifier.RIGHT_ALT`/`AltGr` and `ToggleCapsLock`) into USB HID reports via `HidReportSender`; edits, creates, and persists custom swipe gesture profiles (`GestureProfileDraft`, `SwipeGesturePattern` → `NavigationAction`: Back, Forward, Alt+Tab, Win+Tab, Win+D, Page Up/Down, Close Tab, TV Home/Back, Previous/Next Track) in `SettingsStore` via `ControlProfileCodec`; and dispatches distinct haptic waveforms (`CLICK`, `DRAG_LOCK`, `STEP_TICK`) through `AndroidVibratorHapticEngine`.
- **`BluetoothConnectionManagerService` (*Connected Device FGS* + Auto-Reconnect):** Bound, foreground-capable (`foregroundServiceType="connectedDevice"`) service centralizing discovery (`ACTION_FOUND` / RSSI using `neverForLocation` on Android 12+), pairing (*bonding* / `ACTION_BOND_STATE_CHANGED`), `BluetoothHidDevice` state, persistent notification, and **exponential-backoff automatic reconnection up to 5 attempts** (`2s → 4s → 8s → 16s → 30s`) on unexpected drops (`wasUserInitiated == false`), synchronized via `BluetoothTransportRegistry` and `BluetoothReconnectionBridge` with a **Cancel** action in both notification and UI.
- **Customizable Control Profiles & Bluetooth Disabled Banner:** Quick creation, naming, editing, duplication, deletion, and switching across built-in presets (**Geral**, **Jogos**, **TV**) and user profiles; standardized inline Bluetooth warning `"Ative o bluetooth para conectar"`.
- **Hybrid Keyboard Input:** System keyboard (IME) typing translated via `ImeTextDiffer` into USB HID scancodes for **Português** (`ABNT2`) and **Internacional** (`US_INTL`) selectable under `"Layout do Teclado"`, with **Teclado**, **Controle**, and **Atalhos** tabs, lockable modifiers (`CTRL`, `ALT`, `ALTGR`, `SHIFT`, `WIN` + `TRAVAR`), `F1–F12`, navigation keys, and `Numpad`.
- **Built-In Markdown + Mermaid Help Viewer & Plan ↔ README Sync (`v0.9.7 / v0.9.8 / v0.9.11 / v0.9.12`):** **Ajuda** icon button beside **Ajustes** opens `HelpReadmeSheet` for offline reading of `README.md` (English) and `README-PT.md` (Portuguese) with `EN`/`PT` switcher, embedded SVG images, tables, code blocks, and vector-drawn Mermaid diagrams (`flowchart`, `stateDiagram-v2`, and `sequenceDiagram`). All confirmed updates from the AI Studio plan (`implementation_plan.md`) are continuously merged into `README-PT.md` and translated into `README.md`.
- **Visual Identity:** High-contrast utilitarian dark theme (*Dark Tech*), tuned for living-room TVs, dim rooms, and desktop workstations.

---

## 1. Overview & Core Concept

- **What the app does:** Registers the smartphone as a composite Bluetooth HID peripheral (Keyboard + Mouse + Consumer Control) using the native `BluetoothHidDevice` API. Coordinates discovery, pairing, unexpected-drop auto-reconnection via `BluetoothConnectionManagerService`, hardware `Vibrator` feedback, full-screen landscape desktop mode, customizable profiles, and ECO mode.
- **Target audience & use cases:** Controlling laptops connected to TVs, presentations, HTPC/Android TV media centers, casual gaming sessions, or desk setups missing a physical keyboard and mouse.
- **Key differentiator:** Pure standard Bluetooth HID communication — zero Wi-Fi dependency and zero companion software installed on the remote host.

---

## 2. User Experience, Visual Design & Flows

### Primary User Flows

1. **Splash Screen, Initialization, Permissions & Bluetooth Status:** On launch, `AirDeckSplashScreen` displays a large `target.svg` logo above `title2.svg` before revealing the compact header showing HID connection status (or live `Reconectando (X/5)…` counter), packet counter (`HID #N`), quick **ECO** chip, device picker pill, **Help**, and **Settings** (including the **Language** `pt-BR`/`en-US` combo with bundled `BR.svg`/`US.svg` flags).
2. **Discovery, Pairing & Auto-Reconnect:** `DeviceConnectionSheet` coordinates with `BluetoothConnectionManagerService` to grant Android 12+ permissions, scan nearby devices with RSSI, bond, and connect via HID. On unexpected disconnects, an inline banner, connection sheet, and persistent notification show attempt `1..5` with a **Cancel** action.
3. **Customizable Profiles (`ProfileSwitcherBar` + `ProfileEditorSheet`):** One-tap profile switching and full editor for name, icon category, initial mode, keyboard layout, sensitivities, haptics, gestures, left-handed swap, and custom quick-action buttons (`CustomActionsStrip`).
4. **Control Surfaces (`InputViewModel`):**
   - **Trackpad:** Accelerated relative pointer movement, tap-to-click, 2-finger right-click/scroll, pinch-to-zoom (`Ctrl+Scroll`), configurable 2- and 3-finger navigation swipes, double-tap & drag lock, and a **single sculpted mouse VectorDrawable silhouette** (`ic_mouse_zone_left`, `ic_mouse_zone_middle`, `ic_mouse_zone_right`) split into three zones with a central scroll wheel, tooltip labels (no inline text), electric cyan active highlighting, fixed left/right physical layout when swapped, and distinct haptic waveforms.
   - **Media & TV:** Directional D-Pad, `OK`, `Back`, `Home`, `Search`, volume, and media transport controls.
   - **Air Mouse:** Spatial pointer via `Sensor.TYPE_GYROSCOPE` with dead-zone filtering, visual reticle, recenter/hold lock, and delta forwarding to `InputViewModel`.
5. **Retractable Hybrid Keyboard & Full-Screen Landscape Desktop Mode:**
   - **Portrait:** **Teclado**, **Controle**, and **Atalhos** tabs, lockable modifier bar, real-time IME diff bridge, `F1–F12`, navigation keys, `Numpad`, and shortcut presets.
   - **Landscape Fullscreen (`LandscapeDesktopWorkspace`):** 6-row **US International QWERTY** desktop keyboard on the left (`DesktopUsIntlKeyboard`) with Shift/AltGr dual legends, CapsLock LED, and arrow keys alongside the **Touchpad** on the right (`TrackpadSurface`).

### Visual Identity & Design System

| Token / Element | Value / Definition |
| :--- | :--- |
| **Background (`background`)** | Deep Graphite `#0B0E14` |
| **Surfaces (`surface` / `surfaceContainer`)** | Dark Slate `#141923` / `#1C2331` with `#2A3447` outline |
| **Primary Accent (`primary`)** | Electric Cyan `#38BDF8` |
| **Secondary Accent (`secondary`)** | Technical Indigo `#818CF8` |
| **Connected / ECO (`tertiary`)** | Emerald Green `#34D399` |
| **Reconnecting / Warning (`AmberWarning`)** | Alert Amber `#FBBF24` |
| **Error (`error`)** | Alert Coral `#F87171` |
| **Bundled Fonts (`res/font/`)** | *Space Grotesk* (headings), *JetBrains Mono* (keycaps/telemetry), *Inter* (body) |
| **Adaptive Layout & Safe Areas** | `enableEdgeToEdge()`, `WindowInsets.safeDrawing` in portrait, and full-screen landscape mode (`WindowInsetsControllerCompat` + `displayCutout`) with US-Intl QWERTY on the left and Touchpad on the right |

---

## 3. Technical Decisions, Clean Code, SOLID & Trade-Offs

- **Native `BluetoothHidDevice` Profile vs. Proprietary Server:** Uses Android `BluetoothHidDevice` (API 28+) with explicit version guards over `minSdk 24` for universal host compatibility without desktop agents.
- **SOLID Principles Applied:**
  - **Single Responsibility (SRP):**
    - `InputViewModel`: pure input translation (`TouchGestureEvent`, `KeyboardInputEvent`, `CustomActionButton`, Air Mouse -> HID reports + `HapticPattern` dispatch).
    - `RemoteControlViewModel`: Bluetooth session, discovery, pairing, profiles, ECO state, `ReconnectionState` projection, and gyroscope orchestration.
    - `BluetoothConnectionManagerService`: discovery, bonding, HID host state, exponential-backoff auto-reconnect, and `connectedDevice` foreground notification.
    - Pure JVM-testable domain units: `HidReportEncoder`, `PointerDeltaAccumulator`, `ImeTextDiffer`, `ProfileOperations`, `PowerSaverPolicy`, `ReconnectionPolicy`, `MarkdownParser`, and `MermaidDiagramParser`.
  - **Interface Segregation (ISP) & Dependency Inversion (DIP):**
    - `HidTransport` is split into `HidReportSender` (`InputViewModel`) and `BluetoothConnectionControl` (`RemoteControlViewModel` / `Service`).
    - `HapticFeedbackEngine` abstracts `AndroidVibratorHapticEngine` (`Vibrator` / `VibratorManager`) for deterministic JVM testing.
    - `SettingsStore` abstracts `PreferencesRepository`.
  - **Double-Vibration Prevention:** View-level haptic calls were removed for clicks, gestures, keys, and media, centralizing all feedback in `InputViewModel`.
- **Local Persistence (DataStore Preferences):** Profiles (`ControlProfileCodec`) and ECO settings persist locally in `air_deck_prefs` without SQL or cloud dependencies.

---

## 4. Architecture & Flow Diagrams (Mermaid / Obsidian)

### Component, ViewModel, Haptics & Bluetooth Service Architecture

```mermaid
flowchart TB
    subgraph UI["Presentation Layer (Jetpack Compose + Material 3)"]
        Header["StatusHeaderBar & LandscapeDesktopToolbar<br/>(Logo, BT Status, X/5, Cancel, ECO, Help & Settings)"]
        Profiles["ProfileSwitcherBar & ProfileEditorSheet<br/>(Create, Name, Edit Layout & Gestures)"]
        Actions["CustomActionsStrip<br/>(Active Profile Custom Buttons)"]
        Trackpad["TrackpadSurface<br/>(Multi-Touch Gestures + Mouse Silhouette Drawable)"]
        Media["MediaAndTvPanel<br/>(D-Pad + Volume + Playback)"]
        Air["AirMousePanel<br/>(Reticle + Lock)"]
        Keyboard["HybridKeyboardPanel & DesktopUsIntlKeyboard<br/>(Portrait Hybrid / Landscape US-Intl on Left)"]
        Modals["AirDeckSplashScreen, AboutSheet, SettingsSheet (Language BR/US),<br/>DeviceConnectionSheet, GestureEditor & HelpReadmeSheet"]
    end

    subgraph VM["State Management (MVVM + Factory)"]
        InputVM["InputViewModel<br/>(Touch/Swipe Gestures, Edit/Save Gestures, AltGr/Caps, Haptics)"]
        RemoteVM["RemoteControlViewModel<br/>(Session, Discovery, Reconnect, Profiles, Language, ECO, Help)"]
    end

    subgraph Domain["Pure Domain (Clean Code & SOLID)"]
        Accum["PointerDeltaAccumulator<br/>(Acceleration + ECO Throttle)"]
        Differ["ImeTextDiffer<br/>(IME Diff -> Keystrokes)"]
        ProfOps["ProfileOperations, ControlProfileCodec, SwipeGesturePresets & AppLanguage"]
        EcoPolicy["PowerSaverPolicy & ReconnectionPolicy<br/>(UI / Rate / QoS / 5x Backoff)"]
        Mapper["HidKeyMapper<br/>(Português & Internacional)"]
        Docs["MarkdownParser, MermaidDiagramParser & LocaleHelper<br/>(README EN/PT + SVGs & Live Localization)"]
    end

    subgraph ServiceAndData["Bluetooth Service, Hardware & Persistence"]
        BTService["BluetoothConnectionManagerService<br/>(connectedDevice FGS, Auto-Reconnect & Cancel)"]
        Bridge["BluetoothReconnectionBridge & BluetoothTransportRegistry"]
        HID["BluetoothHidController<br/>(Discovery, Bonding, wasUserInitiated, Encoder)"]
        Haptics["HapticFeedbackEngine -> AndroidVibratorHapticEngine<br/>(VibratorManager / Vibrator Service)"]
        Sensor["AirMouseSensorManager<br/>(SensorManager GAME/NORMAL)"]
        Store["SettingsStore -> PreferencesRepository<br/>(DataStore air_deck_prefs)"]
    end

    Host(("Remote Host<br/>PC / Mac / Linux / Smart TV"))

    Trackpad & Actions & Keyboard & Media --> InputVM
    Header & Profiles & Air & Modals --> RemoteVM
    Sensor -->|airMouseDeltas| RemoteVM
    RemoteVM -->|onAirMouseDelta| InputVM

    InputVM --> Accum & Differ & EcoPolicy & Mapper
    InputVM -->|CLICK / DRAG_LOCK / STEP_TICK| Haptics
    RemoteVM --> ProfOps & EcoPolicy
    InputVM & RemoteVM <--> Store

    InputVM -->|HidReportSender| Bridge
    RemoteVM -->|BluetoothConnectionControl & Cancel| Bridge
    BTService <--> Bridge
    Bridge --> HID
    HID -->|Report ID 1, 2 & 3 / RFCOMM Bonding| Host
```

### Connection, Discovery, Bonding & Auto-Reconnect State Machine

```mermaid
stateDiagram-v2
    [*] --> Registering: Service.onCreate() / start()
    Registering --> Unsupported: API < 28 or no BT adapter
    Registering --> PermissionRequired: Missing BLUETOOTH_* permissions
    Registering --> BluetoothDisabled: Adapter turned off
    Registering --> Disconnected: SDP "Air Deck" & QoS registered

    PermissionRequired --> Registering: Permissions granted
    BluetoothDisabled --> Registering: Bluetooth enabled

    Disconnected --> Connecting: connect(address) [Promote FGS]
    Connecting --> Connected: STATE_CONNECTED [Active Notification]
    Connecting --> Error: Connection failed

    Connected --> Disconnected: Manual disconnect() [wasUserInitiated=true]
    Connected --> AutoReconnecting: Unexpected drop [wasUserInitiated=false]
    Error --> AutoReconnecting: Failure during active session

    state AutoReconnecting {
        [*] --> WaitingBackoff: Attempt 1..5 (2s, 4s, 8s, 16s, 30s)
        WaitingBackoff --> RetryingConnect: delay elapsed -> transport.connect()
        RetryingConnect --> WaitingBackoff: Failed & attempt < 5
    }

    AutoReconnecting --> Connected: Reconnected [Idle]
    AutoReconnecting --> Disconnected: ACTION_CANCEL_RECONNECT or 5 attempts exhausted
```

### Sequence: Haptic Input (`Vibrator`), ECO Mode & Cancelable Auto-Reconnect

```mermaid
sequenceDiagram
    actor User
    participant UI as Compose UI / Notification
    participant Service as BluetoothConnectionManagerService
    participant RVM as RemoteControlViewModel
    participant IVM as InputViewModel
    participant Vib as AndroidVibratorHapticEngine
    participant BT as BluetoothHidController
    participant Host as Remote Host

    Note over User,Vib: 1. Multi-Touch Input & Hardware Vibrator Haptics
    User->>UI: Single tap or Drag Lock
    UI->>IVM: onTouchGesture(SingleTap / DragLockChanged)
    IVM->>IVM: Check activeProfile.hapticFeedback & !powerSaverMode
    alt Haptics allowed & ECO disabled
        IVM->>Vib: trigger(CLICK or DRAG_LOCK)
        Vib-->>User: Distinct Vibrator waveform
    else ECO active
        IVM-->>IVM: Vibration suppressed
    end
    IVM->>BT: sendMouseReport(...)
    BT->>Host: Report ID 2

    Note over Service,Host: 2. Unexpected Drop & Exponential Backoff Reconnect (up to 5x)
    Host--xBT: Bluetooth link dropped unexpectedly
    BT-->>Service: HidConnectionState.Disconnected(wasUserInitiated=false)
    Service->>Service: Start backoff (2s, 4s, 8s, 16s, 30s)
    Service-->>UI: ReconnectionState.Reconnecting(host, 1/5) + Cancel Action
    alt User taps "Cancel"
        User->>UI: Tap Cancel
        UI->>RVM: cancelAutoReconnect()
        RVM->>Service: ACTION_CANCEL_RECONNECT
        Service-->>UI: ReconnectionState.Idle
    else Host responds on attempt N <= 5
        Service->>BT: connect(host.address)
        BT->>Host: HidDevice.connect()
        Host-->>BT: STATE_CONNECTED
        Service-->>UI: ReconnectionState.Idle (Connected)
    end
```

---

## 5. HID Descriptor & Operating Parameters

### Composite USB HID Descriptor

| Report ID | Profile | Size | Byte Layout |
| :---: | :--- | :---: | :--- |
| **`1`** | Standard Keyboard (Usage `0x06`) | 8 bytes | `[Modifiers] [0x00] [Key1] [Key2] [Key3] [Key4] [Key5] [Key6]` |
| **`2`** | Relative Mouse (Usage `0x02`) | 4 bytes | `[Buttons (3 bits)] [Delta X (-127..127)] [Delta Y (-127..127)] [Wheel (-127..127)]` |
| **`3`** | Consumer Control (Usage `0x01`) | 2 bytes | 10-bit mask: Play/Pause, Next, Prev, Stop, Vol+, Vol-, Mute, Home, Back, Search |

### Haptic Patterns (`Vibrator` via `InputViewModel`)

| Pattern | Duration / Waveform | Triggering Events |
| :--- | :--- | :--- |
| **`CLICK`** | Single `14 ms` pulse (amplitude `150`) | Single tap, right-click, middle-click, mouse silhouette zones, custom buttons, and Media/TV actions |
| **`DRAG_LOCK`** | Double pulse `[0, 14, 28, 22] ms` (amplitudes `150 → 215`) | Drag Lock toggle and Modifier Sticky Lock toggle |
| **`STEP_TICK`** | Crisp `7 ms` tick (amplitude `90`, `65 ms` cooldown) | Two-finger scroll ticks, pinch zoom triggers (`Zoom +`/`Zoom -`), special keys, modifiers, and shortcuts |

### Normal Mode vs. Power Saver Mode (ECO)

| Parameter | Standard Mode | ECO Mode |
| :--- | :---: | :---: |
| **UI Animations (`animationsEnabled`)** | Enabled (transitions & Canvas glow) | Disabled (`tween(0)` / `EnterTransition.None`) |
| **Haptic Vibration (`Vibrator` / `hapticsAllowed`)** | Active per profile (`CLICK`, `DRAG_LOCK`, `STEP_TICK`) | Completely suppressed to save battery |
| **HID Report Interval (`hidReportMinIntervalMs`)** | `12 ms` (~83 Hz) | `45 ms` (~22 Hz, with delta coalescing) |
| **Gyroscope Sampling (`SensorManager`)** | `SENSOR_DELAY_GAME` | `SENSOR_DELAY_NORMAL` (UI throttled at `120 ms`) |
| **UI Telemetry Batching (`telemetryUiBatchSize`)** | Every 1 packet | Every 5 packets |
| **Bluetooth QoS (`tokenRate` / `latency`)** | `800 B/s` • `11.25 ms` | `400 B/s` • `22.50 ms` |

---

## 6. Incremental Revision History

| Version | Date | Summary of Changes |
| :--- | :--- | :--- |
| **v0.1.0** | 2026-11-19 | Initial Bluetooth HID (`BluetoothHidDevice`) architecture, *Dark Tech* theme, multi-touch trackpad, hybrid keyboard, and Media/Air Mouse panels. |
| **v0.2.0** | 2026-11-19 | Updated official app identity and name to **Smarties Controller**. |
| **v0.3.0** | 2026-11-19 | Initial HID/UI/DataStore implementation, unit & Robolectric tests, and Mermaid-ready `README.md` documentation. |
| **v0.4.0** | 2026-11-19 | Full package namespace migration to `br.com.smarttarget.android.controller` across source code, tests, and docs. |
| **v0.5.0** | 2026-11-19 | Clean Code & SOLID refactoring (`HidTransport`, `SettingsStore`, `HidReportEncoder`, `PointerDeltaAccumulator`, `ImeTextDiffer`, `ProfileOperations`, `PowerSaverPolicy`), **Customizable Control Profiles**, **Power Saver Mode (ECO)**, and full test coverage. |
| **v0.6.0** | 2026-11-19 | Added `InputViewModel` translating `TouchGestureEvent` (including *pinch-to-zoom*) and `KeyboardInputEvent` into HID reports, `HidReportSender` / `BluetoothConnectionControl` segregation, `ControllerViewModelFactory`, and `InputViewModelTest`. |
| **v0.7.0** | 2026-11-19 | Added `BluetoothConnectionManagerService` (*bound + foreground connectedDevice*) with nearby RSSI discovery, bonding (`ACTION_BOND_STATE_CHANGED`), persistent notification actions, `BluetoothTransportRegistry`, `DeviceConnectionSheet` integration, and `BluetoothConnectionManagerServiceTest`. |
| **v0.8.0** | 2026-11-19 | Complete rebranding to **Air Deck** and package migration to `br.com.smarttarget.android.airdeck` across code, resources, manifest, tests, planning artifact, and documentation. |
| **v0.9.0** | 2026-11-19 | **Hardware `Vibrator` Haptics & Auto-Reconnect:** Distinct waveforms (`CLICK`, `DRAG_LOCK`, `STEP_TICK`) in `InputViewModel` via `AndroidVibratorHapticEngine` (`VIBRATE` permission, suppressed in ECO, no duplicate view haptics); and automatic exponential-backoff reconnection (up to 5 attempts: `2s→4s→8s→16s→30s`) in `BluetoothConnectionManagerService` with unexpected-drop tracking (`wasUserInitiated`) and live **Cancel** UI/notification actions. |
| **v0.9.1** | 2026-11-19 | Standardized document titles: planning artifact as **Air Deck – Planejamento** and root documentation as **Air Deck – Virtual Hardware**. |
| **v0.9.2** | 2026-11-19 | Renamed built-in presets to **Geral**, **Jogos**, and **TV** (`ProfilePresets`) and updated the Bluetooth-off banner to `"Ative o bluetooth para conectar"`. |
| **v0.9.3** | 2026-11-19 | Renamed `KeyboardLayout` labels to **Português** (`ABNT2`) and **Internacional** (`US_INTL`), simplified the `SettingsSheet` header to `"Layout do Teclado"`, and updated `ExampleRobolectricTest`. |
| **v0.9.4** | 2026-11-19 | Converted **Mouse**, **Mídia**, **Air**, and **Teclado** buttons (`ModeSwitcherBar` / `ModeChip`) to icon-only with Material 3 `TooltipBox` + `PlainTooltip` labels and `ExampleRobolectricTest` coverage. |
| **v0.9.5** | 2026-11-19 | Renamed keyboard tabs `"Teclado IME"` → **"Teclado"** and `"F1–F12 & Num"` → **"Controle"**; redesigned bottom mouse buttons into a unified 3-zone sculpted mouse silhouette (`ic_mouse_zone_left`, `ic_mouse_zone_middle`, `ic_mouse_zone_right`) with central wheel, Material 3 tooltips, cyan active highlight, and fixed left/right physical order in left-handed mode. |
| **v0.9.6** | 2026-11-19 | Added custom swipe gesture profile editing and saving in `InputViewModel` (`SwipeGesturePattern` → `NavigationAction`, `GestureProfileDraft`, backward-compatible `ControlProfileCodec`), 2/3-finger swipe detection in `TrackpadSurface`, `GestureProfileEditorSheet` via `SettingsSheet`, and test coverage. |
| **v0.9.7** | 2026-11-19 | Added **Ajuda** icon button beside **Ajustes** in `StatusHeaderBar` (with tooltip) opening the offline `HelpReadmeSheet` reader (`MarkdownParser`, `MermaidDiagramParser`, `MarkdownRenderer`, `MermaidDiagramCard`) with zoom and visual/source toggle for `flowchart`, `stateDiagram-v2`, and `sequenceDiagram`. |
| **v0.9.8** | 2026-12-03 | Split documentation into English `README.md` and Portuguese `README-PT.md` (created first in Portuguese and then translated) with `EN`/`PT` switcher in `HelpReadmeSheet`; and implemented the **full-screen landscape desktop layout (`LandscapeDesktopWorkspace`)** placing a 6-row **US International QWERTY** desktop keyboard (`DesktopUsIntlKeyboard` with `AltGr`/`MOD_RIGHT_ALT` and `ToggleCapsLock`) on the left and the **Touchpad** on the right. |
| **v0.9.9** | 2026-12-03 | Converted the **ECO** toggle (`power_saver_chip`) in both `StatusHeaderBar` and `LandscapeDesktopToolbar` to an icon-only button (`BatterySaver`) with an `"ECO"` Material 3 tooltip (`TooltipBox` + `PlainTooltip`). |
| **v0.9.10** | 2026-12-03 | Added a **PC** icon button (`Icons.Rounded.DesktopWindows` / `mode_pc_desktop`) to the mode switcher row (**Mouse**, **Mídia**, **Air**, and **PC**) to open and toggle the full-screen landscape desktop layout (`LandscapeDesktopWorkspace`) with the US International keyboard and touchpad, syncing orientation (`SCREEN_ORIENTATION_SENSOR_LANDSCAPE`) and Android Back support. |
| **v0.9.11** | 2026-12-03 | Standardized all **Cancelar** buttons to display an icon (`Close`) before the text label and all save buttons (`ProfileEditorSheet` and `GestureProfileEditorSheet`) to display an icon (`Save`) plus the simplified label **"Salvar"**; and continuously merged the full AI Studio plan with `README-PT.md`, `README.md`, and `assets/`. |
| **v0.9.12** | 2026-12-03 | Embedded Smart Target brand SVGs (`target.svg`, `title1.svg`, `title2.svg`) into `assets/brand/` via `coil-svg`, updated app launcher icon and header badge with `target.svg`, added Markdown image rendering (`MarkdownParser`/`MarkdownRenderer`), created **About** / **Sobre** README section with logo + `title2.svg`, added orientation-aware `AboutSheet` (`title1.svg` in landscape and `title2.svg` in portrait), and aligned `applicationId` with package namespace (`br.com.smarttarget.android.airdeck`). |
| **v0.9.13** | 2026-12-03 | Full app localization in `pt-BR` and `en-US` (`values-pt-rBR`, `values-en-rUS`, `LocaleHelper`, `AppLanguage`, ViewModels, and `BluetoothConnectionManagerService` notifications) plus a **Language** combo inside `SettingsSheet` using bundled `BR.svg` and `US.svg` flags from `assets/flags/` and DataStore persistence (`app_language`). |
| **v0.9.14** | 2026-12-03 | Added `AirDeckSplashScreen` on app launch displaying a large `target.svg` emblem above `title2.svg` with smooth transition into the main controller, updating planning, READMEs, and test coverage. |
| **v1.0.0** | 2026-12-03 | Set official version to `1.0.0` (`versionName = "1.0.0"`), auto-increment build number (`versionCode` via `version.properties`) on each build, export the **release** APK to the root `distribution/` folder (`air-deck-v1.0.0-release.apk`), and hide the **Air** button automatically when the device has no gyroscope sensor. |
