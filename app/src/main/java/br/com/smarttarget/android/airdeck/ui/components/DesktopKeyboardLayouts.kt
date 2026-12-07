package br.com.smarttarget.android.airdeck.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.KeyboardReturn
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.ui.graphics.vector.ImageVector
import br.com.smarttarget.android.airdeck.hid.HidConstants
import br.com.smarttarget.android.airdeck.ui.KeyboardModifier

internal sealed interface DesktopKeyKind {
    data class Standard(
        val keyCode: Int,
        val primary: String,
        val shifted: String? = null,
        val altGr: String? = null,
        val isLetter: Boolean = false,
        val icon: ImageVector? = null,
        val contentDescription: String = primary,
        val feedbackLabel: String = primary,
        val accentRole: KeyAccentRole = KeyAccentRole.ALPHA
    ) : DesktopKeyKind

    data class ModifierKey(
        val modifierType: KeyboardModifier,
        val label: String
    ) : DesktopKeyKind

    data object CapsLock : DesktopKeyKind
}

internal enum class KeyAccentRole {
    ALPHA,
    FUNCTION,
    MODIFIER_SURFACE,
    ENTER_PRIMARY
}

internal data class DesktopKeySpec(
    val weight: Float,
    val tag: String,
    val kind: DesktopKeyKind
)

private fun letterKey(
    keyCode: Int,
    letter: String,
    altGr: String? = null,
    tagOverride: String? = null
): DesktopKeySpec = DesktopKeySpec(
    weight = 1f,
    tag = tagOverride ?: "desktop_key_${letter.lowercase()}",
    kind = DesktopKeyKind.Standard(
        keyCode = keyCode,
        primary = letter,
        altGr = altGr,
        isLetter = true,
        feedbackLabel = letter.uppercase()
    )
)

private fun buildFunctionRow(): List<DesktopKeySpec> = listOf(
    DesktopKeySpec(
        weight = 1.1f,
        tag = "desktop_key_esc",
        kind = DesktopKeyKind.Standard(
            HidConstants.KEY_ESCAPE,
            primary = "Esc",
            feedbackLabel = "Esc",
            accentRole = KeyAccentRole.FUNCTION
        )
    ),
    DesktopKeySpec(1f, "desktop_key_f1", DesktopKeyKind.Standard(HidConstants.KEY_F1, "F1", accentRole = KeyAccentRole.FUNCTION)),
    DesktopKeySpec(1f, "desktop_key_f2", DesktopKeyKind.Standard(HidConstants.KEY_F2, "F2", accentRole = KeyAccentRole.FUNCTION)),
    DesktopKeySpec(1f, "desktop_key_f3", DesktopKeyKind.Standard(HidConstants.KEY_F3, "F3", accentRole = KeyAccentRole.FUNCTION)),
    DesktopKeySpec(1f, "desktop_key_f4", DesktopKeyKind.Standard(HidConstants.KEY_F4, "F4", accentRole = KeyAccentRole.FUNCTION)),
    DesktopKeySpec(1f, "desktop_key_f5", DesktopKeyKind.Standard(HidConstants.KEY_F5, "F5", accentRole = KeyAccentRole.FUNCTION)),
    DesktopKeySpec(1f, "desktop_key_f6", DesktopKeyKind.Standard(HidConstants.KEY_F6, "F6", accentRole = KeyAccentRole.FUNCTION)),
    DesktopKeySpec(1f, "desktop_key_f7", DesktopKeyKind.Standard(HidConstants.KEY_F7, "F7", accentRole = KeyAccentRole.FUNCTION)),
    DesktopKeySpec(1f, "desktop_key_f8", DesktopKeyKind.Standard(HidConstants.KEY_F8, "F8", accentRole = KeyAccentRole.FUNCTION)),
    DesktopKeySpec(1f, "desktop_key_f9", DesktopKeyKind.Standard(HidConstants.KEY_F9, "F9", accentRole = KeyAccentRole.FUNCTION)),
    DesktopKeySpec(1f, "desktop_key_f10", DesktopKeyKind.Standard(HidConstants.KEY_F10, "F10", accentRole = KeyAccentRole.FUNCTION)),
    DesktopKeySpec(1f, "desktop_key_f11", DesktopKeyKind.Standard(HidConstants.KEY_F11, "F11", accentRole = KeyAccentRole.FUNCTION)),
    DesktopKeySpec(1f, "desktop_key_f12", DesktopKeyKind.Standard(HidConstants.KEY_F12, "F12", accentRole = KeyAccentRole.FUNCTION)),
    DesktopKeySpec(1f, "desktop_key_prtsc", DesktopKeyKind.Standard(HidConstants.KEY_PRINT_SCREEN, "Prt", feedbackLabel = "PrtSc", accentRole = KeyAccentRole.FUNCTION)),
    DesktopKeySpec(1.2f, "desktop_key_del", DesktopKeyKind.Standard(HidConstants.KEY_DELETE, "Del", accentRole = KeyAccentRole.FUNCTION))
)

