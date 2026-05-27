package com.enterprise.smartglass.domain.ai

import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

@Singleton
class AiUiStateCoordinator @Inject constructor() {
    private val _uiState = MutableStateFlow(AiUiState())
    val uiState: StateFlow<AiUiState> = _uiState.asStateFlow()

    fun updateState(modelOutput: ModelOutput) {
        _uiState.update { current ->
            current.copy(
                outputs = current.outputs + (modelOutput.modelId to modelOutput),
                history = (current.history + modelOutput).takeLast(50)
            )
        }
    }

    fun clearState() {
        _uiState.value = AiUiState()
    }
}

data class AiUiState(
    val outputs: Map<String, ModelOutput> = emptyMap<String, ModelOutput>(),
    val history: List<ModelOutput> = emptyList<ModelOutput>(),
    val activeInferences: Set<String> = emptySet<String>()
)
