package com.enterprise.smartglass.data.model

import androidx.compose.ui.graphics.Color

// ─── Sensor & Input Models ────────────────────────────────────────────────────

data class SensorPayload(
    val sessionId: String,
    val timestamp: Long = System.currentTimeMillis(),
    val cameraActive: Boolean = false,
    val micActive: Boolean = false,
    val bluetoothConnected: Boolean = false,
    val wifiConnected: Boolean = false,
    val locationAvailable: Boolean = false,
    val signalStrength: Int = 0  // 0–100
)

// ─── Feature Extraction Models ────────────────────────────────────────────────

data class VisualFeatures(
    val postureScore: Float = 0f,        // 0-1
    val facialStressScore: Float = 0f,   // 0-1
    val breathingDifficulty: Float = 0f, // 0-1
    val bodyImbalance: Float = 0f,       // 0-1
    val fatigueLevel: Float = 0f,        // 0-1
    val extractionLatencyMs: Long = 0L
)

data class AudioFeatures(
    val coughDetected: Boolean = false,
    val breathingStressScore: Float = 0f,   // 0-1
    val respiratoryInstability: Float = 0f, // 0-1
    val ambientEmergencyCues: Boolean = false,
    val noiseLevel: Float = 0f,
    val extractionLatencyMs: Long = 0L
)

data class VoiceFeatures(
    val weakSpeech: Boolean = false,
    val confusionScore: Float = 0f,     // 0-1
    val stressInVoice: Float = 0f,      // 0-1
    val responseHesitation: Float = 0f, // 0-1
    val speechClarity: Float = 0f,      // 0-1
    val extractionLatencyMs: Long = 0L
)

data class TriageFeatures(
    val visual: VisualFeatures,
    val audio: AudioFeatures,
    val voice: VoiceFeatures,
    val aggregationTimestamp: Long = System.currentTimeMillis()
)

// ─── AI / LLM Output Models ───────────────────────────────────────────────────

enum class ConfidenceCategory { CONFIDENT, UNCERTAIN, INSUFFICIENT }

enum class Criticality(val label: String, val colorHex: Long) {
    LOW("Low", 0xFF00E5FF),
    MODERATE("Moderate", 0xFFFFD600),
    HIGH("High", 0xFFFF6D00),
    CRITICAL("Critical", 0xFFFF1744);
}

enum class Department(val label: String) {
    CARDIOLOGY("Cardiology"),
    NEUROLOGY("Neurology"),
    PULMONOLOGY("Pulmonology"),
    GENERAL_MEDICINE("General Medicine"),
    EMERGENCY("Emergency"),
    ORTHOPEDICS("Orthopedics")
}

enum class Disease(val label: String) {
    RESPIRATORY_DISTRESS("Respiratory Distress"),
    STROKE_SUSPICION("Stroke Suspicion"),
    CARDIAC_IRREGULARITY("Cardiac Irregularity"),
    DEHYDRATION("Dehydration"),
    FATIGUE_SYNDROME("Fatigue Syndrome"),
    ANXIETY_EPISODE("Anxiety Episode")
}

data class MedicalConclusion(
    val disease: Disease,
    val department: Department,
    val criticality: Criticality,
    val confidencePercent: Int,          // 0–100
    val confidenceCategory: ConfidenceCategory,
    val recommendation: String,
    val reasoningSummary: String,
    val llmLatencyMs: Long = 0L
)

data class DynamicQuestion(
    val id: String,
    val text: String,
    val category: String,               // e.g. "Cardiac", "Respiratory"
    val simulatedResponse: String       // Pre-baked patient response for demo
)

// ─── Runtime / Telemetry Models ───────────────────────────────────────────────

data class RuntimeTelemetry(
    val uptimeMs: Long = 0L,
    val totalCycles: Int = 0,
    val averageLatencyMs: Long = 0L,
    val lastCycleLatencyMs: Long = 0L,
    val vfeLatencyMs: Long = 0L,
    val afeLatencyMs: Long = 0L,
    val pveLatencyMs: Long = 0L,
    val llmLatencyMs: Long = 0L
)

data class RuntimeLogEntry(
    val timestamp: Long = System.currentTimeMillis(),
    val tag: String,
    val message: String,
    val level: LogLevel = LogLevel.INFO
)

enum class LogLevel { DEBUG, INFO, WARN, ERROR, SUCCESS }

// ─── Session State Machine ────────────────────────────────────────────────────

enum class AnalysisStage {
    IDLE,
    INGESTING_SENSORS,
    EXTRACTING_VISUAL,
    EXTRACTING_AUDIO,
    EXTRACTING_VOICE,
    AGGREGATING_FEATURES,
    PROMPTING_ENGINE,
    LLM_REASONING,
    EVALUATING_CONFIDENCE,
    GENERATING_QUESTION,
    AWAITING_RESPONSE,
    FINALIZING,
    COMPLETE
}

data class PipelineStageStatus(
    val stage: String,
    val isActive: Boolean = false,
    val isComplete: Boolean = false,
    val latencyMs: Long = 0L
)

data class SessionState(
    val sessionId: String = "",
    val isRunning: Boolean = false,
    val currentStage: AnalysisStage = AnalysisStage.IDLE,
    val sensor: SensorPayload? = null,
    val visualFeatures: VisualFeatures? = null,
    val audioFeatures: AudioFeatures? = null,
    val voiceFeatures: VoiceFeatures? = null,
    val triageFeatures: TriageFeatures? = null,
    val conclusion: MedicalConclusion? = null,
    val currentQuestion: DynamicQuestion? = null,
    val questionCount: Int = 0,
    val telemetry: RuntimeTelemetry = RuntimeTelemetry(),
    val logs: List<RuntimeLogEntry> = emptyList<RuntimeLogEntry>(),
    val pipelineStages: List<PipelineStageStatus> = emptyList<PipelineStageStatus>(),
    val glassesConnected: Boolean = false,
    val analysisLoopCount: Int = 0,
    val ttsActive: Boolean = false,
    val patientResponding: Boolean = false
)
