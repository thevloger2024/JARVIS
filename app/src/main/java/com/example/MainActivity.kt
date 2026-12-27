package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.JarvisViewModel
import com.example.ui.components.GlassBackdrop
import com.example.ui.screens.ActivityScreen
import com.example.ui.screens.AgentsScreen
import com.example.ui.screens.AssistantScreen
import com.example.ui.screens.CodeStudioScreen
import com.example.ui.screens.DeviceScreen
import com.example.ui.screens.DiagnosticsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MemoryScreen
import com.example.ui.screens.ModelsScreen
import com.example.ui.screens.MoreScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.PowerScreen
import com.example.ui.screens.RepoHistoryScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.VaultScreen
import com.example.ui.screens.VoiceScreen
import com.example.ui.theme.JarvisTheme
import com.example.ui.theme.LocalGlassTokens
import com.example.voice.Asset007VoiceManager

private data class TopTab(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector
)

private val primaryTabs = listOf(
    TopTab("home", "Home", Icons.Outlined.Home, Icons.Filled.Home),
    TopTab("assistant", "Assistant", Icons.Outlined.ChatBubbleOutline, Icons.Filled.ChatBubble),
    TopTab("agents", "Agents", Icons.Outlined.Groups, Icons.Filled.Groups),
    TopTab("activity", "Activity", Icons.Outlined.TaskAlt, Icons.Filled.TaskAlt),
    TopTab("more", "More", Icons.Outlined.GridView, Icons.Filled.GridView)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: JarvisViewModel = viewModel()
            val state by vm.state.collectAsStateWithLifecycle()

            JarvisTheme(themeMode = state.themeMode) {
                if (!state.onboardingDone) {
                    OnboardingScreen(
                        selectedLanguage = state.languageChoice,
                        deviceAudit = state.deviceAudit,
                        onComplete = { vm.completeOnboarding(it) }
                    )
                } else {
                    JarvisMainShell(vm = vm, state = state)
                }
            }
        }
    }
}

