package com.r3ap3redit.anisurgex.screens.profiles

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CollectionsBookmark
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.People
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.r3ap3redit.anisurgex.data.services.ViewingContextState
import com.r3ap3redit.anisurgex.i18n.LocalAppStrings
import com.r3ap3redit.anisurgex.screens.watch.mizukiGlass
import com.r3ap3redit.anisurgex.theme.MizukiUi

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
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        HubPill(
            label = active?.name ?: strings.familyProfiles,
            onClick = onProfiles,
        ) { Icon(Icons.Outlined.People, contentDescription = null, tint = MizukiUi.Blue, modifier = Modifier.size(16.dp)) }
        HubPill(
            label = strings.collections,
            onClick = onCollections,
        ) { Icon(Icons.Outlined.CollectionsBookmark, contentDescription = null, tint = MizukiUi.Blue, modifier = Modifier.size(16.dp)) }
        HubPill(
            label = strings.discovery,
            onClick = onDiscovery,
        ) { Icon(Icons.Outlined.Explore, contentDescription = null, tint = MizukiUi.Blue, modifier = Modifier.size(16.dp)) }
        if (insightsEnabled) {
            HubPill(
                label = strings.viewingInsights,
                onClick = onInsights,
            ) { Icon(Icons.Outlined.Insights, contentDescription = null, tint = MizukiUi.Blue, modifier = Modifier.size(16.dp)) }
        }
    }
}

@Composable
private fun HubPill(label: String, onClick: () -> Unit, icon: @Composable () -> Unit) {
    Row(
        modifier = Modifier
            .height(38.dp)
            .mizukiGlass(shape = RoundedCornerShape(999.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 15.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        icon()
        Text(
            label,
            color = MizukiUi.LabelPrimary,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.width(1.dp))
    }
}
