package com.enterprise.smartglass.domain.simulator

import com.enterprise.smartglass.data.model.TriageFeatures
import kotlinx.coroutines.delay
import javax.inject.Inject

/**
 * Simulates: TriageFeatures → Medical Prompt Builder → Medical LLM input
 */
class PromptingEngineSimulator @Inject constructor() {

    suspend fun buildPrompt(features: TriageFeatures): String {
        // Simulate prompt construction latency (1200ms)
        delay(1200)

        val visual = features.visual
        val audio = features.audio
        val voice = features.voice

        return buildString {
            appendLine("[MEDICAL TRIAGE PROMPT v3.2]")
            appendLine("VISUAL_FEATURES:")
            appendLine("  posture_score=${visual.postureScore.fmt()}")
            appendLine("  facial_stress=${visual.facialStressScore.fmt()}")
            appendLine("  breathing_difficulty=${visual.breathingDifficulty.fmt()}")
            appendLine("  body_imbalance=${visual.bodyImbalance.fmt()}")
            appendLine("  fatigue_level=${visual.fatigueLevel.fmt()}")
            appendLine("AUDIO_FEATURES:")
            appendLine("  cough_detected=${audio.coughDetected}")
            appendLine("  breathing_stress=${audio.breathingStressScore.fmt()}")
            appendLine("  respiratory_instability=${audio.respiratoryInstability.fmt()}")
            appendLine("  emergency_cues=${audio.ambientEmergencyCues}")
            appendLine("VOICE_FEATURES:")
            appendLine("  weak_speech=${voice.weakSpeech}")
            appendLine("  confusion_score=${voice.confusionScore.fmt()}")
            appendLine("  stress_in_voice=${voice.stressInVoice.fmt()}")
            appendLine("  response_hesitation=${voice.responseHesitation.fmt()}")
            appendLine("[END_PROMPT]")
        }
    }

    private fun Float.fmt() = "%.3f".format(this)
}
