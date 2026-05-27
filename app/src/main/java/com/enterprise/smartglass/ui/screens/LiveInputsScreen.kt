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
import com.enterprise.smartglass.data.model.SessionState
import com.enterprise.smartglass.ui.components.*
import com.enterprise.smartglass.ui.theme.MedColors

@Composable
fun LiveInputsScreen(state: SessionState) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MedColors.Background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        // Camera Feed Simulation
        NeonCard(accentColor = MedColors.NeonGreen) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SectionHeader("CAMERA FEED", MedColors.NeonGreen, active = state.sensor?.cameraActive == true)
                StatusBadge("LIVE", MedColors.NeonGreen, state.sensor?.cameraActive == true)
            }
            Spacer(Modifier.height(12.dp))
            CameraFeedSimulation(active = state.sensor?.cameraActive == true)
            Spacer(Modifier.height(8.dp))
            MetricRow("Resolution", "1920 × 1080", MedColors.TextSecondary)
            Spacer(Modifier.height(4.dp))
            MetricRow("Frame Rate", "30 fps", MedColors.TextSecondary)
            Spacer(Modifier.height(4.dp))
            MetricRow("Pipeline", "MediaPipe Holistic", MedColors.NeonCyan)
        }

        // Audio Waveform
        NeonCard(accentColor = MedColors.NeonCyan) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SectionHeader("ENVIRONMENTAL AUDIO", MedColors.NeonCyan, active = state.sensor?.micActive == true)
                StatusBadge("RECORDING", MedColors.NeonCyan, state.sensor?.micActive == true)
            }
            Spacer(Modifier.height(12.dp))
            WaveformBar(
                modifier = Modifier.fillMaxWidth().height(48.dp),
                color = MedColors.NeonCyan,
                active = state.sensor?.micActive == true,
                barCount = 32
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                MetricColumn("NOISE", "${((state.audioFeatures?.noiseLevel ?: 0f) * 100).toInt()}%", MedColors.NeonYellow)
                MetricColumn("BREATH STRESS", "${((state.audioFeatures?.breathingStressScore ?: 0f) * 100).toInt()}%", MedColors.NeonOrange)
                MetricColumn("COUGH", if (state.audioFeatures?.coughDetected == true) "YES" else "NO",
                    if (state.audioFeatures?.coughDetected == true) MedColors.NeonRed else MedColors.NeonGreen)
            }
        }

        // Voice Waveform
        NeonCard(accentColor = MedColors.NeonPurple) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SectionHeader("PATIENT VOICE", MedColors.NeonPurple, active = state.patientResponding)
                StatusBadge(
                    label = if (state.patientResponding) "SPEAKING" else "SILENT",
                    color = if (state.patientResponding) MedColors.NeonPurple else MedColors.TextMuted,
                    active = state.patientResponding
                )
            }
            Spacer(Modifier.height(12.dp))
            WaveformBar(
                modifier = Modifier.fillMaxWidth().height(48.dp),
                color = MedColors.NeonPurple,
                active = state.patientResponding,
                barCount = 32
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                MetricColumn("CLARITY",
                    "${((state.voiceFeatures?.speechClarity ?: 0f) * 100).toInt()}%",
                    MedColors.NeonGreen)
                MetricColumn("HESITATION",
                    "${((state.voiceFeatures?.responseHesitation ?: 0f) * 100).toInt()}%",
                    MedColors.NeonYellow)
                MetricColumn("CONFUSION",
                    "${((state.voiceFeatures?.confusionScore ?: 0f) * 100).toInt()}%",
                    MedColors.NeonOrange)
            }
        }

        // TTS Status
        NeonCard(accentColor = MedColors.NeonYellow) {
            SectionHeader("GLASSES TTS OUTPUT", MedColors.NeonYellow, active = state.ttsActive)
            Spacer(Modifier.height(12.dp))
            if (state.ttsActive && state.currentQuestion != null) {
                WaveformBar(
                    modifier = Modifier.fillMaxWidth().height(36.dp),
                    color = MedColors.NeonYellow,
                    active = true,
                    barCount = 28
                )
                Spacer(Modifier.height(8.dp))
                MonoLabel("▶ \"${state.currentQuestion.text}\"", MedColors.NeonYellow, 11.sp)
            } else {
                MonoLabel("TTS standby — no active transmission", MedColors.TextMuted, 11.sp)
            }
        }

        // Connectivity Details
        NeonCard(accentColor = MedColors.NeonBlue) {
            SectionHeader("CONNECTIVITY", MedColors.NeonBlue)
            Spacer(Modifier.height(12.dp))
            ConnRow("Bluetooth LE", state.sensor?.bluetoothConnected == true, "Smart Glass XT-7", MedColors.NeonCyan)
            Spacer(Modifier.height(8.dp))
            ConnRow("WiFi 6E", state.sensor?.wifiConnected == true, "HOSP-TRIAGE-5G", MedColors.NeonBlue)
            Spacer(Modifier.height(8.dp))
            ConnRow("GPS + Location", state.sensor?.locationAvailable == true, "ER Bay 3 — Floor 2", MedColors.NeonGreen)
            Spacer(Modifier.height(8.dp))
            if (state.sensor != null) {
                MetricRow("Signal Quality", "${state.sensor.signalStrength}%",
                    if (state.sensor.signalStrength > 80) MedColors.NeonGreen else MedColors.NeonYellow)
            }
        }
    }
}

