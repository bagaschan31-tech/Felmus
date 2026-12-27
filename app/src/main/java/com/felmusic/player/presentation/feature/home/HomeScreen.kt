package com.felmusic.player.presentation.feature.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.felmusic.player.R
import com.felmusic.player.core.ui.FelAdaptiveMetrics
import com.felmusic.player.designsystem.components.AlbumArtworkCard
import com.felmusic.player.designsystem.components.FelMusicLogo
import com.felmusic.player.designsystem.components.GlassButton
import com.felmusic.player.designsystem.components.GlassCard
import com.felmusic.player.designsystem.components.GlassIconButton
import com.felmusic.player.designsystem.components.SectionHeader
import com.felmusic.player.designsystem.theme.FelColors
import com.felmusic.player.designsystem.theme.FelMusicThemeTokens
import com.felmusic.player.domain.model.PrototypeAlbum

@Composable
fun HomeScreen(
    uiState: HomeUiState,
    adaptiveMetrics: FelAdaptiveMetrics,
    bottomContentPadding: Dp,
    onIntent: (HomeIntent) -> Unit,
    onPlayAlbum: (PrototypeAlbum) -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val catalog = uiState.catalog
    val glass = FelMusicThemeTokens.glassColors
    val horizontalPad = adaptiveMetrics.horizontalPadding

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
            .testTag("home_screen_list"),
        contentPadding = PaddingValues(
            top = 14.dp,
            bottom = bottomContentPadding
        ),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        // Header: FelMusic Logo + Greeting + Search + Settings
        item(key = "home_header") {
            HomeHeader(
                greeting = uiState.greeting,
                isSearchExpanded = uiState.isSearchExpanded,
                onSearchClick = { onIntent(HomeIntent.ToggleSearch) },
                onSettingsClick = onOpenSettings,
                modifier = Modifier.padding(horizontal = horizontalPad)
            )
        }

        // Expandable Frosted Search Bar
        item(key = "home_search_bar") {
            AnimatedVisibility(
                visible = uiState.isSearchExpanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                GlassSearchField(
                    query = uiState.searchQuery,
                    onQueryChange = { onIntent(HomeIntent.UpdateSearchQuery(it)) },
                    onDismiss = { onIntent(HomeIntent.ClearSearch) },
                    modifier = Modifier.padding(horizontal = horizontalPad)
                )
            }
        }

        if (catalog != null) {
            // If actively searching, show filtered prototype results cleanly
            if (uiState.isSearchExpanded && uiState.searchQuery.isNotBlank()) {
                item(key = "search_results_header") {
                    SectionHeader(
                        title = "Matching Preview Albums",
                        badgeText = "${uiState.filteredAlbums.size} found",
                        modifier = Modifier.padding(horizontal = horizontalPad)
                    )
                }

                if (uiState.filteredAlbums.isEmpty()) {
                    item(key = "search_empty") {
                        GlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = horizontalPad),
                            tintColor = FelColors.BabyBlue
                        ) {
                            Text(
                                text = "No prototype albums match \"${uiState.searchQuery}\". Local FLAC file search arrives in Phase 2.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = glass.subtleText
                            )
                        }
                    }
                } else {
                    item(key = "search_results_row") {
                        AlbumHorizontalShelf(
                            albums = uiState.filteredAlbums,
                            cardWidth = adaptiveMetrics.albumCardWidth,
                            horizontalPadding = horizontalPad,
                            onAlbumClick = onPlayAlbum
                        )
                    }
                }
            }

            // Hero Featured Album Card
            item(key = "hero_featured_album") {
                FeaturedAlbumHeroCard(
                    album = catalog.featuredAlbum,
                    isWideLayout = adaptiveMetrics.isWideHeroLayout,
                    onPlayClick = { onPlayAlbum(catalog.featuredAlbum) },
                    modifier = Modifier
                        .padding(horizontal = horizontalPad)
                        .testTag("hero_featured_card")
                )
            }

            // Prototype separation notice chip
            item(key = "prototype_origin_notice") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = horizontalPad),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(glass.chipFill)
                            .border(
                                width = 0.8.dp,
                                color = glass.glassBorderHighlight,
                                shape = RoundedCornerShape(999.dp)
                            )
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.GraphicEq,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = stringResource(R.string.home_prototype_notice),
                                style = MaterialTheme.typography.labelMedium,
                                color = glass.subtleText
                            )
                        }
                    }
                }
            }

            // 1. Recently Played
            item(key = "section_recently_played") {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionHeader(
                        title = stringResource(R.string.home_section_recently_played),
                        badgeText = "${catalog.recentlyPlayed.size} albums",
                        modifier = Modifier.padding(horizontal = horizontalPad)
                    )
                    AlbumHorizontalShelf(
                        albums = catalog.recentlyPlayed,
                        cardWidth = adaptiveMetrics.albumCardWidth,
                        horizontalPadding = horizontalPad,
                        onAlbumClick = onPlayAlbum
                    )
                }
            }

            // 2. Recently Added
            item(key = "section_recently_added") {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionHeader(
                        title = stringResource(R.string.home_section_recently_added),
                        badgeText = "Hi-Res",
                        modifier = Modifier.padding(horizontal = horizontalPad)
                    )
                    AlbumHorizontalShelf(
                        albums = catalog.recentlyAdded,
                        cardWidth = adaptiveMetrics.albumCardWidth,
                        horizontalPadding = horizontalPad,
                        onAlbumClick = onPlayAlbum
                    )
                }
            }

            // 3. Your Albums
            item(key = "section_your_albums") {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionHeader(
                        title = stringResource(R.string.home_section_your_albums),
                        badgeText = "${catalog.yourAlbums.size} total",
                        modifier = Modifier.padding(horizontal = horizontalPad)
                    )
                    AlbumHorizontalShelf(
                        albums = catalog.yourAlbums,
                        cardWidth = adaptiveMetrics.albumCardWidth,
                        horizontalPadding = horizontalPad,
                        onAlbumClick = onPlayAlbum
                    )
                }
            }

            // 4. Favorite Music
            item(key = "section_favorite_music") {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionHeader(
                        title = stringResource(R.string.home_section_favorite_music),
                        badgeText = "Lossless",
                        modifier = Modifier.padding(horizontal = horizontalPad)
                    )
                    AlbumHorizontalShelf(
                        albums = catalog.favoriteMusic,
                        cardWidth = adaptiveMetrics.albumCardWidth,
                        horizontalPadding = horizontalPad,
                        onAlbumClick = onPlayAlbum
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeHeader(
    greeting: String,
    isSearchExpanded: Boolean,
    onSearchClick: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val glass = FelMusicThemeTokens.glassColors
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            FelMusicLogo(size = 46.dp)
            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "$greeting • ${stringResource(R.string.app_tagline)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = glass.subtleText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            GlassIconButton(
                onClick = onSearchClick,
                icon = if (isSearchExpanded) Icons.Rounded.Close else Icons.Rounded.Search,
                contentDescription = stringResource(R.string.cd_search),
                tintColor = if (isSearchExpanded) FelColors.Lavender else null,
                modifier = Modifier.testTag("home_search_button")
            )
            GlassIconButton(
                onClick = onSettingsClick,
                icon = Icons.Outlined.Settings,
                contentDescription = stringResource(R.string.cd_settings),
                modifier = Modifier.testTag("home_settings_button")
            )
        }
    }
}