private fun buildBottomRow(
    spaceLabel: String,
    spaceFeedback: String,
    leftArrowCd: String,
    downArrowCd: String,
    rightArrowCd: String
): List<DesktopKeySpec> = listOf(
    DesktopKeySpec(1.25f, "desktop_key_ctrl_left", DesktopKeyKind.ModifierKey(KeyboardModifier.CTRL, "Ctrl")),
    DesktopKeySpec(1.1f, "desktop_key_win", DesktopKeyKind.ModifierKey(KeyboardModifier.GUI, "Win")),
    DesktopKeySpec(1.1f, "desktop_key_alt_left", DesktopKeyKind.ModifierKey(KeyboardModifier.ALT, "Alt")),
    DesktopKeySpec(
        weight = 6.15f,
        tag = "desktop_key_space",
        kind = DesktopKeyKind.Standard(HidConstants.KEY_SPACE, spaceLabel, feedbackLabel = spaceFeedback)
    ),
    DesktopKeySpec(1.25f, "desktop_key_alt_gr", DesktopKeyKind.ModifierKey(KeyboardModifier.RIGHT_ALT, "AltGr")),
    DesktopKeySpec(1.15f, "desktop_key_ctrl_right", DesktopKeyKind.ModifierKey(KeyboardModifier.CTRL, "Ctrl")),
    DesktopKeySpec(
        weight = 1f,
        tag = "desktop_key_left",
        kind = DesktopKeyKind.Standard(
            keyCode = HidConstants.KEY_LEFT,
            primary = "←",
            icon = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
            contentDescription = leftArrowCd,
            feedbackLabel = "←",
            accentRole = KeyAccentRole.MODIFIER_SURFACE
        )
    ),
    DesktopKeySpec(
        weight = 1f,
        tag = "desktop_key_down",
        kind = DesktopKeyKind.Standard(
            keyCode = HidConstants.KEY_DOWN,
            primary = "↓",
            icon = Icons.Rounded.KeyboardArrowDown,
            contentDescription = downArrowCd,
            feedbackLabel = "↓",
            accentRole = KeyAccentRole.MODIFIER_SURFACE
        )
    ),
    DesktopKeySpec(
        weight = 1f,
        tag = "desktop_key_right",
        kind = DesktopKeyKind.Standard(
            keyCode = HidConstants.KEY_RIGHT,
            primary = "→",
            icon = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = rightArrowCd,
            feedbackLabel = "→",
            accentRole = KeyAccentRole.MODIFIER_SURFACE
        )
    )
)

