package com.felmusic.player.core.di

import android.content.Context
import com.felmusic.player.core.model.AppThemeMode
import com.felmusic.player.data.local.MusicStore
import com.felmusic.player.data.prototype.PrototypeCatalogDataSource
import com.felmusic.player.data.repository.MusicRepository
import com.felmusic.player.data.repository.PrototypeCatalogRepositoryImpl
import com.felmusic.player.domain.repository.CatalogRepository
import com.felmusic.player.domain.usecase.GetHomeCatalogUseCase
import com.felmusic.player.playback.PlaybackController
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Lightweight manual dependency container.
 * Phase 2 wires the real local library ([MusicRepository]) and playback
 * engine ([PlaybackController]); the Phase 1 prototype catalog stays
 * isolated and is no longer shown as the user's music.
 * A null [context] (unit tests) keeps storage/playback inert.
 */
class AppContainer(context: Context? = null) {

    private val appContext: Context? = context?.applicationContext

    val store: MusicStore by lazy { MusicStore(appContext) }

    val musicRepository: MusicRepository by lazy {
        MusicRepository(appContext, store)
    }

    val playbackController: PlaybackController by lazy {
        PlaybackController(appContext, musicRepository, store)
    }

    /** Phase 1 visual-prototype catalog, kept isolated from real user data. */
    val catalogRepository: CatalogRepository by lazy {
        PrototypeCatalogRepositoryImpl(PrototypeCatalogDataSource)
    }

    val getHomeCatalogUseCase: GetHomeCatalogUseCase by lazy {
        GetHomeCatalogUseCase(catalogRepository)
    }

    private val _themeMode = MutableStateFlow(store.themeMode)
    val themeMode: StateFlow<AppThemeMode> = _themeMode.asStateFlow()

    fun setThemeMode(mode: AppThemeMode) {
        _themeMode.value = mode
        store.themeMode = mode
    }
}
