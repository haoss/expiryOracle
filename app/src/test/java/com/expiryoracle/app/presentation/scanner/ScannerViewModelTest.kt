package com.expiryoracle.app.presentation.scanner

import com.expiryoracle.app.core.camera.CameraErrorReason
import com.expiryoracle.app.core.privacy.PrivacyManager
import com.expiryoracle.app.domain.scan.CircleGeometry
import com.expiryoracle.app.domain.scan.ScannerState
import com.expiryoracle.app.testutil.FakeSettingsRepository
import com.expiryoracle.app.testutil.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ScannerViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun permissionDeniedSetsPermissionRequiredAndPermanentFlag() = runTest {
        val viewModel = ScannerViewModel(FakeSettingsRepository(), PrivacyManager())
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect() }

        viewModel.onPermissionRequestResult(granted = false, shouldShowRationale = false)
        assertEquals(ScannerState.CAMERA_PERMISSION_REQUIRED, viewModel.uiState.value.scannerState)
        assertTrue(viewModel.uiState.value.permissionPermanentlyDenied)
    }

    @Test
    fun tryBeginCapturePreventsParallelCaptures() = runTest {
        val viewModel = ScannerViewModel(FakeSettingsRepository(), PrivacyManager())
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect() }

        viewModel.onPermissionEvaluated(true)
        assertFalse(viewModel.tryBeginCapture()) // Camera not ready yet

        viewModel.onCameraReady()
        assertTrue(viewModel.tryBeginCapture())
        assertEquals(ScannerState.CAPTURE_IN_PROGRESS, viewModel.uiState.value.scannerState)
        assertFalse(viewModel.tryBeginCapture()) // Second tap blocked
    }

    @Test
    fun diameterStepReturnsFalseAtBoundaries() = runTest {
        val viewModel = ScannerViewModel(FakeSettingsRepository(), PrivacyManager())
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect() }

        repeat(CircleGeometry.DEFAULT_DIAMETER_CU - CircleGeometry.MIN_DIAMETER_CU) {
            assertTrue(viewModel.onDecrementDiameter())
        }
        assertEquals(CircleGeometry.MIN_DIAMETER_CU, viewModel.uiState.value.circle.diameterCu)
        assertFalse(viewModel.onDecrementDiameter())
    }

    @Test
    fun returningFromOutdatedImagePreservesSelectedDiameter() = runTest {
        val viewModel = ScannerViewModel(FakeSettingsRepository(), PrivacyManager())
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect() }

        viewModel.onPermissionEvaluated(true)
        viewModel.onIncrementDiameter()
        viewModel.onIncrementDiameter()
        assertEquals(42, viewModel.uiState.value.circle.diameterCu)

        viewModel.onOpenOutdatedImage()
        assertEquals(ScannerState.OUTDATED_IMAGE_NOTICE, viewModel.uiState.value.scannerState)

        viewModel.onPermissionEvaluated(true)
        assertEquals(ScannerState.CAMERA_ACTIVE, viewModel.uiState.value.scannerState)
        assertEquals(42, viewModel.uiState.value.circle.diameterCu)
    }

    @Test
    fun cameraErrorTransitionsToErrorAndRetryRestoresActive() = runTest {
        val viewModel = ScannerViewModel(FakeSettingsRepository(), PrivacyManager())
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect() }

        viewModel.onPermissionEvaluated(true)
        viewModel.onCameraError(CameraErrorReason.IN_USE)
        assertEquals(ScannerState.ERROR, viewModel.uiState.value.scannerState)
        assertEquals(CameraErrorReason.IN_USE, viewModel.uiState.value.errorReason)

        viewModel.onRetryCamera(permissionGranted = true)
        assertEquals(ScannerState.CAMERA_ACTIVE, viewModel.uiState.value.scannerState)
    }

    @Test
    fun captureSuccessAndFailureAndResetBehaveCorrectly() = runTest {
        val viewModel = ScannerViewModel(FakeSettingsRepository(), PrivacyManager())
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect() }

        viewModel.onPermissionEvaluated(true)
        viewModel.onCameraReady()
        assertTrue(viewModel.tryBeginCapture())
        assertTrue(viewModel.onCaptureSucceeded())
        assertEquals(ScannerState.ANALYZING, viewModel.uiState.value.scannerState)

        // Second onCaptureSucceeded outside CAPTURE_IN_PROGRESS returns false
        assertFalse(viewModel.onCaptureSucceeded())

        viewModel.resetSession()
        assertEquals(ScannerState.READY, viewModel.uiState.value.scannerState)
        assertEquals(CircleGeometry.DEFAULT_DIAMETER_CU, viewModel.uiState.value.circle.diameterCu)

        viewModel.onPermissionEvaluated(true)
        viewModel.onCameraReady()
        assertTrue(viewModel.tryBeginCapture())
        viewModel.onCaptureFailed(CameraErrorReason.CAPTURE_FAILED)
        assertEquals(ScannerState.ERROR, viewModel.uiState.value.scannerState)
        assertEquals(CameraErrorReason.CAPTURE_FAILED, viewModel.uiState.value.errorReason)
    }

    @Test
    fun onPausedDuringCaptureCancelsCaptureAndResetsCameraReady() = runTest {
        val viewModel = ScannerViewModel(FakeSettingsRepository(), PrivacyManager())
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect() }

        viewModel.onPermissionEvaluated(true)
        viewModel.onCameraReady()
        assertTrue(viewModel.tryBeginCapture())

        viewModel.onPaused()
        assertEquals(ScannerState.CAMERA_ACTIVE, viewModel.uiState.value.scannerState)
        assertFalse(viewModel.uiState.value.isCameraReady)
        assertFalse(viewModel.uiState.value.showCaptureFlash)
        assertFalse(viewModel.onCaptureSucceeded())
    }

    @Test
    fun returningFromAnalysisWithUnstableSignalRestartsCamera() = runTest {
        val viewModel = ScannerViewModel(FakeSettingsRepository(), PrivacyManager())
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect() }

        viewModel.onPermissionEvaluated(true)
        viewModel.onCameraReady()
        assertTrue(viewModel.tryBeginCapture())
        assertTrue(viewModel.onCaptureSucceeded())
        viewModel.onPaused()

        assertTrue(viewModel.onReturnedFromAnalysis(permissionGranted = true, unstableSignal = true))
        val state = viewModel.uiState.value
        assertEquals(ScannerState.CAMERA_ACTIVE, state.scannerState)
        assertTrue(state.showUnstableSignalNotice)

        // The camera reports ready again, so the shutter works.
        viewModel.onCameraReady()
        assertTrue(viewModel.tryBeginCapture())
    }

    @Test
    fun returningFromAnalysisIsIgnoredOutsideAnalysis() = runTest {
        val viewModel = ScannerViewModel(FakeSettingsRepository(), PrivacyManager())
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect() }

        viewModel.onPermissionEvaluated(true)
        assertFalse(viewModel.onReturnedFromAnalysis(permissionGranted = true, unstableSignal = true))
        assertFalse(viewModel.uiState.value.showUnstableSignalNotice)
    }
}