internal fun buildUsIntlDesktopRows(
    spaceLabel: String,
    spaceFeedback: String,
    upArrowCd: String,
    leftArrowCd: String,
    downArrowCd: String,
    rightArrowCd: String
): List<List<DesktopKeySpec>> = listOf(
    buildFunctionRow(),
    // Row 2: Number Row (US International)
    listOf(
        DesktopKeySpec(1f, "desktop_key_grave", DesktopKeyKind.Standard(HidConstants.KEY_GRAVE, "`", shifted = "~", feedbackLabel = "`")),
        DesktopKeySpec(1f, "desktop_key_1", DesktopKeyKind.Standard(HidConstants.KEY_1, "1", shifted = "!", altGr = "¡")),
        DesktopKeySpec(1f, "desktop_key_2", DesktopKeyKind.Standard(HidConstants.KEY_2, "2", shifted = "@", altGr = "²")),
        DesktopKeySpec(1f, "desktop_key_3", DesktopKeyKind.Standard(HidConstants.KEY_3, "3", shifted = "#", altGr = "³")),
        DesktopKeySpec(1f, "desktop_key_4", DesktopKeyKind.Standard(HidConstants.KEY_4, "4", shifted = "$", altGr = "¤")),
        DesktopKeySpec(1f, "desktop_key_5", DesktopKeyKind.Standard(HidConstants.KEY_5, "5", shifted = "%", altGr = "€")),
        DesktopKeySpec(1f, "desktop_key_6", DesktopKeyKind.Standard(HidConstants.KEY_6, "6", shifted = "^")),
        DesktopKeySpec(1f, "desktop_key_7", DesktopKeyKind.Standard(HidConstants.KEY_7, "7", shifted = "&")),
        DesktopKeySpec(1f, "desktop_key_8", DesktopKeyKind.Standard(HidConstants.KEY_8, "8", shifted = "*")),
        DesktopKeySpec(1f, "desktop_key_9", DesktopKeyKind.Standard(HidConstants.KEY_9, "9", shifted = "(")),
        DesktopKeySpec(1f, "desktop_key_0", DesktopKeyKind.Standard(HidConstants.KEY_0, "0", shifted = ")")),
        DesktopKeySpec(1f, "desktop_key_minus", DesktopKeyKind.Standard(HidConstants.KEY_MINUS, "-", shifted = "_")),
        DesktopKeySpec(1f, "desktop_key_equal", DesktopKeyKind.Standard(HidConstants.KEY_EQUAL, "=", shifted = "+")),
        DesktopKeySpec(
            weight = 2.0f,
            tag = "desktop_key_backspace",
            kind = DesktopKeyKind.Standard(
                keyCode = HidConstants.KEY_BACKSPACE,
                primary = "Bksp",
                icon = Icons.AutoMirrored.Rounded.Backspace,
                contentDescription = "Backspace",
                feedbackLabel = "Backspace",
                accentRole = KeyAccentRole.MODIFIER_SURFACE
            )
        )
    ),
    // Row 3: QWERTY Top Row (US International)
    listOf(
        DesktopKeySpec(
            weight = 1.5f,
            tag = "desktop_key_tab",
            kind = DesktopKeyKind.Standard(HidConstants.KEY_TAB, "Tab", accentRole = KeyAccentRole.MODIFIER_SURFACE)
        ),
        letterKey(HidConstants.KEY_Q, "Q"),
        letterKey(HidConstants.KEY_W, "W"),
        letterKey(HidConstants.KEY_E, "E", altGr = "é"),
        letterKey(HidConstants.KEY_R, "R"),
        letterKey(HidConstants.KEY_T, "T"),
        letterKey(HidConstants.KEY_Y, "Y"),
        letterKey(HidConstants.KEY_U, "U", altGr = "ú"),
        letterKey(HidConstants.KEY_I, "I", altGr = "í"),
        letterKey(HidConstants.KEY_O, "O", altGr = "ó"),
        letterKey(HidConstants.KEY_P, "P"),
        DesktopKeySpec(1f, "desktop_key_lbracket", DesktopKeyKind.Standard(HidConstants.KEY_LEFT_BRACKET, "[", shifted = "{")),
        DesktopKeySpec(1f, "desktop_key_rbracket", DesktopKeyKind.Standard(HidConstants.KEY_RIGHT_BRACKET, "]", shifted = "}")),
        DesktopKeySpec(1.5f, "desktop_key_backslash", DesktopKeyKind.Standard(HidConstants.KEY_BACKSLASH, "\\", shifted = "|"))
    ),
    // Row 4: ASDF Home Row (US International)
    listOf(
        DesktopKeySpec(1.75f, "desktop_key_caps", DesktopKeyKind.CapsLock),
        letterKey(HidConstants.KEY_A, "A", altGr = "á"),
        letterKey(HidConstants.KEY_S, "S"),
        letterKey(HidConstants.KEY_D, "D"),
        letterKey(HidConstants.KEY_F, "F"),
        letterKey(HidConstants.KEY_G, "G"),
        letterKey(HidConstants.KEY_H, "H"),
        letterKey(HidConstants.KEY_J, "J"),
        letterKey(HidConstants.KEY_K, "K"),
        letterKey(HidConstants.KEY_L, "L"),
        DesktopKeySpec(1f, "desktop_key_semicolon", DesktopKeyKind.Standard(HidConstants.KEY_SEMICOLON, ";", shifted = ":")),
        DesktopKeySpec(1f, "desktop_key_apostrophe", DesktopKeyKind.Standard(HidConstants.KEY_APOSTROPHE, "'", shifted = "\"", altGr = "´")),
        DesktopKeySpec(
            weight = 2.25f,
            tag = "desktop_key_enter",
            kind = DesktopKeyKind.Standard(
                keyCode = HidConstants.KEY_ENTER,
                primary = "Enter",
                icon = Icons.AutoMirrored.Rounded.KeyboardReturn,
                contentDescription = "Enter",
                feedbackLabel = "Enter",
                accentRole = KeyAccentRole.ENTER_PRIMARY
            )
        )
    ),
    // Row 5: ZXCV Row + Up Arrow (US International)
    listOf(
        DesktopKeySpec(2.25f, "desktop_key_shift_left", DesktopKeyKind.ModifierKey(KeyboardModifier.SHIFT, "⇧ Shift")),
        letterKey(HidConstants.KEY_Z, "Z"),
        letterKey(HidConstants.KEY_X, "X"),
        letterKey(HidConstants.KEY_C, "C"),
        letterKey(HidConstants.KEY_V, "V"),
        letterKey(HidConstants.KEY_B, "B"),
        letterKey(HidConstants.KEY_N, "N", altGr = "ñ"),
        letterKey(HidConstants.KEY_M, "M"),
        DesktopKeySpec(1f, "desktop_key_comma", DesktopKeyKind.Standard(HidConstants.KEY_COMMA, ",", shifted = "<", altGr = "ç")),
        DesktopKeySpec(1f, "desktop_key_period", DesktopKeyKind.Standard(HidConstants.KEY_PERIOD, ".", shifted = ">")),
        DesktopKeySpec(1f, "desktop_key_slash", DesktopKeyKind.Standard(HidConstants.KEY_SLASH, "/", shifted = "?", altGr = "¿")),
        DesktopKeySpec(
            weight = 1f,
            tag = "desktop_key_up",
            kind = DesktopKeyKind.Standard(
                keyCode = HidConstants.KEY_UP,
                primary = "↑",
                icon = Icons.Rounded.KeyboardArrowUp,
                contentDescription = upArrowCd,
                feedbackLabel = "↑",
                accentRole = KeyAccentRole.MODIFIER_SURFACE
            )
        ),
        DesktopKeySpec(1.75f, "desktop_key_shift_right", DesktopKeyKind.ModifierKey(KeyboardModifier.SHIFT, "Shift ⇧"))
    ),
    buildBottomRow(spaceLabel, spaceFeedback, leftArrowCd, downArrowCd, rightArrowCd)
)

