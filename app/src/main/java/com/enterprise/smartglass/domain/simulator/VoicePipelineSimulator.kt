package com.enterprise.smartglass.domain.simulator

import com.enterprise.smartglass.data.model.VoiceFeatures
import kotlinx.coroutines.delay
import javax.inject.Inject
import kotlin.random.Random

/**
 * Simulates: Mic Array → Fixed Beamformer → SPE Model (GTCRN) → Voice Output → AFE
 */
class VoicePipelineSimulator @Inject constructor() {

    private var cycleCount = 0

    suspend fun extract(): VoiceFeatures {
        val start = System.currentTimeMillis()

        // Fixed Beamformer (100ms)
        delay(100)
        // GTCRN SPE Model (300ms)
        delay(300)
        // Voice → AFE bridge (100ms)
        delay(100)

        cycleCount++

        return VoiceFeatures(
            weakSpeech = Random.nextFloat() > 0.65f,
            confusionScore = clamp(Random.nextFloat() * 0.5f),
            stressInVoice = clamp(0.2f + Random.nextFloat() * 0.5f),
            responseHesitation = clamp(Random.nextFloat() * 0.6f),
            speechClarity = clamp(0.3f + Random.nextFloat() * 0.6f),
            extractionLatencyMs = System.currentTimeMillis() - start
        )
    }

    private fun clamp(v: Float) = v.coerceIn(0f, 1f)
}
