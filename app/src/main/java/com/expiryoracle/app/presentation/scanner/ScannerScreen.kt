package com.expiryoracle.app.presentation.scanner

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.app.ActivityCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.expiryoracle.app.R
import com.expiryoracle.app.core.camera.CameraController
import com.expiryoracle.app.core.camera.CameraErrorReason
import com.expiryoracle.app.core.haptics.HapticsController
import com.expiryoracle.app.core.sound.OracleSound
import com.expiryoracle.app.core.sound.SoundController
import com.expiryoracle.app.core.permissions.CameraPermissionManager
import com.expiryoracle.app.domain.result.ObjectPack
import com.expiryoracle.app.domain.scan.CircleGeometry
import com.expiryoracle.app.domain.scan.ScannerState
import com.expiryoracle.app.presentation.components.DiagnosticBadge
import com.expiryoracle.app.presentation.components.DiagnosticGridBackground
import com.expiryoracle.app.presentation.components.DiagnosticOutlinedButton
import com.expiryoracle.app.presentation.components.DiagnosticPanel
import com.expiryoracle.app.presentation.components.DiagnosticPrimaryButton
import com.expiryoracle.app.presentation.components.DiagnosticTopBar
import com.expiryoracle.app.presentation.theme.OracleAmber
import com.expiryoracle.app.presentation.theme.OracleBackground
import com.expiryoracle.app.presentation.theme.OracleBorder
import com.expiryoracle.app.presentation.theme.OracleError
import com.expiryoracle.app.presentation.theme.OracleOnAccent
import com.expiryoracle.app.presentation.theme.OracleSurface
import com.expiryoracle.app.presentation.theme.OracleTeal
import com.expiryoracle.app.presentation.theme.OracleTextPrimary
import com.expiryoracle.app.presentation.theme.OracleTextSecondary