internal data class Abnt2DesktopMatrix(
    val functionRow: List<DesktopKeySpec>,
    val numberRow: List<DesktopKeySpec>,
    val qwertyRowKeysBeforeEnter: List<DesktopKeySpec>,
    val homeRowKeysBeforeEnter: List<DesktopKeySpec>,
    val zxcvRow: List<DesktopKeySpec>,
    val bottomRow: List<DesktopKeySpec>
)

internal fun buildAbnt2DesktopMatrix(
    spaceLabel: String,
    spaceFeedback: String,
    upArrowCd: String,
    leftArrowCd: String,
    downArrowCd: String,
    rightArrowCd: String
): Abnt2DesktopMatrix = Abnt2DesktopMatrix(
    functionRow = buildFunctionRow(),
    // Row 2: ABNT2 Number Row (' ", 1!¹, 2@², 3#³, 4$£, 5%¢, 6¨¬, 7&, 8*, 9(, 0), -_, =+§, Backspace)
    numberRow = listOf(
        DesktopKeySpec(1f, "desktop_key_quote", DesktopKeyKind.Standard(HidConstants.KEY_GRAVE, "'", shifted = "\"", feedbackLabel = "'")),
        DesktopKeySpec(1f, "desktop_key_1", DesktopKeyKind.Standard(HidConstants.KEY_1, "1", shifted = "!", altGr = "¹")),
        DesktopKeySpec(1f, "desktop_key_2", DesktopKeyKind.Standard(HidConstants.KEY_2, "2", shifted = "@", altGr = "²")),
        DesktopKeySpec(1f, "desktop_key_3", DesktopKeyKind.Standard(HidConstants.KEY_3, "3", shifted = "#", altGr = "³")),
        DesktopKeySpec(1f, "desktop_key_4", DesktopKeyKind.Standard(HidConstants.KEY_4, "4", shifted = "$", altGr = "£")),
        DesktopKeySpec(1f, "desktop_key_5", DesktopKeyKind.Standard(HidConstants.KEY_5, "5", shifted = "%", altGr = "¢")),
        DesktopKeySpec(1f, "desktop_key_6", DesktopKeyKind.Standard(HidConstants.KEY_6, "6", shifted = "¨", altGr = "¬")),
        DesktopKeySpec(1f, "desktop_key_7", DesktopKeyKind.Standard(HidConstants.KEY_7, "7", shifted = "&")),
        DesktopKeySpec(1f, "desktop_key_8", DesktopKeyKind.Standard(HidConstants.KEY_8, "8", shifted = "*")),
        DesktopKeySpec(1f, "desktop_key_9", DesktopKeyKind.Standard(HidConstants.KEY_9, "9", shifted = "(")),
        DesktopKeySpec(1f, "desktop_key_0", DesktopKeyKind.Standard(HidConstants.KEY_0, "0", shifted = ")")),
        DesktopKeySpec(1f, "desktop_key_minus", DesktopKeyKind.Standard(HidConstants.KEY_MINUS, "-", shifted = "_")),
        DesktopKeySpec(1f, "desktop_key_equal", DesktopKeyKind.Standard(HidConstants.KEY_EQUAL, "=", shifted = "+", altGr = "§")),
        DesktopKeySpec(
            weight = 2.0f,
            tag = "desktop_key_backspace",
            kind = DesktopKeyKind.Standard(
                keyCode = HidConstants.KEY_BACKSPACE,
                primary = "Bksp",
                icon = Icons.AutoMirrored.Rounded.Backspace,
                contentDescription = "Backspace",
                feedbackLabel = "Backspace",
                accentRole = KeyAccentRole.MODIFIER_SURFACE
            )
        )
    ),
    // Row 3: ABNT2 QWERTY Row (sum of weights = 13.5f; remaining 1.5f is top half of L-shaped Enter)
    qwertyRowKeysBeforeEnter = listOf(
        DesktopKeySpec(
            weight = 1.5f,
            tag = "desktop_key_tab",
            kind = DesktopKeyKind.Standard(HidConstants.KEY_TAB, "Tab", accentRole = KeyAccentRole.MODIFIER_SURFACE)
        ),
        letterKey(HidConstants.KEY_Q, "Q", altGr = "/"),
        letterKey(HidConstants.KEY_W, "W", altGr = "?"),
        letterKey(HidConstants.KEY_E, "E", altGr = "°"),
        letterKey(HidConstants.KEY_R, "R"),
        letterKey(HidConstants.KEY_T, "T"),
        letterKey(HidConstants.KEY_Y, "Y"),
        letterKey(HidConstants.KEY_U, "U"),
        letterKey(HidConstants.KEY_I, "I"),
        letterKey(HidConstants.KEY_O, "O"),
        letterKey(HidConstants.KEY_P, "P"),
        DesktopKeySpec(1f, "desktop_key_acute", DesktopKeyKind.Standard(HidConstants.KEY_LEFT_BRACKET, "´", shifted = "`", feedbackLabel = "´")),
        DesktopKeySpec(1f, "desktop_key_lbracket", DesktopKeyKind.Standard(HidConstants.KEY_RIGHT_BRACKET, "[", shifted = "{", altGr = "ª"))
    ),
    // Row 4: ABNT2 ASDF Row (sum of weights = 13.75f; remaining 1.25f is bottom stem of L-shaped Enter)
    homeRowKeysBeforeEnter = listOf(
        DesktopKeySpec(1.75f, "desktop_key_caps", DesktopKeyKind.CapsLock),
        letterKey(HidConstants.KEY_A, "A"),
        letterKey(HidConstants.KEY_S, "S"),
        letterKey(HidConstants.KEY_D, "D"),
        letterKey(HidConstants.KEY_F, "F"),
        letterKey(HidConstants.KEY_G, "G"),
        letterKey(HidConstants.KEY_H, "H"),
        letterKey(HidConstants.KEY_J, "J"),
        letterKey(HidConstants.KEY_K, "K"),
        letterKey(HidConstants.KEY_L, "L"),
        letterKey(HidConstants.KEY_SEMICOLON, "Ç", tagOverride = "desktop_key_cedilla"),
        DesktopKeySpec(1f, "desktop_key_tilde", DesktopKeyKind.Standard(HidConstants.KEY_APOSTROPHE, "~", shifted = "^", feedbackLabel = "~")),
        DesktopKeySpec(1f, "desktop_key_rbracket", DesktopKeyKind.Standard(HidConstants.KEY_BACKSLASH, "]", shifted = "}", altGr = "º"))
    ),
    // Row 5: ABNT2 ZXCV Row (includes \| after Left Shift and /?° before Up/Right Shift)
    zxcvRow = listOf(
        DesktopKeySpec(1.35f, "desktop_key_shift_left", DesktopKeyKind.ModifierKey(KeyboardModifier.SHIFT, "⇧")),
        DesktopKeySpec(1f, "desktop_key_non_us_backslash", DesktopKeyKind.Standard(HidConstants.KEY_NON_US_BACKSLASH, "\\", shifted = "|", feedbackLabel = "\\")),
        letterKey(HidConstants.KEY_Z, "Z"),
        letterKey(HidConstants.KEY_X, "X"),
        letterKey(HidConstants.KEY_C, "C"),
        letterKey(HidConstants.KEY_V, "V"),
        letterKey(HidConstants.KEY_B, "B"),
        letterKey(HidConstants.KEY_N, "N"),
        letterKey(HidConstants.KEY_M, "M"),
        DesktopKeySpec(1f, "desktop_key_comma", DesktopKeyKind.Standard(HidConstants.KEY_COMMA, ",", shifted = "<")),
        DesktopKeySpec(1f, "desktop_key_period", DesktopKeyKind.Standard(HidConstants.KEY_PERIOD, ".", shifted = ">")),
        DesktopKeySpec(1f, "desktop_key_semicolon", DesktopKeyKind.Standard(HidConstants.KEY_SLASH, ";", shifted = ":")),
        DesktopKeySpec(1f, "desktop_key_intl_slash", DesktopKeyKind.Standard(HidConstants.KEY_INTL_1, "/", shifted = "?", altGr = "°", feedbackLabel = "/")),
        DesktopKeySpec(
            weight = 1f,
            tag = "desktop_key_up",
            kind = DesktopKeyKind.Standard(
                keyCode = HidConstants.KEY_UP,
                primary = "↑",
                icon = Icons.Rounded.KeyboardArrowUp,
                contentDescription = upArrowCd,
                feedbackLabel = "↑",
                accentRole = KeyAccentRole.MODIFIER_SURFACE
            )
        ),
        DesktopKeySpec(1.35f, "desktop_key_shift_right", DesktopKeyKind.ModifierKey(KeyboardModifier.SHIFT, "⇧"))
    ),
    bottomRow = buildBottomRow(spaceLabel, spaceFeedback, leftArrowCd, downArrowCd, rightArrowCd)
)
