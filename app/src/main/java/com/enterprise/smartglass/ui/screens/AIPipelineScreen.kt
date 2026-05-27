package com.enterprise.smartglass.ui.screens

import androidx.compose.animation.core.EaseInOut
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.enterprise.smartglass.data.model.AnalysisStage
import com.enterprise.smartglass.data.model.SessionState
import com.enterprise.smartglass.domain.ai.AiUiState
import com.enterprise.smartglass.ui.ai.AiInferencePanel
import com.enterprise.smartglass.ui.components.MonoLabel
import com.enterprise.smartglass.ui.components.NeonCard
import com.enterprise.smartglass.ui.components.NeonDivider
import com.enterprise.smartglass.ui.components.PulseDot
import com.enterprise.smartglass.ui.components.SectionHeader
import com.enterprise.smartglass.ui.theme.MedColors

@Composable
fun AIPipelineScreen(state: SessionState, aiState: AiUiState) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MedColors.Background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Multi-Model AI Orchestration Panel
        NeonCard(accentColor = MedColors.NeonCyan) {
            Box(modifier = Modifier.height(300.dp)) {
                AiInferencePanel(state = aiState)
            }
        }

        // Visual Pipeline
        NeonCard(accentColor = MedColors.NeonGreen) {
            SectionHeader("VISUAL FEATURE EXTRACTION", MedColors.NeonGreen, "MediaPipe → VisNet", active = isVisualActive(state.currentStage))
            Spacer(Modifier.height(16.dp))
            PipelineFlow(
                stages = listOf(
                    PipelineNode("CAMERA\nFEED", MedColors.NeonGreen, isVisualActive(state.currentStage)),
                    PipelineNode("MEDIA\nPIPE", MedColors.NeonCyan, state.currentStage == AnalysisStage.EXTRACTING_VISUAL),
                    PipelineNode("MINI\nEXCEPT", MedColors.NeonBlue, state.currentStage == AnalysisStage.EXTRACTING_VISUAL),
                    PipelineNode("VIS\nNET", MedColors.NeonPurple, state.currentStage == AnalysisStage.EXTRACTING_VISUAL),
                    PipelineNode("VFE\nOUT", MedColors.NeonYellow, state.visualFeatures != null),
                )
            )
            if (state.visualFeatures != null) {
                Spacer(Modifier.height(12.dp))
                NeonDivider()
                Spacer(Modifier.height(8.dp))
                FeatureGrid(listOf(
                    "POSTURE" to "${(state.visualFeatures.postureScore * 100).toInt()}%",
                    "FACIAL STRESS" to "${(state.visualFeatures.facialStressScore * 100).toInt()}%",
                    "BREATHING DIFF" to "${(state.visualFeatures.breathingDifficulty * 100).toInt()}%",
                    "BODY IMBALANCE" to "${(state.visualFeatures.bodyImbalance * 100).toInt()}%",
                    "FATIGUE" to "${(state.visualFeatures.fatigueLevel * 100).toInt()}%",
                    "LATENCY" to "${state.visualFeatures.extractionLatencyMs}ms"
                ))
            }
        }

        // Audio Pipeline
        NeonCard(accentColor = MedColors.NeonCyan) {
            SectionHeader("AUDIO FEATURE EXTRACTION", MedColors.NeonCyan, "Noise Isolation → AFE", active = isAudioActive(state.currentStage))
            Spacer(Modifier.height(16.dp))
            PipelineFlow(
                stages = listOf(
                    PipelineNode("ENV\nAUDIO", MedColors.NeonCyan, isAudioActive(state.currentStage)),
                    PipelineNode("NOISE\nISOL", MedColors.NeonBlue, state.currentStage == AnalysisStage.EXTRACTING_AUDIO),
                    PipelineNode("AFE\nPROC", MedColors.NeonPurple, state.currentStage == AnalysisStage.EXTRACTING_AUDIO),
                    PipelineNode("AFE\nOUT", MedColors.NeonYellow, state.audioFeatures != null),
                )
            )
            if (state.audioFeatures != null) {
                Spacer(Modifier.height(12.dp))
                NeonDivider()
                Spacer(Modifier.height(8.dp))
                FeatureGrid(listOf(
                    "COUGH DETECTED" to if (state.audioFeatures.coughDetected) "YES" else "NO",
                    "BREATH STRESS" to "${(state.audioFeatures.breathingStressScore * 100).toInt()}%",
                    "RESP INSTABILITY" to "${(state.audioFeatures.respiratoryInstability * 100).toInt()}%",
                    "EMERGENCY CUES" to if (state.audioFeatures.ambientEmergencyCues) "DETECTED" else "NONE",
                    "NOISE LEVEL" to "${(state.audioFeatures.noiseLevel * 100).toInt()}%",
                    "LATENCY" to "${state.audioFeatures.extractionLatencyMs}ms"
                ))
            }
        }

        // Voice Pipeline
        NeonCard(accentColor = MedColors.NeonPurple) {
            SectionHeader("PATIENT VOICE EXTRACTION", MedColors.NeonPurple, "Beamformer → GTCRN → AFE", active = isVoiceActive(state.currentStage))
            Spacer(Modifier.height(16.dp))
            PipelineFlow(
                stages = listOf(
                    PipelineNode("MIC\nARRAY", MedColors.NeonPurple, isVoiceActive(state.currentStage)),
                    PipelineNode("FIXED\nBEAM", MedColors.NeonBlue, state.currentStage == AnalysisStage.EXTRACTING_VOICE),
                    PipelineNode("GTCRN\nSPE", MedColors.NeonCyan, state.currentStage == AnalysisStage.EXTRACTING_VOICE),
                    PipelineNode("AFE\nBRDG", MedColors.NeonYellow, state.voiceFeatures != null),
                )
            )
            if (state.voiceFeatures != null) {
                Spacer(Modifier.height(12.dp))
                NeonDivider()
                Spacer(Modifier.height(8.dp))
                FeatureGrid(listOf(
                    "WEAK SPEECH" to if (state.voiceFeatures.weakSpeech) "YES" else "NO",
                    "CONFUSION" to "${(state.voiceFeatures.confusionScore * 100).toInt()}%",
                    "VOICE STRESS" to "${(state.voiceFeatures.stressInVoice * 100).toInt()}%",
                    "HESITATION" to "${(state.voiceFeatures.responseHesitation * 100).toInt()}%",
                    "CLARITY" to "${(state.voiceFeatures.speechClarity * 100).toInt()}%",
                    "LATENCY" to "${state.voiceFeatures.extractionLatencyMs}ms"
                ))
            }
        }

        // Prompting + LLM pipeline
        NeonCard(accentColor = MedColors.NeonOrange) {
            SectionHeader("TRIAGE AI PIPELINE", MedColors.NeonOrange, "Aggregator → LLM", active = isLlmActive(state.currentStage))
            Spacer(Modifier.height(16.dp))
            PipelineFlow(
                stages = listOf(
                    PipelineNode("TRIAGE\nFEAT", MedColors.NeonGreen, state.triageFeatures != null),
                    PipelineNode("PROMPT\nENG", MedColors.NeonYellow, state.currentStage == AnalysisStage.PROMPTING_ENGINE),
                    PipelineNode("MED\nLLM", MedColors.NeonOrange, state.currentStage == AnalysisStage.LLM_REASONING),
                    PipelineNode("CONF\nEVAL", MedColors.NeonRed, state.currentStage == AnalysisStage.EVALUATING_CONFIDENCE),
                    PipelineNode("OUTPUT", MedColors.NeonCyan, state.conclusion != null),
                )
            )
            if (state.conclusion != null) {
                Spacer(Modifier.height(12.dp))
                NeonDivider()
                Spacer(Modifier.height(8.dp))
                FeatureGrid(listOf(
                    "DISEASE" to state.conclusion.disease.label,
                    "DEPT" to state.conclusion.department.label,
                    "CRITICALITY" to state.conclusion.criticality.label,
                    "CONFIDENCE" to "${state.conclusion.confidencePercent}%",
                    "CATEGORY" to state.conclusion.confidenceCategory.name,
                    "LLM LATENCY" to "${state.conclusion.llmLatencyMs}ms"
                ))
            }
        }
    }
}

