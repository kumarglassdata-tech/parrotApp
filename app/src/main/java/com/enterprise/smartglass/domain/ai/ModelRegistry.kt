package com.enterprise.smartglass.domain.ai

import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

@Singleton
class ModelRegistry @Inject constructor(
    private val providers: Set<@JvmSuppressWildcards AiModelProvider>
) {
    private val _models = MutableStateFlow<Map<String, AiModelProvider>>(
        providers.associateBy { it.modelId }
    )
    val models: StateFlow<Map<String, AiModelProvider>> = _models.asStateFlow()

    fun registerModel(model: AiModelProvider) {
        _models.value = _models.value + (model.modelId to model)
    }

    fun getModel(modelId: String): AiModelProvider? {
        return _models.value[modelId]
    }

    fun getAllModels(): List<AiModelProvider> {
        return _models.value.values.toList()
    }
}
