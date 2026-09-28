package com.r3ap3redit.anisurgex.screens.profiles

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.People
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.r3ap3redit.anisurgex.data.services.ViewingContextState
import com.r3ap3redit.anisurgex.i18n.LocalAppStrings
import com.r3ap3redit.anisurgex.screens.watch.mizukiGlass
import com.r3ap3redit.anisurgex.theme.MizukiUi
import com.r3ap3redit.anisurgex.ui.tvFocusableClick

@Composable
fun ViewingHubBar(
    context: ViewingContextState,
    insightsEnabled: Boolean,
    onProfiles: () -> Unit,
    onInsights: () -> Unit,
) {
    val strings = LocalAppStrings.current.viewing
    val active = context.activeProfile
    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        HubPill(active?.name ?: strings.familyProfiles, onProfiles, Modifier.semantics { stateDescription = strings.switchProfile }) {
            if (active != null) ProfilePortrait(active, Modifier.size(28.dp))
            else Icon(Icons.Outlined.People, contentDescription = null, tint = MizukiUi.Blue, modifier = Modifier.size(18.dp))
        }
        if (insightsEnabled) {
            HubPill(strings.wrappedTitle, onInsights) {
                Icon(Icons.Outlined.Insights, contentDescription = null, tint = MizukiUi.Blue, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
private fun HubPill(label: String, onClick: () -> Unit, modifier: Modifier = Modifier, icon: @Composable () -> Unit) {
    Row(
        modifier = modifier.heightIn(min = 48.dp)
            .mizukiGlass(shape = MizukiUi.CornerPill)
            .semantics { role = Role.Button }
            .tvFocusableClick(shape = MizukiUi.CornerPill, onClick = onClick)
            .padding(horizontal = 15.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        icon()
        Text(label, color = MizukiUi.LabelPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}
