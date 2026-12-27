package com.felmusic.player.presentation

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.felmusic.player.core.di.AppContainer
import com.felmusic.player.core.ui.FelAdaptiveMetrics
import com.felmusic.player.core.ui.computeAdaptiveMetrics
import com.felmusic.player.designsystem.components.BottomNavigation
import com.felmusic.player.designsystem.components.GlassNavItem
import com.felmusic.player.designsystem.components.GlassNavigationRail
import com.felmusic.player.designsystem.components.GradientBackground
import com.felmusic.player.designsystem.components.MiniPlayer
import com.felmusic.player.presentation.feature.home.HomeScreen
import com.felmusic.player.presentation.feature.home.HomeViewModel
import com.felmusic.player.presentation.feature.library.LibraryScreen
import com.felmusic.player.presentation.feature.library.LibraryViewModel
import com.felmusic.player.presentation.feature.player.MiniPlayerViewModel
import com.felmusic.player.presentation.feature.player.NowPlayingSheet
import com.felmusic.player.presentation.feature.playlists.PlaylistsScreen
import com.felmusic.player.presentation.feature.playlists.PlaylistsViewModel
import com.felmusic.player.presentation.feature.settings.SettingsScreen
import com.felmusic.player.presentation.feature.settings.SettingsViewModel
import com.felmusic.player.presentation.feature.splash.FelMusicSplashOverlay
import com.felmusic.player.presentation.navigation.FelDestination