@Composable
fun ScannerScreen(
    viewModel: ScannerViewModel,
    cameraController: CameraController,
    hapticsController: HapticsController,
    soundController: SoundController,
    hasUnstableSignalNotice: () -> Boolean = { false },
    /** Shown instead of the object pack picker while the scan is a game turn. */
    turnBanner: String? = null,
    objectPack: ObjectPack,
    packsUnlocked: Boolean,
    onSelectObjectPack: (ObjectPack) -> Unit,
    onOpenPremium: () -> Unit,
    onBack: () -> Unit,
    onOpenOutdatedImage: () -> Unit,
    onProceedToAnalysis: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val view = LocalView.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var previewWidthPx by remember { mutableFloatStateOf(0f) }
    var previewHeightPx by remember { mutableFloatStateOf(0f) }
    var resumeBindTick by remember { mutableIntStateOf(0) }
    val latestUiState by rememberUpdatedState(uiState)

    val handleBack: () -> Unit = {
        cameraController.unbind()
        viewModel.resetSession()
        onBack()
    }

    BackHandler(onBack = handleBack)

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        val activity = context as? Activity
        val shouldShowRationale = activity?.let {
            ActivityCompat.shouldShowRequestPermissionRationale(
                it,
                CameraPermissionManager.CAMERA_PERMISSION
            )
        } ?: true
        viewModel.onPermissionRequestResult(granted, shouldShowRationale)
    }

    LaunchedEffect(Unit) {
        val granted = CameraPermissionManager.isCameraPermissionGranted(context)
        viewModel.onPermissionEvaluated(granted)
        if (hasUnstableSignalNotice()) {
            viewModel.onUnstableSignalReturned()
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> {
                    val granted = CameraPermissionManager.isCameraPermissionGranted(context)
                    val currentState = latestUiState.scannerState
                    if (!granted && currentState == ScannerState.CAMERA_ACTIVE) {
                        viewModel.onPermissionEvaluated(false)
                    } else if (granted && currentState == ScannerState.CAMERA_PERMISSION_REQUIRED) {
                        viewModel.onPermissionEvaluated(true)
                        resumeBindTick++
                    } else if (granted && currentState == ScannerState.CAMERA_ACTIVE) {
                        resumeBindTick++
                    } else if (currentState == ScannerState.ANALYZING) {
                        // Back from analysis without this screen being recreated:
                        // the move to CAMERA_ACTIVE binds the camera again.
                        viewModel.onReturnedFromAnalysis(
                            permissionGranted = granted,
                            unstableSignal = hasUnstableSignalNotice()
                        )
                    }
                }
                Lifecycle.Event.ON_PAUSE -> {
                    cameraController.unbind()
                    viewModel.onPaused()
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            cameraController.unbind()
        }
    }

    when (uiState.scannerState) {
        ScannerState.CAMERA_ACTIVE,
        ScannerState.CAPTURE_IN_PROGRESS,
        ScannerState.ANALYZING -> {
            ActiveCameraContent(
                uiState = uiState,
                resumeBindTick = resumeBindTick,
                cameraController = cameraController,
                lifecycleOwner = lifecycleOwner,
                onPreviewSizeChanged = { w, h ->
                    previewWidthPx = w
                    previewHeightPx = h
                },
                onMoveCircle = viewModel::onMoveCircle,
                onResizeCircle = viewModel::onResizeCircle,
                onIncrement = {
                    if (viewModel.onIncrementDiameter()) {
                        hapticsController.performStepTick(view, latestUiState.hapticsEnabled)
                    }
                },
                onDecrement = {
                    if (viewModel.onDecrementDiameter()) {
                        hapticsController.performStepTick(view, latestUiState.hapticsEnabled)
                    }
                },
                onShutterClick = {
                    if (viewModel.tryBeginCapture()) {
                        cameraController.captureFrameInMemory(
                            circle = latestUiState.circle,
                            previewWidth = previewWidthPx,
                            previewHeight = previewHeightPx,
                            onCaptured = {
                                if (viewModel.onCaptureSucceeded()) {
                                    hapticsController.performShutterPulse(view, latestUiState.hapticsEnabled)
                                    soundController.play(OracleSound.SHUTTER)
                                    onProceedToAnalysis()
                                }
                            },
                            onError = viewModel::onCaptureFailed
                        )
                    }
                },
                onGalleryClick = {
                    cameraController.unbind()
                    viewModel.onOpenOutdatedImage()
                    onOpenOutdatedImage()
                },
                onDismissUnstableNotice = viewModel::dismissUnstableSignalNotice,
                turnBanner = turnBanner,
                objectPack = objectPack,
                packsUnlocked = packsUnlocked,
                onSelectObjectPack = onSelectObjectPack,
                onLockedPackClick = {
                    cameraController.unbind()
                    onOpenPremium()
                },
                onBack = handleBack,
                onCameraReady = viewModel::onCameraReady,
                onCameraError = viewModel::onCameraError
            )
        }

        ScannerState.CAMERA_PERMISSION_REQUIRED,
        ScannerState.READY -> {
            PermissionRequiredContent(
                permanentlyDenied = uiState.permissionPermanentlyDenied,
                onRequestPermission = {
                    permissionLauncher.launch(CameraPermissionManager.CAMERA_PERMISSION)
                },
                onOpenSettings = { CameraPermissionManager.openAppSettings(context) },
                onOpenGallery = {
                    viewModel.onOpenOutdatedImage()
                    onOpenOutdatedImage()
                },
                onBack = {
                    viewModel.resetSession()
                    onBack()
                }
            )
        }

        ScannerState.ERROR -> {
            CameraErrorContent(
                reason = uiState.errorReason ?: CameraErrorReason.INIT_FAILED,
                onRetry = {
                    val granted = CameraPermissionManager.isCameraPermissionGranted(context)
                    viewModel.onRetryCamera(granted)
                },
                onBack = {
                    viewModel.resetSession()
                    onBack()
                }
            )
        }

        ScannerState.OUTDATED_IMAGE_NOTICE,
        ScannerState.RESULT -> {
            DiagnosticGridBackground {
                Box(modifier = Modifier.fillMaxSize())
            }
        }
    }
}

