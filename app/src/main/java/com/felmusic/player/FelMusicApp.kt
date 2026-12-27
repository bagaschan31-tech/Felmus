package com.felmusic.player

import android.app.Application
import com.felmusic.player.core.di.AppContainer

class FelMusicApp : Application() {
    val container: AppContainer by lazy { AppContainer(applicationContext) }
}
