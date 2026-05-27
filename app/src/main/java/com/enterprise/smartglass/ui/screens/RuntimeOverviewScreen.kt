package com.enterprise.smartglass.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.enterprise.smartglass.data.model.AnalysisStage
import com.enterprise.smartglass.data.model.SessionState
import com.enterprise.smartglass.ui.components.*
import com.enterprise.smartglass.ui.theme.MedColors

@Composable
fun RuntimeOverviewScreen(state: SessionState) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MedColors.Background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Session Header
        NeonCard(accentColor = MedColors.NeonCyan) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    SectionHeader("SESSION RUNTIME", MedColors.NeonCyan, active = state.isRunning)
                    Spacer(Modifier.height(4.dp))
                    if (state.sessionId.isNotEmpty()) {
                        MonoLabel("SESSION ID: ${state.sessionId}", MedColors.TextSecondary, 10.sp)
                    }
                }
                StatusBadge(
                    label = if (state.isRunning) "ACTIVE" else "IDLE",
                    color = if (state.isRunning) MedColors.NeonGreen else MedColors.TextMuted,
                    active = state.isRunning
                )
            }
            Spacer(Modifier.height(12.dp))
            NeonDivider()
            Spacer(Modifier.height(12.dp))
            MetricRow("Uptime", formatUptime(state.telemetry.uptimeMs), MedColors.NeonGreen)
            Spacer(Modifier.height(6.dp))
            MetricRow("Analysis Cycles", "${state.telemetry.totalCycles}", MedColors.NeonCyan)
            Spacer(Modifier.height(6.dp))
            MetricRow("Avg Cycle Latency", "${state.telemetry.averageLatencyMs}ms", MedColors.NeonYellow)
            Spacer(Modifier.height(6.dp))
            MetricRow("Last Cycle Latency", "${state.telemetry.lastCycleLatencyMs}ms", MedColors.NeonCyan)
            Spacer(Modifier.height(6.dp))
            MetricRow("Question Loop Count", "${state.analysisLoopCount}", MedColors.NeonPurple)
        }

        // Glasses + Connectivity
        NeonCard(accentColor = MedColors.NeonBlue) {
            SectionHeader("SMART GLASS NODE", MedColors.NeonBlue, active = state.glassesConnected)
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ConnStatusChip("BLE", state.sensor?.bluetoothConnected == true, MedColors.NeonCyan, Modifier.weight(1f))
                ConnStatusChip("WiFi", state.sensor?.wifiConnected == true, MedColors.NeonBlue, Modifier.weight(1f))
                ConnStatusChip("GPS", state.sensor?.locationAvailable == true, MedColors.NeonGreen, Modifier.weight(1f))
            }
            Spacer(Modifier.height(8.dp))
            if (state.sensor != null) {
                MetricRow("Signal Strength", "${state.sensor.signalStrength}%", MedColors.NeonGreen)
            }
        }

        // Engine States
        NeonCard(accentColor = MedColors.NeonPurple) {
            SectionHeader("ENGINE STATES", MedColors.NeonPurple)
            Spacer(Modifier.height(12.dp))
            val engines = listOf(
                Triple("MedicalTriageEngine", state.isRunning, MedColors.NeonCyan),
                Triple("VisualPipeline", state.currentStage == AnalysisStage.EXTRACTING_VISUAL, MedColors.NeonGreen),
                Triple("AudioPipeline", state.currentStage == AnalysisStage.EXTRACTING_AUDIO, MedColors.NeonYellow),
                Triple("VoicePipeline", state.currentStage == AnalysisStage.EXTRACTING_VOICE, MedColors.NeonOrange),
                Triple("PromptingEngine", state.currentStage == AnalysisStage.PROMPTING_ENGINE, MedColors.NeonPurple),
                Triple("MedicalLLM", state.currentStage == AnalysisStage.LLM_REASONING, MedColors.NeonRed),
            )
            engines.forEach { (name, active, color) ->
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    MonoLabel(name, MedColors.TextSecondary, 11.sp)
                    StatusBadge(
                        label = if (active) "RUNNING" else "STANDBY",
                        color = if (active) color else MedColors.TextMuted,
                        active = active
                    )
                }
            }
        }

        // Current Stage
        NeonCard(accentColor = MedColors.NeonYellow) {
            SectionHeader("CURRENT STAGE", MedColors.NeonYellow, active = state.isRunning)
            Spacer(Modifier.height(12.dp))
            Text(
                text = state.currentStage.name.replace("_", " "),
                color = MedColors.NeonYellow,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
            Spacer(Modifier.height(4.dp))
            MonoLabel(stageDescription(state.currentStage), MedColors.TextSecondary, 11.sp)
        }
    }
}

@Composable
fun ConnStatusChip(
    label: String,
    active: Boolean,
    color: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        PulseDot(color = if (active) color else MedColors.TextMuted, active = active)
        MonoLabel(label, if (active) color else MedColors.TextMuted, 10.sp, FontWeight.Bold)
    }
}

private fun stageDescription(stage: AnalysisStage): String = when (stage) {
    AnalysisStage.IDLE -> "Engine initialized, awaiting session start"
    AnalysisStage.INGESTING_SENSORS -> "Reading multimodal sensor payload from glasses"
    AnalysisStage.EXTRACTING_VISUAL -> "MediaPipe → Mini Exception → VisNet inference"
    AnalysisStage.EXTRACTING_AUDIO -> "Noise isolation → AFE processing pipeline"
    AnalysisStage.EXTRACTING_VOICE -> "Beamformer → GTCRN → Voice feature extraction"
    AnalysisStage.AGGREGATING_FEATURES -> "Merging VFE + AFE + PVE into TriageFeatures"
    AnalysisStage.PROMPTING_ENGINE -> "Building structured medical reasoning prompt"
    AnalysisStage.LLM_REASONING -> "Medical LLM inference and disease mapping"
    AnalysisStage.EVALUATING_CONFIDENCE -> "Evaluating confidence category threshold"
    AnalysisStage.GENERATING_QUESTION -> "Generating dynamic follow-up question"
    AnalysisStage.AWAITING_RESPONSE -> "TTS active — awaiting patient response"
    AnalysisStage.FINALIZING -> "Finalizing diagnosis and generating report"
    AnalysisStage.COMPLETE -> "Triage complete — diagnosis confirmed"
}
