package com.felmusic.player.domain.usecase

import com.felmusic.player.domain.model.HomeCatalogSnapshot
import com.felmusic.player.domain.repository.CatalogRepository
import kotlinx.coroutines.flow.Flow

class GetHomeCatalogUseCase(
    private val repository: CatalogRepository
) {
    operator fun invoke(): Flow<HomeCatalogSnapshot> = repository.observeHomeCatalog()
}