data class PipelineNode(val label: String, val color: Color, val active: Boolean)

@Composable
fun PipelineFlow(stages: List<PipelineNode>) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        stages.forEachIndexed { index, node ->
            PipelineStageBox(node)
            if (index < stages.lastIndex) {
                FlowArrow(active = node.active)
            }
        }
    }
}

@Composable
fun RowScope.PipelineStageBox(node: PipelineNode) {
    val alpha by rememberInfiniteTransition(label = "stage").animateFloat(
        initialValue = if (node.active) 0.5f else 1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(700, easing = EaseInOut), RepeatMode.Reverse),
        label = "stageAlpha"
    )
    Column(
        modifier = Modifier
            .weight(1f)
            .alpha(if (node.active) alpha else 0.4f)
            .clip(RoundedCornerShape(6.dp))
            .background(node.color.copy(alpha = if (node.active) 0.2f else 0.08f))
            .border(1.dp, node.color.copy(alpha = if (node.active) 0.8f else 0.3f), RoundedCornerShape(6.dp))
            .padding(vertical = 6.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (node.active) PulseDot(node.color, 6.dp)
        Text(
            text = node.label,
            color = node.color,
            fontSize = 8.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            lineHeight = 11.sp
        )
    }
}

@Composable
fun FlowArrow(active: Boolean) {
    val alpha by rememberInfiniteTransition(label = "arrow").animateFloat(
        initialValue = 0.3f,
        targetValue = if (active) 1f else 0.3f,
        animationSpec = infiniteRepeatable(tween(500, easing = EaseInOut), RepeatMode.Reverse),
        label = "arrowAlpha"
    )
    Text(
        "→",
        color = MedColors.NeonCyan.copy(alpha = alpha),
        fontSize = 12.sp,
        fontFamily = FontFamily.Monospace,
        modifier = Modifier.padding(horizontal = 2.dp)
    )
}

@Composable
fun FeatureGrid(items: List<Pair<String, String>>) {
    val cols = items.chunked(3)
    cols.forEach { row ->
        Row(modifier = Modifier.fillMaxWidth()) {
            row.forEach { (label, value) ->
                Column(modifier = Modifier.weight(1f)) {
                    MonoLabel(label, MedColors.TextMuted, 8.sp)
                    MonoLabel(value, MedColors.TextPrimary, 11.sp, FontWeight.Bold)
                }
            }
        }
        Spacer(Modifier.height(6.dp))
    }
}

private fun isVisualActive(s: AnalysisStage) = s == AnalysisStage.EXTRACTING_VISUAL || s == AnalysisStage.INGESTING_SENSORS
private fun isAudioActive(s: AnalysisStage) = s == AnalysisStage.EXTRACTING_AUDIO || s == AnalysisStage.INGESTING_SENSORS
private fun isVoiceActive(s: AnalysisStage) = s == AnalysisStage.EXTRACTING_VOICE || s == AnalysisStage.INGESTING_SENSORS
private fun isLlmActive(s: AnalysisStage) = s == AnalysisStage.LLM_REASONING || s == AnalysisStage.PROMPTING_ENGINE
