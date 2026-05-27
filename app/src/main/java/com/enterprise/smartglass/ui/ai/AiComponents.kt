package com.enterprise.smartglass.ui.ai

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.enterprise.smartglass.domain.ai.AiOutput
import com.enterprise.smartglass.domain.ai.AiUiState
import com.enterprise.smartglass.domain.ai.ModelOutput
import com.enterprise.smartglass.ui.theme.MedColors
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun AiInferencePanel(state: AiUiState) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "AI ORCHESTRATION FEED",
            style = MaterialTheme.typography.labelMedium,
            color = MedColors.NeonCyan,
            letterSpacing = 2.sp
        )
        
        Spacer(modifier = Modifier.height(12.dp))
        
        AiOutputFeed(history = state.history)
    }
}

@Composable
fun AiOutputFeed(history: List<ModelOutput>) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(history.reversed()) { output ->
            AiResultCard(output)
        }
    }
}

@Composable
fun AiResultCard(modelOutput: ModelOutput) {
    val timeFormatter = SimpleDateFormat("HH:mm:ss.SSS", Locale.getDefault())
    
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(MedColors.CardBg)
            .border(1.dp, MedColors.CardBorder, RoundedCornerShape(8.dp))
            .padding(12.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = modelOutput.modelId.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MedColors.NeonBlue,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = timeFormatter.format(Date(modelOutput.timestamp)),
                    style = MaterialTheme.typography.labelSmall,
                    color = MedColors.TextMuted
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            when (val out = modelOutput.output) {
                is AiOutput.Text -> {
                    Text(
                        text = out.content,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MedColors.TextPrimary
                    )
                }
                is AiOutput.Structured -> {
                    Text(
                        text = out.json,
                        style = MaterialTheme.typography.bodySmall,
                        color = MedColors.NeonGreen,
                        fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                    )
                }
                is AiOutput.Error -> {
                    Text(
                        text = out.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MedColors.NeonRed
                    )
                }
                is AiOutput.VisionDetections -> {
                    out.detections.forEach { detection ->
                        Text(
                            text = "• ${detection.label} (${(detection.confidence * 100).toInt()}%)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MedColors.NeonYellow
                        )
                    }
                }
            }
        }
    }
}