@Composable
private fun JarvisMainShell(
    vm: JarvisViewModel,
    state: com.example.data.model.JarvisUiState
) {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route ?: "home"
    val showPrimaryChrome = currentRoute in primaryTabs.map { it.route }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.statusBanner) {
        state.statusBanner?.let {
            snackbarHostState.showSnackbar(it)
            vm.clearBanner()
        }
    }

    fun navigateTopTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        GlassBackdrop {
            Row(modifier = Modifier.fillMaxSize()) {
                if (useRail && showPrimaryChrome) {
                    NavigationRail(
                        containerColor = LocalGlassTokens.current.navBarFill,
                        modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing)
                    ) {
                        primaryTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTopTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.icon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) }
                            )
                        }
                    }
                }

                Scaffold(
                    containerColor = Color.Transparent,
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    bottomBar = {
                        if (!useRail && showPrimaryChrome) {
                            NavigationBar(
                                containerColor = LocalGlassTokens.current.navBarFill,
                                tonalElevation = 0.dp
                            ) {
                                primaryTabs.forEach { tab ->
                                    val selected = currentRoute == tab.route
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { navigateTopTab(tab.route) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.icon,
                                                contentDescription = tab.label
                                            )
                                        },
                                        label = { Text(tab.label) }
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(if (showPrimaryChrome) innerPadding else androidx.compose.foundation.layout.PaddingValues(0.dp)),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        NavHost(
                            navController = navController,
                            startDestination = "home",
                            modifier = Modifier.then(
                                if (showPrimaryChrome) Modifier.widthIn(max = 840.dp).fillMaxSize() else Modifier.fillMaxSize()
                            )
                        ) {
                            composable("home") {
                                HomeScreen(
                                    state = state,
                                    onSendCommand = { vm.sendCommand(it) },
                                    onOpenAssistant = { navigateTopTab("assistant") },
                                    onOpenActivity = { navigateTopTab("activity") },
                                    onOpenRoute = { navController.navigate(it) }
                                )
                            }
                            composable("assistant") {
                                AssistantScreen(
                                    state = state,
                                    onSendCommand = { vm.sendCommand(it) },
                                    onSelectConversation = { vm.selectConversation(it) },
                                    onNewConversation = { vm.startNewConversation() },
                                    onDeleteConversation = { vm.deleteConversation(it) },
                                    onSpeak = { vm.speakText(it) },
                                    onStopSpeak = { vm.stopSpeaking() },
                                    onToggleAutoSpeak = { vm.setAutoSpeakReplies(it) },
                                    onNotify = { vm.showBanner(it) }
                                )
                            }
                            composable("agents") {
                                AgentsScreen(
                                    agents = state.agents,
                                    onSelfTest = { vm.runAgentSelfTest(it) }
                                )
                            }
                            composable("activity") {
                                ActivityScreen(
                                    state = state,
                                    onAddTask = { t, d, a, r -> vm.addTask(t, d, a, r) },
                                    onUpdateTaskStatus = { task, status, actId -> vm.updateTaskStatus(task, status, actId) },
                                    onDeleteTask = { vm.deleteTask(it) },
                                    onMarkAlertRead = { id, read -> vm.markAlertRead(id, read) },
                                    onOpenNotificationSettings = { vm.openNotificationListenerSettings() }
                                )
                            }
                            composable("more") {
                                MoreScreen(
                                    state = state,
                                    onOpenRoute = { navController.navigate(it) }
                                )
                            }
                            composable("code_studio") {
                                CodeStudioScreen(
                                    state = state,
                                    onBack = { navController.popBackStack() },
                                    onSaveScratchpad = { n, p, c, id -> vm.saveScratchpad(n, p, c, id) },
                                    onAddExperience = { l, t, o, e, v -> vm.addExperienceRecord(l, t, o, e, v) },
                                    onDeleteExperience = { vm.deleteExperience(it) }
                                )
                            }
                            composable("device") {
                                DeviceScreen(
                                    state = state,
                                    onBack = { navController.popBackStack() },
                                    onRefresh = { vm.refreshDeviceAndPermissions() },
                                    onUpdateDeviceLabel = { vm.updateDeviceLabel(it) },
                                    onRotateIdentityKey = { vm.rotateIdentityKey() },
                                    onAttachSdFolder = { vm.attachSdCardFolder(it) },
                                    onRefreshSdHealth = { vm.refreshSdCardHealth() },
                                    onSyncSnapshot = { vm.syncPortableSnapshot(it) },
                                    onReconcileJournal = { vm.reconcileSdJournal() },
                                    onRestoreSnapshot = { consent, pass -> vm.restorePortableSnapshot(consent, pass) },
                                    onDetachSdFolder = { vm.detachSdCardFolder() },
                                    onOpenAppSettings = { vm.openAppSettings() },
                                    onOpenNotificationSettings = { vm.openNotificationListenerSettings() }
                                )
                            }
                            composable("memory") {
                                MemoryScreen(
                                    state = state,
                                    onBack = { navController.popBackStack() },
                                    onAddMemory = { t, c, l -> vm.addMemory(t, c, l) },
                                    onDeleteMemory = { vm.deleteMemory(it) }
                                )
                            }
                            composable("models") {
                                ModelsScreen(
                                    state = state,
                                    onBack = { navController.popBackStack() },
                                    onImportModelManifest = { jsonStr, uri -> vm.importLocalModelManifest(jsonStr, uri) },
                                    onStageModel = { manifest, uri -> vm.stageRegisteredModel(manifest, uri) },
                                    onUnloadStagedModel = { vm.unloadStagedModel() },
                                    onSetEngineTemplate = { vm.setEngineTemplate(it) },
                                    onUnloadEngine = { vm.unloadEngine() }
                                )
                            }
                            composable("voice") {
                                VoiceScreen(
                                    state = state,
                                    onBack = { navController.popBackStack() },
                                    onSetLanguage = { vm.setLanguage(it) },
                                    onImportAsset007Uri = { uri, key -> vm.importAsset007FromUri(uri, key) },
                                    onPlayAsset007Sample = { vm.playAsset007Preview() },
                                    onStopSpeak = { vm.stopSpeaking() },
                                    onDeleteAsset007 = { vm.deleteAsset007() },
                                    onTestLiveSpeechContract = { vm.speakText(it, Asset007VoiceManager.ASSET_ID) },
                                    onEnrollVoiceFromMic = { vm.enrollVoiceFromMic(it) },
                                    onDeleteVoiceProfile = { vm.deleteVoiceProfile() },
                                    onPlayMithiPreview = { vm.playMithiPreviewSample() },
                                    onPlayMithiHindiPreview = { vm.playMithiHindiPreviewSample() },
                                    onUnloadMithiModel = { vm.unloadMithiVoiceModel() },
                                    onSetSpeechParams = { r, p -> vm.setSpeechParams(r, p) },
                                    onSetAutoSpeak = { vm.setAutoSpeakReplies(it) },
                                    onSelectMithiSpeaker = { vm.setMithiSpeaker(it) },
                                    onSelectVoiceEngine = { vm.setMithiVoiceEngine(it) },
                                    onSelectMithiEdgeSpeaker = { vm.setMithiEdgeSpeaker(it) },
                                    onSelectMithiProsody = { vm.setMithiProsodyPreset(it) },
                                    onSpeakCustomText = { vm.speakText(it) }
                                )
                            }
                            composable("power") {
                                PowerScreen(
                                    state = state,
                                    onBack = { navController.popBackStack() },
                                    onSelectPowerMode = { vm.setPowerMode(it) }
                                )
                            }
                            composable("diagnostics") {
                                DiagnosticsScreen(
                                    state = state,
                                    onBack = { navController.popBackStack() },
                                    onRunDiagnostics = { vm.runDiagnostics(recordAudit = true) },
                                    onBuildRedactedDiagnosticsJson = { vm.buildRedactedDiagnosticsJson() }
                                )
                            }
                            composable("repo") {
                                RepoHistoryScreen(onBack = { navController.popBackStack() })
                            }
                            composable("vault") {
                                VaultScreen(
                                    state = state,
                                    onBack = { navController.popBackStack() },
                                    onUnlock = { vm.unlockVaultAfterAuth() },
                                    onLock = { vm.lockVault() },
                                    onAddNote = { t, b -> vm.addVaultNote(t, b) },
                                    onDeleteNote = { vm.deleteVaultNote(it) }
                                )
                            }
                            composable("settings") {
                                SettingsScreen(
                                    state = state,
                                    onBack = { navController.popBackStack() },
                                    onSetTheme = { vm.setThemeMode(it) },
                                    onSetLanguage = { vm.setLanguage(it) },
                                    onSetQuietHours = { vm.setQuietHours(it) },
                                    onBuildExportJson = { vm.buildExportJson() },
                                    onWipeAllData = { vm.wipeAllLocalData() }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
