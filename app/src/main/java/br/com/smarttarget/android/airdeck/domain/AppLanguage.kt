package br.com.smarttarget.android.airdeck.domain

import br.com.smarttarget.android.airdeck.hid.KeyboardLayout
import br.com.smarttarget.android.airdeck.hid.ShortcutPreset

enum class AppLanguage(
    val tag: String,
    val nativeName: String,
    val flagAssetUrl: String,
    val flagRemoteUrl: String
) {
    PT_BR(
        tag = "pt-BR",
        nativeName = "Português (Brasil)",
        flagAssetUrl = "file:///android_asset/flags/BR.svg",
        flagRemoteUrl = "https://assets.smarttarget.com.br/flags/BR.svg"
    ),
    EN_US(
        tag = "en-US",
        nativeName = "English (US)",
        flagAssetUrl = "file:///android_asset/flags/US.svg",
        flagRemoteUrl = "https://assets.smarttarget.com.br/flags/US.svg"
    );

    companion object {
        fun fromTag(raw: String?): AppLanguage = when (raw?.trim()?.lowercase()) {
            "en-us", "en_us", "en" -> EN_US
            else -> PT_BR
        }
    }
}

fun ProfileIconType.localizedLabel(lang: AppLanguage): String = when (lang) {
    AppLanguage.PT_BR -> label
    AppLanguage.EN_US -> when (this) {
        ProfileIconType.WORK -> "Work"
        ProfileIconType.GAMING -> "Gaming"
        ProfileIconType.MEDIA -> "Media / TV"
        ProfileIconType.PRESENTATION -> "Presentation"
        ProfileIconType.CUSTOM -> "Custom"
    }
}

fun ButtonActionType.localizedLabel(lang: AppLanguage): String = when (lang) {
    AppLanguage.PT_BR -> label
    AppLanguage.EN_US -> when (this) {
        ButtonActionType.KEY_COMBO -> "Keyboard Shortcut"
        ButtonActionType.CONSUMER_MEDIA -> "Media / TV"
        ButtonActionType.MOUSE_CLICK -> "Mouse Click"
    }
}

fun SwipeGesturePattern.localizedLabel(lang: AppLanguage): String = when (lang) {
    AppLanguage.PT_BR -> label
    AppLanguage.EN_US -> when (this) {
        SwipeGesturePattern.THREE_FINGER_LEFT -> "3-finger swipe ←"
        SwipeGesturePattern.THREE_FINGER_RIGHT -> "3-finger swipe →"
        SwipeGesturePattern.THREE_FINGER_UP -> "3-finger swipe ↑"
        SwipeGesturePattern.THREE_FINGER_DOWN -> "3-finger swipe ↓"
        SwipeGesturePattern.TWO_FINGER_SWIPE_LEFT -> "Quick 2-finger swipe ←"
        SwipeGesturePattern.TWO_FINGER_SWIPE_RIGHT -> "Quick 2-finger swipe →"
    }
}

fun SwipeGesturePattern.localizedShortHint(lang: AppLanguage): String = when (lang) {
    AppLanguage.PT_BR -> shortHint
    AppLanguage.EN_US -> when (this) {
        SwipeGesturePattern.THREE_FINGER_LEFT -> "3 fingers ←"
        SwipeGesturePattern.THREE_FINGER_RIGHT -> "3 fingers →"
        SwipeGesturePattern.THREE_FINGER_UP -> "3 fingers ↑"
        SwipeGesturePattern.THREE_FINGER_DOWN -> "3 fingers ↓"
        SwipeGesturePattern.TWO_FINGER_SWIPE_LEFT -> "2 fingers ←"
        SwipeGesturePattern.TWO_FINGER_SWIPE_RIGHT -> "2 fingers →"
    }
}

fun NavigationAction.localizedLabel(lang: AppLanguage): String = when (lang) {
    AppLanguage.PT_BR -> label
    AppLanguage.EN_US -> when (this) {
        NavigationAction.NONE -> "No action"
        NavigationAction.BROWSER_BACK -> "Back (Alt + ←)"
        NavigationAction.BROWSER_FORWARD -> "Forward (Alt + →)"
        NavigationAction.SWITCH_WINDOW_NEXT -> "Switch Window (Alt + Tab)"
        NavigationAction.SWITCH_WINDOW_PREV -> "Previous Window (Alt + Shift + Tab)"
        NavigationAction.TASK_VIEW -> "Task View (Win + Tab)"
        NavigationAction.SHOW_DESKTOP -> "Show Desktop (Win + D)"
        NavigationAction.PAGE_UP -> "Page Up"
        NavigationAction.PAGE_DOWN -> "Page Down"
        NavigationAction.CLOSE_TAB -> "Close Tab (Ctrl + W)"
        NavigationAction.TV_HOME -> "Home (TV)"
        NavigationAction.TV_BACK -> "Back (TV / Android)"
        NavigationAction.MEDIA_NEXT -> "Next Track"
        NavigationAction.MEDIA_PREV -> "Previous Track"
    }
}

fun NavigationAction.localizedBadge(lang: AppLanguage): String = when (lang) {
    AppLanguage.PT_BR -> badge
    AppLanguage.EN_US -> when (this) {
        NavigationAction.NONE -> "—"
        NavigationAction.BROWSER_BACK -> "Back"
        NavigationAction.BROWSER_FORWARD -> "Forward"
        NavigationAction.SWITCH_WINDOW_NEXT -> "Alt+Tab"
        NavigationAction.SWITCH_WINDOW_PREV -> "Alt+Shift+Tab"
        NavigationAction.TASK_VIEW -> "Win+Tab"
        NavigationAction.SHOW_DESKTOP -> "Win+D"
        NavigationAction.PAGE_UP -> "PgUp"
        NavigationAction.PAGE_DOWN -> "PgDn"
        NavigationAction.CLOSE_TAB -> "Ctrl+W"
        NavigationAction.TV_HOME -> "Home"
        NavigationAction.TV_BACK -> "TV Back"
        NavigationAction.MEDIA_NEXT -> "Next"
        NavigationAction.MEDIA_PREV -> "Prev"
    }
}

