package com.r3ap3redit.anisurgex.screens.profiles

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.r3ap3redit.anisurgex.AppComponent
import com.r3ap3redit.anisurgex.data.models.CreateViewingProfileRequest
import com.r3ap3redit.anisurgex.data.models.ProfileState
import com.r3ap3redit.anisurgex.data.models.UpdateViewingProfileRequest
import com.r3ap3redit.anisurgex.data.models.ViewingProfile
import com.r3ap3redit.anisurgex.data.services.ViewingFeaturesService
import com.r3ap3redit.anisurgex.data.services.ViewingProfileContext
import com.r3ap3redit.anisurgex.i18n.LocalAppStrings
import com.r3ap3redit.anisurgex.theme.AppColors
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
        title = { Text(if (required) strings.chooseProfile else strings.familyProfiles) },
        text = {
            Column(
                Modifier.fillMaxWidth().heightIn(max = 560.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (context.loading) CircularProgressIndicator()
                if (context.error != null) {
                    Text(strings.profileUnavailableDescription, color = AppColors.textMuted)
                    OutlinedButton(onClick = { submit { service.refreshProfiles() } }, enabled = !busy) {
                        Text(strings.retry)
                    }
                }
                when (action) {
                    ProfileAction.SELECT -> {
                        Text(strings.familyDescription)
                        context.profiles.forEach { profile ->
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                tonalElevation = if (profile.id == context.profileId && !context.locked) 4.dp else 0.dp,
                                shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
                            ) {
                                Row(
                                    Modifier.fillMaxWidth().padding(12.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Column(Modifier.weight(1f).clickable(enabled = !busy) {
                                        if (profile.id == context.profileId && !context.locked) {
                                            onProfileSelected()
                                        } else if (profile.hasPin || (profile.isPrimary && context.familyEnabled == true)) {
                                            selected = profile
                                            pin = ""
                                            error = null
                                        } else {
                                            submit(leaveOnSuccess = true) { service.selectProfile(profile.id) }
                                        }
                                    }) {
                                        Text(profile.name, fontWeight = FontWeight.SemiBold)
                                        Text(
                                            when {
                                                profile.isPrimary -> strings.primaryProfile
                                                profile.isChild -> strings.childProfile
                                                else -> strings.profileName
                                            },
                                            color = AppColors.textMuted,
                                        )
                                    }
                                    if (parentSelected && context.familyEnabled == true) {
                                        TextButton(onClick = { resetForm(ProfileAction.EDIT, profile) }, enabled = !busy) {
                                            Text(strings.edit)
                                        }
                                    }
                                }
                            }
                        }
                        selected?.let { profile ->
                            HorizontalDivider()
                            Text(profile.name, fontWeight = FontWeight.SemiBold)
                            PinField(pin, { pin = it }, strings.profilePin, enabled = !busy)
                            Button(
                                onClick = { submit(leaveOnSuccess = true) { service.selectProfile(profile.id, pin) } },
                                enabled = !busy && isValidProfilePin(pin),
                            ) { Text(strings.switchProfile) }
                        }
                        if (parentSelected) {
                            if (context.familyEnabled != true) {
                                OutlinedButton(onClick = { resetForm(ProfileAction.SETUP) }, enabled = !busy) {
                                    Text(strings.setupFamily)
                                }
                            } else {
                                OutlinedButton(
                                    onClick = { resetForm(ProfileAction.CREATE) },
                                    enabled = !busy && context.profiles.size < 6,
                                ) { Text(strings.addProfile) }
                            }
                        }
                    }
                    ProfileAction.SETUP -> {
                        Text(strings.familyDescription)
                        PinField(pin, { pin = it }, strings.parentPin, enabled = !busy)
                        PinField(confirmPin, { confirmPin = it }, strings.confirmPin, enabled = !busy)
                        Text(strings.pinRequirements, color = AppColors.textMuted)
                        if (confirmPin.isNotEmpty() && pin != confirmPin) Text(strings.pinMismatch, color = AppColors.accent)
                    }
                    ProfileAction.CREATE, ProfileAction.EDIT -> {
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it.take(32) },
                            label = { Text(strings.profileName) },
                            singleLine = true,
                            enabled = !busy,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        if (selected?.isPrimary != true) {
                            ProfileToggle(strings.childProfile, child, { child = it }, !busy)
                            if (child) {
                                Text(strings.maxAgeRating)
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    listOf(0, 13, 16, 18).forEach { age ->
                                        FilterChip(
                                            selected = maxAge == age,
                                            onClick = { maxAge = age },
                                            label = { Text(strings.ageRating(age)) },
                                            enabled = !busy,
                                        )
                                    }
                                }
                                ProfileToggle(strings.blockUnrated, blockUnrated, { blockUnrated = it }, !busy)
                                Text(strings.blockUnratedDescription, color = AppColors.textMuted)
                            }
                        }
                        PinField(pin, { pin = it }, strings.profilePin, enabled = !busy)
                        Text(strings.pinRequirements, color = AppColors.textMuted)
                        PinField(parentPin, { parentPin = it }, strings.parentPin, enabled = !busy)
                        if (action == ProfileAction.EDIT && selected?.isPrimary == false) {
                            TextButton(onClick = { action = ProfileAction.DELETE }, enabled = !busy) {
                                Text(strings.deleteProfile, color = AppColors.accent)
                            }
                        }
                    }
                    ProfileAction.DELETE -> {
                        Text(strings.deleteProfileConfirmation(selected?.name.orEmpty()))
                        PinField(parentPin, { parentPin = it }, strings.parentPin, enabled = !busy)
                    }
                }
                error?.let { Text(it, color = AppColors.accent) }
                if (busy) CircularProgressIndicator()
            }
        },
        confirmButton = {
            when (action) {
                ProfileAction.SELECT -> Unit
                ProfileAction.SETUP -> Button(
                    onClick = { submit { service.setupFamily(pin) } },
                    enabled = !busy && isValidProfilePin(pin) && pin == confirmPin,
                ) { Text(strings.setupFamily) }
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
                ) { Text(strings.save) }
                ProfileAction.DELETE -> Button(
                    onClick = { selected?.let { submit { service.deleteProfile(it.id, parentPin) } } },
                    enabled = !busy && isValidProfilePin(parentPin),
                ) { Text(strings.delete) }
            }
        },
        dismissButton = {
            if (action != ProfileAction.SELECT) {
                TextButton(onClick = { resetForm(ProfileAction.SELECT) }, enabled = !busy) { Text(strings.back) }
            } else if (!required) {
                TextButton(onClick = onDismiss, enabled = !busy) { Text(strings.close) }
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
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun ProfileToggle(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit, enabled: Boolean) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(label, Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange, enabled = enabled)
    }
}

internal fun isValidProfilePin(pin: String): Boolean = pin.length in 4..8 && pin.all { it in '0'..'9' }
