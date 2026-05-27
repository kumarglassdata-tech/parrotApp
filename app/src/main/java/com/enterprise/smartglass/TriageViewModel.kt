package com.enterprise.smartglass

import android.content.Context
import android.content.Intent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.enterprise.smartglass.data.model.SessionState
import com.enterprise.smartglass.domain.ai.AiUiState
import com.enterprise.smartglass.domain.ai.AiUiStateCoordinator
import com.enterprise.smartglass.domain.runtime.SessionRuntime
import com.enterprise.smartglass.service.TriageForegroundService
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

/**
 * ViewModel is the ONLY bridge between UI and runtime.
 * Compose observes state here. No business logic lives in Compose.
 */
@HiltViewModel
class TriageViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val sessionRuntime: SessionRuntime,
    private val aiUiStateCoordinator: AiUiStateCoordinator
) : ViewModel() {

    val sessionState: StateFlow<SessionState> = sessionRuntime.sessionState
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = SessionState()
        )

    val aiUiState: StateFlow<AiUiState> = aiUiStateCoordinator.uiState
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = AiUiState()
        )

    fun startSession() {
        val intent = Intent(context, TriageForegroundService::class.java).apply {
            action = TriageForegroundService.ACTION_START
        }
        context.startForegroundService(intent)
    }

    fun stopSession() {
        val intent = Intent(context, TriageForegroundService::class.java).apply {
            action = TriageForegroundService.ACTION_STOP
        }
        context.startService(intent)
    }
}
