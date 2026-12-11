package com.kaer.ksunext.domain.usecase

import com.kaer.ksunext.data.susfs.SuSFSRepository

class GetSuSFSStatusUseCase(private val repository: SuSFSRepository) {
    suspend operator fun invoke() = repository.getStatus()
}
