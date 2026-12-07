package br.com.smarttarget.android.airdeck

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorManager
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onAllNodesWithText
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
        composeTestRule.onNodeWithContentDescription("Geral").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Jogos").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("TV").assertIsDisplayed()
        composeTestRule.onNodeWithText("Geral").assertDoesNotExist()
        composeTestRule.onNodeWithText("Jogos").assertDoesNotExist()
        composeTestRule.onNodeWithText("TV").assertDoesNotExist()
        composeTestRule.onNodeWithTag("profile_chip_preset_productivity").performTouchInput { longClick() }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Geral").assertIsDisplayed()
        composeTestRule.mainClock.advanceTimeBy(2000L)
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("mode_trackpad").assertIsDisplayed()
        composeTestRule.onNodeWithTag("mode_media").assertIsDisplayed()
        composeTestRule.onNodeWithTag("mode_air").assertIsDisplayed()
        composeTestRule.onNodeWithTag("mode_switcher_divider").assertIsDisplayed()
        composeTestRule.onNodeWithTag("toggle_keyboard_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("mode_keyboard_pc_divider").assertIsDisplayed()
        composeTestRule.onNodeWithTag("mode_pc_desktop").assertIsDisplayed()
        val mouseBounds = composeTestRule.onNodeWithTag("mode_trackpad").fetchSemanticsNode().boundsInRoot
        val mediaBounds = composeTestRule.onNodeWithTag("mode_media").fetchSemanticsNode().boundsInRoot
        val airBounds = composeTestRule.onNodeWithTag("mode_air").fetchSemanticsNode().boundsInRoot
        val dividerBounds = composeTestRule.onNodeWithTag("mode_switcher_divider").fetchSemanticsNode().boundsInRoot
        val keyboardBounds = composeTestRule.onNodeWithTag("toggle_keyboard_button").fetchSemanticsNode().boundsInRoot
        val keyboardPcDividerBounds = composeTestRule.onNodeWithTag("mode_keyboard_pc_divider").fetchSemanticsNode().boundsInRoot
        val pcBounds = composeTestRule.onNodeWithTag("mode_pc_desktop").fetchSemanticsNode().boundsInRoot
        org.junit.Assert.assertTrue(mouseBounds.left < mediaBounds.left)
        org.junit.Assert.assertTrue(mediaBounds.left < airBounds.left)
        org.junit.Assert.assertTrue(airBounds.right <= dividerBounds.left + 1f)
        org.junit.Assert.assertTrue(dividerBounds.right <= keyboardBounds.left + 1f)
        org.junit.Assert.assertTrue(keyboardBounds.right <= keyboardPcDividerBounds.left + 1f)
        org.junit.Assert.assertTrue(keyboardPcDividerBounds.right <= pcBounds.left + 1f)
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
        composeTestRule.onNodeWithText("1 dedo: mover ou clicar").assertIsDisplayed()
        composeTestRule.onNodeWithText("2 dedos: rolar ou ampliar").assertIsDisplayed()
        composeTestRule.onNodeWithTag("mouse_silhouette_bar").assertIsDisplayed()
        val trackpadMouseBarBounds = composeTestRule.onNodeWithTag("mouse_silhouette_bar").fetchSemanticsNode().boundsInRoot
        val trackpadSurfaceBounds = composeTestRule.onNodeWithTag("trackpad_surface").fetchSemanticsNode().boundsInRoot
        org.junit.Assert.assertTrue(trackpadMouseBarBounds.top < trackpadSurfaceBounds.top)
        org.junit.Assert.assertTrue(kotlin.math.abs(trackpadMouseBarBounds.bottom - trackpadSurfaceBounds.top) <= 1f)
        composeTestRule.onNodeWithTag("mouse_left_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("mouse_middle_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("mouse_right_button").assertIsDisplayed()
        composeTestRule.onNodeWithText("ESQ").assertDoesNotExist()
        composeTestRule.onNodeWithText("MEIO").assertDoesNotExist()
        composeTestRule.onNodeWithText("DIR").assertDoesNotExist()
        composeTestRule.onNodeWithTag("mouse_middle_button").performTouchInput { longClick() }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Botão do Meio (Scroll)").assertIsDisplayed()
        composeTestRule.mainClock.advanceTimeBy(2000L)
        composeTestRule.waitForIdle()

        // Switch to Air Mouse mode and verify it uses the same mouse silhouette style flush above gyroscope surface
        composeTestRule.onNodeWithTag("mode_air").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("mouse_silhouette_bar").assertIsDisplayed()
        composeTestRule.onNodeWithTag("air_mouse_surface").assertIsDisplayed()
        val airMouseBarBounds = composeTestRule.onNodeWithTag("mouse_silhouette_bar").fetchSemanticsNode().boundsInRoot
        val airSurfaceBounds = composeTestRule.onNodeWithTag("air_mouse_surface").fetchSemanticsNode().boundsInRoot
        org.junit.Assert.assertTrue(airMouseBarBounds.top < airSurfaceBounds.top)
        org.junit.Assert.assertTrue(kotlin.math.abs(airMouseBarBounds.bottom - airSurfaceBounds.top) <= 1f)
        composeTestRule.onNodeWithTag("mouse_left_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("mouse_middle_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("mouse_right_button").assertIsDisplayed()
        composeTestRule.onNodeWithText("CLIQUE ESQ").assertDoesNotExist()
        composeTestRule.onNodeWithText("CLIQUE DIR").assertDoesNotExist()
        composeTestRule.onNodeWithContentDescription("Botão Esquerdo").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Botão do Meio (Scroll)").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Botão Direito").assertIsDisplayed()

        // Switch to TV profile -> switches to Media & TV D-Pad automatically
        composeTestRule.onNodeWithTag("profile_chip_preset_tv").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("media_and_tv_panel").assertIsDisplayed()
        composeTestRule.onNodeWithTag("dpad_ok").assertIsDisplayed()
        composeTestRule.onNodeWithTag("media_back_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("media_home_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("media_search_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("media_vol_down").assertIsDisplayed()
        composeTestRule.onNodeWithTag("media_mute").assertIsDisplayed()
        composeTestRule.onNodeWithTag("media_vol_up").assertIsDisplayed()
        val mediaPanelBounds = composeTestRule.onNodeWithTag("media_and_tv_panel").fetchSemanticsNode().boundsInRoot
        val backBounds = composeTestRule.onNodeWithTag("media_back_button").fetchSemanticsNode().boundsInRoot
        val dpadUpBounds = composeTestRule.onNodeWithTag("dpad_up").fetchSemanticsNode().boundsInRoot
        val dpadDownBounds = composeTestRule.onNodeWithTag("dpad_down").fetchSemanticsNode().boundsInRoot
        val prevBounds = composeTestRule.onNodeWithTag("media_prev_button").fetchSemanticsNode().boundsInRoot
        val volDownBounds = composeTestRule.onNodeWithTag("media_vol_down").fetchSemanticsNode().boundsInRoot
        org.junit.Assert.assertTrue(backBounds.top - mediaPanelBounds.top <= 40f)
        org.junit.Assert.assertTrue(mediaPanelBounds.bottom - volDownBounds.bottom <= 40f)
        val topGap = dpadUpBounds.top - backBounds.bottom
        val bottomGap = prevBounds.top - dpadDownBounds.bottom
        org.junit.Assert.assertTrue(kotlin.math.abs(topGap - bottomGap) <= 4f)
        composeTestRule.onNodeWithContentDescription("Voltar").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Início").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Buscar").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Vol -").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Mudo").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Vol +").assertIsDisplayed()
        composeTestRule.onNodeWithText("Voltar").assertDoesNotExist()
        composeTestRule.onNodeWithText("Início").assertDoesNotExist()
        composeTestRule.onNodeWithText("Buscar").assertDoesNotExist()
        composeTestRule.onNode(hasText("Vol -") and !hasTestTag("custom_action_btn_voldown")).assertDoesNotExist()
        composeTestRule.onNode(hasText("Vol +") and !hasTestTag("custom_action_btn_volup")).assertDoesNotExist()
        composeTestRule.onNode(hasText("Mudo") and !hasTestTag("custom_action_btn_mute")).assertDoesNotExist()
        composeTestRule.onNodeWithTag("media_back_button").performTouchInput { longClick() }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Voltar").assertIsDisplayed()
        composeTestRule.mainClock.advanceTimeBy(2000L)
        composeTestRule.waitForIdle()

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

        // Verify Novo and Editar profile buttons are aligned, icon-only, and display text in tooltips
        composeTestRule.onNodeWithTag("create_profile_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("edit_active_profile_button").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Novo").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Editar").assertIsDisplayed()
        composeTestRule.onNodeWithText("Novo").assertDoesNotExist()
        composeTestRule.onNodeWithText("Editar").assertDoesNotExist()
        val createProfileBounds = composeTestRule.onNodeWithTag("create_profile_button").fetchSemanticsNode().boundsInRoot
        val editProfileBounds = composeTestRule.onNodeWithTag("edit_active_profile_button").fetchSemanticsNode().boundsInRoot
        org.junit.Assert.assertTrue(kotlin.math.abs(createProfileBounds.top - editProfileBounds.top) <= 1f)
        org.junit.Assert.assertTrue(kotlin.math.abs(createProfileBounds.bottom - editProfileBounds.bottom) <= 1f)
        org.junit.Assert.assertTrue(createProfileBounds.right <= editProfileBounds.left + 1f)
        composeTestRule.onNodeWithTag("create_profile_button").performTouchInput { longClick() }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Novo").assertIsDisplayed()
        composeTestRule.mainClock.advanceTimeBy(2000L)
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("edit_active_profile_button").performTouchInput { longClick() }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Editar").assertIsDisplayed()
        composeTestRule.mainClock.advanceTimeBy(2000L)
        composeTestRule.waitForIdle()

        // Open New Profile Editor, select a FontAwesome icon, verify equal-size Salvar / Cancelar buttons, and save
        composeTestRule.onNodeWithTag("create_profile_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("profile_name_input").performTextReplacement("Edição Vídeo")
        composeTestRule.onNodeWithTag("profile_icon_picker").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("profile_icon_5").performClick()
        composeTestRule.onNodeWithTag("cancel_profile_button").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("save_profile_button").performScrollTo().assertIsDisplayed()
        val cancelProfileBounds = composeTestRule.onNodeWithTag("cancel_profile_button").fetchSemanticsNode().boundsInRoot
        val saveProfileBounds = composeTestRule.onNodeWithTag("save_profile_button").fetchSemanticsNode().boundsInRoot
        org.junit.Assert.assertTrue(kotlin.math.abs(cancelProfileBounds.width - saveProfileBounds.width) <= 1f)
        org.junit.Assert.assertTrue(kotlin.math.abs(cancelProfileBounds.height - saveProfileBounds.height) <= 1f)
        composeTestRule.onNodeWithText("Salvar").assertIsDisplayed()
        composeTestRule.onNodeWithText("Salvar Perfil").assertDoesNotExist()
        composeTestRule.onNodeWithTag("save_profile_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithContentDescription("Edição Vídeo").assertIsDisplayed()
        composeTestRule.onNodeWithText("Edição Vídeo").assertDoesNotExist()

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
        composeTestRule.onNodeWithTag("kb_layout_toggle").assertIsDisplayed()
        composeTestRule.onNodeWithText("ABNT2").assertIsDisplayed()
        composeTestRule.onNodeWithTag("abnt2_quick_keys_row").assertIsDisplayed()
        composeTestRule.onNodeWithTag("abnt2_key_cedilla").assertIsDisplayed()
        composeTestRule.onNodeWithTag("abnt2_key_question").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("kb_layout_toggle").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("US").assertIsDisplayed()
        composeTestRule.onNodeWithTag("abnt2_quick_keys_row").assertDoesNotExist()
        composeTestRule.onNodeWithTag("kb_layout_toggle").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("ABNT2").assertIsDisplayed()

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
        // Verify SettingsSheet language + keyboard layout card with BR/US flag SVGs, combo dropdown, and mouse button position setting
        composeTestRule.onNodeWithTag("settings_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("settings_language_card").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("selected_language_flag", useUnmergedTree = true).assertIsDisplayed()
        composeTestRule.onNodeWithTag("selected_keyboard_layout_flag", useUnmergedTree = true).assertIsDisplayed()
        composeTestRule.onNodeWithTag("keyboard_layout_combo_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("layout_flag_abnt2", useUnmergedTree = true).assertIsDisplayed()
        composeTestRule.onNodeWithTag("layout_flag_us_intl", useUnmergedTree = true).assertIsDisplayed()
        composeTestRule.onAllNodesWithText("Português (ABNT2)").assertCountEquals(2)
        composeTestRule.onNodeWithText("Inglês (Internacional)").assertIsDisplayed()
        composeTestRule.onNodeWithTag("layout_abnt2").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("language_combo_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("flag_pt_br", useUnmergedTree = true).assertIsDisplayed()
        composeTestRule.onNodeWithTag("flag_en_us", useUnmergedTree = true).assertIsDisplayed()
        composeTestRule.onNodeWithTag("language_option_en_us").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Language").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Keyboard Layout").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Portuguese (ABNT2)").assertIsDisplayed()
        composeTestRule.onNodeWithTag("keyboard_layout_combo_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("English (International)").assertIsDisplayed()
        composeTestRule.onNodeWithTag("layout_abnt2").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("language_combo_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("language_option_pt_br").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Layout do Teclado").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Português (ABNT2)").assertIsDisplayed()

        // Configure mouse buttons position to Abaixo and verify mouse_silhouette_bar moves flush below trackpad
        composeTestRule.onNodeWithTag("mouse_buttons_pos_bottom").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        // Open Custom Gesture Profile Editor, verify Salvar / Cancelar, map swipe gesture to navigation action, and save
        composeTestRule.onNodeWithTag("open_gesture_editor_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Perfis de Gestos").assertIsDisplayed()
        composeTestRule.onNodeWithTag("cancel_gestures_button").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("save_gestures_button").performScrollTo().assertIsDisplayed()
        val cancelGesturesBounds = composeTestRule.onNodeWithTag("cancel_gestures_button").fetchSemanticsNode().boundsInRoot
        val saveGesturesBounds = composeTestRule.onNodeWithTag("save_gestures_button").fetchSemanticsNode().boundsInRoot
        org.junit.Assert.assertTrue(kotlin.math.abs(cancelGesturesBounds.width - saveGesturesBounds.width) <= 1f)
        org.junit.Assert.assertTrue(kotlin.math.abs(cancelGesturesBounds.height - saveGesturesBounds.height) <= 1f)
        composeTestRule.onNodeWithText("Salvar").assertIsDisplayed()
        composeTestRule.onNodeWithText("Salvar Gestos").assertDoesNotExist()
        composeTestRule.onNodeWithTag("gesture_pattern_three_finger_left").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("gesture_action_three_finger_left_close_tab").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("save_gestures_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Perfis de Gestos").assertDoesNotExist()
        val bottomMouseBarBounds = composeTestRule.onNodeWithTag("mouse_silhouette_bar").fetchSemanticsNode().boundsInRoot
        val bottomTrackpadBounds = composeTestRule.onNodeWithTag("trackpad_surface").fetchSemanticsNode().boundsInRoot
        org.junit.Assert.assertTrue(bottomTrackpadBounds.bottom < bottomMouseBarBounds.bottom)
        org.junit.Assert.assertTrue(kotlin.math.abs(bottomTrackpadBounds.bottom - bottomMouseBarBounds.top) <= 1f)

        // Verify Ajuda icon button beside Ajustes opens PT/EN README with Mermaid diagram support
        composeTestRule.onNodeWithTag("help_button").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Ajuda").assertIsDisplayed()
        composeTestRule.onNodeWithTag("help_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("help_readme_sheet").assertIsDisplayed()
        composeTestRule.onNodeWithText("Air Deck – Teclado e Mouse Virtual").assertIsDisplayed()
        composeTestRule.onNodeWithText("README-PT.md • Markdown + Mermaid").assertIsDisplayed()
        composeTestRule.onNodeWithTag("markdown_image_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("markdown_image_item_0", useUnmergedTree = true).assertIsDisplayed()
        composeTestRule.onNodeWithTag("markdown_image_item_1", useUnmergedTree = true).assertIsDisplayed()
        composeTestRule.onNodeWithTag("markdown_image_item_2", useUnmergedTree = true).assertIsDisplayed()
        composeTestRule.onNodeWithText("Decisões Confirmadas e Padrões Adotados").assertIsDisplayed()
        composeTestRule.onNodeWithTag("help_lang_en").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Air Deck – Virtual Keyboard and Mouse").assertIsDisplayed()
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
        composeTestRule.onNodeWithTag("about_airdeck_wordmark").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Air Deck – Teclado e Mouse Virtual").performScrollTo().assertIsDisplayed()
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
    fun `landscape fullscreen renders ABNT2 and US International desktop keyboard on left and touchpad on right`() {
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
        composeTestRule.onNodeWithTag("desktop_abnt2_matrix").assertIsDisplayed()
        composeTestRule.onNodeWithTag("desktop_keyboard_layout_toggle").assertIsDisplayed()
        composeTestRule.onNodeWithText("ABNT2").assertIsDisplayed()
        composeTestRule.onNodeWithTag("desktop_key_cedilla").assertIsDisplayed()
        composeTestRule.onNodeWithTag("desktop_key_non_us_backslash").assertIsDisplayed()
        composeTestRule.onNodeWithTag("desktop_key_intl_slash").assertIsDisplayed()
        composeTestRule.onNodeWithTag("desktop_key_enter").assertIsDisplayed()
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

        // Toggle ABNT2 -> US International -> ABNT2 on fullscreen desktop keyboard
        composeTestRule.onNodeWithTag("desktop_keyboard_layout_toggle").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("US").assertIsDisplayed()
        composeTestRule.onNodeWithTag("desktop_abnt2_matrix").assertDoesNotExist()
        composeTestRule.onNodeWithTag("desktop_key_grave").assertIsDisplayed()
        composeTestRule.onNodeWithTag("desktop_keyboard_layout_toggle").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("ABNT2").assertIsDisplayed()
        composeTestRule.onNodeWithTag("desktop_abnt2_matrix").assertIsDisplayed()

        // Interact with fullscreen desktop keys (Caps, AltGr, Q, Ç, Space)
        composeTestRule.onNodeWithTag("desktop_key_esc").assertIsDisplayed()
        composeTestRule.onNodeWithTag("desktop_key_caps").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("desktop_key_cedilla").performClick()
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