fun ActionTemplate.localizedLabel(lang: AppLanguage): String = when (lang) {
    AppLanguage.PT_BR -> label
    AppLanguage.EN_US -> when (id) {
        "copy" -> "Copy"
        "paste" -> "Paste"
        "undo" -> "Undo"
        "alt_tab" -> "Alt+Tab"
        "space" -> "Space"
        "enter" -> "Enter"
        "esc" -> "Esc"
        "f5" -> "F5"
        "reload_r" -> "R"
        "interact_e" -> "E"
        "crouch_ctrl" -> "Ctrl"
        "play_pause" -> "Play/Pause"
        "vol_up" -> "Vol +"
        "vol_down" -> "Vol -"
        "mute" -> "Mute"
        "middle_click" -> "Middle Click"
        else -> label
    }
}

fun ActionTemplate.localizedDescription(lang: AppLanguage): String = when (lang) {
    AppLanguage.PT_BR -> description
    AppLanguage.EN_US -> when (id) {
        "copy" -> "Ctrl+C"
        "paste" -> "Ctrl+V"
        "undo" -> "Ctrl+Z"
        "alt_tab" -> "Switch window"
        "space" -> "Space key / Jump"
        "enter" -> "Confirm"
        "esc" -> "Menu / Exit"
        "f5" -> "Start / Refresh"
        "reload_r" -> "Reload (Gaming)"
        "interact_e" -> "Interact (Gaming)"
        "crouch_ctrl" -> "Crouch / Modifier"
        "play_pause" -> "Media Play/Pause"
        "vol_up" -> "Volume Up"
        "vol_down" -> "Volume Down"
        "mute" -> "Mute Audio"
        "middle_click" -> "Middle Mouse Click"
        else -> description
    }
}

fun ControlProfile.localizedName(lang: AppLanguage): String = when (id) {
    "preset_productivity" -> if (name == "Geral" || name == "General") {
        if (lang == AppLanguage.EN_US) "General" else "Geral"
    } else name
    "preset_gaming" -> if (name == "Jogos" || name == "Gaming") {
        if (lang == AppLanguage.EN_US) "Gaming" else "Jogos"
    } else name
    "preset_tv" -> "TV"
    else -> name
}

fun CustomActionButton.localizedLabel(lang: AppLanguage): String {
    if (lang == AppLanguage.PT_BR) return label
    return when (id) {
        "btn_copy" -> if (label == "Copiar") "Copy" else label
        "btn_paste" -> if (label == "Colar") "Paste" else label
        "btn_undo" -> if (label == "Desfazer") "Undo" else label
        "btn_alttab" -> label
        "btn_space" -> if (label == "Pular") "Jump" else label
        "btn_reload" -> if (label == "Recarregar") "Reload" else label
        "btn_interact" -> if (label == "Usar (E)") "Use (E)" else label
        "btn_esc" -> label
        "btn_play" -> label
        "btn_voldown" -> label
        "btn_volup" -> label
        "btn_mute" -> if (label == "Mudo") "Mute" else label
        else -> label
    }
}

fun KeyboardLayout.localizedLabel(lang: AppLanguage): String = when (lang) {
    AppLanguage.PT_BR -> label
    AppLanguage.EN_US -> when (this) {
        KeyboardLayout.ABNT2 -> "Portuguese (ABNT2)"
        KeyboardLayout.US_INTL -> "English (International)"
    }
}

fun ShortcutPreset.localizedTitle(lang: AppLanguage): String = when (lang) {
    AppLanguage.PT_BR -> title
    AppLanguage.EN_US -> when (id) {
        "copy" -> "Copy"
        "paste" -> "Paste"
        "cut" -> "Cut"
        "undo" -> "Undo"
        "redo" -> "Redo"
        "select_all" -> "Select All"
        "alt_tab" -> "Switch"
        "desktop" -> "Desktop"
        "find" -> "Find"
        "close_tab" -> "Close Tab"
        "new_tab" -> "New Tab"
        "task_mgr" -> "Task Mgr"
        else -> title
    }
}

fun MermaidDiagram.localizedKindLabel(lang: AppLanguage): String = when (lang) {
    AppLanguage.PT_BR -> kindLabel
    AppLanguage.EN_US -> when (this) {
        is MermaidDiagram.Flowchart -> "Flowchart ($direction)"
        is MermaidDiagram.StateDiagram -> "State Diagram"
        is MermaidDiagram.SequenceDiagram -> "Sequence Diagram"
        is MermaidDiagram.Generic -> header.ifBlank { "Mermaid" }
    }
}

object LocalizedDomainText {
    fun newProfileName(lang: AppLanguage): String =
        if (lang == AppLanguage.EN_US) "New Profile" else "Novo Perfil"

    fun customProfileFallbackName(lang: AppLanguage): String =
        if (lang == AppLanguage.EN_US) "Custom Profile" else "Perfil Personalizado"

    fun profileCopySuffix(lang: AppLanguage): String =
        if (lang == AppLanguage.EN_US) "Copy" else "Cópia"

    fun defaultCustomGestureProfileName(lang: AppLanguage): String =
        if (lang == AppLanguage.EN_US) "Custom Gestures" else "Gestos Personalizados"

    fun gesturesSavedFeedback(lang: AppLanguage, profileName: String): String =
        if (lang == AppLanguage.EN_US) "Gestures saved ($profileName)" else "Gestos salvos ($profileName)"
}
