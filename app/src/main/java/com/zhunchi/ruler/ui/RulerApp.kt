package com.zhunchi.ruler.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.zhunchi.ruler.RulerViewModel
import com.zhunchi.ruler.data.MeasurementKind
import com.zhunchi.ruler.data.PrivacyPolicy
import com.zhunchi.ruler.data.readDisplayInfo
import com.zhunchi.ruler.ui.theme.Zh
import java.util.Locale
import kotlinx.coroutines.delay

private enum class AppScreen {
    HUB,
    RULER,
    CALIBRATION,
    PRIVACY,
    DECIBEL,
    MAGNETIC,
    LEVEL,
    HISTORY,
}

@Composable
fun RulerApp(
    viewModel: RulerViewModel = viewModel(),
    onExitApp: () -> Unit = {},
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val displayInfo = remember(context, configuration) { readDisplayInfo(context) }

    var screen by rememberSaveable { mutableStateOf(AppScreen.HUB) }
    var privacyReturnScreen by rememberSaveable { mutableStateOf(AppScreen.HUB) }
    var showAbout by rememberSaveable { mutableStateOf(false) }
    var setupDismissed by rememberSaveable { mutableStateOf(false) }
    var savedNotice by remember { mutableStateOf<String?>(null) }
    // Marker positions are physical mm offsets from the scale zero, so they
    // survive calibration trips and configuration changes; RulerScreen clamps
    // them to the workspace whenever the orientation or calibration changes.
    var markerA by rememberSaveable { mutableStateOf(0f) }
    var markerB by rememberSaveable { mutableStateOf<Float?>(null) }
    var consentChecked by rememberSaveable { mutableStateOf(false) }
    var showPrivacyFromConsent by rememberSaveable { mutableStateOf(false) }
    val consentGranted = uiState.privacyConsentVersion == PrivacyPolicy.VERSION

    // A calibration belongs to the physical display it was made on. Rotating the
    // phone keeps the signature, while switching panels or resolutions invalidates it.
    val validCalibration = uiState.calibration?.takeIf { it.displaySignature == displayInfo.signature }
    val pxPerMm = validCalibration?.pxPerMm ?: displayInfo.defaultPxPerMm

    // Before any measurement UI is shown, the user must explicitly opt in to the
    // current privacy policy. Back/outside taps never grant consent; declining
    // or pressing Back exits the app without recording agreement.
    if (!consentGranted) {
        BackHandler(enabled = true) {
            if (showPrivacyFromConsent) {
                showPrivacyFromConsent = false
            } else {
                onExitApp()
            }
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Zh.Paper),
        ) {
            if (showPrivacyFromConsent) {
                PrivacyPolicyScreen(onBack = { showPrivacyFromConsent = false })
            } else {
                PrivacyConsentScreen(
                    agreed = consentChecked,
                    onAgreedChange = { consentChecked = it },
                    onAgree = {
                        viewModel.acceptPrivacyPolicy()
                        consentChecked = false
                    },
                    onDecline = onExitApp,
                    onViewPolicy = { showPrivacyFromConsent = true },
                )
            }
        }
        return
    }

    BackHandler(enabled = screen == AppScreen.CALIBRATION) {
        screen = AppScreen.RULER
    }
    BackHandler(enabled = screen == AppScreen.PRIVACY) {
        screen = privacyReturnScreen
    }
    BackHandler(
        enabled = screen == AppScreen.RULER ||
            screen == AppScreen.DECIBEL ||
            screen == AppScreen.MAGNETIC ||
            screen == AppScreen.LEVEL ||
            screen == AppScreen.HISTORY,
    ) {
        screen = AppScreen.HUB
    }
    BackHandler(enabled = screen == AppScreen.HUB) {
        onExitApp()
    }

    LaunchedEffect(savedNotice) {
        if (savedNotice != null) {
            delay(2_600)
            savedNotice = null
        }
    }

    fun openPrivacyFromAbout() {
        privacyReturnScreen = screen
        showAbout = false
        screen = AppScreen.PRIVACY
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Zh.Paper),
    ) {
        when (screen) {
            AppScreen.HUB -> ToolboxHomeScreen(
                records = uiState.records,
                calibrated = validCalibration != null,
                unit = uiState.unit,
                onOpenRuler = { screen = AppScreen.RULER },
                onOpenSound = { screen = AppScreen.DECIBEL },
                onOpenMagnetic = { screen = AppScreen.MAGNETIC },
                onOpenLevel = { screen = AppScreen.LEVEL },
                onOpenHistory = { screen = AppScreen.HISTORY },
                onAbout = { showAbout = true },
            )

            AppScreen.RULER -> RulerScreen(
                unit = uiState.unit,
                pxPerMm = pxPerMm,
                calibrated = validCalibration != null,
                savedNotice = savedNotice,
                setupDismissed = setupDismissed,
                markerA = markerA,
                markerB = markerB,
                onBack = { screen = AppScreen.HUB },
                onDismissSetup = { setupDismissed = true },
                onMarkerAChange = { markerA = it },
                onMarkerBChange = { markerB = it },
                onSelectUnit = viewModel::selectUnit,
                onCalibrate = { screen = AppScreen.CALIBRATION },
                onSaveReading = { value, detail ->
                    viewModel.addRecord(MeasurementKind.RULER, value, detail)
                    savedNotice = "已保存读数 · ${value}"
                },
                onAbout = { showAbout = true },
            )

            AppScreen.CALIBRATION -> CalibrationScreen(
                displayInfo = displayInfo,
                initialCalibration = validCalibration,
                onBack = { screen = AppScreen.RULER },
                onSaved = { newScale, reference ->
                    val saved = viewModel.saveCalibration(
                        pxPerMm = newScale,
                        referenceMm = reference.referenceMm.toFloat(),
                        referenceLabel = "${reference.chipTitle} · ${reference.valueLabel}",
                        displaySignature = displayInfo.signature,
                    )
                    if (saved) {
                        screen = AppScreen.RULER
                        savedNotice = "校准已保存 · ${formatScaleNotice(newScale)} px/mm"
                    }
                },
            )

            AppScreen.PRIVACY -> PrivacyPolicyScreen(
                onBack = { screen = privacyReturnScreen },
            )

            AppScreen.DECIBEL -> SoundLevelScreen(
                offsetDb = uiState.soundOffsetDb,
                onOffsetChange = viewModel::setSoundOffsetDb,
                onSave = { value, detail ->
                    viewModel.addRecord(MeasurementKind.SOUND, value, detail)
                },
                onBack = { screen = AppScreen.HUB },
                onAbout = { showAbout = true },
            )

            AppScreen.MAGNETIC -> MagneticFieldScreen(
                onSave = { value, detail ->
                    viewModel.addRecord(MeasurementKind.MAGNETIC, value, detail)
                },
                onBack = { screen = AppScreen.HUB },
                onAbout = { showAbout = true },
            )

            AppScreen.LEVEL -> LevelScreen(
                levelZero = uiState.levelZero,
                onSaveZero = viewModel::saveLevelZero,
                onClearZero = viewModel::clearLevelZero,
                onSave = { value, detail ->
                    viewModel.addRecord(MeasurementKind.LEVEL, value, detail)
                },
                onBack = { screen = AppScreen.HUB },
                onAbout = { showAbout = true },
            )

            AppScreen.HISTORY -> MeasurementHistoryScreen(
                records = uiState.records,
                onBack = { screen = AppScreen.HUB },
                onAbout = { showAbout = true },
                onDelete = viewModel::deleteRecord,
                onClear = viewModel::clearRecords,
            )
        }

        if (showAbout) {
            AboutSheet(
                calibrated = validCalibration != null,
                calibration = validCalibration,
                currentUnit = uiState.unit,
                onDismiss = { showAbout = false },
                onOpenCalibration = {
                    showAbout = false
                    screen = AppScreen.CALIBRATION
                },
                onOpenPrivacy = ::openPrivacyFromAbout,
                onClearCalibration = { viewModel.clearCalibration() },
            )
        }
    }
}

private fun formatScaleNotice(scale: Float): String = String.format(Locale.US, "%.3f", scale)
