package com.r3ap3redit.anisurgex.screens.profiles

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CollectionsBookmark
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.People
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.r3ap3redit.anisurgex.data.services.ViewingContextState
import com.r3ap3redit.anisurgex.i18n.LocalAppStrings

@Composable
fun ViewingHubBar(
    context: ViewingContextState,
    insightsEnabled: Boolean,
    onProfiles: () -> Unit,
    onCollections: () -> Unit,
    onDiscovery: () -> Unit,
    onInsights: () -> Unit,
) {
    val strings = LocalAppStrings.current.viewing
    val active = context.profiles.firstOrNull { it.id == context.profileId }
    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        AssistChip(
            onClick = onProfiles,
            label = { Text(active?.name ?: strings.familyProfiles) },
            leadingIcon = { Icon(Icons.Outlined.People, contentDescription = null) },
        )
        AssistChip(
            onClick = onCollections,
            label = { Text(strings.collections) },
            leadingIcon = { Icon(Icons.Outlined.CollectionsBookmark, contentDescription = null) },
        )
        AssistChip(
            onClick = onDiscovery,
            label = { Text(strings.discovery) },
            leadingIcon = { Icon(Icons.Outlined.Explore, contentDescription = null) },
        )
        if (insightsEnabled) {
            AssistChip(
                onClick = onInsights,
                label = { Text(strings.viewingInsights) },
                leadingIcon = { Icon(Icons.Outlined.Insights, contentDescription = null) },
            )
        }
    }
}