@SuppressLint("UnusedBoxWithConstraintsScope")
@Composable
fun FelMusicRoot(
    appContainer: AppContainer,
    modifier: Modifier = Modifier,
    showSplashOnLaunch: Boolean = true
) {
    val navController = rememberNavController()
    var splashVisible by rememberSaveable { mutableStateOf(showSplashOnLaunch) }
    var nowPlayingVisible by rememberSaveable { mutableStateOf(false) }
    val context = LocalContext.current

    val homeViewModel: HomeViewModel = viewModel(
        factory = HomeViewModel.factory(appContainer.musicRepository, appContainer.playbackController)
    )
    val libraryViewModel: LibraryViewModel = viewModel(
        factory = LibraryViewModel.factory(appContainer.musicRepository, appContainer.playbackController)
    )
    val playlistsViewModel: PlaylistsViewModel = viewModel(
        factory = PlaylistsViewModel.factory(appContainer.musicRepository, appContainer.playbackController)
    )
    val settingsViewModel: SettingsViewModel = viewModel(
        factory = SettingsViewModel.factory(appContainer)
    )
    val miniPlayerViewModel: MiniPlayerViewModel = viewModel(
        factory = MiniPlayerViewModel.factory(appContainer.musicRepository, appContainer.playbackController)
    )

    val homeState by homeViewModel.uiState.collectAsStateWithLifecycle()
    val libraryState by libraryViewModel.uiState.collectAsStateWithLifecycle()
    val playlistsState by playlistsViewModel.uiState.collectAsStateWithLifecycle()
    val settingsState by settingsViewModel.uiState.collectAsStateWithLifecycle()
    val miniPlayerState by miniPlayerViewModel.uiState.collectAsStateWithLifecycle()

    val folderPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        if (uri != null) {
            appContainer.musicRepository.onFolderPicked(uri)
        }
    }
    val pickFolder: () -> Unit = { folderPicker.launch(null) }

    // Notification permission for the background-playback controls.
    val notificationPermission = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { /* Playback still works if denied; notification may be hidden. */ }
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context, Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: FelDestination.HOME.route

    val navItems = FelDestination.entries.map { destination ->
        GlassNavItem(
            route = destination.route,
            label = stringResource(destination.labelRes),
            selectedIcon = destination.selectedIcon,
            unselectedIcon = destination.unselectedIcon,
            accentColor = destination.accentColor,
            testTag = destination.testTag
        )
    }

    Box(modifier = modifier.fillMaxSize()) {
        GradientBackground {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val adaptiveMetrics: FelAdaptiveMetrics = computeAdaptiveMetrics(
                    maxWidth = maxWidth,
                    maxHeight = maxHeight
                )

                if (adaptiveMetrics.useNavigationRail) {
                    Row(modifier = Modifier.fillMaxSize()) {
                        GlassNavigationRail(
                            items = navItems,
                            selectedRoute = currentRoute,
                            onItemSelected = { item ->
                                navController.navigatePreservingState(item.route)
                            }
                        )

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        ) {
                            FelNavHost(
                                navController = navController,
                                adaptiveMetrics = adaptiveMetrics,
                                bottomContentPadding = 112.dp,
                                homeViewModel = homeViewModel,
                                homeState = homeState,
                                libraryViewModel = libraryViewModel,
                                libraryState = libraryState,
                                playlistsViewModel = playlistsViewModel,
                                playlistsState = playlistsState,
                                settingsViewModel = settingsViewModel,
                                settingsState = settingsState,
                                onPickFolder = pickFolder
                            )

                            MiniPlayer(
                                player = miniPlayerState.player,
                                onTogglePlayPause = miniPlayerViewModel::togglePlayPause,
                                onNext = miniPlayerViewModel::next,
                                onPrevious = miniPlayerViewModel::previous,
                                onOpenNowPlaying = { nowPlayingVisible = true },
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .windowInsetsPadding(WindowInsets.navigationBars)
                                    .padding(bottom = 12.dp)
                            )
                        }
                    }
                } else {
                    Box(modifier = Modifier.fillMaxSize()) {
                        FelNavHost(
                            navController = navController,
                            adaptiveMetrics = adaptiveMetrics,
                            bottomContentPadding = 188.dp,
                            homeViewModel = homeViewModel,
                            homeState = homeState,
                            libraryViewModel = libraryViewModel,
                            libraryState = libraryState,
                            playlistsViewModel = playlistsViewModel,
                            playlistsState = playlistsState,
                            settingsViewModel = settingsViewModel,
                            settingsState = settingsState,
                            onPickFolder = pickFolder
                        )

                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                        ) {
                            MiniPlayer(
                                player = miniPlayerState.player,
                                onTogglePlayPause = miniPlayerViewModel::togglePlayPause,
                                onNext = miniPlayerViewModel::next,
                                onPrevious = miniPlayerViewModel::previous,
                                onOpenNowPlaying = { nowPlayingVisible = true }
                            )

                            BottomNavigation(
                                items = navItems,
                                selectedRoute = currentRoute,
                                onItemSelected = { item ->
                                    navController.navigatePreservingState(item.route)
                                }
                            )
                        }
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = splashVisible,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            FelMusicSplashOverlay(
                onFinished = { splashVisible = false }
            )
        }
    }

    if (nowPlayingVisible && miniPlayerState.player.hasQueue) {
        NowPlayingSheet(
            uiState = miniPlayerState,
            onDismiss = { nowPlayingVisible = false },
            onTogglePlayPause = miniPlayerViewModel::togglePlayPause,
            onNext = miniPlayerViewModel::next,
            onPrevious = miniPlayerViewModel::previous,
            onSeekTo = miniPlayerViewModel::seekTo,
            onToggleShuffle = miniPlayerViewModel::toggleShuffle,
            onCycleRepeat = miniPlayerViewModel::cycleRepeat,
            onToggleFavorite = miniPlayerViewModel::toggleFavorite,
            onAddToPlaylist = miniPlayerViewModel::addToPlaylist,
            onCreatePlaylistAndAdd = miniPlayerViewModel::createPlaylistAndAdd,
            onPlayQueueItem = miniPlayerViewModel::playQueueItem
        )
    }

    miniPlayerState.player.errorMessage?.let { message ->
        AlertDialog(
            onDismissRequest = miniPlayerViewModel::clearError,
            title = { Text("Pemutaran gagal") },
            text = { Text(message) },
            confirmButton = {
                TextButton(onClick = miniPlayerViewModel::clearError) { Text("Oke") }
            }
        )
    }
}

