package com.expiryoracle.app.presentation.scanner

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.expiryoracle.app.core.camera.CameraErrorReason
import com.expiryoracle.app.core.privacy.PrivacyManager
import com.expiryoracle.app.domain.scan.CircleGeometry
import com.expiryoracle.app.domain.scan.ScannerState
import com.expiryoracle.app.domain.settings.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

data class ScannerUiState(
    val scannerState: ScannerState = ScannerState.READY,
    val circle: CircleGeometry = CircleGeometry(),
    val isCameraReady: Boolean = false,
    val showCaptureFlash: Boolean = false,
    val showUnstableSignalNotice: Boolean = false,
    val errorReason: CameraErrorReason? = null,
    val permissionPermanentlyDenied: Boolean = false,
    val hapticsEnabled: Boolean = true
)

class ScannerViewModel(
    settingsRepository: SettingsRepository,
    private val privacyManager: PrivacyManager
) : ViewModel() {

    private val internalState = MutableStateFlow(ScannerUiState())

    val uiState: StateFlow<ScannerUiState> = combine(
        internalState,
        settingsRepository.settingsFlow
    ) { state, settings ->
        state.copy(hapticsEnabled = settings.hapticsEnabled)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ScannerUiState()
    )

    fun onPermissionEvaluated(granted: Boolean) {
        internalState.update { current ->
            if (granted) {
                current.copy(
                    scannerState = ScannerState.CAMERA_ACTIVE,
                    permissionPermanentlyDenied = false,
                    errorReason = null
                )
            } else {
                current.copy(
                    scannerState = ScannerState.CAMERA_PERMISSION_REQUIRED,
                    isCameraReady = false
                )
            }
        }
    }

    fun onPermissionRequestResult(granted: Boolean, shouldShowRationale: Boolean) {
        internalState.update { current ->
            if (granted) {
                current.copy(
                    scannerState = ScannerState.CAMERA_ACTIVE,
                    permissionPermanentlyDenied = false,
                    errorReason = null
                )
            } else {
                current.copy(
                    scannerState = ScannerState.CAMERA_PERMISSION_REQUIRED,
                    permissionPermanentlyDenied = !shouldShowRationale,
                    isCameraReady = false
                )
            }
        }
    }

    fun onCameraReady() {
        internalState.update { current ->
            if (current.scannerState == ScannerState.CAMERA_ACTIVE) {
                current.copy(isCameraReady = true, errorReason = null)
            } else {
                current
            }
        }
    }

    fun onCameraError(reason: CameraErrorReason) {
        privacyManager.clearActivePayload()
        internalState.update { current ->
            current.copy(
                scannerState = ScannerState.ERROR,
                isCameraReady = false,
                showCaptureFlash = false,
                errorReason = reason
            )
        }
    }

    fun onRetryCamera(permissionGranted: Boolean) {
        internalState.update { current ->
            current.copy(
                scannerState = if (permissionGranted) {
                    ScannerState.CAMERA_ACTIVE
                } else {
                    ScannerState.CAMERA_PERMISSION_REQUIRED
                },
                isCameraReady = false,
                showCaptureFlash = false,
                errorReason = null
            )
        }
    }

    fun onMoveCircle(deltaX: Float, deltaY: Float, previewW: Float, previewH: Float) {
        internalState.update { current ->
            current.copy(
                circle = current.circle.movedByPx(deltaX, deltaY, previewW, previewH)
            )
        }
    }

    fun onResizeCircle(targetRadiusPx: Float, previewW: Float, previewH: Float) {
        internalState.update { current ->
            current.copy(
                circle = current.circle.resizedToRadiusPx(targetRadiusPx, previewW, previewH)
            )
        }
    }

    /**
     * Increments diameter by 1 CU. Returns true if the value changed (used to gate haptics).
     */
    fun onIncrementDiameter(): Boolean {
        val before = internalState.value.circle.diameterCu
        val updated = internalState.value.circle.incrementDiameter()
        if (updated.diameterCu == before) return false
        internalState.update { it.copy(circle = updated) }
        return true
    }

    /**
     * Decrements diameter by 1 CU. Returns true if the value changed (used to gate haptics).
     */
    fun onDecrementDiameter(): Boolean {
        val before = internalState.value.circle.diameterCu
        val updated = internalState.value.circle.decrementDiameter()
        if (updated.diameterCu == before) return false
        internalState.update { it.copy(circle = updated) }
        return true
    }

    /**
     * Guards against parallel captures on rapid shutter taps.
     */
    fun tryBeginCapture(): Boolean {
        val current = internalState.value
        if (current.scannerState != ScannerState.CAMERA_ACTIVE || !current.isCameraReady) {
            return false
        }
        internalState.update {
            it.copy(
                scannerState = ScannerState.CAPTURE_IN_PROGRESS,
                showCaptureFlash = true,
                showUnstableSignalNotice = false
            )
        }
        return true
    }

    /**
     * The scanner is visible again while still marked ANALYZING. This happens when
     * analysis rejects the frame so quickly (e.g. a dark table) that the scanner never
     * left the screen, so its start-up code did not run again. Restart the camera and
     * show the unstable-signal notice if analysis sent us back for that reason.
     * Returns true if the state was changed.
     */
    fun onReturnedFromAnalysis(permissionGranted: Boolean, unstableSignal: Boolean): Boolean {
        if (internalState.value.scannerState != ScannerState.ANALYZING) return false
        internalState.update {
            it.copy(
                scannerState = if (permissionGranted) {
                    ScannerState.CAMERA_ACTIVE
                } else {
                    ScannerState.CAMERA_PERMISSION_REQUIRED
                },
                isCameraReady = false,
                showCaptureFlash = false,
                showUnstableSignalNotice = unstableSignal || it.showUnstableSignalNotice
            )
        }
        return true
    }

    fun onUnstableSignalReturned() {
        internalState.update {
            it.copy(showUnstableSignalNotice = true)
        }
    }

    fun dismissUnstableSignalNotice() {
        internalState.update {
            it.copy(showUnstableSignalNotice = false)
        }
    }

    fun onCaptureSucceeded(): Boolean {
        if (internalState.value.scannerState != ScannerState.CAPTURE_IN_PROGRESS) {
            privacyManager.clearActivePayload()
            return false
        }
        internalState.update {
            it.copy(
                scannerState = ScannerState.ANALYZING,
                showCaptureFlash = false
            )
        }
        return true
    }

    fun onCaptureFailed(reason: CameraErrorReason) {
        if (internalState.value.scannerState != ScannerState.CAPTURE_IN_PROGRESS) {
            return
        }
        privacyManager.clearActivePayload()
        internalState.update {
            it.copy(
                scannerState = ScannerState.ERROR,
                showCaptureFlash = false,
                isCameraReady = false,
                errorReason = reason
            )
        }
    }

    fun onOpenOutdatedImage() {
        privacyManager.clearActivePayload()
        internalState.update {
            it.copy(
                scannerState = ScannerState.OUTDATED_IMAGE_NOTICE,
                isCameraReady = false,
                showCaptureFlash = false
            )
        }
    }

    fun onPaused() {
        internalState.update { current ->
            if (current.scannerState == ScannerState.CAPTURE_IN_PROGRESS) {
                privacyManager.clearActivePayload()
                current.copy(
                    scannerState = ScannerState.CAMERA_ACTIVE,
                    isCameraReady = false,
                    showCaptureFlash = false
                )
            } else {
                current.copy(isCameraReady = false)
            }
        }
    }

    fun resetSession() {
        privacyManager.clearActivePayload()
        internalState.value = ScannerUiState()
    }
}
