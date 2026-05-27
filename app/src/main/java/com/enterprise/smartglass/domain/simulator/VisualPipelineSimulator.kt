package com.enterprise.smartglass.domain.simulator

import com.enterprise.smartglass.data.model.VisualFeatures
import kotlinx.coroutines.delay
import javax.inject.Inject
import kotlin.random.Random

/**
 * Simulates: Camera → MediaPipe Holistic → Mini Exception Model → VisNet → Triage Features
 * All delays simulate real pipeline latency.
 */
class VisualPipelineSimulator @Inject constructor() {

    private var cycleCount = 0

    suspend fun extract(): VisualFeatures {
        val start = System.currentTimeMillis()

        // Simulate MediaPipe Holistic (300ms)
        delay(300)
        // Simulate Mini Exception Model (200ms)
        delay(200)
        // Simulate VisNet inference (200ms)
        delay(200)

        cycleCount++
        val trend = (cycleCount % 6).toFloat() / 5f   // oscillate over cycles for demo realism

        return VisualFeatures(
            postureScore = clamp(0.35f + Random.nextFloat() * 0.4f + trend * 0.1f),
            facialStressScore = clamp(0.25f + Random.nextFloat() * 0.5f),
            breathingDifficulty = clamp(0.1f + Random.nextFloat() * 0.6f + trend * 0.15f),
            bodyImbalance = clamp(Random.nextFloat() * 0.5f),
            fatigueLevel = clamp(0.3f + Random.nextFloat() * 0.4f),
            extractionLatencyMs = System.currentTimeMillis() - start
        )
    }

    private fun clamp(v: Float) = v.coerceIn(0f, 1f)
}
