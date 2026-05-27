package com.enterprise.smartglass.domain.engine

import com.enterprise.smartglass.data.model.SessionState
import kotlinx.coroutines.flow.StateFlow

/**
 * Base contract for all runtime engines.
 * UI NEVER owns engines. Compose only observes state.
 */
interface RuntimeEngine {
    val state: StateFlow<SessionState>
    suspend fun start()
    suspend fun stop()
    fun isRunning(): Boolean
}
