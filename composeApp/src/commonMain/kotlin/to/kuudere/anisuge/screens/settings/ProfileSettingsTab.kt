package com.r3ap3redit.anisurgex.screens.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import com.r3ap3redit.anisurgex.ui.Button
import com.r3ap3redit.anisurgex.ui.ButtonDefaults
import com.r3ap3redit.anisurgex.ui.CircularProgressIndicator
import com.r3ap3redit.anisurgex.ui.Icon
import com.r3ap3redit.anisurgex.ui.IconButton
import com.r3ap3redit.anisurgex.ui.OutlinedTextField
import com.r3ap3redit.anisurgex.ui.OutlinedTextFieldDefaults
import com.r3ap3redit.anisurgex.ui.Surface
import com.r3ap3redit.anisurgex.ui.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.composables.icons.lucide.Eye
import com.composables.icons.lucide.EyeOff
import com.composables.icons.lucide.Link
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Palette
import com.composables.icons.lucide.Pencil
import com.composables.icons.lucide.Shield
import com.composables.icons.lucide.User
import com.r3ap3redit.anisurgex.data.models.BffShopItem
import com.r3ap3redit.anisurgex.data.models.UserProfile
import com.r3ap3redit.anisurgex.platform.ChatImagePick
import com.r3ap3redit.anisurgex.platform.rememberProfileImagePicker
import com.r3ap3redit.anisurgex.theme.AppColors
import com.r3ap3redit.anisurgex.ui.MizukiShape
import com.r3ap3redit.anisurgex.ui.OfflineState
import com.r3ap3redit.anisurgex.ui.ProfileAvatar
import top.yukonga.miuix.kmp.squircle.squircleBackground
import top.yukonga.miuix.kmp.squircle.squircleClip

@Composable
private fun profileFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = AppColors.text,
    unfocusedTextColor = AppColors.text,
    focusedBorderColor = AppColors.accent,
    unfocusedBorderColor = AppColors.text.copy(alpha = 0.15f),
    cursorColor = AppColors.accent,
    focusedContainerColor = AppColors.text.copy(alpha = 0.08f),
    unfocusedContainerColor = AppColors.text.copy(alpha = 0.03f),
)

