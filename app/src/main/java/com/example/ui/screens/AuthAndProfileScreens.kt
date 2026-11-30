package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.SrmState
import com.example.ui.components.SrmGradientButton
import com.example.ui.components.SrmOutlinedButton
import com.example.ui.components.SrmPageHeader
import com.example.ui.components.SrmTextField
import com.example.ui.theme.OrbitronFontFamily
import com.example.ui.theme.SrmBackground
import com.example.ui.theme.SrmBorder
import com.example.ui.theme.SrmMutedText
import com.example.ui.theme.SrmPrimary
import com.example.ui.theme.SrmSurface
import com.example.ui.theme.SrmSurfaceVariant

@Composable
fun LoginScreen(
    onLogin: (email: String, password: String) -> Unit,
    onNavigateToRegister: () -> Unit,
    modifier: Modifier = Modifier
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .fillMaxSize()
            .background(SrmBackground)
    ) {
        item {
            Column(modifier = Modifier.widthIn(max = 520.dp)) {
                SrmPageHeader(eyebrow = "Players", title = "Log in")

                Surface(
                    color = SrmSurface,
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(1.dp, SrmBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier.padding(18.dp)
                    ) {
                        SrmTextField(
                            value = email,
                            onValueChange = { email = it },
                            label = "Email",
                            placeholder = "player@mail.com",
                            keyboardType = KeyboardType.Email,
                            testTag = "login_email_input"
                        )
                        SrmTextField(
                            value = password,
                            onValueChange = { password = it },
                            label = "Password",
                            placeholder = "6+ characters",
                            isPassword = true,
                            testTag = "login_password_input"
                        )
                        SrmGradientButton(
                            text = "Log in",
                            onClick = { onLogin(email, password) },
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "login_submit_button"
                        )
                        Row(
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "New here? ",
                                style = MaterialTheme.typography.bodyMedium,
                                color = SrmMutedText
                            )
                            Text(
                                text = "Create an account",
                                style = MaterialTheme.typography.labelLarge,
                                color = SrmPrimary,
                                modifier = Modifier
                                    .clickable(onClick = onNavigateToRegister)
                                    .testTag("go_to_register_link")
                            )
                        }
                        Text(
                            text = "Demo: admin@srmesports.gg or arjun@mail.com, any 6+ character password.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SrmMutedText
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Surface(
                                color = SrmSurfaceVariant,
                                shape = RoundedCornerShape(4.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable {
                                        email = "arjun@mail.com"
                                        password = "password123"
                                    }
                                    .testTag("fill_player_demo")
                            ) {
                                Text(
                                    text = "Fill Player Demo",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                            Surface(
                                color = SrmSurfaceVariant,
                                shape = RoundedCornerShape(4.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable {
                                        email = "admin@srmesports.gg"
                                        password = "password123"
                                    }
                                    .testTag("fill_admin_demo")
                            ) {
                                Text(
                                    text = "Fill Admin Demo",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = SrmPrimary,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RegisterScreen(
    onRegister: (name: String, email: String, password: String, ign: String, uid: String) -> Unit,
    onNavigateToLogin: () -> Unit,
    modifier: Modifier = Modifier
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var ign by remember { mutableStateOf("") }
    var ffUid by remember { mutableStateOf("") }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .fillMaxSize()
            .background(SrmBackground)
    ) {
        item {
            Column(modifier = Modifier.widthIn(max = 520.dp)) {
                SrmPageHeader(eyebrow = "Join the battle", title = "Player registration")

                Surface(
                    color = SrmSurface,
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(1.dp, SrmBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier.padding(18.dp)
                    ) {
                        SrmTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = "Full name",
                            testTag = "register_name_input"
                        )
                        SrmTextField(
                            value = email,
                            onValueChange = { email = it },
                            label = "Email",
                            keyboardType = KeyboardType.Email,
                            testTag = "register_email_input"
                        )
                        SrmTextField(
                            value = password,
                            onValueChange = { password = it },
                            label = "Password",
                            isPassword = true,
                            testTag = "register_password_input"
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            SrmTextField(
                                value = ign,
                                onValueChange = { ign = it },
                                label = "In-game name",
                                modifier = Modifier.weight(1f),
                                testTag = "register_ign_input"
                            )
                            SrmTextField(
                                value = ffUid,
                                onValueChange = { ffUid = it.filter { ch -> ch.isDigit() } },
                                label = "Free Fire UID",
                                placeholder = "8–12 digits",
                                keyboardType = KeyboardType.Number,
                                modifier = Modifier.weight(1f),
                                testTag = "register_uid_input"
                            )
                        }
                        SrmGradientButton(
                            text = "Create account",
                            onClick = { onRegister(name, email, password, ign, ffUid) },
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "register_submit_button"
                        )
                        Row(
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Already registered? ",
                                style = MaterialTheme.typography.bodyMedium,
                                color = SrmMutedText
                            )
                            Text(
                                text = "Log in",
                                style = MaterialTheme.typography.labelLarge,
                                color = SrmPrimary,
                                modifier = Modifier.clickable(onClick = onNavigateToLogin)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileScreen(
    state: SrmState,
    onSaveProfile: (ign: String, uid: String) -> Unit,
    onLeaveTeam: () -> Unit,
    onLogout: () -> Unit,
    onNavigateToLogin: () -> Unit,
    onNavigateToCreateTeam: () -> Unit,
    onNavigateToJoinTeam: () -> Unit,
    modifier: Modifier = Modifier
) {
    val user = state.currentUser
    if (user == null) {
        Box(
            contentAlignment = Alignment.TopCenter,
            modifier = modifier
                .fillMaxSize()
                .background(SrmBackground)
                .padding(16.dp)
        ) {
            Column(modifier = Modifier.widthIn(max = 520.dp)) {
                SrmPageHeader(title = "Log in to view your profile")
                SrmGradientButton(text = "Log in", onClick = onNavigateToLogin)
            }
        }
        return
    }

    var ign by remember(user.id) { mutableStateOf(user.ign) }
    var ffUid by remember(user.id) { mutableStateOf(user.uid) }
    LaunchedEffect(user.ign, user.uid) {
        ign = user.ign
        ffUid = user.uid
    }
    val team = state.teams.find { it.id == user.teamId }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = modifier
            .fillMaxSize()
            .background(SrmBackground)
    ) {
        item {
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                SrmPageHeader(
                    eyebrow = "Player",
                    title = user.ign,
                    subtitle = "${user.name} · ${user.email}",
                    modifier = Modifier.weight(1f)
                )
                SrmOutlinedButton(
                    text = "Log out",
                    onClick = onLogout,
                    testTag = "profile_logout_button"
                )
            }
        }

        item {
            Surface(
                color = SrmSurface,
                shape = RoundedCornerShape(6.dp),
                border = BorderStroke(1.dp, SrmBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.padding(18.dp)
                ) {
                    Text(
                        text = "GAME DETAILS",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    SrmTextField(
                        value = ign,
                        onValueChange = { ign = it },
                        label = "In-game name",
                        testTag = "profile_ign_input"
                    )
                    SrmTextField(
                        value = ffUid,
                        onValueChange = { ffUid = it.filter { ch -> ch.isDigit() } },
                        label = "Free Fire UID",
                        keyboardType = KeyboardType.Number,
                        testTag = "profile_uid_input"
                    )
                    SrmGradientButton(
                        text = "Save",
                        onClick = { onSaveProfile(ign, ffUid) },
                        testTag = "profile_save_button"
                    )
                }
            }
        }

        item {
            Surface(
                color = SrmSurface,
                shape = RoundedCornerShape(6.dp),
                border = BorderStroke(1.dp, SrmBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(18.dp)
                ) {
                    Text(
                        text = "MY TEAM",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    if (team != null) {
                        Text(
                            text = "[${team.tag}] ${team.name}",
                            fontFamily = OrbitronFontFamily,
                            fontWeight = FontWeight.Black,
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Join code: ${team.joinCode}" + if (team.captainId == user.id) " · You are captain" else "",
                            style = MaterialTheme.typography.bodyLarge,
                            color = SrmMutedText
                        )
                        Column {
                            team.memberIds.forEach { memberId ->
                                val member = state.players.find { it.id == memberId }
                                HorizontalDivider(color = SrmBorder)
                                Row(
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 10.dp)
                                ) {
                                    Text(
                                        text = member?.ign ?: "Unknown",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        text = "UID ${member?.uid ?: "—"}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = SrmMutedText
                                    )
                                }
                            }
                        }
                        if (team.captainId != user.id) {
                            Spacer(Modifier.height(4.dp))
                            SrmOutlinedButton(
                                text = "Leave team",
                                onClick = onLeaveTeam,
                                testTag = "profile_leave_team_button"
                            )
                        }
                    } else {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            SrmGradientButton(text = "Create team", onClick = onNavigateToCreateTeam)
                            SrmOutlinedButton(text = "Join team", onClick = onNavigateToJoinTeam)
                        }
                    }
                }
            }
        }
    }
}