@Composable
private fun ActiveCameraContent(
    uiState: ScannerUiState,
    resumeBindTick: Int,
    cameraController: CameraController,
    lifecycleOwner: androidx.lifecycle.LifecycleOwner,
    onPreviewSizeChanged: (Float, Float) -> Unit,
    onMoveCircle: (Float, Float, Float, Float) -> Unit,
    onResizeCircle: (Float, Float, Float) -> Unit,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    onShutterClick: () -> Unit,
    onGalleryClick: () -> Unit,
    onDismissUnstableNotice: () -> Unit,
    turnBanner: String?,
    objectPack: ObjectPack,
    packsUnlocked: Boolean,
    onSelectObjectPack: (ObjectPack) -> Unit,
    onLockedPackClick: () -> Unit,
    onBack: () -> Unit,
    onCameraReady: () -> Unit,
    onCameraError: (CameraErrorReason) -> Unit
) {
    val context = LocalContext.current
    val cameraPreview = remember(context) { PreviewView(context) }

    LaunchedEffect(uiState.scannerState, resumeBindTick) {
        if (uiState.scannerState == ScannerState.CAMERA_ACTIVE) {
            cameraController.bindBackCamera(
                lifecycleOwner = lifecycleOwner,
                previewView = cameraPreview,
                onReady = onCameraReady,
                onError = onCameraError
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(OracleBackground)
    ) {
        AndroidView(
            factory = { cameraPreview },
            modifier = Modifier.fillMaxSize()
        )

        CircleOverlay(
            circle = uiState.circle,
            enabled = uiState.scannerState == ScannerState.CAMERA_ACTIVE,
            onPreviewSizeChanged = onPreviewSizeChanged,
            onMoveBy = onMoveCircle,
            onResizeToRadius = onResizeCircle,
            modifier = Modifier.fillMaxSize()
        )

        if (uiState.showUnstableSignalNotice) {
            Surface(
                onClick = onDismissUnstableNotice,
                shape = RoundedCornerShape(10.dp),
                color = OracleSurface.copy(alpha = 0.94f),
                border = BorderStroke(1.dp, OracleAmber),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .safeDrawingPadding()
                    .padding(top = 68.dp, start = 20.dp, end = 20.dp)
            ) {
                Text(
                    text = stringResource(R.string.scanner_unstable_signal),
                    style = MaterialTheme.typography.bodyMedium,
                    color = OracleAmber,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                )
            }
        }

        AnimatedVisibility(
            visible = uiState.showCaptureFlash,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(OracleTeal.copy(alpha = 0.28f))
            )
        }

        // Top HUD overlay
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .safeDrawingPadding()
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .align(Alignment.TopCenter),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(48.dp)
                    .background(OracleSurface.copy(alpha = 0.8f), CircleShape)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.action_back),
                    tint = OracleTextPrimary
                )
            }

            val statusText = when {
                uiState.scannerState == ScannerState.CAPTURE_IN_PROGRESS ->
                    stringResource(R.string.scanner_status_capturing)
                uiState.isCameraReady ->
                    stringResource(R.string.scanner_status_ready)
                else ->
                    stringResource(R.string.scanner_status_initializing)
            }
            DiagnosticBadge(text = statusText)

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = OracleSurface.copy(alpha = 0.88f),
                border = BorderStroke(1.dp, OracleTeal.copy(alpha = 0.7f))
            ) {
                Text(
                    text = stringResource(R.string.scanner_diameter_value, uiState.circle.diameterCu),
                    style = MaterialTheme.typography.labelLarge,
                    color = OracleTeal,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
        }

        // Bottom controls HUD
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .background(OracleBackground.copy(alpha = 0.82f))
                .safeDrawingPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (turnBanner != null) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = OracleSurface.copy(alpha = 0.9f),
                    border = BorderStroke(1.dp, OracleAmber.copy(alpha = 0.8f))
                ) {
                    Text(
                        text = turnBanner,
                        style = MaterialTheme.typography.labelLarge,
                        color = OracleAmber,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            } else {
                ObjectPackPicker(
                    selected = objectPack,
                    packsUnlocked = packsUnlocked,
                    onSelect = onSelectObjectPack,
                    onLockedClick = onLockedPackClick
                )
            }

            Text(
                text = stringResource(R.string.scanner_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = OracleTextSecondary,
                textAlign = TextAlign.Center
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                IconButton(
                    onClick = onGalleryClick,
                    modifier = Modifier
                        .size(52.dp)
                        .background(OracleSurface, CircleShape)
                        .border(1.dp, OracleBorder, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.PhotoLibrary,
                        contentDescription = stringResource(R.string.scanner_cd_gallery),
                        tint = OracleTextPrimary
                    )
                }

                IconButton(
                    onClick = onDecrement,
                    enabled = uiState.circle.diameterCu > CircleGeometry.MIN_DIAMETER_CU &&
                        uiState.scannerState == ScannerState.CAMERA_ACTIVE,
                    modifier = Modifier
                        .size(52.dp)
                        .background(OracleSurface, CircleShape)
                        .border(1.dp, OracleBorder, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.Remove,
                        contentDescription = stringResource(R.string.scanner_cd_decrease),
                        tint = OracleTextPrimary
                    )
                }

                // Shutter button
                val shutterContentDescription = stringResource(R.string.scanner_cd_shutter)
                Surface(
                    onClick = onShutterClick,
                    enabled = uiState.scannerState == ScannerState.CAMERA_ACTIVE && uiState.isCameraReady,
                    shape = CircleShape,
                    color = if (uiState.isCameraReady) OracleTeal else OracleBorder,
                    border = BorderStroke(3.dp, Color.White.copy(alpha = 0.85f)),
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .semantics {
                            contentDescription = shutterContentDescription
                            role = Role.Button
                        }
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Text(
                            text = "●",
                            color = OracleOnAccent,
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }

                IconButton(
                    onClick = onIncrement,
                    enabled = uiState.circle.diameterCu < CircleGeometry.MAX_DIAMETER_CU &&
                        uiState.scannerState == ScannerState.CAMERA_ACTIVE,
                    modifier = Modifier
                        .size(52.dp)
                        .background(OracleSurface, CircleShape)
                        .border(1.dp, OracleBorder, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = stringResource(R.string.scanner_cd_increase),
                        tint = OracleTextPrimary
                    )
                }
            }
        }
    }
}

