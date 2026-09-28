package com.r3ap3redit.anisurgex.screens.profiles

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.r3ap3redit.anisurgex.AppComponent
import com.r3ap3redit.anisurgex.data.models.CreateViewingProfileRequest
import com.r3ap3redit.anisurgex.data.models.ProfileState
import com.r3ap3redit.anisurgex.data.models.UpdateViewingProfileRequest
import com.r3ap3redit.anisurgex.data.models.ViewingProfile
import com.r3ap3redit.anisurgex.data.services.ViewingFeaturesService
import com.r3ap3redit.anisurgex.data.services.ViewingProfileContext
import com.r3ap3redit.anisurgex.i18n.LocalAppStrings
import com.r3ap3redit.anisurgex.screens.watch.mizukiGlass
import com.r3ap3redit.anisurgex.theme.AppColors
import com.r3ap3redit.anisurgex.theme.MizukiUi
import kotlinx.coroutines.launch

private enum class ProfileAction { SELECT, SETUP, CREATE, EDIT, DELETE }

@Composable
fun FamilyProfilesDialog(
    onDismiss: () -> Unit,
    onProfileSelected: () -> Unit,
    required: Boolean = false,
    service: ViewingFeaturesService = AppComponent.viewingFeaturesService,
) {
    val strings = LocalAppStrings.current.viewing
    val context by ViewingProfileContext.state.collectAsState()
    val scope = rememberCoroutineScope()
    var action by remember { mutableStateOf(ProfileAction.SELECT) }
    var selected by remember { mutableStateOf<ViewingProfile?>(null) }
    var name by remember { mutableStateOf("") }
    var child by remember { mutableStateOf(true) }
    var maxAge by remember { mutableStateOf(13) }
    var blockUnrated by remember { mutableStateOf(true) }
    var pin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }
    var parentPin by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val parentSelected = context.isPrimary && !context.locked && !context.loading

    fun resetForm(next: ProfileAction, profile: ViewingProfile? = null) {
        action = next
        selected = profile
        name = profile?.name.orEmpty()
        child = profile?.isChild ?: true
        maxAge = profile?.maxAgeRating ?: 13
        blockUnrated = profile?.blockUnrated ?: true
        pin = ""
        confirmPin = ""
        parentPin = ""
        error = null
    }

    fun submit(leaveOnSuccess: Boolean = false, operation: suspend () -> Result<ProfileState>) {
        if (busy) return
        busy = true
        error = null
        scope.launch {
            try {
                operation().fold(
                    onSuccess = {
                        resetForm(ProfileAction.SELECT)
                        if (leaveOnSuccess) onProfileSelected()
                    },
                    onFailure = { error = it.message ?: strings.viewingError },
                )
            } finally {
                busy = false
            }
        }
    }

    AlertDialog(
        onDismissRequest = { if (!busy && !required) onDismiss() },
        containerColor = AppColors.surface,
        shape = MizukiUi.CornerContainer,
        title = { Text(if (required) strings.chooseProfile else strings.familyProfiles, color = MizukiUi.LabelPrimary, fontWeight = FontWeight.ExtraBold) },
        text = {
            Column(
                Modifier.fillMaxWidth().heightIn(max = 560.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (context.loading) CircularProgressIndicator(color = MizukiUi.Blue, modifier = Modifier.align(Alignment.CenterHorizontally))
                if (context.error != null) {
                    Text(strings.profileUnavailableDescription, color = MizukiUi.LabelSecondary, fontSize = 13.sp)
                    TextButton(onClick = { submit { service.refreshProfiles() } }, enabled = !busy) {
                        Text(strings.retry, color = MizukiUi.Blue, fontWeight = FontWeight.SemiBold)
                    }
                }
                when (action) {
                    ProfileAction.SELECT -> {
                        Text(strings.familyDescription, color = MizukiUi.LabelSecondary, fontSize = 13.sp)
                        context.profiles.forEach { profile ->
                            val active = profile.id == context.profileId && !context.locked
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .mizukiGlass(shape = MizukiUi.CornerCard, selected = active)
                                    .clickable(enabled = !busy) {
                                        if (active) {
                                            onProfileSelected()
                                        } else if (profile.hasPin || (profile.isPrimary && context.familyEnabled == true)) {
                                            selected = profile
                                            pin = ""
                                            error = null
                                        } else {
                                            submit(leaveOnSuccess = true) { service.selectProfile(profile.id) }
                                        }
                                    }
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        profile.name,
                                        color = MizukiUi.LabelPrimary,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.sp,
                                    )
                                    Text(
                                        when {
                                            profile.isPrimary -> strings.primaryProfile
                                            profile.isChild -> strings.childProfile
                                            else -> strings.profileName
                                        },
                                        color = MizukiUi.LabelSecondary,
                                        fontSize = 12.sp,
                                    )
                                }
                                if (active) {
                                    Icon(
                                        Icons.Filled.CheckCircle,
                                        contentDescription = null,
                                        tint = MizukiUi.Blue,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                                if (parentSelected && context.familyEnabled == true) {
                                    TextButton(onClick = { resetForm(ProfileAction.EDIT, profile) }, enabled = !busy) {
                                        Text(strings.edit, color = MizukiUi.Blue)
                                    }
                                }
                            }
                        }
                        selected?.let { profile ->
                            HorizontalDivider(color = MizukiUi.Separator)
                            Text(profile.name, color = MizukiUi.LabelPrimary, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                            PinField(pin, { pin = it }, strings.profilePin, enabled = !busy)
                            Button(
                                onClick = { submit(leaveOnSuccess = true) { service.selectProfile(profile.id, pin) } },
                                enabled = !busy && isValidProfilePin(pin),
                                shape = MizukiUi.CornerPill,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MizukiUi.Blue,
                                    contentColor = AppColors.onAccent,
                                ),
                            ) { Text(strings.switchProfile, fontWeight = FontWeight.SemiBold) }
                        }
                        if (parentSelected) {
                            if (context.familyEnabled != true) {
                                TextButton(onClick = { resetForm(ProfileAction.SETUP) }, enabled = !busy) {
                                    Text(strings.setupFamily, color = MizukiUi.Blue, fontWeight = FontWeight.SemiBold)
                                }
                            } else {
                                TextButton(
                                    onClick = { resetForm(ProfileAction.CREATE) },
                                    enabled = !busy && context.profiles.size < 6,
                                ) {
                                    Text(strings.addProfile, color = if (context.profiles.size < 6) MizukiUi.Blue else MizukiUi.LabelTertiary, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                    ProfileAction.SETUP -> {
                        Text(strings.familyDescription, color = MizukiUi.LabelSecondary, fontSize = 13.sp)
                        PinField(pin, { pin = it }, strings.parentPin, enabled = !busy)
                        PinField(confirmPin, { confirmPin = it }, strings.confirmPin, enabled = !busy)
                        Text(strings.pinRequirements, color = MizukiUi.LabelTertiary, fontSize = 12.sp)
                        if (confirmPin.isNotEmpty() && pin != confirmPin) Text(strings.pinMismatch, color = MizukiUi.Red, fontSize = 13.sp)
                    }
                    ProfileAction.CREATE, ProfileAction.EDIT -> {
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it.take(32) },
                            label = { Text(strings.profileName) },
                            singleLine = true,
                            enabled = !busy,
                            shape = MizukiUi.CornerInput,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        if (selected?.isPrimary != true) {
                            ProfileToggle(strings.childProfile, child, { child = it }, !busy)
                            if (child) {
                                Text(strings.maxAgeRating, color = MizukiUi.LabelPrimary, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                                ) {
                                    listOf(0, 13, 16, 18).forEach { age ->
                                        FilterChip(
                                            selected = maxAge == age,
                                            onClick = { maxAge = age },
                                            label = { Text(strings.ageRating(age)) },
                                            enabled = !busy,
                                            shape = MizukiUi.CornerPill,
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = MizukiUi.Blue,
                                                selectedLabelColor = AppColors.onAccent,
                                            ),
                                        )
                                    }
                                }
                                ProfileToggle(strings.blockUnrated, blockUnrated, { blockUnrated = it }, !busy)
                                Text(strings.blockUnratedDescription, color = MizukiUi.LabelTertiary, fontSize = 12.sp)
                            }
                        }
                        PinField(pin, { pin = it }, strings.profilePin, enabled = !busy)
                        Text(strings.pinRequirements, color = MizukiUi.LabelTertiary, fontSize = 12.sp)
                        PinField(parentPin, { parentPin = it }, strings.parentPin, enabled = !busy)
                        if (action == ProfileAction.EDIT && selected?.isPrimary == false) {
                            TextButton(onClick = { action = ProfileAction.DELETE }, enabled = !busy) {
                                Text(strings.deleteProfile, color = MizukiUi.Red, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                    ProfileAction.DELETE -> {
                        Text(strings.deleteProfileConfirmation(selected?.name.orEmpty()), color = MizukiUi.LabelPrimary, fontSize = 13.sp)
                        PinField(parentPin, { parentPin = it }, strings.parentPin, enabled = !busy)
                    }
                }
                error?.let { Text(it, color = MizukiUi.Red, fontSize = 13.sp) }
                if (busy) CircularProgressIndicator(color = MizukiUi.Blue, modifier = Modifier.align(Alignment.CenterHorizontally))
                Spacer(Modifier.height(1.dp))
            }
        },
        confirmButton = {
            when (action) {
                ProfileAction.SELECT -> Unit
                ProfileAction.SETUP -> Button(
                    onClick = { submit { service.setupFamily(pin) } },
                    enabled = !busy && isValidProfilePin(pin) && pin == confirmPin,
                    shape = MizukiUi.CornerPill,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MizukiUi.Blue,
                        contentColor = AppColors.onAccent,
                    ),
                ) { Text(strings.setupFamily, fontWeight = FontWeight.SemiBold) }
                ProfileAction.CREATE, ProfileAction.EDIT -> Button(
                    onClick = {
                        val current = selected
                        if (action == ProfileAction.CREATE) {
                            submit {
                                service.createProfile(CreateViewingProfileRequest(
                                    name = name.trim(),
                                    isChild = child,
                                    maxAgeRating = if (child) maxAge else null,
                                    blockUnrated = child && blockUnrated,
                                    pin = pin.takeIf { it.isNotBlank() },
                                    parentPin = parentPin,
                                ))
                            }
                        } else if (current != null) {
                            submit {
                                service.updateProfile(current.id, UpdateViewingProfileRequest(
                                    name = name.trim(),
                                    isChild = if (current.isPrimary) false else child,
                                    maxAgeRating = if (!current.isPrimary && child) maxAge else null,
                                    blockUnrated = !current.isPrimary && child && blockUnrated,
                                    pin = pin.takeIf { it.isNotBlank() },
                                    parentPin = parentPin,
                                ))
                            }
                        }
                    },
                    enabled = !busy && name.isNotBlank() && isValidProfilePin(parentPin) &&
                        (pin.isBlank() || isValidProfilePin(pin)),
                    shape = MizukiUi.CornerPill,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MizukiUi.Blue,
                        contentColor = AppColors.onAccent,
                    ),
                ) { Text(strings.save, fontWeight = FontWeight.SemiBold) }
                ProfileAction.DELETE -> Button(
                    onClick = { selected?.let { submit { service.deleteProfile(it.id, parentPin) } } },
                    enabled = !busy && isValidProfilePin(parentPin),
                    shape = MizukiUi.CornerPill,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MizukiUi.Red,
                        contentColor = AppColors.onAccent,
                    ),
                ) { Text(strings.delete, fontWeight = FontWeight.SemiBold) }
            }
        },
        dismissButton = {
            if (action != ProfileAction.SELECT) {
                TextButton(onClick = { resetForm(ProfileAction.SELECT) }, enabled = !busy) {
                    Text(strings.back, color = MizukiUi.LabelSecondary)
                }
            } else if (!required) {
                TextButton(onClick = onDismiss, enabled = !busy) { Text(strings.close, color = MizukiUi.LabelSecondary) }
            }
        },
    )
}

@Composable
private fun PinField(value: String, onValueChange: (String) -> Unit, label: String, enabled: Boolean) {
    OutlinedTextField(
        value = value,
        onValueChange = { onValueChange(it.filter(Char::isDigit).take(8)) },
        label = { Text(label) },
        visualTransformation = PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
        singleLine = true,
        enabled = enabled,
        shape = MizukiUi.CornerInput,
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun ProfileToggle(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit, enabled: Boolean) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, Modifier.weight(1f), color = MizukiUi.LabelPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        Switch(checked = checked, onCheckedChange = onCheckedChange, enabled = enabled)
    }
}

internal fun isValidProfilePin(pin: String): Boolean = pin.length in 4..8 && pin.all { it in '0'..'9' }
