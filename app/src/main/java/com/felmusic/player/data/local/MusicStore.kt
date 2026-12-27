package com.felmusic.player.data.local

import android.content.Context
import android.content.SharedPreferences
import com.felmusic.player.core.model.AppThemeMode
import com.felmusic.player.domain.model.UserPlaylist
import org.json.JSONArray
import org.json.JSONObject

/**
 * Small local persistence for Phase 2 (SharedPreferences + JSON).
 * Stores: picked folder, favorites, user playlists, play history,
 * last track/position for resume, and theme mode. No account, no cloud.
 * A null [context] (unit tests) turns every operation into an in-memory no-op.
 */
class MusicStore(context: Context?) {

    private val prefs: SharedPreferences? =
        context?.applicationContext?.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    var folderUri: String?
        get() = prefs?.getString(KEY_FOLDER_URI, null)
        set(value) = prefs?.edit()?.putString(KEY_FOLDER_URI, value)?.apply() ?: Unit

    var folderName: String?
        get() = prefs?.getString(KEY_FOLDER_NAME, null)
        set(value) = prefs?.edit()?.putString(KEY_FOLDER_NAME, value)?.apply() ?: Unit

    var themeMode: AppThemeMode
        get() = runCatching {
            AppThemeMode.valueOf(prefs?.getString(KEY_THEME, null) ?: AppThemeMode.SYSTEM.name)
        }.getOrDefault(AppThemeMode.SYSTEM)
        set(value) = prefs?.edit()?.putString(KEY_THEME, value.name)?.apply() ?: Unit

    fun favorites(): Set<String> =
        prefs?.getStringSet(KEY_FAVORITES, emptySet())?.toSet() ?: emptySet()

    fun saveFavorites(ids: Set<String>) {
        prefs?.edit()?.putStringSet(KEY_FAVORITES, ids)?.apply()
    }

    fun history(): List<String> = decodeStringList(prefs?.getString(KEY_HISTORY, null))

    fun saveHistory(ids: List<String>) {
        prefs?.edit()?.putString(KEY_HISTORY, JSONArray(ids).toString())?.apply()
    }

    fun playlists(): List<UserPlaylist> {
        val raw = prefs?.getString(KEY_PLAYLISTS, null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            List(array.length()) { i ->
                val obj = array.getJSONObject(i)
                UserPlaylist(
                    id = obj.getString("id"),
                    name = obj.getString("name"),
                    trackIds = decodeStringList(obj.optString("trackIds", null)),
                    createdAt = obj.optLong("createdAt", 0L)
                )
            }
        }.getOrDefault(emptyList())
    }

    fun savePlaylists(playlists: List<UserPlaylist>) {
        val array = JSONArray()
        playlists.forEach { playlist ->
            array.put(
                JSONObject()
                    .put("id", playlist.id)
                    .put("name", playlist.name)
                    .put("trackIds", JSONArray(playlist.trackIds).toString())
                    .put("createdAt", playlist.createdAt)
            )
        }
        prefs?.edit()?.putString(KEY_PLAYLISTS, array.toString())?.apply()
    }

    var lastTrackId: String?
        get() = prefs?.getString(KEY_LAST_TRACK, null)
        set(value) = prefs?.edit()?.putString(KEY_LAST_TRACK, value)?.apply() ?: Unit

    var lastPositionMs: Long
        get() = prefs?.getLong(KEY_LAST_POSITION, 0L) ?: 0L
        set(value) = prefs?.edit()?.putLong(KEY_LAST_POSITION, value)?.apply() ?: Unit

    private fun decodeStringList(raw: String?): List<String> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            List(array.length()) { array.getString(it) }
        }.getOrDefault(emptyList())
    }

    private companion object {
        const val PREFS_NAME = "felmusic_store"
        const val KEY_FOLDER_URI = "folder_uri"
        const val KEY_FOLDER_NAME = "folder_name"
        const val KEY_THEME = "theme_mode"
        const val KEY_FAVORITES = "favorites"
        const val KEY_HISTORY = "history"
        const val KEY_PLAYLISTS = "playlists"
        const val KEY_LAST_TRACK = "last_track_id"
        const val KEY_LAST_POSITION = "last_position_ms"
    }
}
