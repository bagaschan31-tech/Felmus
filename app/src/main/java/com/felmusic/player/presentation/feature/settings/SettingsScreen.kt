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
import androidx.compose.material.icons.rounded.HighQuality
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Waves
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.felmusic.player.R
import com.felmusic.player.core.model.AppThemeMode
import com.felmusic.player.core.ui.FelAdaptiveMetrics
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
    modifier: Modifier = Modifier
) {
    val glass = FelMusicThemeTokens.glassColors
    val horizontalPad = adaptiveMetrics.horizontalPadding

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
            .testTag("settings_screen"),
        contentPadding = PaddingValues(
            start = horizontalPad,
            end = horizontalPad,
            top = 18.dp,
            bottom = bottomContentPadding
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item(key = "settings_header") {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(R.string.settings_title),
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = stringResource(R.string.settings_subtitle),
                    style = MaterialTheme.typography.bodyLarge,
                    color = glass.subtleText
                )
            }
        }

        item(key = "settings_appearance_header") {
            SectionHeader(title = stringResource(R.string.settings_theme_section))
        }

        item(key = "settings_theme_selector") {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                tintColor = FelColors.Lavender
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = stringResource(R.string.settings_theme_mode),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ThemeModeOptionChip(
                            label = stringResource(R.string.settings_theme_system),
                            icon = Icons.Rounded.BrightnessAuto,
                            selected = uiState.themeMode == AppThemeMode.SYSTEM,
                            onClick = { onSelectThemeMode(AppThemeMode.SYSTEM) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("theme_mode_system")
                        )
                        ThemeModeOptionChip(
                            label = stringResource(R.string.settings_theme_light),
                            icon = Icons.Rounded.LightMode,
                            selected = uiState.themeMode == AppThemeMode.LIGHT,
                            onClick = { onSelectThemeMode(AppThemeMode.LIGHT) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("theme_mode_light")
                        )
                        ThemeModeOptionChip(
                            label = stringResource(R.string.settings_theme_dark),
                            icon = Icons.Rounded.DarkMode,
                            selected = uiState.themeMode == AppThemeMode.DARK,
                            onClick = { onSelectThemeMode(AppThemeMode.DARK) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("theme_mode_dark")
                        )
                    }
                }
            }
        }

        item(key = "settings_audio_header") {
            SectionHeader(
                title = stringResource(R.string.settings_audio_section),
                badgeText = "Phase 2"
            )
        }

        item(key = "settings_audio_cards") {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SettingsInfoRowCard(
                    icon = Icons.Rounded.HighQuality,
                    title = stringResource(R.string.settings_flac_decoder),
                    subtitle = stringResource(R.string.settings_flac_decoder_desc),
                    tintColor = FelColors.BabyBlue
                )
                SettingsInfoRowCard(
                    icon = Icons.Rounded.Waves,
                    title = stringResource(R.string.settings_gapless),
                    subtitle = stringResource(R.string.settings_gapless_desc),
                    tintColor = FelColors.Mint
                )
            }
        }

        item(key = "settings_about_header") {
            SectionHeader(title = stringResource(R.string.settings_about_section))
        }

        item(key = "settings_about_card") {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                tintColor = FelColors.Peach
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = "${stringResource(R.string.app_name)} — ${stringResource(R.string.app_tagline)}",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    AboutMetaRow(
                        label = stringResource(R.string.settings_version_label),
                        value = "${uiState.appVersion} (${uiState.applicationId})"
                    )
                    AboutMetaRow(
                        label = stringResource(R.string.settings_architecture_label),
                        value = stringResource(R.string.settings_architecture_value)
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
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val glass = FelMusicThemeTokens.glassColors
    val background = if (selected) {
        FelColors.Lavender.copy(alpha = if (glass.isDark) 0.42f else 0.90f)
    } else {
        glass.chipFill
    }

    Column(
        modifier = modifier
            .defaultMinSize(minHeight = 56.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(background)
            .border(
                width = 1.dp,
                color = if (selected) glass.glassBorderHighlight else glass.glassBorderEdge,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 10.dp),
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
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun SettingsInfoRowCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    tintColor: Color
) {
    val glass = FelMusicThemeTokens.glassColors
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        tintColor = tintColor
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(24.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = glass.subtleText
                )
            }
        }
    }
}

@Composable
private fun AboutMetaRow(
    label: String,
    value: String
) {
    val glass = FelMusicThemeTokens.glassColors
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = glass.subtleText
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
