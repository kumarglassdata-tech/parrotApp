package com.enterprise.smartglass.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.enterprise.smartglass.data.model.LogLevel
import com.enterprise.smartglass.data.model.RuntimeLogEntry
import com.enterprise.smartglass.data.model.SessionState
import com.enterprise.smartglass.ui.components.*
import com.enterprise.smartglass.ui.theme.MedColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun RuntimeLogsScreen(state: SessionState) {
    val scrollState = rememberLazyListState()
    val logs = state.logs.reversed()  // newest first

    LaunchedEffect(logs.size) {
        if (logs.isNotEmpty()) scrollState.animateScrollToItem(0)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MedColors.Background)
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        // Header bar
        NeonCard(accentColor = MedColors.NeonGreen) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SectionHeader("RUNTIME LOG STREAM", MedColors.NeonGreen, active = state.isRunning)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatusBadge("${logs.size} ENTRIES", MedColors.NeonCyan)
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LogLevelBadge("DEBUG", MedColors.TextMuted)
                LogLevelBadge("INFO", MedColors.NeonCyan)
                LogLevelBadge("WARN", MedColors.NeonYellow)
                LogLevelBadge("ERROR", MedColors.NeonRed)
                LogLevelBadge("SUCCESS", MedColors.NeonGreen)
            }
        }

        Spacer(Modifier.height(8.dp))

        // Log list
        LazyColumn(
            state = scrollState,
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            items(logs, key = { it.timestamp.toString() + it.message.take(20) }) { entry ->
                AnimatedVisibility(visible = true, enter = fadeIn()) {
                    LogRow(entry)
                }
            }
        }
    }
}

@Composable
fun LogRow(entry: RuntimeLogEntry) {
    val (tagColor, msgColor, bgColor) = logColors(entry.level)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(6.dp))
            .background(bgColor)
            .border(1.dp, tagColor.copy(alpha = 0.2f), RoundedCornerShape(6.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Timestamp
        Text(
            formatLogTime(entry.timestamp),
            color = MedColors.TextMuted,
            fontSize = 9.sp,
            fontFamily = FontFamily.Monospace,
            modifier = Modifier.padding(top = 1.dp)
        )

        // Level indicator
        Box(
            modifier = Modifier
                .padding(top = 3.dp)
                .size(6.dp, 6.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(tagColor)
        )

        // Tag
        Text(
            "[${entry.tag}]",
            color = tagColor,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            modifier = Modifier.widthIn(min = 72.dp)
        )

        // Message
        Text(
            entry.message,
            color = msgColor,
            fontSize = 10.sp,
            fontFamily = FontFamily.Monospace,
            lineHeight = 14.sp,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun LogLevelBadge(label: String, color: Color) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .background(color.copy(alpha = 0.1f))
            .padding(horizontal = 6.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(5.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(color)
        )
        Text(label, color = color, fontSize = 8.sp, fontFamily = FontFamily.Monospace)
    }
}

private val timeFormat = SimpleDateFormat("HH:mm:ss.SSS", Locale.US)

private fun formatLogTime(ts: Long): String = timeFormat.format(Date(ts))

private data class LogColors(val tag: Color, val msg: Color, val bg: Color)

private fun logColors(level: LogLevel): LogColors = when (level) {
    LogLevel.DEBUG   -> LogColors(MedColors.TextMuted, MedColors.TextMuted, Color(0xFF080F1A))
    LogLevel.INFO    -> LogColors(MedColors.NeonCyan, MedColors.TextSecondary, Color(0xFF08151F))
    LogLevel.WARN    -> LogColors(MedColors.NeonYellow, Color(0xFFCCAA00), Color(0xFF161200))
    LogLevel.ERROR   -> LogColors(MedColors.NeonRed, Color(0xFFCC0020), Color(0xFF160005))
    LogLevel.SUCCESS -> LogColors(MedColors.NeonGreen, Color(0xFF00AA55), Color(0xFF051208))
}
