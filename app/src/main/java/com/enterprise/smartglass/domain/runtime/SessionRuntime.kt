package com.enterprise.smartglass.domain.runtime

import com.enterprise.smartglass.data.model.SessionState
import com.enterprise.smartglass.domain.engine.MedicalTriageEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

/**
 * SessionRuntime owns the engine lifecycle.
 * The ForegroundService holds SessionRuntime.
 * UI NEVER touches this directly — it observes state via ViewModel.
 */
@Singleton
class SessionRuntime @Inject constructor(
    private val engine: MedicalTriageEngine
) {
    private val runtimeScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    val sessionState: StateFlow<SessionState> = engine.state

    fun startSession() {
        runtimeScope.launch {
            engine.start()
        }
    }

    fun stopSession() {
        runtimeScope.launch {
            engine.stop()
        }
    }

    fun isActive(): Boolean = engine.isRunning()
}
