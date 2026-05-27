package com.enterprise.smartglass.domain.simulator

import com.enterprise.smartglass.data.model.AudioFeatures
import kotlinx.coroutines.delay
import javax.inject.Inject
import kotlin.random.Random

/**
 * Simulates: Environmental Audio → Noise Isolation → AFE Processing → Triage Features
 */
class AudioPipelineSimulator @Inject constructor() {

    private var cycleCount = 0

    suspend fun extract(): AudioFeatures {
        val start = System.currentTimeMillis()

        // Noise isolation (150ms)
        delay(150)
        // AFE processing (250ms)
        delay(250)

        cycleCount++

        return AudioFeatures(
            coughDetected = Random.nextFloat() > 0.6f,
            breathingStressScore = clamp(0.2f + Random.nextFloat() * 0.6f),
            respiratoryInstability = clamp(Random.nextFloat() * 0.7f),
            ambientEmergencyCues = Random.nextFloat() > 0.8f,
            noiseLevel = clamp(0.1f + Random.nextFloat() * 0.5f),
            extractionLatencyMs = System.currentTimeMillis() - start
        )
    }

    private fun clamp(v: Float) = v.coerceIn(0f, 1f)
}
