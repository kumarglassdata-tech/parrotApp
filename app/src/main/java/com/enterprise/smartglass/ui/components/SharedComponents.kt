package com.enterprise.smartglass.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.enterprise.smartglass.ui.theme.MedColors

// ─── Pulse Dot ────────────────────────────────────────────────────────────────

@Composable
fun PulseDot(
    color: Color = MedColors.NeonGreen,
    size: Dp = 10.dp,
    active: Boolean = true
) {
    val alpha by rememberInfiniteTransition(label = "pulse").animateFloat(
        initialValue = if (active) 0.3f else 1f,
        targetValue = if (active) 1f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = EaseInOut),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )
    Box(
        modifier = Modifier
            .size(size)
            .alpha(if (active) alpha else 0.3f)
            .clip(CircleShape)
            .background(color)
    )
}

// ─── Neon Card ────────────────────────────────────────────────────────────────

@Composable
fun NeonCard(
    modifier: Modifier = Modifier,
    accentColor: Color = MedColors.NeonCyan,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MedColors.CardBg)
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    listOf(accentColor.copy(alpha = 0.6f), MedColors.CardBorder)
                ),
                shape = RoundedCornerShape(12.dp)
            )
            .padding(16.dp),
        content = content
    )
}

// ─── Section Header ───────────────────────────────────────────────────────────

@Composable
fun SectionHeader(
    title: String,
    accentColor: Color = MedColors.NeonCyan,
    subtitle: String? = null,
    active: Boolean = false
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        if (active) {
            PulseDot(color = accentColor, size = 8.dp)
            Spacer(Modifier.width(8.dp))
        }
        Column {
            Text(
                text = title,
                color = accentColor,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 2.sp
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    color = MedColors.TextMuted,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace
                )
            }
        }
    }
}

// ─── Metric Row ───────────────────────────────────────────────────────────────

@Composable
fun MetricRow(
    label: String,
    value: String,
    valueColor: Color = MedColors.TextPrimary
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            color = MedColors.TextMuted,
            fontSize = 11.sp,
            fontFamily = FontFamily.Monospace
        )
        Text(
            text = value,
            color = valueColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace
        )
    }
}

// ─── Progress Bar ─────────────────────────────────────────────────────────────

@Composable
fun NeonProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    color: Color = MedColors.NeonCyan,
    height: Dp = 6.dp
) {
    val animProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(800, easing = FastOutSlowInEasing),
        label = "progress"
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(3.dp))
            .background(MedColors.CardBorder)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(animProgress)
                .fillMaxHeight()
                .clip(RoundedCornerShape(3.dp))
                .background(
                    Brush.horizontalGradient(
                        listOf(color.copy(alpha = 0.6f), color)
                    )
                )
        )
    }
}

// ─── Status Badge ─────────────────────────────────────────────────────────────

@Composable
fun StatusBadge(
    label: String,
    color: Color = MedColors.NeonGreen,
    active: Boolean = true
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(color.copy(alpha = 0.12f))
            .border(1.dp, color.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        PulseDot(color = color, size = 6.dp, active = active)
        Text(
            text = label,
            color = color,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            letterSpacing = 1.sp
        )
    }
}

// ─── Animated Waveform ────────────────────────────────────────────────────────

@Composable
fun WaveformBar(
    modifier: Modifier = Modifier,
    color: Color = MedColors.NeonCyan,
    active: Boolean = true,
    barCount: Int = 20
) {
    val infiniteTransition = rememberInfiniteTransition(label = "wave")
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(barCount) { index ->
            val height by infiniteTransition.animateFloat(
                initialValue = 4f,
                targetValue = if (active) (8 + (index * 3) % 28).toFloat() else 4f,
                animationSpec = infiniteRepeatable(
                    animation = tween(
                        durationMillis = 400 + (index * 60) % 600,
                        easing = EaseInOut
                    ),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "bar$index"
            )
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height(height.dp)
                    .clip(RoundedCornerShape(1.dp))
                    .background(color.copy(alpha = if (active) 0.8f else 0.2f))
            )
        }
    }
}

// ─── Divider ──────────────────────────────────────────────────────────────────

@Composable
fun NeonDivider(color: Color = MedColors.CardBorder) {
    Spacer(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(color)
    )
}

// ─── Mono Label ───────────────────────────────────────────────────────────────

@Composable
fun MonoLabel(
    text: String,
    color: Color = MedColors.TextSecondary,
    size: TextUnit = 11.sp,
    weight: FontWeight = FontWeight.Normal,
    maxLines: Int = Int.MAX_VALUE
) {
    Text(
        text = text,
        color = color,
        fontSize = size,
        fontFamily = FontFamily.Monospace,
        fontWeight = weight,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis
    )
}

// ─── Uptime formatter ─────────────────────────────────────────────────────────

fun formatUptime(ms: Long): String {
    val totalSeconds = ms / 1000
    val h = totalSeconds / 3600
    val m = (totalSeconds % 3600) / 60
    val s = totalSeconds % 60
    return "%02d:%02d:%02d".format(h, m, s)
}
