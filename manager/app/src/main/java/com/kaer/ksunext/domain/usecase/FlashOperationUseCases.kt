package com.kaer.ksunext.domain.usecase

import com.kaer.ksunext.data.flash.FlashRepository
import com.kaer.ksunext.domain.model.FlashOperation

class ExecuteFlashOperationUseCase(private val repository: FlashRepository) {
    operator fun invoke(operation: FlashOperation) = repository.execute(operation)
}
