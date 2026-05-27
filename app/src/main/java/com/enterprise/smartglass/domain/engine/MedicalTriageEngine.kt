package com.enterprise.smartglass.domain.engine

import com.enterprise.smartglass.data.model.*
import com.enterprise.smartglass.domain.ai.AiInput
import com.enterprise.smartglass.domain.ai.AiOrchestratorEngine
import com.enterprise.smartglass.domain.simulator.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MedicalTriageEngine @Inject constructor(
    private val visualSim: VisualPipelineSimulator,
    private val audioSim: AudioPipelineSimulator,
    private val voiceSim: VoicePipelineSimulator,
    private val promptingEngine: PromptingEngineSimulator,
    private val llmSim: MedicalLlmSimulator,
    private val aiOrchestrator: AiOrchestratorEngine
) : RuntimeEngine {

    private val _state = MutableStateFlow(SessionState())
    override val state: StateFlow<SessionState> = _state.asStateFlow()

    private var engineScope: CoroutineScope? = null
    private var sessionStartTime = 0L
    private val usedQuestionIds = mutableSetOf<String>()
    private var totalCycles = 0
    private var latencyAccum = 0L

    override fun isRunning(): Boolean = _state.value.isRunning

    override suspend fun start() {
        if (_state.value.isRunning) return

        val sessionId = "SGT-${UUID.randomUUID().toString().take(8).uppercase()}"
        sessionStartTime = System.currentTimeMillis()
        usedQuestionIds.clear()
        totalCycles = 0
        latencyAccum = 0L
        llmSim.assignScenario()

        engineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

        _state.update {
            SessionState(
                sessionId = sessionId,
                isRunning = true,
                glassesConnected = true,
                currentStage = AnalysisStage.IDLE,
                pipelineStages = buildInitialPipelineStages()
            )
        }

        log("ENGINE", "Session started: $sessionId", LogLevel.SUCCESS)
        log("SENSOR", "Smart glasses connected via BLE + WiFi", LogLevel.INFO)
        log("SENSOR", "Camera feed active | Mic array armed", LogLevel.INFO)

        engineScope?.launch { runSensorSimulation() }
        engineScope?.launch { runAnalysisLoop() }
        engineScope?.launch { runUptimeTicker() }
    }

    override suspend fun stop() {
        log("ENGINE", "Session terminated by operator", LogLevel.WARN)
        engineScope?.cancel()
        engineScope = null
        _state.update { it.copy(isRunning = false, currentStage = AnalysisStage.IDLE) }
    }

    // ─── Sensor Simulation ────────────────────────────────────────────────────

    private suspend fun runSensorSimulation() {
        while (_state.value.isRunning) {
            val sessionId = _state.value.sessionId
            _state.update { s ->
                s.copy(
                    sensor = SensorPayload(
                        sessionId = sessionId,
                        cameraActive = true,
                        micActive = true,
                        bluetoothConnected = true,
                        wifiConnected = true,
                        locationAvailable = true,
                        signalStrength = (75..98).random()
                    )
                )
            }
            delay(2000)
        }
    }

    // ─── Uptime Ticker ────────────────────────────────────────────────────────

    private suspend fun runUptimeTicker() {
        while (_state.value.isRunning) {
            val uptime = System.currentTimeMillis() - sessionStartTime
            _state.update { s ->
                s.copy(
                    telemetry = s.telemetry.copy(uptimeMs = uptime)
                )
            }
            delay(500)
        }
    }

    // ─── Main Analysis Loop ───────────────────────────────────────────────────

    private suspend fun runAnalysisLoop() {
        // Brief boot delay
        delay(1500)
        log("ENGINE", "Runtime analysis loop initialized", LogLevel.INFO)

        var loopCount = 0

        while (_state.value.isRunning) {
            val cycleStart = System.currentTimeMillis()

            // ── Stage: Ingesting Sensors ─────────────────────────────────────
            setStage(AnalysisStage.INGESTING_SENSORS)
            log("SENSOR", "Ingesting multimodal sensor payload", LogLevel.INFO)
            delay(400)

            // ── Stage: Parallel Feature Extraction ───────────────────────────
            log("VFE", "Starting Visual Feature Extraction (MediaPipe → VisNet)", LogLevel.INFO)
            log("AFE", "Starting Audio Feature Extraction (Noise Isolation → AFE)", LogLevel.INFO)
            log("PVE", "Starting Patient Voice Extraction (Beamformer → GTCRN)", LogLevel.INFO)

            setStage(AnalysisStage.EXTRACTING_VISUAL)

            // Run VFE, AFE, PVE in PARALLEL
            val (vfe, afe, pve) = coroutineScope {
                val vfeDeferred = async { visualSim.extract() }
                val afeDeferred = async { audioSim.extract() }
                val pveDeferred = async { voiceSim.extract() }
                Triple(vfeDeferred.await(), afeDeferred.await(), pveDeferred.await())
            }

            _state.update { s ->
                s.copy(
                    visualFeatures = vfe,
                    audioFeatures = afe,
                    voiceFeatures = pve
                )
            }
            updatePipelineStage("VFE", isComplete = true, latencyMs = vfe.extractionLatencyMs)
            updatePipelineStage("AFE", isComplete = true, latencyMs = afe.extractionLatencyMs)
            updatePipelineStage("PVE", isComplete = true, latencyMs = pve.extractionLatencyMs)

            log("VFE", "Complete — posture=${vfe.postureScore.fmt()}, stress=${vfe.facialStressScore.fmt()}, breathing=${vfe.breathingDifficulty.fmt()}", LogLevel.SUCCESS)
            log("AFE", "Complete — cough=${afe.coughDetected}, breathing_stress=${afe.breathingStressScore.fmt()}", LogLevel.SUCCESS)
            log("PVE", "Complete — clarity=${pve.speechClarity.fmt()}, confusion=${pve.confusionScore.fmt()}", LogLevel.SUCCESS)

            // ── Stage: Aggregate Features ─────────────────────────────────────
            setStage(AnalysisStage.AGGREGATING_FEATURES)
            log("AGGREGATOR", "Merging VFE + AFE + PVE into TriageFeatures", LogLevel.INFO)
            delay(300)

            val triageFeatures = TriageFeatures(visual = vfe, audio = afe, voice = pve)
            _state.update { s -> s.copy(triageFeatures = triageFeatures) }
            updatePipelineStage("AGGREGATOR", isComplete = true, latencyMs = 300)

            // ── Stage: Prompting Engine ───────────────────────────────────────
            setStage(AnalysisStage.PROMPTING_ENGINE)
            updatePipelineStage("PROMPTING", isActive = true)
            log("PROMPT", "Constructing medical reasoning prompt...", LogLevel.INFO)

            val prompt = promptingEngine.buildPrompt(triageFeatures)
            updatePipelineStage("PROMPTING", isComplete = true, latencyMs = 1200)
            log("PROMPT", "Prompt constructed (${prompt.length} tokens)", LogLevel.SUCCESS)

            // ── Stage: LLM Reasoning ──────────────────────────────────────────
            setStage(AnalysisStage.LLM_REASONING)
            updatePipelineStage("LLM", isActive = true)
            log("LLM", "Medical LLM inference in progress...", LogLevel.INFO)

            // Trigger the multi-model orchestration platform simultaneously
            engineScope?.launch {
                aiOrchestrator.broadcastInference(AiInput.Text(prompt))
            }

            val conclusion = llmSim.reason(prompt, loopCount)
            _state.update { s ->
                s.copy(
                    conclusion = conclusion,
                    telemetry = s.telemetry.copy(
                        llmLatencyMs = conclusion.llmLatencyMs,
                        vfeLatencyMs = vfe.extractionLatencyMs,
                        afeLatencyMs = afe.extractionLatencyMs,
                        pveLatencyMs = pve.extractionLatencyMs
                    )
                )
            }
            updatePipelineStage("LLM", isComplete = true, latencyMs = conclusion.llmLatencyMs)
            log("LLM", "Inference complete — ${conclusion.disease.label} | ${conclusion.criticality.label} | ${conclusion.confidencePercent}%", LogLevel.SUCCESS)

            // ── Stage: Evaluate Confidence ────────────────────────────────────
            setStage(AnalysisStage.EVALUATING_CONFIDENCE)
            delay(200)

            when (conclusion.confidenceCategory) {
                ConfidenceCategory.CONFIDENT -> {
                    log("TRIAGE", "Confidence SUFFICIENT (${conclusion.confidencePercent}%) — finalizing diagnosis", LogLevel.SUCCESS)
                    setStage(AnalysisStage.FINALIZING)
                    delay(400)
                    finalize(conclusion, cycleStart)
                    // After finalize, pause then restart
                    delay(8000)
                    loopCount = 0
                    llmSim.assignScenario()
                    usedQuestionIds.clear()
                    resetPipelineStages()
                    log("ENGINE", "Starting new triage session...", LogLevel.INFO)
                }

                ConfidenceCategory.UNCERTAIN, ConfidenceCategory.INSUFFICIENT -> {
                    val label = if (conclusion.confidenceCategory == ConfidenceCategory.UNCERTAIN) "UNCERTAIN" else "INSUFFICIENT"
                    log("TRIAGE", "Confidence $label (${conclusion.confidencePercent}%) — initiating follow-up", LogLevel.WARN)
                    setStage(AnalysisStage.GENERATING_QUESTION)

                    val question = llmSim.getNextQuestion(usedQuestionIds)
                    usedQuestionIds.add(question.id)
                    _state.update { s -> s.copy(currentQuestion = question, questionCount = s.questionCount + 1) }

                    log("TTS", "Sending question to glasses: \"${question.text}\"", LogLevel.INFO)
                    setStage(AnalysisStage.AWAITING_RESPONSE)
                    _state.update { s -> s.copy(ttsActive = true) }

                    // Simulate TTS + patient response time
                    delay(2500)
                    _state.update { s -> s.copy(ttsActive = false, patientResponding = true) }
                    delay(2000)

                    log("PATIENT", "Response received: \"${question.simulatedResponse}\"", LogLevel.INFO)
                    _state.update { s -> s.copy(patientResponding = false) }
                    delay(500)

                    loopCount++
                    resetPipelineStages()
                    log("ENGINE", "Re-analysis triggered with enriched data (loop #$loopCount)", LogLevel.INFO)
                }
            }

            totalCycles++
            val cycleLatency = System.currentTimeMillis() - cycleStart
            latencyAccum += cycleLatency
            _state.update { s ->
                s.copy(
                    analysisLoopCount = loopCount,
                    telemetry = s.telemetry.copy(
                        totalCycles = totalCycles,
                        lastCycleLatencyMs = cycleLatency,
                        averageLatencyMs = if (totalCycles > 0) latencyAccum / totalCycles else 0L
                    )
                )
            }
        }
    }

    // ─── Finalize ─────────────────────────────────────────────────────────────

    private suspend fun finalize(conclusion: MedicalConclusion, cycleStart: Long) {
        setStage(AnalysisStage.COMPLETE)
        log("TRIAGE", "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━", LogLevel.SUCCESS)
        log("TRIAGE", "FINAL DIAGNOSIS: ${conclusion.disease.label}", LogLevel.SUCCESS)
        log("TRIAGE", "DEPARTMENT: ${conclusion.department.label}", LogLevel.SUCCESS)
        log("TRIAGE", "CRITICALITY: ${conclusion.criticality.label}", LogLevel.SUCCESS)
        log("TRIAGE", "CONFIDENCE: ${conclusion.confidencePercent}%", LogLevel.SUCCESS)
        log("TRIAGE", "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━", LogLevel.SUCCESS)
    }

    // ─── Helpers ──────────────────────────────────────────────────────────────

    private fun setStage(stage: AnalysisStage) {
        _state.update { it.copy(currentStage = stage) }
    }

    private fun log(tag: String, message: String, level: LogLevel = LogLevel.INFO) {
        val entry = RuntimeLogEntry(tag = tag, message = message, level = level)
        _state.update { s ->
            val updated = (s.logs + entry).takeLast(120)
            s.copy(logs = updated)
        }
    }

    private fun buildInitialPipelineStages() = listOf(
        PipelineStageStatus("CAMERA"),
        PipelineStageStatus("MEDIAPIPE"),
        PipelineStageStatus("MINI_EXCEPTION"),
        PipelineStageStatus("VISNET"),
        PipelineStageStatus("VFE"),
        PipelineStageStatus("AFE"),
        PipelineStageStatus("PVE"),
        PipelineStageStatus("AGGREGATOR"),
        PipelineStageStatus("PROMPTING"),
        PipelineStageStatus("LLM")
    )

    private fun resetPipelineStages() {
        _state.update { s ->
            s.copy(pipelineStages = buildInitialPipelineStages())
        }
    }

    private fun updatePipelineStage(name: String, isActive: Boolean = false, isComplete: Boolean = false, latencyMs: Long = 0L) {
        _state.update { s ->
            val updated = s.pipelineStages.map { stage ->
                if (stage.stage == name) stage.copy(isActive = isActive, isComplete = isComplete, latencyMs = latencyMs)
                else stage
            }
            s.copy(pipelineStages = updated)
        }
    }

    private fun Float.fmt() = "%.2f".format(this)
}
