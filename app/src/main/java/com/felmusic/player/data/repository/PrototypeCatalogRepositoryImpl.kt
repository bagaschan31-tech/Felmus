package com.felmusic.player.data.repository

import com.felmusic.player.data.prototype.PrototypeCatalogDataSource
import com.felmusic.player.domain.model.HomeCatalogSnapshot
import com.felmusic.player.domain.model.PrototypeAlbum
import com.felmusic.player.domain.repository.CatalogRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class PrototypeCatalogRepositoryImpl(
    private val dataSource: PrototypeCatalogDataSource = PrototypeCatalogDataSource
) : CatalogRepository {

    private val snapshotFlow = MutableStateFlow(dataSource.createSnapshot())

    override fun observeHomeCatalog(): Flow<HomeCatalogSnapshot> = snapshotFlow.asStateFlow()

    override fun getAllPrototypeAlbums(): List<PrototypeAlbum> = dataSource.allPrototypeAlbums()
}
