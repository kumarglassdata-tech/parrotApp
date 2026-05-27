package com.enterprise.smartglass.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.enterprise.smartglass.data.model.SessionState
import com.enterprise.smartglass.domain.ai.AiUiState
import com.enterprise.smartglass.ui.components.StatusBadge
import com.enterprise.smartglass.ui.components.formatUptime
import com.enterprise.smartglass.ui.screens.*
import com.enterprise.smartglass.ui.theme.MedColors

enum class NavTab(val label: String, val icon: ImageVector) {
    OVERVIEW("Runtime",  Icons.Default.Dashboard),
    INPUTS("Inputs",     Icons.Default.Sensors),
    PIPELINE("Pipeline", Icons.Default.AccountTree),
    TRIAGE("Triage",     Icons.Default.MonitorHeart),
    LOGS("Logs",         Icons.Default.Terminal),
}

@Composable
fun TriageMainShell(
    state: SessionState,
    aiState: AiUiState,
    onStart: () -> Unit,
    onStop: () -> Unit
) {
    var selectedTab by remember { mutableStateOf(NavTab.TRIAGE) }

    Scaffold(
        containerColor = MedColors.Background,
        topBar = { TopStatusBar(state, onStart, onStop) },
        bottomBar = { BottomNavBar(selectedTab) { selectedTab = it } }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MedColors.Background)
        ) {
            when (selectedTab) {
                NavTab.OVERVIEW  -> RuntimeOverviewScreen(state)
                NavTab.INPUTS    -> LiveInputsScreen(state)
                NavTab.PIPELINE  -> AIPipelineScreen(state, aiState)
                NavTab.TRIAGE    -> TriageDashboardScreen(state)
                NavTab.LOGS      -> RuntimeLogsScreen(state)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopStatusBar(state: SessionState, onStart: () -> Unit, onStop: () -> Unit) {
    TopAppBar(
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MedColors.Surface,
            titleContentColor = MedColors.NeonCyan
        ),
        title = {
            Column {
                Text(
                    "SMARTGLASS TRIAGE",
                    color = MedColors.NeonCyan,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 2.sp
                )
                if (state.sessionId.isNotEmpty()) {
                    Text(
                        "${state.sessionId}  ·  ${formatUptime(state.telemetry.uptimeMs)}",
                        color = MedColors.TextMuted,
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        },
        actions = {
            Row(
                modifier = Modifier.padding(end = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (state.isRunning) {
                    StatusBadge("LIVE", MedColors.NeonGreen, true)
                }
                val btnColor = if (state.isRunning) MedColors.NeonRed else MedColors.NeonGreen
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(btnColor.copy(alpha = 0.15f))
                        .border(1.dp, btnColor.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                        .clickable { if (state.isRunning) onStop() else onStart() }
                        .padding(horizontal = 14.dp, vertical = 7.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        if (state.isRunning) "STOP" else "START",
                        color = btnColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }
    )
}

@Composable
fun BottomNavBar(selected: NavTab, onSelect: (NavTab) -> Unit) {
    NavigationBar(
        containerColor = MedColors.Surface,
        contentColor = MedColors.NeonCyan,
        tonalElevation = 0.dp
    ) {
        NavTab.values().forEach { tab ->
            val isSelected = tab == selected
            val color = if (isSelected) MedColors.NeonCyan else MedColors.TextMuted
            NavigationBarItem(
                selected = isSelected,
                onClick = { onSelect(tab) },
                icon = {
                    Icon(tab.icon, contentDescription = tab.label,
                        tint = color,
                        modifier = Modifier.size(20.dp))
                },
                label = {
                    Text(tab.label,
                        color = color,
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = MedColors.NeonCyan.copy(alpha = 0.1f),
                    selectedIconColor = MedColors.NeonCyan,
                    unselectedIconColor = MedColors.TextMuted
                )
            )
        }
    }
}
