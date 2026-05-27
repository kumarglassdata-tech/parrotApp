package com.enterprise.smartglass.di

import com.enterprise.smartglass.data.ai.GeminiProProvider
import com.enterprise.smartglass.data.ai.OcrModelProvider
import com.enterprise.smartglass.data.ai.VisionModelProvider
import com.enterprise.smartglass.domain.ai.AiModelProvider
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet

@Module
@InstallIn(SingletonComponent::class)
abstract class AiModule {

    @Binds
    @IntoSet
    abstract fun bindGeminiProvider(geminiProProvider: GeminiProProvider): AiModelProvider

    @Binds
    @IntoSet
    abstract fun bindOcrProvider(ocrModelProvider: OcrModelProvider): AiModelProvider

    @Binds
    @IntoSet
    abstract fun bindVisionProvider(visionModelProvider: VisionModelProvider): AiModelProvider
}
