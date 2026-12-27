package com.felmusic.player.core.di

import com.felmusic.player.core.model.AppThemeMode
import com.felmusic.player.data.prototype.PrototypeCatalogDataSource
import com.felmusic.player.data.repository.PrototypeCatalogRepositoryImpl
import com.felmusic.player.domain.repository.CatalogRepository
import com.felmusic.player.domain.usecase.GetHomeCatalogUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Lightweight manual dependency container for Phase 1.
 * Avoids annotation-processing DI overhead while keeping clean separation of concerns.
 */
class AppContainer {
    val catalogRepository: CatalogRepository by lazy {
        PrototypeCatalogRepositoryImpl(PrototypeCatalogDataSource)
    }

    val getHomeCatalogUseCase: GetHomeCatalogUseCase by lazy {
        GetHomeCatalogUseCase(catalogRepository)
    }

    private val _themeMode = MutableStateFlow(AppThemeMode.SYSTEM)
    val themeMode: StateFlow<AppThemeMode> = _themeMode.asStateFlow()

    fun setThemeMode(mode: AppThemeMode) {
        _themeMode.value = mode
    }
}