@Composable
private fun ProfileSectionCard(
    icon: ImageVector,
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    entranceIndex: Int? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val cardModifier = if (entranceIndex != null) {
        modifier.fillMaxWidth().padding(bottom = 4.dp).settingsCardEntrance(entranceIndex)
    } else {
        modifier.fillMaxWidth().padding(bottom = 4.dp)
    }
    Column(modifier = cardModifier) {
        Row(
            modifier = Modifier.padding(start = 4.dp, end = 4.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(icon, null, tint = AppColors.accent, modifier = Modifier.size(15.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    title,
                    color = AppColors.text,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                if (description.isNotBlank()) {
                    Text(description, color = AppColors.textMuted, fontSize = 12.sp, lineHeight = 16.sp)
                }
            }
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .squircleBackground(color = AppColors.surface, cornerRadius = MizukiShape.CardRadius)
                .squircleClip(cornerRadius = MizukiShape.CardRadius)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            content()
        }
    }
}

@Composable
private fun ProfileStatTile(label: String, value: String, valueColor: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .squircleBackground(color = AppColors.surfaceVariant, cornerRadius = 16.dp)
            .squircleClip(cornerRadius = 16.dp)
            .padding(vertical = 12.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            value,
            color = valueColor,
            fontSize = 17.sp,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(label, color = AppColors.textMuted, fontSize = 11.sp, modifier = Modifier.padding(top = 2.dp))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProfileHeroCard(
    uiState: SettingsUiState,
    user: UserProfile,
    onPickCustomPfp: () -> Unit,
) {
    val badges = resolveUserBadges(user)
    val photoInteraction = remember { MutableInteractionSource() }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .settingsCardEntrance(0)
            .squircleBackground(color = AppColors.surface, cornerRadius = MizukiShape.SheetRadius)
            .squircleClip(cornerRadius = MizukiShape.SheetRadius),
    ) {
        Column(Modifier.fillMaxWidth()) {
            Box(Modifier.fillMaxWidth()) {
                ProfileCoverBanner(coverUrl = user.chatWallpaperUrl, height = 96)

                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(top = 48.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        Modifier
                            .size(92.dp)
                            .border(2.dp, AppColors.background, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        ProfileAvatar(
                            url = user.effectiveAvatar,
                            avatarSize = 80.dp,
                            frameUrl = user.equippedFrameUrl,
                            frameCacheKey = user.equippedFrameItemId,
                            contentDescription = user.displayName,
                        )
                        if (uiState.isUploadingPfp) {
                            Box(
                                Modifier.size(80.dp).clip(CircleShape).background(Color.Black.copy(alpha = 0.65f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                CircularProgressIndicator(color = AppColors.text, modifier = Modifier.size(26.dp), strokeWidth = 2.5.dp)
                            }
                        }
                    }
                }
            }

            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                ) {
                    Text(
                        user.displayName ?: user.username ?: "Anonymous",
                        color = AppColors.text,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = (-0.4).sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    if (user.isPremium) {
                        Surface(
                            shape = SettingsButtonShape,
                            color = ProfileGoldAccent,
                        ) {
                            Text(
                                "PRO",
                                color = Color.Black,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Black,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }
                    }
                }
                user.username?.takeIf { it.isNotBlank() }?.let {
                    Text(
                        "@$it",
                        color = AppColors.textMuted,
                        fontSize = 13.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    badges.forEach { badge ->
                        ProfileBadgePill(badge.label, badge.color, icon = badge.icon)
                    }
                }

                Box(
                    modifier = Modifier
                        .settingsPressFeedback(photoInteraction, pressedScale = 0.95f, hoveredScale = 1.02f)
                        .squircleBackground(color = AppColors.accent.copy(alpha = 0.16f), cornerRadius = 12.dp)
                        .squircleClip(cornerRadius = 12.dp)
                        .hoverable(photoInteraction)
                        .clickable(
                            enabled = !uiState.isUploadingPfp,
                            interactionSource = photoInteraction,
                            indication = null,
                            onClick = onPickCustomPfp,
                        )
                        .heightIn(min = 44.dp)
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                    ) {
                        Icon(
                            Lucide.Pencil,
                            null,
                            tint = AppColors.accent,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            if (uiState.isUploadingPfp) "Uploading…" else "Change photo",
                            color = AppColors.text,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
                Text(
                    "PNG, JPG, GIF · max 2.5 MB",
                    color = AppColors.textMuted.copy(alpha = 0.8f),
                    fontSize = 11.sp,
                )

                ProfileLevelProgressBar(
                    level = user.level,
                    xp = user.xp,
                    xpToNext = user.xpToNext,
                )

                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ProfileStatTile("Berries", "฿ ${user.coins}", ProfileGoldAccent, Modifier.weight(1f))
                    ProfileStatTile("Level", "${user.level}", Color(0xFF38BDF8), Modifier.weight(1f))
                    ProfileStatTile("Total XP", "${user.xp}", AppColors.text, Modifier.weight(1f))
                }
                Text(
                    "Account ID · ${user.email?.substringBefore("@") ?: "guest"}",
                    color = AppColors.textMuted.copy(alpha = 0.8f),
                    fontSize = 11.sp,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
        }
    }
}

@Composable
private fun ProfileAccountSection(
    uiState: SettingsUiState,
    onPickCustomPfp: () -> Unit,
    onUsernameChange: (String) -> Unit,
    onSaveUsername: () -> Unit,
    onBioChange: (String) -> Unit,
    onWebsiteChange: (String) -> Unit,
    onSaveProfileDetails: () -> Unit,
    onCurrentPasswordChange: (String) -> Unit,
    onNewPasswordChange: (String) -> Unit,
    onConfirmPasswordChange: (String) -> Unit,
    onChangePassword: () -> Unit,
    onEquipFrame: (BffShopItem?) -> Unit,
    onChatProfilePrivacyChange: (Boolean) -> Unit,
) {
    val user = uiState.userProfile ?: return
    val profileDetailsChanged =
        uiState.bioDraft.trim() != user.bio.orEmpty() ||
            uiState.websiteDraft.trim() != user.website.orEmpty()
    val usernameChanged = uiState.usernameDraft.trim() != (user.username ?: "") && uiState.usernameDraft.isNotBlank()
    val fieldColors = profileFieldColors()

    val hero: @Composable () -> Unit = { ProfileHeroCard(uiState, user, onPickCustomPfp) }

    val frames: @Composable () -> Unit = {
        ProfileSectionCard(
            icon = Lucide.Palette,
            title = "Avatar frames",
            description = "Equipped frames sync instantly to your profile, chat and comments.",
            entranceIndex = 1,
        ) {
            ProfileFramePickerSection(
                user = user,
                ownedFrames = uiState.shopOwned,
                selectedItemId = user.equippedFrameItemId,
                isSaving = uiState.isSavingEquippedFrame,
                isLoadingOwned = uiState.isLoadingOwnedFrames,
                showChrome = false,
                onSelectFrame = onEquipFrame,
            )
        }
    }

    val identity: @Composable () -> Unit = {
        ProfileSectionCard(
            icon = Lucide.User,
            title = "Username",
            description = "Unique to this account — shown across chat, comments and your profile. Changing it costs ${uiState.usernameChangeCost} Berries.",
            entranceIndex = 2,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = uiState.usernameDraft,
                    onValueChange = onUsernameChange,
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    leadingIcon = { Text("@", color = AppColors.textMuted, fontSize = 16.sp, fontWeight = FontWeight.Bold) },
                    placeholder = { Text(user.username ?: "Enter username", color = AppColors.textMuted) },
                    shape = SettingsFieldShape,
                    colors = fieldColors,
                )
                val saveUserInteraction = remember { MutableInteractionSource() }
                Button(
                    onClick = onSaveUsername,
                    enabled = usernameChanged && !uiState.isSavingUsername,
                    interactionSource = saveUserInteraction,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AppColors.accent,
                        contentColor = AppColors.onAccent,
                        disabledContainerColor = AppColors.text.copy(alpha = 0.08f),
                        disabledContentColor = AppColors.textMuted,
                    ),
                    shape = SettingsButtonShape,
                    modifier = Modifier
                        .height(56.dp)
                        .settingsPressFeedback(saveUserInteraction, pressedScale = 0.96f, hoveredScale = 1.02f),
                ) {
                    if (uiState.isSavingUsername) {
                        CircularProgressIndicator(color = AppColors.onAccent, modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                    } else {
                        Text("Save", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    val about: @Composable () -> Unit = {
        ProfileSectionCard(
            icon = Lucide.Pencil,
            title = "About you",
            description = "Bio and link shown when people tap your avatar in Community Chat.",
            entranceIndex = 3,
        ) {
            Column {
                Text("Bio", color = AppColors.textMuted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = uiState.bioDraft,
                    onValueChange = onBioChange,
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("What you watch, favorite genres…", color = AppColors.textMuted) },
                    shape = SettingsFieldShape,
                    colors = fieldColors,
                )
                Text(
                    "${uiState.bioDraft.length}/280",
                    color = if (uiState.bioDraft.length > 280) AppColors.error else AppColors.textMuted,
                    fontSize = 11.sp,
                    modifier = Modifier.align(Alignment.End).padding(top = 4.dp),
                )
            }
            Column {
                Text("Website / social link", color = AppColors.textMuted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = uiState.websiteDraft,
                    onValueChange = onWebsiteChange,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = { Icon(Lucide.Link, null, tint = AppColors.textMuted, modifier = Modifier.size(18.dp)) },
                    placeholder = { Text("https://your-site.com", color = AppColors.textMuted) },
                    shape = SettingsFieldShape,
                    colors = fieldColors,
                )
            }
            if (profileDetailsChanged) {
                val saveDetailsInteraction = remember { MutableInteractionSource() }
                Button(
                    onClick = onSaveProfileDetails,
                    enabled = !uiState.isSavingProfileDetails,
                    interactionSource = saveDetailsInteraction,
                    colors = ButtonDefaults.buttonColors(containerColor = AppColors.accent, contentColor = AppColors.onAccent),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                        .settingsPressFeedback(saveDetailsInteraction, pressedScale = 0.97f, hoveredScale = 1.015f),
                    shape = SettingsButtonShape,
                ) {
                    if (uiState.isSavingProfileDetails) {
                        CircularProgressIndicator(color = AppColors.onAccent, modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    } else {
                        Text("Save changes", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    val privacy: @Composable () -> Unit = {
        ProfileSectionCard(
            icon = Lucide.Shield,
            title = "Privacy",
            description = if (user.isPremium) "Control what others see when inspecting your chat profile." else "Premium required to change chat profile privacy.",
            entranceIndex = 4,
        ) {
            SettingsToggleRow(
                title = "Hide watchlist on chat profile",
                checked = user.chatProfilePrivate,
                onCheckedChange = onChatProfilePrivacyChange,
                enabled = user.isPremium && !uiState.isSavingChatProfilePrivacy,
            )
        }
    }

    val password: @Composable () -> Unit = {
        ProfileSectionCard(
            icon = Lucide.Shield,
            title = "Password",
            description = "Update the password for this Anisurge account.",
            entranceIndex = 5,
        ) {
            ChangePasswordSection(
                uiState = uiState,
                onCurrentPasswordChange = onCurrentPasswordChange,
                onNewPasswordChange = onNewPasswordChange,
                onConfirmPasswordChange = onConfirmPasswordChange,
                onChangePassword = onChangePassword,
            )
        }
    }

    BoxWithConstraints(Modifier.fillMaxWidth()) {
        if (maxWidth >= 720.dp) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(20.dp), verticalAlignment = Alignment.Top) {
                Column(Modifier.weight(0.85f), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    hero()
                    frames()
                }
                Column(Modifier.weight(1.15f), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    identity()
                    about()
                    privacy()
                    password()
                    Spacer(Modifier.height(80.dp))
                }
            }
        } else {
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                hero()
                identity()
                frames()
                about()
                privacy()
                password()
                Spacer(Modifier.height(80.dp))
            }
        }
    }
}

@Composable
private fun ChangePasswordSection(
    uiState: SettingsUiState,
    onCurrentPasswordChange: (String) -> Unit,
    onNewPasswordChange: (String) -> Unit,
    onConfirmPasswordChange: (String) -> Unit,
    onChangePassword: () -> Unit,
) {
    val canSubmit = uiState.currentPassword.isNotBlank() &&
        uiState.newPassword.length >= 8 &&
        uiState.confirmPassword.isNotBlank() &&
        !uiState.isChangingPassword
    val submitInteraction = remember { MutableInteractionSource() }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SettingsPasswordField(
            value = uiState.currentPassword,
            onValueChange = onCurrentPasswordChange,
            placeholder = "Current password",
        )
        SettingsPasswordField(
            value = uiState.newPassword,
            onValueChange = onNewPasswordChange,
            placeholder = "New password (min 8 characters)",
        )
        SettingsPasswordField(
            value = uiState.confirmPassword,
            onValueChange = onConfirmPasswordChange,
            placeholder = "Retype new password",
        )
        Button(
            onClick = onChangePassword,
            enabled = canSubmit,
            interactionSource = submitInteraction,
            colors = ButtonDefaults.buttonColors(
                containerColor = AppColors.accent,
                contentColor = AppColors.onAccent,
                disabledContainerColor = AppColors.text.copy(alpha = 0.08f),
                disabledContentColor = AppColors.textMuted,
            ),
            shape = SettingsButtonShape,
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .settingsPressFeedback(submitInteraction, pressedScale = 0.97f, hoveredScale = 1.015f),
        ) {
            if (uiState.isChangingPassword) {
                CircularProgressIndicator(
                    color = AppColors.onAccent,
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                )
            } else {
                Text("Update Password", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun SettingsPasswordField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
) {
    var passwordVisible by remember { mutableStateOf(false) }

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        modifier = modifier.fillMaxWidth(),
        placeholder = { Text(placeholder, color = AppColors.textMuted) },
        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
        trailingIcon = {
            IconButton(
                onClick = { passwordVisible = !passwordVisible },
                modifier = Modifier.size(44.dp),
            ) {
                Icon(
                    imageVector = if (passwordVisible) Lucide.Eye else Lucide.EyeOff,
                    contentDescription = if (passwordVisible) "Hide password" else "Show password",
                    tint = AppColors.textMuted,
                    modifier = Modifier.size(18.dp),
                )
            }
        },
        shape = SettingsFieldShape,
        colors = profileFieldColors(),
    )
}

@Composable
internal fun MobileProfileAccountDetail(
    uiState: SettingsUiState,
    viewModel: SettingsViewModel,
    onBack: () -> Unit,
) {
    val pickPfp = rememberProfileImagePicker(viewModel::onCustomPfpPicked, viewModel::uploadCustomPfp)
    val accountScrollState = rememberScrollState()
    LaunchedEffect(Unit) {
        accountScrollState.scrollTo(0)
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(AppColors.backgroundGradient),
    ) {
        IosPageHeader(
            title = "Account",
            subtitle = "Photo, username, and password",
            icon = Lucide.User,
            iconColor = Color(0xFF8B5CF6),
            onBack = onBack,
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(accountScrollState)
                .padding(horizontal = 20.dp, vertical = 16.dp)
                .padding(bottom = settingsBottomClearance()),
        ) {
            if (uiState.userProfile != null) {
                ProfileAccountSection(
                    uiState = uiState,
                    onPickCustomPfp = pickPfp,
                    onUsernameChange = viewModel::setUsernameDraft,
                    onSaveUsername = viewModel::saveUsername,
                    onBioChange = viewModel::setBioDraft,
                    onWebsiteChange = viewModel::setWebsiteDraft,
                    onSaveProfileDetails = viewModel::saveProfileDetails,
                    onCurrentPasswordChange = viewModel::setCurrentPassword,
                    onNewPasswordChange = viewModel::setNewPassword,
                    onConfirmPasswordChange = viewModel::setConfirmPassword,
                    onChangePassword = viewModel::changePassword,
                    onEquipFrame = viewModel::equipShopFrame,
                    onChatProfilePrivacyChange = viewModel::setChatProfilePrivate,
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ProfileTab(
    uiState: SettingsUiState,
    onUploadVideo: suspend (ChatImagePick) -> Result<Unit>,
    onRetry: () -> Unit = {},
    onPickCustomPfp: (ChatImagePick?) -> Unit = {},
    onOpenAccount: () -> Unit = {},
    onCloseAccount: () -> Unit = {},
    onUsernameChange: (String) -> Unit = {},
    onSaveUsername: () -> Unit = {},
    onBioChange: (String) -> Unit = {},
    onWebsiteChange: (String) -> Unit = {},
    onSaveProfileDetails: () -> Unit = {},
    onCurrentPasswordChange: (String) -> Unit = {},
    onNewPasswordChange: (String) -> Unit = {},
    onConfirmPasswordChange: (String) -> Unit = {},
    onChangePassword: () -> Unit = {},
    onEquipFrame: (BffShopItem?) -> Unit = {},
    onChatProfilePrivacyChange: (Boolean) -> Unit = {},
    onBuyPremium: () -> Unit = {},
    onTabSelect: (SettingsTab) -> Unit = {},
    onLogout: () -> Unit = {},
    isLoggingOut: Boolean = false,
    navItems: List<SettingsNavItem> = emptyList(),
) {
    val pickPfp = rememberProfileImagePicker(onPickCustomPfp, onUploadVideo)
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.fillMaxWidth()) {
            if (uiState.showProfileAccount && uiState.userProfile != null) {
                ProfileAccountSection(
                    uiState = uiState,
                    onPickCustomPfp = pickPfp,
                    onUsernameChange = onUsernameChange,
                    onSaveUsername = onSaveUsername,
                    onBioChange = onBioChange,
                    onWebsiteChange = onWebsiteChange,
                    onSaveProfileDetails = onSaveProfileDetails,
                    onCurrentPasswordChange = onCurrentPasswordChange,
                    onNewPasswordChange = onNewPasswordChange,
                    onConfirmPasswordChange = onConfirmPasswordChange,
                    onChangePassword = onChangePassword,
                    onEquipFrame = onEquipFrame,
                    onChatProfilePrivacyChange = onChatProfilePrivacyChange,
                )
            } else {
                DesktopSettingsOverview(
                    navItems = navItems,
                    uiState = uiState,
                    onItemClick = onTabSelect,
                    onOpenAccount = onOpenAccount,
                    onBuyPremium = onBuyPremium,
                    onRetry = onRetry,
                    onLogout = onLogout,
                    isLoggingOut = isLoggingOut,
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun MobileProfileContent(
    uiState: SettingsUiState,
    onRetry: () -> Unit = {},
    onPickCustomPfp: () -> Unit = {},
    onEquipFrame: (BffShopItem?) -> Unit = {},
    onEditProfile: () -> Unit = {},
    onTabSelect: (SettingsTab) -> Unit = {},
) {
    if (uiState.isOffline && uiState.userProfile == null) {
        OfflineState(
            onRetry = onRetry,
            isLoading = uiState.isLoadingProfile,
            modifier = Modifier.fillMaxWidth().height(400.dp),
        )
    } else if (uiState.isLoadingProfile && uiState.userProfile == null) {
        Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = AppColors.text)
        }
    } else if (!uiState.isSignedIn || uiState.userProfile == null) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 48.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                if (uiState.isSignedIn && uiState.errorMessage != null) {
                    Text(uiState.errorMessage, color = AppColors.textMuted, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(16.dp))
                    Button(onClick = onRetry, shape = SettingsButtonShape) { Text("Retry") }
                } else {
                    Text("Please log in to view your profile", color = AppColors.textMuted)
                }
            }
        }
    } else {
        ModernMobileProfileDashboard(
            uiState = uiState,
            onTabSelect = onTabSelect,
            onOpenAccount = onEditProfile,
        )
    }
}
