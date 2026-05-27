package com.enterprise.smartglass.domain.ai

import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

@Singleton
class AiOutputRouter @Inject constructor(
    private val uiStateCoordinator: AiUiStateCoordinator
) {
    private val _outputFlow = MutableSharedFlow<ModelOutput>()
    val outputFlow: SharedFlow<ModelOutput> = _outputFlow.asSharedFlow()

    suspend fun routeOutput(modelId: String, output: AiOutput) {
        val modelOutput = ModelOutput(modelId, output, System.currentTimeMillis())
        _outputFlow.emit(modelOutput)
        uiStateCoordinator.updateState(modelOutput)
    }
}

data class ModelOutput(
    val modelId: String,
    val output: AiOutput,
    val timestamp: Long
)
