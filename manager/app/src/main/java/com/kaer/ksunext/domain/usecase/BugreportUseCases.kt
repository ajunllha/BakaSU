package com.kaer.ksunext.domain.usecase

import java.io.File
import com.kaer.ksunext.data.logging.BugreportRepository

class GenerateBugreportUseCase(
    private val repository: BugreportRepository,
) {
    operator fun invoke(): File = repository.create()
}
