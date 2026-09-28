package com.r3ap3redit.anisurgex.screens.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.r3ap3redit.anisurgex.data.models.AnimeItem
import com.r3ap3redit.anisurgex.i18n.LocalAppStrings
import com.r3ap3redit.anisurgex.theme.AppColors

@Composable
fun DiscoveryDialog(
    viewModel: HomeViewModel,
    onDismiss: () -> Unit,
    onAnimeClick: (String) -> Unit,
    onAddToCollection: (AnimeItem) -> Unit = {},
) {
    val strings = LocalAppStrings.current.viewing
    val home by viewModel.uiState.collectAsState()
    val state by viewModel.discoveryState.collectAsState()
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.discovery) },
        text = {
            Column(
                Modifier.fillMaxWidth().heightIn(max = 620.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(strings.discoveryDescription, color = AppColors.textMuted)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Column(Modifier.weight(1f)) {
                        Text(strings.hideCompleted, fontWeight = FontWeight.SemiBold)
                        Text(strings.hideCompletedDescription, color = AppColors.textMuted)
                    }
                    Switch(
                        checked = state.preferences.hideCompleted,
                        onCheckedChange = viewModel::setHideCompleted,
                        enabled = !state.loading && !state.saving,
                    )
                }
                if (state.loading || state.saving) LinearProgressIndicator(Modifier.fillMaxWidth())
                state.error?.let {
                    Text(it, color = AppColors.accent)
                    OutlinedButton(onClick = viewModel::refreshDiscovery) { Text(strings.retry) }
                }
                Text(strings.recommendations, fontWeight = FontWeight.Bold)
                if (state.seedTitles.isNotEmpty()) Text(strings.becauseOf(state.seedTitles.joinToString(", ")), color = AppColors.textMuted)
                if (!state.loading && home.recommended.isEmpty()) {
                    Text(if (state.seedTitles.isEmpty()) strings.noRecommendationSeeds else strings.noRecommendations)
                }
                home.recommended.take(30).forEach { anime ->
                    Surface(tonalElevation = 2.dp, shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp)) {
                        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(anime.displayTitle, Modifier.clickable { onAnimeClick(anime.activeSlug) }, fontWeight = FontWeight.SemiBold)
                            state.reasons[anime.activeSlug]?.takeIf { it.isNotEmpty() }?.let {
                                Text(strings.becauseOf(it.joinToString(", ")), color = AppColors.textMuted)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                TextButton(onClick = { viewModel.dismissRecommendation(anime) }, enabled = !state.saving) { Text(strings.notInterested) }
                                TextButton(onClick = { onAddToCollection(anime) }) { Text(strings.addToCollection) }
                            }
                        }
                    }
                }
                HorizontalDivider()
                Text(strings.manageDismissals, fontWeight = FontWeight.Bold)
                if (state.preferences.notInterestedAnimeIds.isEmpty()) Text(strings.noDismissals, color = AppColors.textMuted)
                else {
                    TextButton(onClick = viewModel::restoreAllRecommendations, enabled = !state.saving) { Text(strings.restoreAll) }
                    state.preferences.notInterestedAnimeIds.forEach { id ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(state.dismissedTitles[id] ?: id, Modifier.weight(1f))
                            TextButton(onClick = { viewModel.restoreRecommendation(id) }, enabled = !state.saving) { Text(strings.restore) }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(strings.close) } },
    )
}
