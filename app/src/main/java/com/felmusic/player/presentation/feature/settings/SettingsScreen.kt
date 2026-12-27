package com.felmusic.player.presentation.feature.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.felmusic.player.core.model.AppThemeMode
import com.felmusic.player.core.ui.FelAdaptiveMetrics
import com.felmusic.player.designsystem.components.GlassButton
import com.felmusic.player.designsystem.components.GlassCard
import com.felmusic.player.designsystem.components.SectionHeader
import com.felmusic.player.designsystem.theme.FelColors
import com.felmusic.player.designsystem.theme.FelMusicThemeTokens

@Composable
fun SettingsScreen(
    uiState: SettingsUiState,
    adaptiveMetrics: FelAdaptiveMetrics,
    bottomContentPadding: Dp,
    onSelectThemeMode: (AppThemeMode) -> Unit,
    onPickFolder: () -> Unit,
    onRescan: () -> Unit,
    modifier: Modifier = Modifier
) {
    val glass = FelMusicThemeTokens.glassColors

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
            .testTag("settings_screen"),
        contentPadding = PaddingValues(
            start = adaptiveMetrics.horizontalPadding,
            end = adaptiveMetrics.horizontalPadding,
            top = 18.dp,
            bottom = bottomContentPadding
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item(key = "settings_header") {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Pengaturan",
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Tampilan Liquid Glass & folder musik",
                    style = MaterialTheme.typography.bodyLarge,
                    color = glass.subtleText
                )
            }
        }

        item(key = "settings_theme_header") {
            SectionHeader(title = "Tampilan")
        }
        item(key = "settings_theme_card") {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp),
                tintColor = FelColors.Lavender
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Mode Tema",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ThemeModeOptionChip(
                            label = "Sistem",
                            icon = Icons.Rounded.BrightnessAuto,
                            selected = uiState.themeMode == AppThemeMode.SYSTEM,
                            testTag = "theme_mode_system",
                            onClick = { onSelectThemeMode(AppThemeMode.SYSTEM) },
                            modifier = Modifier.weight(1f)
                        )
                        ThemeModeOptionChip(
                            label = "Pastel Terang",
                            icon = Icons.Rounded.LightMode,
                            selected = uiState.themeMode == AppThemeMode.LIGHT,
                            testTag = "theme_mode_light",
                            onClick = { onSelectThemeMode(AppThemeMode.LIGHT) },
                            modifier = Modifier.weight(1f)
                        )
                        ThemeModeOptionChip(
                            label = "Liquid Gelap",
                            icon = Icons.Rounded.DarkMode,
                            selected = uiState.themeMode == AppThemeMode.DARK,
                            testTag = "theme_mode_dark",
                            onClick = { onSelectThemeMode(AppThemeMode.DARK) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        item(key = "settings_folder_header") {
            SectionHeader(title = "Folder Musik")
        }
        item(key = "settings_folder_card") {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp),
                tintColor = FelColors.BabyBlue
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FolderOpen,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(28.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = uiState.folderName ?: "Belum ada folder dipilih",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (uiState.isScanning) {
                                    "Sedang memindai…"
                                } else {
                                    "${uiState.trackCount} lagu terbaca · FLAC, MP3, M4A, OGG, OPUS, WAV"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = glass.subtleText
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        GlassButton(
                            onClick = onPickFolder,
                            accentColor = FelColors.BabyBlue,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(if (uiState.folderName == null) "Pilih Folder" else "Ganti Folder")
                        }
                        GlassButton(
                            onClick = onRescan,
                            accentColor = FelColors.Mint,
                            modifier = Modifier.weight(1f),
                            enabled = uiState.folderName != null && !uiState.isScanning
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Text("Pindai Ulang")
                        }
                    }
                }
            }
        }

        item(key = "settings_audio_header") {
            SectionHeader(title = "Mesin Audio")
        }
        item(key = "settings_audio_card") {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp),
                tintColor = FelColors.Mint
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.GraphicEq,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(28.dp)
                    )
                    Column {
                        Text(
                            text = "Media3 ExoPlayer",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "FLAC lossless, putar di latar belakang dengan notifikasi, " +
                                "badge kualitas dibaca dari file asli.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = glass.subtleText
                        )
                    }
                }
            }
        }

        item(key = "settings_about_header") {
            SectionHeader(title = "Tentang FelMusic")
        }
        item(key = "settings_about_card") {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp),
                tintColor = FelColors.Cream
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "FelMusic — Feel Every Note.",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Text(
                        text = "Versi ${uiState.appVersion} · ${uiState.applicationId}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = glass.subtleText
                    )
                    Text(
                        text = "Pemutar musik lokal offline. Tanpa akun, tanpa iklan, " +
                            "tanpa internet. Kotlin + Jetpack Compose + Media3.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = glass.subtleText
                    )
                }
            }
        }
    }
}

@Composable
private fun ThemeModeOptionChip(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val glass = FelMusicThemeTokens.glassColors
    Box(
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(
                if (selected) FelColors.Lavender.copy(alpha = if (glass.isDark) 0.45f else 0.85f)
                else glass.chipFill
            )
            .border(
                width = 1.dp,
                color = if (selected) FelColors.LavenderDeep else glass.glassBorderHighlight,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 10.dp)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