@Composable
private fun GlassSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val glass = FelMusicThemeTokens.glassColors
    GlassCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        tintColor = FelColors.BabyBlue,
        elevation = 6.dp,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = null,
                tint = glass.subtleText,
                modifier = Modifier.size(20.dp)
            )
            Box(modifier = Modifier.weight(1f)) {
                if (query.isEmpty()) {
                    Text(
                        text = stringResource(R.string.home_search_hint),
                        style = MaterialTheme.typography.bodyMedium,
                        color = glass.subtleText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_search_input")
                )
            }
            IconButton(onClick = onDismiss) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = stringResource(R.string.cd_dismiss_banner),
                    tint = glass.subtleText,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun FeaturedAlbumHeroCard(
    album: PrototypeAlbum,
    isWideLayout: Boolean,
    onPlayClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val glass = FelMusicThemeTokens.glassColors
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(album.artworkResId)
    } else {
        null
    }

    GlassCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(30.dp),
        tintColor = FelColors.Lavender,
        elevation = 14.dp,
        contentPadding = PaddingValues(18.dp),
        onClick = onPlayClick
    ) {
        if (isWideLayout) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HeroArtworkBox(
                    album = album,
                    previewPainter = previewPainter,
                    modifier = Modifier.size(168.dp)
                )
                HeroDetailsColumn(
                    album = album,
                    subtleText = glass.subtleText,
                    chipFill = glass.chipFill,
                    borderHighlight = glass.glassBorderHighlight,
                    onPlayClick = onPlayClick,
                    modifier = Modifier.weight(1f)
                )
            }
        } else {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HeroArtworkBox(
                        album = album,
                        previewPainter = previewPainter,
                        modifier = Modifier
                            .widthIn(min = 104.dp, max = 132.dp)
                            .weight(0.42f)
                            .aspectRatio(1f)
                    )
                    Column(
                        modifier = Modifier.weight(0.58f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(
                                    brush = Brush.horizontalGradient(
                                        colors = listOf(
                                            FelColors.SoftPink.copy(alpha = if (glass.isDark) 0.40f else 0.85f),
                                            FelColors.BabyBlue.copy(alpha = if (glass.isDark) 0.40f else 0.85f)
                                        )
                                    )
                                )
                                .border(
                                    width = 0.8.dp,
                                    color = glass.glassBorderHighlight,
                                    shape = RoundedCornerShape(999.dp)
                                )
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.home_featured_badge),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Text(
                            text = album.title,
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )

                        Text(
                            text = album.artist,
                            style = MaterialTheme.typography.titleMedium,
                            color = glass.subtleText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = album.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = glass.subtleText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 10.dp)
                    )

                    GlassButton(
                        onClick = onPlayClick,
                        accentColor = FelColors.Lavender,
                        modifier = Modifier.testTag("hero_play_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = stringResource(R.string.cd_play_featured),
                            modifier = Modifier.size(20.dp)
                        )
                        Text(text = stringResource(R.string.home_play_now))
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroArtworkBox(
    album: PrototypeAlbum,
    previewPainter: androidx.compose.ui.graphics.painter.Painter?,
    modifier: Modifier = Modifier
) {
    val glass = FelMusicThemeTokens.glassColors
    Box(
        modifier = modifier
            .shadow(
                elevation = 10.dp,
                shape = RoundedCornerShape(22.dp),
                ambientColor = glass.shadowTint,
                spotColor = glass.shadowTint
            )
            .clip(RoundedCornerShape(22.dp))
            .border(
                width = 1.2.dp,
                color = glass.glassBorderHighlight,
                shape = RoundedCornerShape(22.dp)
            )
    ) {
        AsyncImage(
            model = album.artworkResId,
            contentDescription = "${album.title} — ${stringResource(R.string.cd_album_artwork)}",
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
private fun HeroDetailsColumn(
    album: PrototypeAlbum,
    subtleText: Color,
    chipFill: Color,
    borderHighlight: Color,
    onPlayClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(999.dp))
                .background(chipFill)
                .border(
                    width = 0.8.dp,
                    color = borderHighlight,
                    shape = RoundedCornerShape(999.dp)
                )
                .padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            Text(
                text = stringResource(R.string.home_featured_badge),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        Text(
            text = album.title,
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Text(
            text = "${album.artist} • ${album.subtitle}",
            style = MaterialTheme.typography.bodyLarge,
            color = subtleText,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.height(4.dp))

        Row {
            GlassButton(
                onClick = onPlayClick,
                accentColor = FelColors.Lavender,
                modifier = Modifier.testTag("hero_play_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = stringResource(R.string.cd_play_featured),
                    modifier = Modifier.size(20.dp)
                )
                Text(text = stringResource(R.string.home_play_now))
            }
        }
    }
}

@Composable
private fun AlbumHorizontalShelf(
    albums: List<PrototypeAlbum>,
    cardWidth: Dp,
    horizontalPadding: Dp,
    onAlbumClick: (PrototypeAlbum) -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = horizontalPadding),
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        items(items = albums, key = { "${it.id}_${it.formatLabel}" }) { album ->
            AlbumArtworkCard(
                title = album.title,
                artist = album.artist,
                artworkResId = album.artworkResId,
                accentColor = album.accentColor,
                formatBadge = album.formatLabel,
                cardWidth = cardWidth,
                onClick = { onAlbumClick(album) }
            )
        }
    }
}
