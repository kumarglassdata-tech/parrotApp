package com.enterprise.smartglass.data.ai

import com.enterprise.smartglass.domain.ai.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class VisionModelProvider @Inject constructor() : AiModelProvider {
    override val modelId: String = "edge-vision-yolo"
    
    private val _state = MutableStateFlow(ModelState.IDLE)
    override val state: StateFlow<ModelState> = _state.asStateFlow()

    override suspend fun initialize() {
        _state.value = ModelState.READY
    }

    override suspend fun infer(input: AiInput): AiOutput {
        _state.value = ModelState.INFERRING
        delay(200)
        
        val result = AiOutput.VisionDetections(
            detections = listOf(
                AiOutput.Detection("Patient", 0.98f, AiOutput.Rect(10f, 20f, 100f, 200f)),
                AiOutput.Detection("Oxygen Tank", 0.85f, AiOutput.Rect(150f, 50f, 200f, 150f))
            )
        )
        
        _state.value = ModelState.READY
        return result
    }

    override fun supportsStreaming(): Boolean = false
    override fun supportedModalities(): List<AiModality> = listOf(AiModality.IMAGE)
}