@Composable
fun MetricColumn(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, color = color, fontSize = 14.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
        MonoLabel(label, MedColors.TextMuted, 9.sp)
    }
}

@Composable
fun ConnRow(type: String, active: Boolean, detail: String, color: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PulseDot(color = if (active) color else MedColors.TextMuted, active = active)
            Column {
                MonoLabel(type, if (active) color else MedColors.TextMuted, 11.sp, FontWeight.Bold)
                if (active) MonoLabel(detail, MedColors.TextMuted, 10.sp)
            }
        }
        StatusBadge(if (active) "CONNECTED" else "OFFLINE", if (active) color else MedColors.TextMuted, active)
    }
}

@Composable
fun CameraFeedSimulation(active: Boolean) {
    val infiniteTransition = rememberInfiniteTransition(label = "cam")
    val scanY by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "scanLine"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(160.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFF060E1A))
            .border(1.dp, MedColors.NeonGreen.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
    ) {
        if (active) {
            // Grid lines simulation
            Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceEvenly) {
                repeat(6) {
                    Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(MedColors.NeonGreen.copy(alpha = 0.05f)))
                }
            }
            // Skeleton/body outline simulation (simple shapes)
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(40.dp, 80.dp)
                    .border(1.dp, MedColors.NeonGreen.copy(alpha = 0.4f), RoundedCornerShape(4.dp))
            )
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset(y = (-52).dp)
                    .size(26.dp)
                    .border(1.dp, MedColors.NeonGreen.copy(alpha = 0.4f), RoundedCornerShape(13.dp))
            )
            // Scan line
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .offset(y = (160 * scanY - 80).dp)
                    .background(MedColors.NeonGreen.copy(alpha = 0.5f))
            )
            // Corner brackets
            CornerBrackets()
            Text(
                "MEDIAPIPE HOLISTIC",
                modifier = Modifier.align(Alignment.BottomStart).padding(8.dp),
                color = MedColors.NeonGreen.copy(0.7f),
                fontSize = 9.sp,
                fontFamily = FontFamily.Monospace
            )
        } else {
            Text(
                "CAMERA OFFLINE",
                modifier = Modifier.align(Alignment.Center),
                color = MedColors.TextMuted,
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp
            )
        }
    }
}

@Composable
fun BoxScope.CornerBrackets() {
    val color = MedColors.NeonGreen.copy(alpha = 0.7f)
    val size = 14.dp
    val thickness = 1.5.dp
    // Top-left
    Box(Modifier.align(Alignment.TopStart).padding(8.dp).size(size, thickness).background(color))
    Box(Modifier.align(Alignment.TopStart).padding(8.dp).size(thickness, size).background(color))
    // Top-right
    Box(Modifier.align(Alignment.TopEnd).padding(8.dp).size(size, thickness).background(color))
    Box(Modifier.align(Alignment.TopEnd).padding(8.dp).size(thickness, size).background(color))
    // Bottom-left
    Box(Modifier.align(Alignment.BottomStart).padding(8.dp).size(size, thickness).background(color))
    Box(Modifier.align(Alignment.BottomStart).padding(8.dp).size(thickness, size).background(color))
    // Bottom-right
    Box(Modifier.align(Alignment.BottomEnd).padding(8.dp).size(size, thickness).background(color))
    Box(Modifier.align(Alignment.BottomEnd).padding(8.dp).size(thickness, size).background(color))
}
