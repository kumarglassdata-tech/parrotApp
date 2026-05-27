package com.enterprise.smartglass.domain.ai

import kotlinx.coroutines.flow.StateFlow

enum class AiModality {
    TEXT, IMAGE, VIDEO, AUDIO, MULTIMODAL
}

sealed class AiInput {
    data class Text(val text: String) : AiInput()
    data class Image(val bytes: ByteArray) : AiInput()
    data class Audio(val bytes: ByteArray) : AiInput()
    data class Multimodal(val parts: List<AiInput>) : AiInput()
}

sealed class AiOutput {
    data class Text(val content: String) : AiOutput()
    data class Structured(val json: String) : AiOutput()
    data class VisionDetections(val detections: List<Detection>) : AiOutput()
    data class Error(val message: String) : AiOutput()

    data class Detection(
        val label: String,
        val confidence: Float,
        val boundingBox: Rect? = null
    )

    data class Rect(val left: Float, val top: Float, val right: Float, val bottom: Float)
}

enum class ModelState {
    IDLE, INITIALIZING, INFERRING, READY, ERROR
}

interface AiModelProvider {
    val modelId: String
    val state: StateFlow<ModelState>
    
    suspend fun initialize()
    suspend fun infer(input: AiInput): AiOutput
    fun supportsStreaming(): Boolean
    fun supportedModalities(): List<AiModality>
}
