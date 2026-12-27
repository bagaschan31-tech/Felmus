package com.felmusic.player.presentation.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.felmusic.player.domain.usecase.GetHomeCatalogUseCase
import java.util.Calendar
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class HomeViewModel(
    getHomeCatalogUseCase: GetHomeCatalogUseCase
) : ViewModel() {

    private val searchExpanded = MutableStateFlow(false)
    private val searchQuery = MutableStateFlow("")

    val uiState: StateFlow<HomeUiState> = combine(
        getHomeCatalogUseCase(),
        searchExpanded,
        searchQuery
    ) { catalog, expanded, query ->
        val trimmed = query.trim()
        val filtered = if (trimmed.isEmpty()) {
            emptyList()
        } else {
            catalog.yourAlbums.filter { album ->
                album.title.contains(trimmed, ignoreCase = true) ||
                    album.artist.contains(trimmed, ignoreCase = true) ||
                    album.formatLabel.contains(trimmed, ignoreCase = true)
            }
        }
        HomeUiState(
            greeting = timeOfDayGreeting(),
            isSearchExpanded = expanded,
            searchQuery = query,
            catalog = catalog,
            filteredAlbums = filtered,
            dataOrigin = catalog.origin
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = HomeUiState(greeting = timeOfDayGreeting())
    )

    fun onIntent(intent: HomeIntent) {
        when (intent) {
            HomeIntent.ToggleSearch -> {
                val next = !searchExpanded.value
                searchExpanded.value = next
                if (!next) {
                    searchQuery.value = ""
                }
            }

            is HomeIntent.UpdateSearchQuery -> {
                searchQuery.value = intent.query
            }

            HomeIntent.ClearSearch -> {
                searchQuery.value = ""
                searchExpanded.value = false
            }
        }
    }

    private fun timeOfDayGreeting(): String {
        return when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
            in 5..11 -> "Good Morning"
            in 12..16 -> "Good Afternoon"
            in 17..21 -> "Good Evening"
            else -> "Late Night Listening"
        }
    }

    companion object {
        fun factory(getHomeCatalogUseCase: GetHomeCatalogUseCase): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return HomeViewModel(getHomeCatalogUseCase) as T
                }
            }
    }
}
