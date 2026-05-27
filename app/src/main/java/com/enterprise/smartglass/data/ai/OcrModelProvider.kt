package com.enterprise.smartglass.data.ai

import com.enterprise.smartglass.domain.ai.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OcrModelProvider @Inject constructor() : AiModelProvider {
    override val modelId: String = "enterprise-ocr-v2"
    
    private val _state = MutableStateFlow(ModelState.IDLE)
    override val state: StateFlow<ModelState> = _state.asStateFlow()

    override suspend fun initialize() {
        _state.value = ModelState.READY
    }

    override suspend fun infer(input: AiInput): AiOutput {
        _state.value = ModelState.INFERRING
        delay(400) // Fast local model
        
        val result = AiOutput.Text("OCR: Detected 'Aspirin 500mg' in frame")
        
        _state.value = ModelState.READY
        return result
    }

    override fun supportsStreaming(): Boolean = false
    override fun supportedModalities(): List<AiModality> = listOf(AiModality.IMAGE)
}
