package com.expiryoracle.app.domain.scan

/**
 * Explicit state machine for the diagnostic scanner flow.
 * Transitions happen only in response to user actions or operation outcomes.
 */
enum class ScannerState {
    READY,
    OUTDATED_IMAGE_NOTICE,
    CAMERA_PERMISSION_REQUIRED,
    CAMERA_ACTIVE,
    CAPTURE_IN_PROGRESS,
    ANALYZING,
    RESULT,
    ERROR
}
