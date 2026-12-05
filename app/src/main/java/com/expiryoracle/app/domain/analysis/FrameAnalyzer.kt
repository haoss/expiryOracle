package com.expiryoracle.app.domain.analysis

/**
 * Abstraction for analyzing the captured in-memory frame and releasing its buffer.
 */
interface FrameAnalyzer {
    fun analyzeAndReleaseActivePayload(): FrameValidationResult
}
