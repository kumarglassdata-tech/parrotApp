package com.enterprise.smartglass.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.enterprise.smartglass.data.model.*
import com.enterprise.smartglass.ui.components.*
import com.enterprise.smartglass.ui.theme.MedColors

@Composable
fun TriageDashboardScreen(state: SessionState) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MedColors.Background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        val conclusion = state.conclusion

        if (conclusion == null) {
            // Awaiting state
            NeonCard(accentColor = MedColors.NeonCyan) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    PulseDot(MedColors.NeonCyan, 16.dp, active = state.isRunning)
                    MonoLabel(
                        if (state.isRunning) "AI RUNTIME ACTIVE — AWAITING TRIAGE DATA..."
                        else "PRESS START TO BEGIN TRIAGE SESSION",
                        MedColors.NeonCyan, 12.sp, FontWeight.Bold
                    )
                    MonoLabel(
                        "Stage: ${state.currentStage.name.replace("_", " ")}",
                        MedColors.TextSecondary, 11.sp
                    )
                }
            }
            return
        }

        // ── Criticality Banner ────────────────────────────────────────────────
        val critColor = criticalityColor(conclusion.criticality)
        CriticalityBanner(conclusion.criticality, critColor)

        // ── Disease + Department ──────────────────────────────────────────────
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            DiagnosisCard(
                label = "DISEASE",
                value = conclusion.disease.label,
                color = MedColors.NeonRed,
                modifier = Modifier.weight(1f)
            )
            DiagnosisCard(
                label = "DEPARTMENT",
                value = conclusion.department.label,
                color = MedColors.NeonBlue,
                modifier = Modifier.weight(1f)
            )
        }

        // ── Confidence Score ──────────────────────────────────────────────────
        NeonCard(accentColor = MedColors.NeonCyan) {
            SectionHeader("AI CONFIDENCE", MedColors.NeonCyan, active = true)
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "${conclusion.confidencePercent}%",
                    color = confidenceColor(conclusion.confidencePercent),
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
                StatusBadge(
                    conclusion.confidenceCategory.name,
                    confidenceColor(conclusion.confidencePercent),
                    conclusion.confidenceCategory == ConfidenceCategory.CONFIDENT
                )
            }
            Spacer(Modifier.height(8.dp))
            NeonProgressBar(
                progress = conclusion.confidencePercent / 100f,
                color = confidenceColor(conclusion.confidencePercent)
            )
            Spacer(Modifier.height(4.dp))
            MetricRow("Analysis Loop", "#${state.analysisLoopCount}", MedColors.TextSecondary)
            Spacer(Modifier.height(4.dp))
            MetricRow("Questions Asked", "${state.questionCount}", MedColors.TextSecondary)
        }

        // ── Reasoning Summary ─────────────────────────────────────────────────
        NeonCard(accentColor = MedColors.NeonPurple) {
            SectionHeader("REASONING SUMMARY", MedColors.NeonPurple)
            Spacer(Modifier.height(8.dp))
            MonoLabel(conclusion.reasoningSummary, MedColors.TextSecondary, 11.sp)
        }

        // ── Recommendation ────────────────────────────────────────────────────
        NeonCard(accentColor = MedColors.NeonGreen) {
            SectionHeader("CLINICAL RECOMMENDATION", MedColors.NeonGreen)
            Spacer(Modifier.height(8.dp))
            Text(
                conclusion.recommendation,
                color = MedColors.NeonGreen,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = FontFamily.Monospace,
                lineHeight = 20.sp
            )
        }

        // ── Dynamic Question Loop ─────────────────────────────────────────────
        if (state.currentQuestion != null &&
            conclusion.confidenceCategory != ConfidenceCategory.CONFIDENT
        ) {
            DynamicQuestionCard(state)
        }

        // ── Latency Metrics ───────────────────────────────────────────────────
        NeonCard(accentColor = MedColors.TextMuted) {
            SectionHeader("INFERENCE TELEMETRY", MedColors.TextSecondary)
            Spacer(Modifier.height(8.dp))
            MetricRow("VFE Latency", "${state.telemetry.vfeLatencyMs}ms", MedColors.NeonGreen)
            Spacer(Modifier.height(4.dp))
            MetricRow("AFE Latency", "${state.telemetry.afeLatencyMs}ms", MedColors.NeonCyan)
            Spacer(Modifier.height(4.dp))
            MetricRow("PVE Latency", "${state.telemetry.pveLatencyMs}ms", MedColors.NeonPurple)
            Spacer(Modifier.height(4.dp))
            MetricRow("LLM Latency", "${conclusion.llmLatencyMs}ms", MedColors.NeonYellow)
            Spacer(Modifier.height(4.dp))
            MetricRow("Total Cycles", "${state.telemetry.totalCycles}", MedColors.TextSecondary)
        }
    }
}

