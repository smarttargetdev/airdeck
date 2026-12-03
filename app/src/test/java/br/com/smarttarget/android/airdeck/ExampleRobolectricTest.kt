package br.com.smarttarget.android.airdeck

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorManager
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performTouchInput
import androidx.test.core.app.ApplicationProvider
import br.com.smarttarget.android.airdeck.ui.theme.AirDeckTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowSensor

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h891dp")
class ExampleRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `read app name and application id from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Air Deck", appName)
        assertEquals("br.com.smarttarget.android.airdeck", context.packageName)
        assertEquals("br.com.smarttarget.android.airdeck", BuildConfig.APPLICATION_ID)
    }

    private fun registerGyroscopeSensor() {
        val sensorManager = ApplicationProvider.getApplicationContext<Context>()
            .getSystemService(Context.SENSOR_SERVICE) as SensorManager
        Shadows.shadowOf(sensorManager).addSensor(ShadowSensor.newInstance(Sensor.TYPE_GYROSCOPE))
    }

    @Test
    fun `app switches profiles creates custom profile and toggles power saver mode`() {
        registerGyroscopeSensor()
        composeTestRule.setContent {
            AirDeckTheme {
                AirDeckApp()
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Air Deck").assertIsDisplayed()
        composeTestRule.onNodeWithText("Geral").assertIsDisplayed()
        composeTestRule.onNodeWithText("Jogos").assertIsDisplayed()
        composeTestRule.onNodeWithText("TV").assertIsDisplayed()
        composeTestRule.onNodeWithTag("mode_trackpad").assertIsDisplayed()
        composeTestRule.onNodeWithTag("mode_media").assertIsDisplayed()
        composeTestRule.onNodeWithTag("mode_air").assertIsDisplayed()
        composeTestRule.onNodeWithTag("mode_pc_desktop").assertIsDisplayed()
        composeTestRule.onNodeWithTag("toggle_keyboard_button").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Mouse").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Mídia").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Air").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("PC").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Teclado").assertIsDisplayed()
        composeTestRule.onNodeWithText("Mouse").assertDoesNotExist()
        composeTestRule.onNodeWithText("Mídia").assertDoesNotExist()
        composeTestRule.onNodeWithText("Air").assertDoesNotExist()
        composeTestRule.onNodeWithText("PC").assertDoesNotExist()
        composeTestRule.onNodeWithText("Teclado").assertDoesNotExist()
        composeTestRule.onNodeWithTag("mode_trackpad").performTouchInput { longClick() }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Mouse").assertIsDisplayed()
        composeTestRule.onNodeWithTag("trackpad_surface").assertIsDisplayed()
        composeTestRule.onNodeWithTag("mouse_silhouette_bar").assertIsDisplayed()
        composeTestRule.onNodeWithTag("mouse_left_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("mouse_middle_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("mouse_right_button").assertIsDisplayed()
        composeTestRule.onNodeWithText("ESQ").assertDoesNotExist()
        composeTestRule.onNodeWithText("MEIO").assertDoesNotExist()
        composeTestRule.onNodeWithText("DIR").assertDoesNotExist()
        composeTestRule.onNodeWithTag("mouse_middle_button").performTouchInput { longClick() }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Botão do Meio (Scroll)").assertIsDisplayed()

        // Switch to TV profile -> switches to Media & TV D-Pad automatically
        composeTestRule.onNodeWithTag("profile_chip_preset_tv").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("dpad_ok").assertIsDisplayed()

        // Switch back to Geral -> Trackpad
        composeTestRule.onNodeWithTag("profile_chip_preset_productivity").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("trackpad_surface").assertIsDisplayed()

        // Verify ECO button displays icon only with ECO tooltip and toggles Power Saver Mode
        composeTestRule.onNodeWithTag("power_saver_chip").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("ECO").assertIsDisplayed()
        composeTestRule.onNodeWithText("ECO").assertDoesNotExist()
        composeTestRule.onNodeWithTag("power_saver_chip").performTouchInput { longClick() }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("ECO").assertIsDisplayed()
        composeTestRule.mainClock.advanceTimeBy(2000L)
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("power_saver_chip").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Modo ECO ativo • Animações e brilhos desativados").assertIsDisplayed()

        // Open New Profile Editor and verify Salvar / Cancelar labels then save a named profile
        composeTestRule.onNodeWithTag("create_profile_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("profile_name_input").performTextReplacement("Edição Vídeo")
        composeTestRule.onNodeWithTag("cancel_profile_button").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("save_profile_button").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Salvar").assertIsDisplayed()
        composeTestRule.onNodeWithText("Salvar Perfil").assertDoesNotExist()
        composeTestRule.onNodeWithTag("save_profile_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Edição Vídeo").assertIsDisplayed()

        // Toggle hybrid keyboard panel and verify renamed tabs "Teclado" and "Controle"
        composeTestRule.onNodeWithTag("toggle_keyboard_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("ime_bridge_input").assertIsDisplayed()
        composeTestRule.onNodeWithTag("kb_tab_hybrid_ime").assertIsDisplayed()
        composeTestRule.onNodeWithTag("kb_tab_function_and_numpad").assertIsDisplayed()
        composeTestRule.onNodeWithText("Teclado").assertIsDisplayed()
        composeTestRule.onNodeWithText("Controle").assertIsDisplayed()
        composeTestRule.onNodeWithText("Teclado IME").assertDoesNotExist()
        composeTestRule.onNodeWithText("F1–F12 & Num").assertDoesNotExist()

        // Verify live reconnecting status banner and cancel button
        val host = br.com.smarttarget.android.airdeck.hid.BondedHostDevice(
            name = "Notebook Sala",
            address = "11:22:33:44:55:66",
            type = br.com.smarttarget.android.airdeck.hid.HostDeviceType.COMPUTER
        )
        br.com.smarttarget.android.airdeck.domain.BluetoothReconnectionBridge.updateState(
            br.com.smarttarget.android.airdeck.domain.ReconnectionState.Reconnecting(host, 2, 5)
        )
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("reconnecting_banner").assertIsDisplayed()
        composeTestRule.onNodeWithTag("cancel_reconnect_button").performClick()
        composeTestRule.waitForIdle()
        assertEquals(
            br.com.smarttarget.android.airdeck.domain.ReconnectionState.Idle,
            br.com.smarttarget.android.airdeck.domain.BluetoothReconnectionBridge.state.value
        )
        // Verify SettingsSheet language combo with BR/US flag SVGs, live en-US switch, and keyboard layout labels
        composeTestRule.onNodeWithTag("settings_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("settings_language_card").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("selected_language_flag", useUnmergedTree = true).assertIsDisplayed()
        composeTestRule.onNodeWithTag("language_combo_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("flag_pt_br", useUnmergedTree = true).assertIsDisplayed()
        composeTestRule.onNodeWithTag("flag_en_us", useUnmergedTree = true).assertIsDisplayed()
        composeTestRule.onNodeWithTag("language_option_en_us").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Language").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Keyboard Layout").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Portuguese").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("International").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("language_combo_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("language_option_pt_br").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Layout do Teclado").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Português").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Internacional").performScrollTo().assertIsDisplayed()

        // Open Custom Gesture Profile Editor, verify Salvar / Cancelar, map swipe gesture to navigation action, and save
        composeTestRule.onNodeWithTag("open_gesture_editor_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Perfis de Gestos").assertIsDisplayed()
        composeTestRule.onNodeWithTag("cancel_gestures_button").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("save_gestures_button").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Salvar").assertIsDisplayed()
        composeTestRule.onNodeWithText("Salvar Gestos").assertDoesNotExist()
        composeTestRule.onNodeWithTag("gesture_pattern_three_finger_left").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("gesture_action_three_finger_left_close_tab").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("save_gestures_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Perfis de Gestos").assertDoesNotExist()

        // Verify Ajuda icon button beside Ajustes opens PT/EN README with Mermaid diagram support
        composeTestRule.onNodeWithTag("help_button").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Ajuda").assertIsDisplayed()
        composeTestRule.onNodeWithTag("help_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("help_readme_sheet").assertIsDisplayed()
        composeTestRule.onNodeWithText("Air Deck – Virtual Hardware").assertIsDisplayed()
        composeTestRule.onNodeWithText("README-PT.md • Markdown + Mermaid").assertIsDisplayed()
        composeTestRule.onNodeWithText("Decisões Confirmadas e Padrões Adotados").assertIsDisplayed()
        composeTestRule.onNodeWithTag("help_lang_en").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("README.md • Markdown + Mermaid").assertIsDisplayed()
        composeTestRule.onNodeWithText("Confirmed Decisions & Adopted Standards").assertIsDisplayed()
        composeTestRule.onNodeWithTag("help_section_chip_2").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("close_help_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("help_readme_sheet").assertDoesNotExist()

        // Verify Help README displays About section and brand card, and Ajuda can navigate to About
        composeTestRule.onNodeWithTag("header_logo_about_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("header_logo_about_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("about_sheet").assertIsDisplayed()
        composeTestRule.onNodeWithTag("about_logo_image").assertIsDisplayed()
        composeTestRule.onNodeWithTag("about_title_portrait").assertIsDisplayed()
        composeTestRule.onNodeWithTag("about_title_landscape").assertDoesNotExist()
        composeTestRule.onNodeWithText("Desenvolvido por Smart Target").assertIsDisplayed()
        composeTestRule.onNodeWithText("Pacote: br.com.smarttarget.android.airdeck").assertIsDisplayed()
        composeTestRule.onNodeWithTag("about_done_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("about_sheet").assertDoesNotExist()

        // Tap PC icon button in Mouse/Mídia/Air row to display fullscreen landscape desktop keyboard layout, then toggle back
        composeTestRule.onNodeWithTag("mode_pc_desktop").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("landscape_desktop_layout").assertIsDisplayed()
        composeTestRule.onNodeWithTag("desktop_keyboard_panel").assertIsDisplayed()
        composeTestRule.onNodeWithTag("trackpad_surface").assertIsDisplayed()
        composeTestRule.onNodeWithTag("mode_pc_desktop").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("landscape_desktop_layout").assertDoesNotExist()
        composeTestRule.onNodeWithTag("mode_trackpad").assertIsDisplayed()
    }

    @Test
    @Config(sdk = [36], qualifiers = "w891dp-h411dp")
    fun `landscape fullscreen renders US International desktop keyboard on left and touchpad on right`() {
        composeTestRule.setContent {
            AirDeckTheme {
                AirDeckApp()
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("landscape_desktop_layout").assertIsDisplayed()
        composeTestRule.onNodeWithTag("power_saver_chip").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("ECO").assertIsDisplayed()
        composeTestRule.onNodeWithText("ECO").assertDoesNotExist()
        composeTestRule.onNodeWithTag("landscape_qwerty_keyboard").assertIsDisplayed()
        composeTestRule.onNodeWithTag("desktop_keyboard_panel").assertIsDisplayed()
        composeTestRule.onNodeWithTag("landscape_touchpad_pane").assertIsDisplayed()
        composeTestRule.onNodeWithTag("trackpad_surface").assertIsDisplayed()
        composeTestRule.onNodeWithTag("mouse_silhouette_bar").assertIsDisplayed()

        // Verify keyboard is positioned on the left and touchpad on the right
        val keyboardBounds = composeTestRule.onNodeWithTag("landscape_qwerty_keyboard").fetchSemanticsNode().boundsInRoot
        val touchpadBounds = composeTestRule.onNodeWithTag("landscape_touchpad_pane").fetchSemanticsNode().boundsInRoot
        org.junit.Assert.assertTrue(
            "Expected keyboard on left (${keyboardBounds.left}) before touchpad (${touchpadBounds.left})",
            keyboardBounds.right <= touchpadBounds.left + 1f
        )

        // Verify "US International" labels are hidden in fullscreen and Android navigation controls are shown
        composeTestRule.onNodeWithText("US INTERNATIONAL").assertDoesNotExist()
        composeTestRule.onNodeWithText("US International").assertDoesNotExist()
        composeTestRule.onNodeWithText("ESPAÇO").assertIsDisplayed()
        composeTestRule.onNodeWithTag("android_nav_back").assertIsDisplayed()
        composeTestRule.onNodeWithTag("android_nav_home").assertIsDisplayed()
        composeTestRule.onNodeWithTag("android_nav_recents").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Voltar no Android").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Tela inicial do Android").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Alternar aplicativo no Android").assertIsDisplayed()
        composeTestRule.onNodeWithTag("android_nav_back").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("android_nav_home").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("android_nav_recents").performClick()
        composeTestRule.waitForIdle()

        // Interact with fullscreen desktop keys (Caps, AltGr, Q, Space)
        composeTestRule.onNodeWithTag("desktop_key_esc").assertIsDisplayed()
        composeTestRule.onNodeWithTag("desktop_key_caps").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("desktop_key_alt_gr").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("desktop_key_q").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("desktop_key_space").performClick()
        composeTestRule.waitForIdle()

        // Open About sheet in landscape and verify title1.svg is used instead of title2.svg
        composeTestRule.onNodeWithTag("header_logo_about_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("about_sheet").assertIsDisplayed()
        composeTestRule.onNodeWithTag("about_logo_image").assertIsDisplayed()
        composeTestRule.onNodeWithTag("about_title_landscape").assertIsDisplayed()
        composeTestRule.onNodeWithTag("about_title_portrait").assertDoesNotExist()
        composeTestRule.onNodeWithTag("close_about_button").performClick()
        composeTestRule.waitForIdle()
    }

    @Test
    fun `splash screen displays large target above title2 and transitions to controller`() {
        composeTestRule.setContent {
            AirDeckTheme {
                AirDeckApp(showSplashOnLaunch = true)
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("splash_screen").assertIsDisplayed()
        composeTestRule.onNodeWithTag("splash_target_logo", useUnmergedTree = true).assertIsDisplayed()
        composeTestRule.onNodeWithTag("splash_title_image", useUnmergedTree = true).assertIsDisplayed()

        val targetBounds = composeTestRule.onNodeWithTag("splash_target_logo", useUnmergedTree = true)
            .fetchSemanticsNode()
            .boundsInRoot
        val titleBounds = composeTestRule.onNodeWithTag("splash_title_image", useUnmergedTree = true)
            .fetchSemanticsNode()
            .boundsInRoot
        org.junit.Assert.assertTrue(
            "Expected large target logo (${targetBounds.width}) >= 150px",
            targetBounds.width >= 150f
        )
        org.junit.Assert.assertTrue(
            "Expected target logo bottom (${targetBounds.bottom}) above title2 top (${titleBounds.top})",
            targetBounds.bottom <= titleBounds.top + 1f
        )

        composeTestRule.mainClock.advanceTimeBy(1800L)
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("splash_screen").assertDoesNotExist()
        composeTestRule.onNodeWithTag("mode_trackpad").assertIsDisplayed()
    }

    @Test
    fun `hides air button when gyroscope is unavailable`() {
        composeTestRule.setContent {
            AirDeckTheme {
                AirDeckApp()
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("mode_trackpad").assertIsDisplayed()
        composeTestRule.onNodeWithTag("mode_media").assertIsDisplayed()
        composeTestRule.onNodeWithTag("mode_pc_desktop").assertIsDisplayed()
        composeTestRule.onNodeWithTag("toggle_keyboard_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("mode_air").assertDoesNotExist()
        composeTestRule.onNodeWithContentDescription("Air").assertDoesNotExist()
    }
}
