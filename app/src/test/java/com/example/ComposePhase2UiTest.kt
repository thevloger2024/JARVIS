package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import com.example.data.model.JarvisUiState
import com.example.data.model.LanguageChoice
import com.example.ui.screens.DeviceScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.VoiceScreen
import com.example.ui.theme.JarvisTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ComposePhase2UiTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun onboarding_completes_with_language_selection() {
        var chosen: LanguageChoice? = null
        composeRule.setContent {
            JarvisTheme {
                OnboardingScreen(
                    selectedLanguage = LanguageChoice.AUTO,
                    deviceAudit = null,
                    onComplete = { chosen = it }
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("onboarding_continue_button")
            .performScrollTo()
            .assertIsDisplayed()
            .performClick()
        composeRule.waitForIdle()
        assertTrue(chosen != null)
    }

    @Test
    fun home_screen_displays_truthful_offline_asset007_and_bridge_badges() {
        composeRule.setContent {
            JarvisTheme {
                HomeScreen(
                    state = JarvisUiState(onboardingDone = true),
                    onSendCommand = {},
                    onOpenAssistant = {},
                    onOpenActivity = {},
                    onOpenRoute = {}
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("ASSET-007 Missing").assertIsDisplayed()
        composeRule.onNodeWithText("0 LLM · Kotlin Bridge").assertIsDisplayed()
        composeRule.onNodeWithTag("home_command_input").assertIsDisplayed()
    }

    @Test
    fun voice_screen_displays_mithi_satvik_card_and_preserves_asset007_contract_and_consent_gate() {
        composeRule.setContent {
            JarvisTheme {
                VoiceScreen(
                    state = JarvisUiState(
                        onboardingDone = true,
                        mithiTelemetry = com.example.voice.mithi.MithiEngineTelemetry(assetVerified = true)
                    ),
                    onBack = {},
                    onSetLanguage = {},
                    onImportAsset007Uri = { _, _ -> },
                    onPlayAsset007Sample = {},
                    onStopSpeak = {},
                    onDeleteAsset007 = {},
                    onTestLiveSpeechContract = {},
                    onEnrollVoiceFromMic = {},
                    onDeleteVoiceProfile = {},
                    onPlayMithiPreview = {},
                    onUnloadMithiModel = {}
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Active Voice: Mithi Tiny v1 (Satvik)").assertIsDisplayed()
        composeRule.onNodeWithTag("mithi_preview_button").assertIsDisplayed().assertIsEnabled()
        composeRule.onNodeWithTag("mithi_stop_button").assertIsDisplayed()

        composeRule.onNode(hasScrollAction()).performScrollToNode(hasTestTag("import_asset007_button"))
        composeRule.onNodeWithText("Main Assistant Voice (ASSET-007)").assertIsDisplayed()
        composeRule.onNodeWithText("Strictly Disabled (No Fallback)").assertIsDisplayed()
        composeRule.onNodeWithTag("import_asset007_button").assertIsDisplayed()

        composeRule.onNode(hasScrollAction()).performScrollToNode(hasTestTag("enroll_consent_checkbox"))
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("enroll_voice_once_button").assertIsNotEnabled()
        composeRule.onNodeWithTag("enroll_consent_checkbox").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("enroll_voice_once_button").assertIsEnabled()
    }

    @Test
    fun device_screen_shows_identity_keystore_and_sd_archive_controls() {
        composeRule.setContent {
            JarvisTheme {
                DeviceScreen(
                    state = JarvisUiState(onboardingDone = true),
                    onBack = {},
                    onRefresh = {},
                    onUpdateDeviceLabel = {},
                    onRotateIdentityKey = {},
                    onAttachSdFolder = {},
                    onRefreshSdHealth = {},
                    onSyncSnapshot = {},
                    onReconcileJournal = {},
                    onRestoreSnapshot = { _, _ -> },
                    onDetachSdFolder = {},
                    onOpenAppSettings = {},
                    onOpenNotificationSettings = {}
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Device Identity & Keystore").assertIsDisplayed()
        composeRule.onNode(hasScrollAction()).performScrollToNode(hasTestTag("rotate_identity_key_button"))
        composeRule.onNodeWithTag("rotate_identity_key_button").assertIsDisplayed()
        composeRule.onNode(hasScrollAction()).performScrollToNode(hasTestTag("pick_sd_folder_button"))
        composeRule.onNodeWithTag("pick_sd_folder_button").assertIsDisplayed()
    }
}
