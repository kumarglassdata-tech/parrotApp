package com.enterprise.smartglass.di

import com.enterprise.smartglass.domain.engine.MedicalTriageEngine
import com.enterprise.smartglass.domain.engine.RuntimeEngine
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AppModule {

    @Binds
    @Singleton
    abstract fun bindRuntimeEngine(engine: MedicalTriageEngine): RuntimeEngine
}
