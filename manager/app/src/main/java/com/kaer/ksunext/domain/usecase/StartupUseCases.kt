package com.kaer.ksunext.domain.usecase

import com.kaer.ksunext.data.startup.StartupRepository

class ObserveStartupStateUseCase(
    private val repository: StartupRepository,
) {
    operator fun invoke() = repository.state
}