@Composable
private fun PermissionRequiredContent(
    permanentlyDenied: Boolean,
    onRequestPermission: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenGallery: () -> Unit,
    onBack: () -> Unit
) {
    DiagnosticGridBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            DiagnosticTopBar(
                title = stringResource(R.string.scanner_title),
                onBack = onBack
            )

            DiagnosticPanel {
                Text(
                    text = stringResource(R.string.camera_permission_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = OracleAmber
                )
                Text(
                    text = if (permanentlyDenied) {
                        stringResource(R.string.camera_permission_denied)
                    } else {
                        stringResource(R.string.camera_permission_rationale)
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = OracleTextPrimary
                )
            }

            if (permanentlyDenied) {
                DiagnosticPrimaryButton(
                    text = stringResource(R.string.camera_permission_open_settings),
                    onClick = onOpenSettings
                )
            } else {
                DiagnosticPrimaryButton(
                    text = stringResource(R.string.camera_permission_grant),
                    onClick = onRequestPermission
                )
            }

            DiagnosticOutlinedButton(
                text = stringResource(R.string.scanner_cd_gallery),
                onClick = onOpenGallery
            )
        }
    }
}

@Composable
private fun CameraErrorContent(
    reason: CameraErrorReason,
    onRetry: () -> Unit,
    onBack: () -> Unit
) {
    val messageRes = when (reason) {
        CameraErrorReason.UNAVAILABLE -> R.string.camera_error_unavailable
        CameraErrorReason.IN_USE -> R.string.camera_error_in_use
        CameraErrorReason.UNSUPPORTED -> R.string.camera_error_unsupported
        CameraErrorReason.INIT_FAILED -> R.string.camera_error_init_failed
        CameraErrorReason.CAPTURE_FAILED -> R.string.camera_error_capture_failed
    }

    DiagnosticGridBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            DiagnosticTopBar(
                title = stringResource(R.string.scanner_title),
                onBack = onBack
            )

            DiagnosticPanel {
                Text(
                    text = stringResource(R.string.camera_error_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = OracleError
                )
                Text(
                    text = stringResource(messageRes),
                    style = MaterialTheme.typography.bodyMedium,
                    color = OracleTextPrimary
                )
            }

            DiagnosticPrimaryButton(
                text = stringResource(R.string.action_retry),
                onClick = onRetry
            )

            DiagnosticOutlinedButton(
                text = stringResource(R.string.action_back),
                onClick = onBack
            )
        }
    }
}
