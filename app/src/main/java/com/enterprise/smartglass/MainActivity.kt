package com.enterprise.smartglass

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import com.enterprise.smartglass.ui.TriageMainShell
import com.enterprise.smartglass.ui.theme.MedColors
import com.enterprise.smartglass.ui.theme.SmartGlassTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val viewModel: TriageViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)

        setContent {
            SmartGlassTheme {
                val state by viewModel.sessionState.collectAsState()
                val aiState by viewModel.aiUiState.collectAsState()

                TriageMainShell(
                    state = state,
                    aiState = aiState,
                    onStart = { viewModel.startSession() },
                    onStop = { viewModel.stopSession() }
                )
            }
        }
    }
}
