package com.enterprise.smartglass.domain.ai

import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch

@Singleton
class AiOrchestratorEngine @Inject constructor(
    private val modelRegistry: ModelRegistry,
    private val outputRouter: AiOutputRouter,
    private val promptRouter: PromptRouter,
    private val queueManager: InferenceQueueManager
) {
    private val engineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private val _events = MutableSharedFlow<AiEvent>()
    val events: SharedFlow<AiEvent> = _events.asSharedFlow()

    suspend fun processInference(modelId: String, input: AiInput) {
        val model = modelRegistry.getModel(modelId) ?: run {
            _events.emit(AiEvent.Error("Model $modelId not found"))
            return
        }

        queueManager.enqueue {
            engineScope.launch {
                try {
                    _events.emit(AiEvent.InferenceStarted(modelId))
                    
                    val routedInput = if (input is AiInput.Text) {
                        AiInput.Text(promptRouter.route(input, modelId))
                    } else input

                    val output = model.infer(routedInput)
                    outputRouter.routeOutput(modelId, output)
                    _events.emit(AiEvent.InferenceCompleted(modelId))
                } catch (e: Exception) {
                    _events.emit(AiEvent.Error("Inference failed for $modelId: ${e.message}"))
                }
            }
        }
    }

    suspend fun broadcastInference(input: AiInput) {
        modelRegistry.getAllModels().forEach { model ->
            processInference(model.modelId, input)
        }
    }
}

sealed class AiEvent {
    data class InferenceStarted(val modelId: String) : AiEvent()
    data class InferenceCompleted(val modelId: String) : AiEvent()
    data class Error(val message: String) : AiEvent()
}