@Composable
fun CriticalityBanner(criticality: Criticality, color: Color) {
    val pulse by rememberInfiniteTransition(label = "crit").animateFloat(
        initialValue = 0.7f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(600, easing = EaseInOut), RepeatMode.Reverse),
        label = "critPulse"
    )
    val alphaMod = if (criticality == Criticality.CRITICAL) pulse else 1f

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(color.copy(alpha = alphaMod * 0.18f))
            .border(2.dp, color.copy(alpha = alphaMod), RoundedCornerShape(12.dp))
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PulseDot(color, 12.dp, active = criticality == Criticality.CRITICAL || criticality == Criticality.HIGH)
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                MonoLabel("CRITICALITY", MedColors.TextMuted, 10.sp)
                Text(
                    criticality.label.uppercase(),
                    color = color,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 3.sp
                )
            }
            PulseDot(color, 12.dp, active = criticality == Criticality.CRITICAL || criticality == Criticality.HIGH)
        }
    }
}

@Composable
fun DiagnosisCard(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(color.copy(alpha = 0.08f))
            .border(1.dp, color.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
            .padding(12.dp)
    ) {
        MonoLabel(label, color.copy(alpha = 0.7f), 9.sp, FontWeight.Bold)
        Spacer(Modifier.height(6.dp))
        Text(
            value,
            color = color,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            lineHeight = 18.sp
        )
    }
}

@Composable
fun DynamicQuestionCard(state: SessionState) {
    val question = state.currentQuestion ?: return

    NeonCard(accentColor = MedColors.NeonYellow) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SectionHeader("DYNAMIC FOLLOW-UP", MedColors.NeonYellow, active = state.ttsActive)
            StatusBadge(
                if (state.ttsActive) "TTS ACTIVE" else if (state.patientResponding) "PATIENT SPEAKING" else "PENDING",
                if (state.ttsActive) MedColors.NeonYellow else if (state.patientResponding) MedColors.NeonPurple else MedColors.TextMuted,
                state.ttsActive || state.patientResponding
            )
        }
        Spacer(Modifier.height(12.dp))

        // Question text with bracket
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(MedColors.NeonYellow.copy(alpha = 0.06f))
                .border(1.dp, MedColors.NeonYellow.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                .padding(12.dp)
        ) {
            Column {
                MonoLabel("[GLASSES TTS → PATIENT]", MedColors.TextMuted, 9.sp)
                Spacer(Modifier.height(4.dp))
                Text(
                    "\"${question.text}\"",
                    color = MedColors.NeonYellow,
                    fontSize = 13.sp,
                    fontFamily = FontFamily.Monospace,
                    lineHeight = 20.sp
                )
            }
        }

        if (state.patientResponding) {
            Spacer(Modifier.height(10.dp))
            WaveformBar(
                modifier = Modifier.fillMaxWidth().height(28.dp),
                color = MedColors.NeonPurple,
                active = true,
                barCount = 24
            )
            Spacer(Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(MedColors.NeonPurple.copy(alpha = 0.06f))
                    .border(1.dp, MedColors.NeonPurple.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                    .padding(12.dp)
            ) {
                Column {
                    MonoLabel("[PATIENT RESPONSE]", MedColors.TextMuted, 9.sp)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "\"${question.simulatedResponse}\"",
                        color = MedColors.NeonPurple,
                        fontSize = 13.sp,
                        fontFamily = FontFamily.Monospace,
                        lineHeight = 20.sp
                    )
                }
            }
        }

        Spacer(Modifier.height(8.dp))
        MetricRow("Question Category", question.category, MedColors.TextSecondary)
        Spacer(Modifier.height(4.dp))
        MetricRow("Loop #", "${state.analysisLoopCount}", MedColors.TextSecondary)
    }
}

private fun criticalityColor(c: Criticality): Color = when (c) {
    Criticality.LOW -> MedColors.NeonCyan
    Criticality.MODERATE -> MedColors.NeonYellow
    Criticality.HIGH -> MedColors.NeonOrange
    Criticality.CRITICAL -> MedColors.NeonRed
}

private fun confidenceColor(pct: Int): Color = when {
    pct >= 80 -> MedColors.NeonGreen
    pct >= 55 -> MedColors.NeonYellow
    else -> MedColors.NeonOrange
}
