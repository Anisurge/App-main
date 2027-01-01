package com.r3ap3redit.anisurgex.screens.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.r3ap3redit.anisurgex.data.models.BffShopItem
import com.r3ap3redit.anisurgex.data.models.UserProfile
import com.r3ap3redit.anisurgex.theme.AppColors
import com.r3ap3redit.anisurgex.ui.ProfileAvatar

@Composable
fun ProfileFramePickerSection(
    user: UserProfile,
    ownedFrames: List<BffShopItem>,
    selectedItemId: String?,
    isSaving: Boolean,
    isLoadingOwned: Boolean = false,
    /** When false, only the chip row (parent SettingCard supplies title/chrome). */
    showChrome: Boolean = true,
    onSelectFrame: (BffShopItem?) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (showChrome) {
                    Modifier
                        .clip(RoundedCornerShape(18.dp))
                        .background(AppColors.surface)
                        .border(1.dp, AppColors.border, RoundedCornerShape(18.dp))
                        .padding(16.dp)
                } else {
                    Modifier
                },
            ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (showChrome) {
            Text(
                "Animated frames",
                color = AppColors.text,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp,
            )
            Text(
                "Tap a frame to equip — saves instantly for profile and chat.",
                color = AppColors.textMuted,
                fontSize = 12.sp,
                lineHeight = 16.sp,
            )
        }

        if (isLoadingOwned && ownedFrames.isEmpty()) {
            CircularProgressIndicator(
                color = AppColors.accent,
                modifier = Modifier
                    .size(28.dp)
                    .align(Alignment.CenterHorizontally),
                strokeWidth = 2.dp,
            )
            return@Column
        }

        if (ownedFrames.isEmpty()) {
            Text(
                "No frames yet — buy some in the Store.",
                color = AppColors.textMuted,
                fontSize = 12.sp,
            )
            return@Column
        }

        // A plain scrolling row keeps its height inside the Account page's vertical scroll.
        // LazyRow was measured with an unbounded height there, so the chips collapsed to a
        // blank strip and the rest of the page never came into view.
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            FramePickChip(
                label = "None",
                selected = selectedItemId == null && user.equippedFrameUrl.isNullOrBlank(),
                isSaving = isSaving,
                accent = AppColors.textMuted,
                onClick = { onSelectFrame(null) },
            ) {
                Box(
                    Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(AppColors.surfaceVariant)
                        .border(1.dp, AppColors.border, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("Off", color = AppColors.textMuted, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
            }
            ownedFrames.forEach { item ->
                val selected = selectedItemId == item.id ||
                    user.equippedFrameItemId == item.id
                FramePickChip(
                    label = item.name,
                    selected = selected,
                    isSaving = isSaving,
                    accent = AppColors.accent,
                    onClick = { onSelectFrame(item) },
                ) {
                    ProfileAvatar(
                        url = user.effectiveAvatar,
                        avatarSize = 44.dp,
                        frameUrl = item.assetUrl,
                        frameCacheKey = item.id,
                        playVideo = false,
                    )
                }
            }
        }

        if (isSaving) {
            CircularProgressIndicator(
                color = AppColors.accent,
                modifier = Modifier.size(20.dp).align(Alignment.CenterHorizontally),
                strokeWidth = 2.dp,
            )
        }
    }
}

@Composable
private fun FramePickChip(
    label: String,
    selected: Boolean,
    isSaving: Boolean,
    accent: Color,
    onClick: () -> Unit,
    preview: @Composable () -> Unit,
) {
    val shape = RoundedCornerShape(16.dp)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(112.dp)
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(
                        if (selected) accent.copy(alpha = 0.22f) else AppColors.surfaceVariant,
                        AppColors.surface,
                    ),
                ),
            )
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = if (selected) accent else AppColors.border,
                shape = shape,
            )
            .clickable(enabled = !isSaving, onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 10.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp),
            contentAlignment = Alignment.Center,
        ) {
            preview()
        }
        Text(
            label,
            color = if (selected) AppColors.text else AppColors.textMuted,
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            lineHeight = 13.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp),
        )
    }
}
