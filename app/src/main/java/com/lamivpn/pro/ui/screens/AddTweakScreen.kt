package com.lamivpn.pro.ui.screens

import android.app.DatePickerDialog
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Message
import androidx.compose.material.icons.rounded.Password
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.SignalCellularAlt
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lamivpn.pro.data.TweakMode
import com.lamivpn.pro.data.VpnTweak
import com.lamivpn.pro.ui.components.HtmlText
import com.lamivpn.pro.ui.theme.CardBorder
import com.lamivpn.pro.ui.theme.CardSurface
import com.lamivpn.pro.ui.theme.CyberBlue
import com.lamivpn.pro.ui.theme.DangerRed
import com.lamivpn.pro.ui.theme.DeepNavy
import com.lamivpn.pro.ui.theme.ElectricViolet
import com.lamivpn.pro.ui.theme.GoldDeep
import com.lamivpn.pro.ui.theme.GoldLight
import com.lamivpn.pro.ui.theme.GoldPrimary
import com.lamivpn.pro.ui.theme.StatusConnected
import com.lamivpn.pro.ui.theme.TextMuted
import com.lamivpn.pro.ui.theme.TextPrimary
import com.lamivpn.pro.ui.theme.TextSecondary
import java.util.Calendar
import java.util.Locale
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTweakScreen(
    existingTweak: VpnTweak?,
    deviceHwid: String,
    onSave: (VpnTweak) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val isEditing = existingTweak != null

    var tweakName by remember(existingTweak) { mutableStateOf(existingTweak?.name ?: "") }
    var tweakMessage by remember(existingTweak) { mutableStateOf(existingTweak?.messageHtml ?: "") }
    var selectedMode by remember(existingTweak) { mutableStateOf(existingTweak?.mode ?: TweakMode.SSL) }
    var modeExpanded by remember { mutableStateOf(false) }

    var sniHost by remember(existingTweak) { mutableStateOf(existingTweak?.sniHost ?: "") }
    var sshServer by remember(existingTweak) { mutableStateOf(existingTweak?.sshServer ?: "") }
    var sshPort by remember(existingTweak) {
        mutableStateOf(existingTweak?.sshPort?.toString() ?: TweakMode.SSL.defaultPort.toString())
    }
    var username by remember(existingTweak) { mutableStateOf(existingTweak?.username ?: "") }
    var password by remember(existingTweak) { mutableStateOf(existingTweak?.password ?: "") }
    var passwordVisible by remember { mutableStateOf(false) }

    // Extras
    var expirationEnabled by remember(existingTweak) {
        mutableStateOf(existingTweak?.expirationEnabled ?: false)
    }
    var expirationDate by remember(existingTweak) {
        mutableStateOf(existingTweak?.expirationDate ?: "")
    }
    var hwidLockEnabled by remember(existingTweak) {
        mutableStateOf(existingTweak?.hwidLockEnabled ?: false)
    }
    var passwordLockEnabled by remember(existingTweak) {
        mutableStateOf(existingTweak?.passwordLockEnabled ?: false)
    }
    var lockPassword by remember(existingTweak) {
        mutableStateOf(existingTweak?.lockPassword ?: "")
    }
    var lockPasswordVisible by remember { mutableStateOf(false) }
    var mobileDataOnly by remember(existingTweak) {
        mutableStateOf(existingTweak?.mobileDataOnly ?: false)
    }
    var blockRootedDevices by remember(existingTweak) {
        mutableStateOf(existingTweak?.blockRootedDevices ?: false)
    }

    var errorText by remember { mutableStateOf<String?>(null) }

    fun openDatePicker() {
        val cal = Calendar.getInstance()
        if (expirationDate.matches(Regex("\\d{4}-\\d{2}-\\d{2}"))) {
            val parts = expirationDate.split("-")
            cal.set(parts[0].toInt(), parts[1].toInt() - 1, parts[2].toInt())
        }
        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                expirationDate = String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, dayOfMonth)
                errorText = null
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    fun handleSave() {
        val trimmedName = tweakName.trim()
        val trimmedServer = sshServer.trim()
        val portNum = sshPort.trim().toIntOrNull()

        when {
            trimmedName.isEmpty() -> {
                errorText = "Please enter a Tweak Name."
                return
            }
            trimmedServer.isEmpty() -> {
                errorText = "Please enter the SSH Server address."
                return
            }
            portNum == null || portNum !in 1..65535 -> {
                errorText = "SSH Port must be a valid number (1–65535)."
                return
            }
            expirationEnabled && expirationDate.isBlank() -> {
                errorText = "Please select an expiration date."
                return
            }
            passwordLockEnabled && lockPassword.isBlank() -> {
                errorText = "Please enter a password for Password Lock."
                return
            }
        }

        val saved = VpnTweak(
            id = existingTweak?.id ?: "tweak-${UUID.randomUUID()}",
            name = trimmedName,
            messageHtml = tweakMessage.trim(),
            mode = selectedMode,
            sniHost = sniHost.trim(),
            sshServer = trimmedServer,
            sshPort = portNum,
            username = username.trim(),
            password = password,
            expirationEnabled = expirationEnabled,
            expirationDate = if (expirationEnabled) expirationDate else "",
            hwidLockEnabled = hwidLockEnabled,
            lockedHwid = if (hwidLockEnabled) {
                existingTweak?.lockedHwid?.takeIf { it.isNotBlank() } ?: deviceHwid
            } else {
                ""
            },
            passwordLockEnabled = passwordLockEnabled,
            lockPassword = if (passwordLockEnabled) lockPassword else "",
            mobileDataOnly = mobileDataOnly,
            blockRootedDevices = blockRootedDevices,
            createdAt = existingTweak?.createdAt ?: System.currentTimeMillis()
        )
        onSave(saved)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
    ) {
        // Top Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(CardSurface)
                    .border(1.dp, CardBorder, CircleShape)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = TextPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column {
                Text(
                    text = if (isEditing) "Edit Tweak" else "Add Tweak",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        color = TextPrimary,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 20.sp
                    )
                )
                Text(
                    text = "Custom SSL / HTTP / WebSocket configuration",
                    style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary)
                )
            }
        }

        // Scrollable form
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Basic Info Section
            item {
                SectionCard(title = "Tweak Details") {
                    TweakTextField(
                        value = tweakName,
                        onValueChange = {
                            tweakName = it
                            errorText = null
                        },
                        label = "Tweak Name *",
                        placeholder = "e.g. Instagram SSL Fast",
                        leadingIcon = Icons.Rounded.Tune
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    TweakTextField(
                        value = tweakMessage,
                        onValueChange = { tweakMessage = it },
                        label = "Tweak Message (Optional, supports HTML)",
                        placeholder = "e.g. <b>Fast Server</b> • Unlimited",
                        leadingIcon = Icons.Rounded.Message,
                        singleLine = false,
                        minLines = 2
                    )

                    AnimatedVisibility(visible = tweakMessage.isNotBlank()) {
                        Column(modifier = Modifier.padding(top = 8.dp)) {
                            Text(
                                text = "HTML Preview",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = GoldPrimary,
                                    fontSize = 10.sp
                                )
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0x55060A1E))
                                    .border(1.dp, CardBorder, RoundedCornerShape(10.dp))
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                HtmlText(html = tweakMessage, textColor = TextPrimary)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Tweak Mode Dropdown
                    ExposedDropdownMenuBox(
                        expanded = modeExpanded,
                        onExpandedChange = { modeExpanded = !modeExpanded }
                    ) {
                        OutlinedTextField(
                            value = selectedMode.displayName,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Tweak Mode") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Tune,
                                    contentDescription = null,
                                    tint = GoldPrimary
                                )
                            },
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = modeExpanded)
                            },
                            colors = tweakTextFieldColors(),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable, enabled = true)
                        )
                        ExposedDropdownMenu(
                            expanded = modeExpanded,
                            onDismissRequest = { modeExpanded = false },
                            modifier = Modifier.background(Color(0xFF141B42))
                        ) {
                            TweakMode.entries.forEach { mode ->
                                DropdownMenuItem(
                                    text = {
                                        Column {
                                            Text(
                                                text = mode.displayName,
                                                color = if (mode == selectedMode) GoldPrimary else TextPrimary,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = mode.description,
                                                color = TextSecondary,
                                                fontSize = 11.sp
                                            )
                                        }
                                    },
                                    onClick = {
                                        val prevDefault = selectedMode.defaultPort.toString()
                                        selectedMode = mode
                                        if (sshPort.isBlank() || sshPort == prevDefault) {
                                            sshPort = mode.defaultPort.toString()
                                        }
                                        modeExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    TweakTextField(
                        value = sniHost,
                        onValueChange = { sniHost = it },
                        label = "SNI Host",
                        placeholder = "http://www.instagram.com",
                        leadingIcon = Icons.Rounded.Language,
                        keyboardType = KeyboardType.Uri
                    )
                }
            }

            // SSH Credentials Section
            item {
                SectionCard(title = "SSH Configuration") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(modifier = Modifier.weight(0.68f)) {
                            TweakTextField(
                                value = sshServer,
                                onValueChange = {
                                    sshServer = it
                                    errorText = null
                                },
                                label = "SSH Server *",
                                placeholder = "sg1.server.com",
                                leadingIcon = Icons.Rounded.Dns,
                                keyboardType = KeyboardType.Uri
                            )
                        }
                        Box(modifier = Modifier.weight(0.32f)) {
                            TweakTextField(
                                value = sshPort,
                                onValueChange = { input ->
                                    if (input.all { it.isDigit() } && input.length <= 5) {
                                        sshPort = input
                                        errorText = null
                                    }
                                },
                                label = "SSH Port *",
                                placeholder = "443",
                                keyboardType = KeyboardType.Number
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    TweakTextField(
                        value = username,
                        onValueChange = { username = it },
                        label = "Username",
                        placeholder = "SSH username",
                        leadingIcon = Icons.Rounded.Person
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Password") },
                        placeholder = { Text("SSH password", color = TextMuted) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Password,
                                contentDescription = null,
                                tint = CyberBlue
                            )
                        },
                        trailingIcon = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    imageVector = if (passwordVisible) Icons.Rounded.VisibilityOff
                                    else Icons.Rounded.Visibility,
                                    contentDescription = "Toggle password",
                                    tint = TextSecondary
                                )
                            }
                        },
                        singleLine = true,
                        visualTransformation = if (passwordVisible) VisualTransformation.None
                        else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        colors = tweakTextFieldColors(),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Extras Section
            item {
                SectionCard(title = "Extras") {
                    // Expiration Date
                    ExtraToggleRow(
                        icon = Icons.Rounded.Event,
                        title = "Set Expiration Date",
                        subtitle = if (expirationEnabled && expirationDate.isNotBlank()) {
                            "Expires on $expirationDate"
                        } else {
                            "Automatically block tweak after selected date"
                        },
                        checked = expirationEnabled,
                        onCheckedChange = { checked ->
                            expirationEnabled = checked
                            if (checked && expirationDate.isBlank()) {
                                openDatePicker()
                            }
                        }
                    )

                    AnimatedVisibility(visible = expirationEnabled) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp, bottom = 4.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0x55060A1E))
                                .border(1.dp, GoldPrimary.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                                .clickable(onClick = ::openDatePicker)
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CalendarMonth,
                                    contentDescription = null,
                                    tint = GoldPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = expirationDate.ifBlank { "Tap to choose date" },
                                    color = if (expirationDate.isBlank()) TextMuted else TextPrimary,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.5.sp
                                )
                            }
                            Text(
                                text = "PICK",
                                color = GoldPrimary,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // HWID Lock
                    ExtraToggleRow(
                        icon = Icons.Rounded.Fingerprint,
                        title = "HWID Lock",
                        subtitle = "Lock to this device (${existingTweak?.lockedHwid?.ifBlank { deviceHwid } ?: deviceHwid})",
                        checked = hwidLockEnabled,
                        onCheckedChange = { hwidLockEnabled = it }
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Password Lock
                    ExtraToggleRow(
                        icon = Icons.Rounded.Lock,
                        title = "Password Lock",
                        subtitle = "Require password before connecting or editing",
                        checked = passwordLockEnabled,
                        onCheckedChange = { passwordLockEnabled = it }
                    )

                    AnimatedVisibility(visible = passwordLockEnabled) {
                        OutlinedTextField(
                            value = lockPassword,
                            onValueChange = {
                                lockPassword = it
                                errorText = null
                            },
                            label = { Text("Lock Password *") },
                            placeholder = { Text("Enter lock password", color = TextMuted) },
                            trailingIcon = {
                                IconButton(onClick = { lockPasswordVisible = !lockPasswordVisible }) {
                                    Icon(
                                        imageVector = if (lockPasswordVisible) Icons.Rounded.VisibilityOff
                                        else Icons.Rounded.Visibility,
                                        contentDescription = "Toggle lock password",
                                        tint = TextSecondary
                                    )
                                }
                            },
                            singleLine = true,
                            visualTransformation = if (lockPasswordVisible) VisualTransformation.None
                            else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            colors = tweakTextFieldColors(),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Mobile Data Only
                    ExtraToggleRow(
                        icon = Icons.Rounded.SignalCellularAlt,
                        title = "Mobile Data Only",
                        subtitle = "Allow connection only on cellular network",
                        checked = mobileDataOnly,
                        onCheckedChange = { mobileDataOnly = it }
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Block Rooted Devices
                    ExtraToggleRow(
                        icon = Icons.Rounded.Security,
                        title = "Block Rooted Devices",
                        subtitle = "Prevent connecting on rooted Android phones",
                        checked = blockRootedDevices,
                        onCheckedChange = { blockRootedDevices = it }
                    )
                }
            }

            if (errorText != null) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(DangerRed.copy(alpha = 0.16f))
                            .border(1.dp, DangerRed.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = errorText!!,
                            color = DangerRed,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(8.dp)) }
        }

        // Large SAVE button pinned at the bottom
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, DeepNavy.copy(alpha = 0.92f), DeepNavy)
                    )
                )
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 12.dp)
        ) {
            Button(
                onClick = ::handleSave,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent,
                    contentColor = Color(0xFF1A1033)
                ),
                contentPadding = PaddingValues(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .background(
                        Brush.horizontalGradient(listOf(GoldLight, GoldPrimary, GoldDeep)),
                        RoundedCornerShape(16.dp)
                    )
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Save,
                        contentDescription = null,
                        tint = Color(0xFF1A1033),
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = if (isEditing) "SAVE CHANGES" else "SAVE",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.2.sp,
                        color = Color(0xFF1A1033)
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(18.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(CardSurface)
            .border(1.dp, CardBorder, shape)
            .padding(14.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall.copy(
                color = GoldPrimary,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp
            )
        )
        Spacer(modifier = Modifier.height(10.dp))
        content()
    }
}

@Composable
private fun TweakTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    leadingIcon: ImageVector? = null,
    singleLine: Boolean = true,
    minLines: Int = 1,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        placeholder = { Text(placeholder, color = TextMuted) },
        leadingIcon = leadingIcon?.let { icon ->
            {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = CyberBlue,
                    modifier = Modifier.size(20.dp)
                )
            }
        },
        singleLine = singleLine,
        minLines = minLines,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        colors = tweakTextFieldColors(),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun ExtraToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (checked) ElectricViolet.copy(alpha = 0.22f) else Color.Transparent)
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 6.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(if (checked) StatusConnected.copy(alpha = 0.18f) else Color(0x33FFFFFF)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (checked) StatusConnected else TextSecondary,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = TextPrimary,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = subtitle,
                color = TextSecondary,
                fontSize = 11.sp
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = DeepNavy,
                checkedTrackColor = GoldPrimary,
                uncheckedThumbColor = TextMuted,
                uncheckedTrackColor = Color(0x44101633)
            )
        )
    }
}

@Composable
private fun tweakTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary,
    focusedBorderColor = GoldPrimary,
    unfocusedBorderColor = CardBorder,
    focusedLabelColor = GoldPrimary,
    unfocusedLabelColor = TextSecondary,
    cursorColor = GoldPrimary,
    focusedContainerColor = Color(0x44060A1E),
    unfocusedContainerColor = Color(0x33060A1E)
)
