# Air Deck – Teclado e Mouse Virtual

> **Aplicativo:** `Air Deck`  
> **Namespace & Application ID:** `br.com.smarttarget.android.airdeck`  
> **Idioma:** [English (README.md)](README.md) · **Português (README-PT.md)**  
> **Resumo:** O **Air Deck** transforma o smartphone Android em um periférico **Bluetooth HID (Human Interface Device)** nativo de baixa latência, emulando mouse/trackpad multi-toque, teclado híbrido (**Português** `ABNT2` / **Internacional** `US_INTL`), teclado físico **US International** em tela cheia no modo paisagem, controle de mídia/Smart TV e Air Mouse via giroscópio em PCs, notebooks, tablets e Smart TVs sem exigir nenhum software servidor no dispositivo remoto.

---

## Sobre

![Smart Target Logo](https://assets.smarttarget.com.br/brand/target.svg) ![Smart Target](https://assets.smarttarget.com.br/brand/title2.svg) ![Air Deck](https://assets.smarttarget.com.br/brand/airdeck.svg)

Desenvolvido pela **Smart Target**, o **Air Deck** (`br.com.smarttarget.android.airdeck`) integra os ativos vetoriais oficiais da marca (`target.svg`, `title1.svg` para telas em **paisagem**, `title2.svg` para telas em **retrato** e `airdeck.svg`) diretamente no pacote do aplicativo (`assets/brand/` + `coil-svg` e ícone adaptativo do launcher), mantendo carregamento instantâneo offline tanto na tela **Sobre** (`AboutSheet`) quanto nesta documentação.

---

## Decisões Confirmadas e Padrões Adotados

> Mesclado continuamente a partir do planejamento incremental do AI Studio (`v0.1.0 – v1.0.0`).

- **Identidade, Marca & Pacote:** Nome oficial **Air Deck**, logotipo oficial `target.svg`, wordmark adaptativa `title1.svg` (paisagem) / `title2.svg` (retrato) e `namespace` = `applicationId` = `br.com.smarttarget.android.airdeck` (sincronizado entre AndroidManifest, `strings.xml`, `build.gradle.kts`, `settings.gradle.kts`, SDP HID, ícone do launcher e `metadata.json`; evoluiu de *Smarties Controller* em `v0.2.0` e `br.com.smarttarget.android.controller` em `v0.4.0`).
- **Splash Screen com Marca Smart Target (`v0.9.14`):** Tela inicial (`AirDeckSplashScreen`) exibindo o logotipo `target.svg` em destaque grande centralizado acima de `title2.svg`, transicionando suavemente para a tela principal (ou com toque para avançar imediatamente).
- **Localização Completa (`pt-BR` / `en-US`) & Combo de Idioma (`v0.9.13`):** Todos os textos da interface, tooltips, descrições de acessibilidade, perfis/gestos pré-definidos (`AppLanguage`), mensagens de feedback dos ViewModels e notificações do serviço Bluetooth estão localizados em **Português (Brasil)** (`pt-BR`) e **Inglês (EUA)** (`en-US`). O combo **Idioma** dentro de `SettingsSheet` exibe as bandeiras `BR.svg` e `US.svg` incorporadas em `assets/flags/` e aplica a troca ao vivo via `LocaleHelper` e `PreferencesRepository` (`app_language`), além de sincronizar o idioma padrão do `HelpReadmeSheet`.
- **Perfil de Controle Principal, Barra de Modos & Silhueta Mouse (`v0.9.4 – v0.9.10`):** Trackpad amplo como superfície dominante, painel Mídia & TV, Air Mouse e teclado híbrido retrátil acionados pela barra compacta de ícones com tooltips Material 3 (**Mouse**, **Mídia**, **Air**, **PC** e **Teclado** via `TooltipBox` + `PlainTooltip`). Abaixo do trackpad, os botões virtuais de mouse utilizam silhueta única contínua em `VectorDrawable` (`ic_mouse_zone_left`, `ic_mouse_zone_middle`, `ic_mouse_zone_right`) dividida em três zonas com roda central, tooltips sem texto inline, destaque ciano ativo e posições físicas fixas no modo canhoto.
- **Botão ECO Exclusivo em Ícone (`v0.9.9`) & Economia de Energia:** O botão rápido **ECO** (`power_saver_chip`) no `StatusHeaderBar` e na `LandscapeDesktopToolbar` exibe apenas o ícone (`Icons.Rounded.BatterySaver`) com tooltip `"ECO"`. Quando ativo, desativa animações (`tween(0)` / `EnterTransition.None`) e brilhos no `Canvas`, suprime **toda** vibração do `Vibrator`, reduz relatórios HID (`12 ms` / ~83 Hz → `45 ms` / ~22 Hz com coalescência), reduz amostragem do giroscópio (`SENSOR_DELAY_GAME` → `SENSOR_DELAY_NORMAL`), agrupa telemetria (lote de 5) e otimiza QoS Bluetooth (`800 B/s` / `11.25 ms` → `400 B/s` / `22.50 ms`).
- **Botão PC & Layout Paisagem em Tela Cheia Estilo Desktop (`v0.9.8 / v0.9.10`):** Ao tocar no ícone **PC** (`Icons.Rounded.DesktopWindows` / `mode_pc_desktop`) na linha de modos (**Mouse**, **Mídia**, **Air** e **PC**) ou girar o dispositivo para paisagem (`maxWidth > maxHeight && maxWidth >= 560.dp`), o app sincroniza a orientação (`SCREEN_ORIENTATION_SENSOR_LANDSCAPE` quando acionado pelo botão **PC**, com retorno via botão **PC** ou *Voltar* do Android), oculta barras do sistema (`WindowCompat.getInsetsController` + `BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE`, respeitando `WindowInsets.displayCutout`) e exibe `LandscapeDesktopWorkspace` com **teclado QWERTY completo de desktop US International (ANSI 6 linhas)** à esquerda (62% da largura, com `F1–F12`, `Esc`, `Prt`, `Del`, legendas `Shift` + `AltGr`, `Caps` com LED, `Ctrl`, `Win`, `Alt`, barra de espaço e setas direcionais) e **Touchpad** à direita (38% da largura).
- **Padronização dos Botões Cancelar e Salvar (`v0.9.11`):** Todos os botões **Cancelar** exibem o ícone (`Icons.Rounded.Close`) posicionado **antes** do texto `"Cancelar"`; e todos os botões de confirmação de salvamento (`ProfileEditorSheet` e `GestureProfileEditorSheet`) exibem o ícone (`Icons.Rounded.Save`) antes e utilizam apenas o texto **"Salvar"**.
- **SVGs Incorporados & Tela Sobre Responsiva (`v0.9.12`):** Os arquivos `target.svg`, `title1.svg` e `title2.svg` (e bandeiras `BR.svg`, `US.svg` em `v0.9.13`) são incorporados ao APK em `assets/brand/` e `assets/flags/` (`BrandAssets` + `coil-svg`) e renderizados na tela **Sobre** (`AboutSheet`), que seleciona `title1.svg` em **paisagem** e `title2.svg` em **retrato**, além de alimentar imagens Markdown (`![alt](url)`) no leitor de ajuda.
- **`InputViewModel` Dedicado à Entrada + Gestos Personalizados + Háptica via `Vibrator`:** Traduz eventos imutáveis de toque multi-toque (`TouchGestureEvent`, incluindo movimento, cliques, rolagem, *pinch-to-zoom* via `Ctrl+Scroll` e **deslizes personalizados** `SwipeGesture`), deltas de giroscópio (`onAirMouseDelta`) e digitação (`KeyboardInputEvent`, incluindo `KeyboardModifier.RIGHT_ALT`/`AltGr` e `ToggleCapsLock`) em pacotes USB/HID via `HidReportSender`; edita, cria e salva perfis de gestos personalizados (`GestureProfileDraft`, `SwipeGesturePattern` → `NavigationAction`: Voltar, Avançar, Alt+Tab, Win+Tab, Win+D, Page Up/Down, Fechar Aba, Home/Voltar TV, Faixa Anterior/Próxima) no `SettingsStore` via `ControlProfileCodec`; e dispara padrões táteis distintos (`CLICK`, `DRAG_LOCK`, `STEP_TICK`) pelo `AndroidVibratorHapticEngine`.
- **`BluetoothConnectionManagerService` (*Connected Device FGS* + Reconexão Automática):** Serviço vinculado e *foreground* (`foregroundServiceType="connectedDevice"`) centralizando descoberta (`ACTION_FOUND` / RSSI, usando `neverForLocation` no Android 12+), pareamento (*bonding* / `ACTION_BOND_STATE_CHANGED`), estado `BluetoothHidDevice`, notificação persistente e **reconexão automática com *backoff* exponencial de até 5 tentativas** (`2s → 4s → 8s → 16s → 30s`) em quedas inesperadas (`wasUserInitiated == false`), sincronizado via `BluetoothTransportRegistry` e `BluetoothReconnectionBridge` com botão **Cancelar** na notificação e na UI.
- **Perfis de Controle Personalizáveis & Aviso Bluetooth:** Criação, nomeação, edição, duplicação, exclusão e alternância rápida de perfis builtin (**Geral**, **Jogos**, **TV**) e customizados; aviso de Bluetooth desligado padronizado como `"Ative o bluetooth para conectar"`.
- **Entrada de Teclado Híbrido:** Digitação pelo teclado nativo (IME) via `ImeTextDiffer` convertida em scancodes USB/HID nos layouts **Português** (`ABNT2`) e **Internacional** (`US_INTL`) selecionáveis em `"Layout do Teclado"`, com abas **Teclado**, **Controle** e **Atalhos**, modificadores traváveis (`CTRL`, `ALT`, `ALTGR`, `SHIFT`, `WIN` + `TRAVAR`), `F1–F12`, navegação e `Numpad`.
- **Ajuda Integrada em Markdown + Mermaid & Mesclagem Plano ↔ README (`v0.9.7 / v0.9.8 / v0.9.11 / v0.9.12`):** Botão de ícone **Ajuda** ao lado de **Ajustes** abrindo `HelpReadmeSheet` para leitura offline de `README.md` (inglês) e `README-PT.md` (português) com seletor `EN`/`PT`, imagens SVG, tabelas, blocos de código e renderização vetorial dos diagramas Mermaid (`flowchart`, `stateDiagram-v2` e `sequenceDiagram`). Todo ajuste confirmado no planejamento (`implementation_plan.md`) é sempre mesclado ao `README-PT.md` e traduzido para `README.md`.
- **Identidade Visual:** Tema escuro utilitário de alto contraste (*Dark Tech*), otimizado para TVs na sala, ambientes escuros e estações de trabalho desktop.

---

## 1. Visão Geral e Conceito Central

- **O que o aplicativo faz:** Registra o smartphone como um dispositivo Bluetooth HID composto (Teclado + Mouse + Consumer Control) via API nativa `BluetoothHidDevice`. Orquestra descoberta, pareamento e reconexão automática após quedas inesperadas no `BluetoothConnectionManagerService`, fornece resposta tátil sob medida pelo `Vibrator` em cada interação e suporta modo desktop paisagem em tela cheia, perfis personalizáveis e modo ECO.
- **Público-alvo e cenários de uso:** Usuários controlando notebooks ligados à TV, apresentações, media centers (HTPC/Android TV), sessões de jogos casuais ou setups sem mouse e teclado físicos.
- **Principal diferencial:** Comunicação direta pelo protocolo padrão Bluetooth HID — zero dependência de rede Wi-Fi ou agentes instalados no host remoto.

---

## 2. Experiência do Usuário, Design Visual e Fluxos

### Fluxos Principais do Usuário

1. **Splash Screen, Inicialização, Permissões e Status Bluetooth:** Na abertura, `AirDeckSplashScreen` apresenta o logo `target.svg` grande acima e `title2.svg` abaixo antes de revelar o cabeçalho compacto com estado da conexão HID (`Reconectando (X/5)…`), contador de relatórios (`HID #N`), botão rápido **ECO**, seletor de dispositivos, **Ajuda** e **Ajustes** (incluindo seletor **Idioma** `pt-BR`/`en-US` com bandeiras SVG `BR.svg`/`US.svg`).
2. **Descoberta, Pareamento e Reconexão Automática:** O modal `DeviceConnectionSheet` interage com o `BluetoothConnectionManagerService` para conceder permissões Android 12+, procurar dispositivos próximos com RSSI, parear (*bonding*) e conectar ao perfil HID. Em quedas inesperadas, tanto o banner principal da tela quanto o cartão da notificação/modal exibem a tentativa atual (`1..5`) com botão **Cancelar**.
3. **Perfis Personalizáveis (`ProfileSwitcherBar` + `ProfileEditorSheet`):** Alternância com 1 toque entre perfis salvos e editor completo para configurar nome, categoria, modo inicial, layout de teclado, sensibilidades, háptica, gestos, inversão de botões e botões personalizados (`CustomActionsStrip`).
4. **Superfícies de Controle (`InputViewModel`):**
   - **Trackpad:** Movimento relativo com aceleração, toque para clique esquerdo, 2 dedos para clique direito/scroll, pinça para zoom (`Ctrl+Scroll`), deslizes configuráveis de 2 e 3 dedos, *double-tap & drag* e **silhueta única de mouse em drawable** (`ic_mouse_zone_left`, `ic_mouse_zone_middle`, `ic_mouse_zone_right`) dividida em três zonas com roda central, sem texto inline (tooltips Material 3), destaque ativo em ciano e posições fixas no modo canhoto — com pulso tátil distinto para cliques, passos de rolagem/zoom e trava de arraste.
   - **Mídia & TV:** D-Pad direcional, `OK`, `Voltar`, `Início`, `Buscar`, volume e transporte de mídia.
   - **Air Mouse:** Controle espacial via `Sensor.TYPE_GYROSCOPE` com zona morta, retículo visual, calibração/trava e repasse de deltas para `InputViewModel`.
5. **Teclado Híbrido Retrátil & Modo Paisagem Desktop:**
   - **Retrato:** Abas **Teclado**, **Controle** e **Atalhos**, barra de modificadores traváveis, ponte IME em tempo real, `F1–F12`, teclas de navegação, `Numpad` e atalhos rápidos.
   - **Paisagem Tela Cheia (`LandscapeDesktopWorkspace`):** Teclado desktop **US International QWERTY** de 6 linhas à esquerda (`DesktopUsIntlKeyboard`) com legendas Shift/AltGr, indicador de CapsLock e setas, pareado ao **Touchpad** à direita (`TrackpadSurface`).

### Identidade Visual & Design System

| Token / Elemento | Valor / Definição |
| :--- | :--- |
| **Fundo (`background`)** | Grafite profundo `#0B0E14` |
| **Superfícies (`surface` / `surfaceContainer`)** | Ardósia escura `#141923` / `#1C2331` com borda `#2A3447` |
| **Acento Primário (`primary`)** | Ciano elétrico `#38BDF8` |
| **Acento Secundário (`secondary`)** | Índigo técnico `#818CF8` |
| **Conectado / ECO (`tertiary`)** | Verde esmeralda `#34D399` |
| **Reconectando / Aviso (`AmberWarning`)** | Âmbar alerta `#FBBF24` |
| **Erro (`error`)** | Coral alerta `#F87171` |
| **Fontes Bundled (`res/font/`)** | *Space Grotesk* (títulos), *JetBrains Mono* (teclas/telemetria), *Inter* (corpo) |
| **Layout Adaptativo & Safe Areas** | `enableEdgeToEdge()`, `WindowInsets.safeDrawing` no retrato e modo paisagem em tela cheia (`WindowInsetsControllerCompat` + `displayCutout`) com teclado US-Intl à esquerda e Touchpad à direita |

---

## 3. Decisões Técnicas, Clean Code, SOLID e Trade-Offs

- **Perfil Nativo `BluetoothHidDevice` vs. Servidor Proprietário:** Adotado `BluetoothHidDevice` (API 28+) com guarda de versão sobre `minSdk 24` para compatibilidade universal sem software no PC.
- **Princípios SOLID Aplicados:**
  - **Single Responsibility (SRP):**
    - `InputViewModel`: processamento puro de entrada (`TouchGestureEvent`, `KeyboardInputEvent`, `CustomActionButton`, Air Mouse -> relatórios HID + disparo de `HapticPattern`).
    - `RemoteControlViewModel`: gerenciamento de sessão Bluetooth, descoberta, pareamento, perfis, ECO, exibição de `ReconnectionState` e giroscópio.
    - `BluetoothConnectionManagerService`: descoberta, *bonding*, estado HID, reconexão automática com *backoff* exponencial e notificação foreground `connectedDevice`.
    - Domínio puro testável na JVM: `HidReportEncoder`, `PointerDeltaAccumulator`, `ImeTextDiffer`, `ProfileOperations`, `PowerSaverPolicy`, `ReconnectionPolicy`, `MarkdownParser` e `MermaidDiagramParser`.
  - **Interface Segregation (ISP) & Dependency Inversion (DIP):**
    - `HidTransport` é segregado em `HidReportSender` (`InputViewModel`) e `BluetoothConnectionControl` (`RemoteControlViewModel` / `Service`).
    - `HapticFeedbackEngine` abstrai `AndroidVibratorHapticEngine` (`Vibrator` / `VibratorManager`), permitindo testes determinísticos na JVM sem acoplamento ao framework Android.
    - `SettingsStore` abstrai `PreferencesRepository`.
  - **Prevenção de Dupla Vibração:** Vibrações para cliques, gestos, teclas e mídia foram removidas das `Views` e unificadas no `InputViewModel`.
- **Persistência Local (DataStore Preferences):** Perfis (`ControlProfileCodec`) e preferência de Economia de Energia persistidos localmente em `air_deck_prefs` sem dependência de banco SQL ou nuvem.

---

## 4. Diagramas de Arquitetura e Fluxos (Mermaid / Obsidian)

### Arquitetura de Componentes, ViewModels, Háptica e Serviço Bluetooth

```mermaid
flowchart TB
    subgraph UI["Camada de Apresentação (Jetpack Compose + Material 3)"]
        Header["StatusHeaderBar & LandscapeDesktopToolbar<br/>(Logo, Status BT, X/5, Cancelar, ECO, Ajuda e Ajustes)"]
        Profiles["ProfileSwitcherBar & ProfileEditorSheet<br/>(Criar, Nomear, Editar Layout e Gestos)"]
        Actions["CustomActionsStrip<br/>(Botões Personalizados do Perfil Ativo)"]
        Trackpad["TrackpadSurface<br/>(Gestos + Silhueta Mouse Drawable)"]
        Media["MediaAndTvPanel<br/>(D-Pad + Volume + Playback)"]
        Air["AirMousePanel<br/>(Retículo + Trava)"]
        Keyboard["HybridKeyboardPanel & DesktopUsIntlKeyboard<br/>(Retrato Híbrido / Paisagem US-Intl à Esquerda)"]
        Modals["AirDeckSplashScreen, AboutSheet, SettingsSheet (Idioma BR/US),<br/>DeviceConnectionSheet, GestureEditor & HelpReadmeSheet"]
    end

    subgraph VM["Gerenciamento de Estado (MVVM + Factory)"]
        InputVM["InputViewModel<br/>(Touch/Swipe Gestures, Editar/Salvar Gestos, AltGr/Caps, Háptica)"]
        RemoteVM["RemoteControlViewModel<br/>(Sessão, Discovery, Reconexão, Perfis, Idioma, ECO, Ajuda)"]
    end

    subgraph Domain["Domínio Puro (Clean Code & SOLID)"]
        Accum["PointerDeltaAccumulator<br/>(Aceleração + Throttle ECO)"]
        Differ["ImeTextDiffer<br/>(Diff IME -> Keystrokes)"]
        ProfOps["ProfileOperations, ControlProfileCodec, SwipeGesturePresets & AppLanguage"]
        EcoPolicy["PowerSaverPolicy & ReconnectionPolicy<br/>(UI / Taxa / QoS / Backoff 5x)"]
        Mapper["HidKeyMapper<br/>(Português & Internacional)"]
        Docs["MarkdownParser, MermaidDiagramParser & LocaleHelper<br/>(README.md EN/PT + SVGs & Tradução ao Vivo)"]
    end

    subgraph ServiceAndData["Serviço Bluetooth, Hardware & Persistência"]
        BTService["BluetoothConnectionManagerService<br/>(FGS connectedDevice, Auto-Reconnect & Cancelar)"]
        Bridge["BluetoothReconnectionBridge & BluetoothTransportRegistry"]
        HID["BluetoothHidController<br/>(Discovery, Bonding, wasUserInitiated, Encoder)"]
        Haptics["HapticFeedbackEngine -> AndroidVibratorHapticEngine<br/>(VibratorManager / Vibrator Service)"]
        Sensor["AirMouseSensorManager<br/>(SensorManager GAME/NORMAL)"]
        Store["SettingsStore -> PreferencesRepository<br/>(DataStore air_deck_prefs)"]
    end

    Host(("Host Remoto<br/>PC / Mac / Linux / Smart TV"))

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
    HID -->|Report ID 1, 2 e 3 / RFCOMM Bonding| Host
```

### Máquina de Estados da Conexão, Descoberta, Pareamento e Reconexão Automática

```mermaid
stateDiagram-v2
    [*] --> Registering: Service.onCreate() / start()
    Registering --> Unsupported: API < 28 ou sem adaptador BT
    Registering --> PermissionRequired: Faltam permissões BLUETOOTH_*
    Registering --> BluetoothDisabled: Adaptador desligado
    Registering --> Disconnected: SDP "Air Deck" & QoS registrados

    PermissionRequired --> Registering: Permissões concedidas
    BluetoothDisabled --> Registering: Bluetooth ligado

    Disconnected --> Connecting: connect(address) [Promove FGS]
    Connecting --> Connected: STATE_CONNECTED [Notificação Ativa]
    Connecting --> Error: Falha ao conectar

    Connected --> Disconnected: disconnect() manual [wasUserInitiated=true]
    Connected --> AutoReconnecting: Queda inesperada [wasUserInitiated=false]
    Error --> AutoReconnecting: Falha durante sessão ativa

    state AutoReconnecting {
        [*] --> WaitingBackoff: Tentativa 1..5 (2s, 4s, 8s, 16s, 30s)
        WaitingBackoff --> RetryingConnect: delay concluído -> transport.connect()
        RetryingConnect --> WaitingBackoff: Falhou & tentativa < 5
    }

    AutoReconnecting --> Connected: Reconectado [Idle]
    AutoReconnecting --> Disconnected: ACTION_CANCEL_RECONNECT ou 5 tentativas esgotadas
```

### Sequência: Entrada Háptica (`Vibrator`), Modo ECO e Reconexão Automática Cancelável

```mermaid
sequenceDiagram
    actor User as Usuário
    participant UI as Compose UI / Notificação
    participant Service as BluetoothConnectionManagerService
    participant RVM as RemoteControlViewModel
    participant IVM as InputViewModel
    participant Vib as AndroidVibratorHapticEngine
    participant BT as BluetoothHidController
    participant Host as Host Remoto

    Note over User,Vib: 1. Entrada Multi-Toque & Feedback Háptico via Vibrator
    User->>UI: Toque simples ou Arraste travado
    UI->>IVM: onTouchGesture(SingleTap / DragLockChanged)
    IVM->>IVM: Valida activeProfile.hapticFeedback & !powerSaverMode
    alt Haptic permitido e ECO desativado
        IVM->>Vib: trigger(CLICK ou DRAG_LOCK)
        Vib-->>User: Pulso distinto no Vibrator
    else Modo ECO ativo
        IVM-->>IVM: Vibração suprimida
    end
    IVM->>BT: sendMouseReport(...)
    BT->>Host: Report ID 2

    Note over Service,Host: 2. Queda Inesperada & Reconexão com Backoff Exponencial (até 5x)
    Host--xBT: Enlace Bluetooth caiu inesperadamente
    BT-->>Service: HidConnectionState.Disconnected(wasUserInitiated=false)
    Service->>Service: Inicia backoff (2s, 4s, 8s, 16s, 30s)
    Service-->>UI: ReconnectionState.Reconnecting(host, 1/5) + Ação Cancelar
    alt Usuário toca em "Cancelar"
        User->>UI: Toca Cancelar
        UI->>RVM: cancelAutoReconnect()
        RVM->>Service: ACTION_CANCEL_RECONNECT
        Service-->>UI: ReconnectionState.Idle
    else Host responde na tentativa N <= 5
        Service->>BT: connect(host.address)
        BT->>Host: HidDevice.connect()
        Host-->>BT: STATE_CONNECTED
        Service-->>UI: ReconnectionState.Idle (Conectado)
    end
```

---

## 5. Especificação dos Descritores HID e Parâmetros

### Descritor USB HID Composto

| Report ID | Perfil | Tamanho | Estrutura dos Bytes |
| :---: | :--- | :---: | :--- |
| **`1`** | Teclado Padrão (Usage `0x06`) | 8 bytes | `[Modificadores] [0x00] [Key1] [Key2] [Key3] [Key4] [Key5] [Key6]` |
| **`2`** | Mouse Relativo (Usage `0x02`) | 4 bytes | `[Botões (3 bits)] [Delta X (-127..127)] [Delta Y (-127..127)] [Wheel (-127..127)]` |
| **`3`** | Consumer Control (Usage `0x01`) | 2 bytes | Bitmask 10 bits: Play/Pause, Next, Prev, Stop, Vol+, Vol-, Mute, Home, Back, Search |

### Padrões Hápticos (`Vibrator` via `InputViewModel`)

| Padrão | Duração / Forma de Onda | Eventos Associados |
| :--- | :--- | :--- |
| **`CLICK`** | Pulso único `14 ms` (amplitude `150`) | Toque simples, clique direito, clique do meio, zonas da silhueta do mouse, botões customizados e ações de Mídia/TV |
| **`DRAG_LOCK`** | Pulso duplo `[0, 14, 28, 22] ms` (amplitudes `150 → 215`) | Ativação/desativação de arraste travado (*Drag Lock*) e trava de modificadores (*Sticky Lock*) |
| **`STEP_TICK`** | Micro-pulso `7 ms` (amplitude `90`, cooldown `65 ms`) | Passos de rolagem com 2 dedos, gatilhos de pinça (`Zoom +`/`Zoom -`), teclas especiais, modificadores e atalhos |

### Comparativo: Modo Normal vs. Modo Economia de Energia (ECO)

| Parâmetro | Modo Padrão | Modo ECO |
| :--- | :---: | :---: |
| **Animações da UI (`animationsEnabled`)** | Ativadas (transitions & Canvas glow) | Desativadas (`tween(0)` / `EnterTransition.None`) |
| **Vibração Háptica (`Vibrator` / `hapticsAllowed`)** | Ativa conforme perfil (`CLICK`, `DRAG_LOCK`, `STEP_TICK`) | Completamente desativada para preservar bateria |
| **Taxa de Envio HID (`hidReportMinIntervalMs`)** | `12 ms` (~83 Hz) | `45 ms` (~22 Hz, com coalescência de deltas) |
| **Amostragem do Giroscópio (`SensorManager`)** | `SENSOR_DELAY_GAME` | `SENSOR_DELAY_NORMAL` (UI throttled a `120 ms`) |
| **Telemetria na UI (`telemetryUiBatchSize`)** | A cada 1 pacote | A cada 5 pacotes |
| **QoS Bluetooth (`tokenRate` / `latency`)** | `800 B/s` • `11.25 ms` | `400 B/s` • `22.50 ms` |

---

## 6. Histórico Incremental de Versões

| Versão | Data | Resumo das Alterações |
| :--- | :--- | :--- |
| **v0.1.0** | 2026-11-19 | Definição inicial da arquitetura Bluetooth HID (`BluetoothHidDevice`), tema *Dark Tech*, trackpad multi-toque, teclado híbrido e controles Mídia/Air Mouse. |
| **v0.2.0** | 2026-11-19 | Atualização da identidade e nome oficial do aplicativo para **Smarties Controller**. |
| **v0.3.0** | 2026-11-19 | Implementação inicial da camada HID/UI/DataStore, testes unitários/Robolectric e geração de `README.md` com diagramas Mermaid para Obsidian. |
| **v0.4.0** | 2026-11-19 | Migração completa do namespace do pacote para `br.com.smarttarget.android.controller` em código-fonte, testes e documentação. |
| **v0.5.0** | 2026-11-19 | Refatoração Clean Code & SOLID (`HidTransport`, `SettingsStore`, `HidReportEncoder`, `PointerDeltaAccumulator`, `ImeTextDiffer`, `ProfileOperations`, `PowerSaverPolicy`), adição de **Perfis de Controle Personalizáveis**, **Modo Economia de Energia (ECO)**, suíte de testes unitários/Robolectric e consolidação integral do planejamento. |
| **v0.6.0** | 2026-11-19 | Criação do `InputViewModel` para tradução de `TouchGestureEvent` (incl. *pinch-to-zoom*) e `KeyboardInputEvent` em relatórios HID, segregação `HidReportSender` / `BluetoothConnectionControl`, `ControllerViewModelFactory` e testes unitários em `InputViewModelTest`. |
| **v0.7.0** | 2026-11-19 | Criação do `BluetoothConnectionManagerService` (*bound + foreground connectedDevice*) com descoberta ativa de dispositivos próximos (RSSI), pareamento (*bonding* / `ACTION_BOND_STATE_CHANGED`), notificação persistente com ação de desconectar, `BluetoothTransportRegistry`, integração com `DeviceConnectionSheet` e testes Robolectric em `BluetoothConnectionManagerServiceTest`. |
| **v0.8.0** | 2026-11-19 | Rebranding completo para **Air Deck** e migração do namespace do pacote para `br.com.smarttarget.android.airdeck` em código-fonte, recursos, manifesto, testes, artefato de planejamento e documentação. |
| **v0.9.0** | 2026-11-19 | **Feedback háptico via `Vibrator` & Reconexão Automática:** Padrões táteis distintos (`CLICK`, `DRAG_LOCK`, `STEP_TICK`) no `InputViewModel` via `AndroidVibratorHapticEngine` (`HapticFeedbackEngine`, permissão `VIBRATE`, bloqueio total em ECO e prevenção de dupla vibração nas Views); e reconexão automática no `BluetoothConnectionManagerService` com distinção de queda inesperada (`wasUserInitiated`), *backoff* exponencial de até 5 tentativas (`2s→4s→8s→16s→30s`), status ao vivo e botão **Cancelar** na notificação, banner inline e `DeviceConnectionSheet`, com testes em `InputViewModelTest`, `AndroidVibratorHapticEngineTest`, `BluetoothConnectionManagerServiceTest` e `ExampleRobolectricTest`. |
| **v0.9.1** | 2026-11-19 | Padronização dos títulos dos documentos: artefato de planejamento como **Air Deck – Planejamento** e documentação raiz como **Air Deck – Virtual Hardware**. |
| **v0.9.2** | 2026-11-19 | Renomeação dos perfis builtin para **Geral**, **Jogos** e **TV** (`ProfilePresets`) e atualização do texto do banner de Bluetooth desligado para `"Ative o bluetooth para conectar"`. |
| **v0.9.3** | 2026-11-19 | Renomeação dos rótulos de `KeyboardLayout` para **Português** (`ABNT2`) e **Internacional** (`US_INTL`), simplificação do título da seção em `SettingsSheet` para `"Layout do Teclado"` e atualização da suíte Robolectric (`ExampleRobolectricTest`). |
| **v0.9.4** | 2026-11-19 | Conversão dos botões **Mouse**, **Mídia**, **Air** e **Teclado** (`ModeSwitcherBar` / `ModeChip`) para exibição exclusiva de ícones com rótulo em tooltip (`TooltipBox` + `PlainTooltip`) e validação em `ExampleRobolectricTest`. |
| **v0.9.5** | 2026-11-19 | Renomeação das abas de teclado `"Teclado IME"` → **"Teclado"** e `"F1–F12 & Num"` → **"Controle"**; e remodelagem dos botões do mouse abaixo do trackpad em silhueta única via `VectorDrawable` (`ic_mouse_zone_left`, `ic_mouse_zone_middle`, `ic_mouse_zone_right`) dividida em 3 zonas + roda central, com tooltips Material 3, destaque em ciano, posições fixas no modo canhoto e verificação em `ExampleRobolectricTest`. |
| **v0.9.6** | 2026-11-19 | Edição, criação e salvamento de perfis de gestos personalizados no `InputViewModel` (`SwipeGesturePattern` → `NavigationAction`, `GestureProfileDraft`, persistência retrocompatível em `ControlProfileCodec`), detecção de deslizes de 2 e 3 dedos no `TrackpadSurface`, modal `GestureProfileEditorSheet` via `SettingsSheet` e testes em `InputViewModelTest`, `ControlProfileAndPowerSaverTest` e `ExampleRobolectricTest`. |
| **v0.9.7** | 2026-11-19 | Adição do botão de ícone **Ajuda** ao lado de **Ajustes** no `StatusHeaderBar` (com tooltip), leitor offline `HelpReadmeSheet` (`MarkdownParser`, `MermaidDiagramParser`, `MarkdownRenderer` e `MermaidDiagramCard`) renderizando o README empacotado em assets com tabelas e diagramas Mermaid (`flowchart`, `stateDiagram-v2` e `sequenceDiagram`), zoom interativo e alternância entre visualização gráfica e código-fonte. |
| **v0.9.8** | 2026-12-03 | Separação da documentação em `README.md` (inglês) e `README-PT.md` (português, criada primeiro e traduzida) com seletor `EN`/`PT` no `HelpReadmeSheet`; e criação do **layout paisagem em tela cheia (`LandscapeDesktopWorkspace`)** com teclado desktop **US International QWERTY** (`DesktopUsIntlKeyboard`, suporte a `AltGr`/`MOD_RIGHT_ALT` e `ToggleCapsLock`) à esquerda e **Touchpad** à direita. |
| **v0.9.9** | 2026-12-03 | Conversão do botão **ECO** (`power_saver_chip`) no `StatusHeaderBar` e na `LandscapeDesktopToolbar` para exibição exclusiva de ícone (`BatterySaver`) com rótulo `"ECO"` em tooltip Material 3 (`TooltipBox` + `PlainTooltip`). |
| **v0.9.10** | 2026-12-03 | Inclusão do botão com ícone de **PC** (`Icons.Rounded.DesktopWindows` / `mode_pc_desktop`) na linha de modos (**Mouse**, **Mídia**, **Air** e **PC**) para abrir/alternar o layout landscape em tela cheia (`LandscapeDesktopWorkspace`) com teclado US International e touchpad, sincronizando orientação (`SCREEN_ORIENTATION_SENSOR_LANDSCAPE`) e suporte ao botão Voltar. |
| **v0.9.11** | 2026-12-03 | Padronização de todos os botões **Cancelar** exibindo o ícone (`Close`) antes do texto e dos botões de salvamento (`ProfileEditorSheet` e `GestureProfileEditorSheet`) exibindo o ícone (`Save`) + texto simplificado **"Salvar"**; e mesclagem contínua de todo o plano do AI Studio com `README-PT.md`, `README.md` e `assets/`. |
| **v0.9.12** | 2026-12-03 | Incorporação dos SVGs da Smart Target (`target.svg`, `title1.svg`, `title2.svg`) em `assets/brand/` com `coil-svg`, atualização do ícone adaptativo do app e do cabeçalho com `target.svg`, suporte a imagens Markdown (`MarkdownParser`/`MarkdownRenderer`), criação da seção **Sobre** no README com logo + `title2.svg`, criação da tela **About** (`AboutSheet` com `title1.svg` em paisagem e `title2.svg` em retrato) e sincronização do `applicationId` com o namespace (`br.com.smarttarget.android.airdeck`). |
| **v0.9.13** | 2026-12-03 | Localização completa do app em `pt-BR` e `en-US` (`values-pt-rBR`, `values-en-rUS`, `LocaleHelper`, `AppLanguage`, ViewModels e notificações do `BluetoothConnectionManagerService`) e adição do combo de **Idioma** nas configurações (`SettingsSheet`) usando os SVGs de bandeira `BR.svg` e `US.svg` incorporados em `assets/flags/`. |
| **v0.9.14** | 2026-12-03 | Criação da tela `AirDeckSplashScreen` na abertura do aplicativo exibindo `target.svg` grande acima e `title2.svg` abaixo, com transição suave para o controle e atualização do planejamento, READMEs e testes. |
| **v1.0.0** | 2026-12-03 | Definição da versão oficial `1.0.0` (`versionName = "1.0.0"`), incremento automático do número de build (`versionCode` via `version.properties`) a cada compilação, exportação do APK **release** para a pasta raiz `distribution/` (`air-deck-v1.0.0-release.apk`) e ocultação automática do botão **Air** quando o dispositivo não possui giroscópio. |
