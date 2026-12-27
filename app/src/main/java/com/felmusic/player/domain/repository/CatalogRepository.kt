package com.felmusic.player.domain.repository

import com.felmusic.player.domain.model.HomeCatalogSnapshot
import com.felmusic.player.domain.model.PrototypeAlbum
import kotlinx.coroutines.flow.Flow

interface CatalogRepository {
    fun observeHomeCatalog(): Flow<HomeCatalogSnapshot>
    fun getAllPrototypeAlbums(): List<PrototypeAlbum>
}
