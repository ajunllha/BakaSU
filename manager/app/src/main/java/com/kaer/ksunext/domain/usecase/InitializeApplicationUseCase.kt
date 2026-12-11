package com.kaer.ksunext.domain.usecase

import com.kaer.ksunext.data.AppSettingsRepository
import com.kaer.ksunext.data.startup.ApplicationInitializationRepository
import com.kaer.ksunext.data.startup.StartupRepository

class InitializeApplicationUseCase(
    private val settingsRepository: AppSettingsRepository,
    private val startupRepository: StartupRepository,
    private val initializationRepository: ApplicationInitializationRepository,
) {
    suspend operator fun invoke() {
        runCatching {
            settingsRepository.preload()
            initializationRepository.initialize()
        }.onSuccess {
            startupRepository.markReady()
        }.onFailure { error ->
            startupRepository.markFailed(error)
        }
    }
}