@Composable
private fun FelNavHost(
    navController: NavHostController,
    adaptiveMetrics: FelAdaptiveMetrics,
    bottomContentPadding: androidx.compose.ui.unit.Dp,
    homeViewModel: HomeViewModel,
    homeState: com.felmusic.player.presentation.feature.home.HomeUiState,
    libraryViewModel: LibraryViewModel,
    libraryState: com.felmusic.player.presentation.feature.library.LibraryUiState,
    playlistsViewModel: PlaylistsViewModel,
    playlistsState: com.felmusic.player.presentation.feature.playlists.PlaylistsUiState,
    settingsViewModel: SettingsViewModel,
    settingsState: com.felmusic.player.presentation.feature.settings.SettingsUiState,
    onPickFolder: () -> Unit
) {
    NavHost(
        navController = navController,
        startDestination = FelDestination.HOME.route,
        modifier = Modifier.fillMaxSize()
    ) {
        composable(FelDestination.HOME.route) {
            HomeScreen(
                uiState = homeState,
                adaptiveMetrics = adaptiveMetrics,
                bottomContentPadding = bottomContentPadding,
                onPickFolder = onPickFolder,
                onOpenSettings = {
                    navController.navigatePreservingState(FelDestination.SETTINGS.route)
                },
                onPlayTrack = homeViewModel::playTrack,
                onPlayAll = homeViewModel::playAll,
                onToggleFavorite = homeViewModel::toggleFavorite,
                onAddToPlaylist = homeViewModel::addToPlaylist,
                onCreatePlaylistAndAdd = homeViewModel::createPlaylistAndAdd
            )
        }
        composable(FelDestination.LIBRARY.route) {
            LibraryScreen(
                uiState = libraryState,
                adaptiveMetrics = adaptiveMetrics,
                bottomContentPadding = bottomContentPadding,
                onPickFolder = onPickFolder,
                onSearchQueryChange = libraryViewModel::updateSearchQuery,
                onSelectSort = libraryViewModel::selectSort,
                onSelectFormatFilter = libraryViewModel::selectFormatFilter,
                onRescan = libraryViewModel::rescan,
                onPlayTrack = libraryViewModel::playTrack,
                onPlayAll = libraryViewModel::playAll,
                onToggleFavorite = libraryViewModel::toggleFavorite,
                onAddToPlaylist = libraryViewModel::addToPlaylist,
                onCreatePlaylistAndAdd = libraryViewModel::createPlaylistAndAdd
            )
        }
        composable(FelDestination.PLAYLISTS.route) {
            PlaylistsScreen(
                uiState = playlistsState,
                adaptiveMetrics = adaptiveMetrics,
                bottomContentPadding = bottomContentPadding,
                onPickFolder = onPickFolder,
                onCreatePlaylist = playlistsViewModel::createPlaylist,
                onDeletePlaylist = playlistsViewModel::deletePlaylist,
                onRemoveFromPlaylist = playlistsViewModel::removeFromPlaylist,
                onPlayTrack = playlistsViewModel::playTrack,
                onPlayAll = playlistsViewModel::playAll,
                onToggleFavorite = playlistsViewModel::toggleFavorite,
                onAddToPlaylist = playlistsViewModel::addToPlaylist,
                onCreatePlaylistAndAdd = playlistsViewModel::createPlaylistAndAdd
            )
        }
        composable(FelDestination.SETTINGS.route) {
            SettingsScreen(
                uiState = settingsState,
                adaptiveMetrics = adaptiveMetrics,
                bottomContentPadding = bottomContentPadding,
                onSelectThemeMode = settingsViewModel::selectThemeMode,
                onPickFolder = onPickFolder,
                onRescan = settingsViewModel::rescan
            )
        }
    }
}

private fun NavHostController.navigatePreservingState(route: String) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}
