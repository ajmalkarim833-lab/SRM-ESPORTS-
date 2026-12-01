package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.example.data.Formatters
import com.example.data.GameplaySpecialty
import com.example.data.PlayerBadgeDisplay
import com.example.data.PlayerMatchHistoryItem
import com.example.data.PlayerPerformanceStats
import com.example.data.ProfileRow
import com.example.data.Scoring
import com.example.data.SrmState
import com.example.data.TeamRow
import com.example.ui.components.BadgeInlineStrip
import com.example.ui.components.EsportsPlayerCard
import com.example.ui.components.PlayerBadgeCollectionSection
import com.example.ui.components.PlayerMatchHistorySection
import com.example.ui.components.SrmGradientButton
import com.example.ui.components.SrmOutlinedButton
import com.example.ui.components.SrmPageHeader
import com.example.ui.components.SrmTextField
import com.example.ui.theme.SrmBackground
import com.example.ui.theme.SrmBorder
import com.example.ui.theme.SrmMutedText
import com.example.ui.theme.SrmPrimary
import com.example.ui.theme.SrmSurface
import com.example.ui.theme.SrmSurfaceVariant
import java.io.ByteArrayOutputStream
import java.io.File

private fun createTempCameraUri(context: Context): Uri {
    val dir = File(context.cacheDir, "camera").apply { mkdirs() }
    val file = File(dir, "avatar_${System.currentTimeMillis()}.jpg")
    return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
}

private fun readAndCompressImageBytes(context: Context, uri: Uri, maxDim: Int = 720): ByteArray? {
    return try {
        val raw = context.contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: return null
        val decoded = BitmapFactory.decodeByteArray(raw, 0, raw.size) ?: return raw
        val ratio = minOf(maxDim.toFloat() / decoded.width, maxDim.toFloat() / decoded.height, 1f)
        val targetW = (decoded.width * ratio).toInt().coerceAtLeast(1)
        val targetH = (decoded.height * ratio).toInt().coerceAtLeast(1)
        val scaled = if (ratio < 1f) {
            Bitmap.createScaledBitmap(decoded, targetW, targetH, true)
        } else {
            decoded
        }
        val out = ByteArrayOutputStream()
        scaled.compress(Bitmap.CompressFormat.JPEG, 85, out)
        out.toByteArray()
    } catch (_: Exception) {
        null
    }
}

@Composable
private fun rememberPhotoPickers(
    onPhotoReady: (ByteArray) -> Unit,
    onError: (String) -> Unit
): Pair<() -> Unit, () -> Unit> {
    val context = LocalContext.current
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val bytes = readAndCompressImageBytes(context, uri)
            if (bytes != null) onPhotoReady(bytes)
            else onError("Could not read selected image.")
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val uri = pendingCameraUri
        if (success && uri != null) {
            val bytes = readAndCompressImageBytes(context, uri)
            if (bytes != null) onPhotoReady(bytes)
            else onError("Could not read captured photo.")
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val uri = createTempCameraUri(context)
            pendingCameraUri = uri
            cameraLauncher.launch(uri)
        } else {
            onError("Camera permission is required to take a profile photo.")
        }
    }

    val openGallery: () -> Unit = {
        galleryLauncher.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
    }

    val openCamera: () -> Unit = {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            val uri = createTempCameraUri(context)
            pendingCameraUri = uri
            cameraLauncher.launch(uri)
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    return openGallery to openCamera
}

@Composable
fun LoginScreen(
    isBusy: Boolean,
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
                            placeholder = "Enter password",
                            isPassword = true,
                            testTag = "login_password_input"
                        )
                        SrmGradientButton(
                            text = if (isBusy) "Signing in..." else "Log in",
                            enabled = !isBusy,
                            onClick = { onLogin(email, password) },
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "login_submit_button"
                        )
                        Row(
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "New player? ",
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
                    }
                }
            }
        }
    }
}

@Composable
fun RegisterScreen(
    isBusy: Boolean,
    onShowError: (String) -> Unit,
    onRegister: (
        fullName: String,
        email: String,
        password: String,
        username: String,
        ign: String,
        ffUid: String,
        mobile: String,
        gameplayRole: String,
        bio: String,
        avatarBytes: ByteArray?
    ) -> Unit,
    onNavigateToLogin: () -> Unit,
    modifier: Modifier = Modifier
) {
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var ign by remember { mutableStateOf("") }
    var ffUid by remember { mutableStateOf("") }
    var mobile by remember { mutableStateOf("") }
    var gameplayRole by remember { mutableStateOf(GameplaySpecialty.RUSHER.label) }
    var bio by remember { mutableStateOf("") }
    var avatarBytes by remember { mutableStateOf<ByteArray?>(null) }

    val previewBitmap = remember(avatarBytes) {
        avatarBytes?.let { BitmapFactory.decodeByteArray(it, 0, it.size)?.asImageBitmap() }
    }

    val (openGallery, openCamera) = rememberPhotoPickers(
        onPhotoReady = { bytes -> avatarBytes = bytes },
        onError = onShowError
    )

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .fillMaxSize()
            .background(SrmBackground)
    ) {
        item {
            Column(modifier = Modifier.widthIn(max = 540.dp)) {
                SrmPageHeader(
                    eyebrow = "Join the battle",
                    title = "Player registration",
                    subtitle = "Profile photo is compulsory. Your unique SRM Player ID will be generated automatically."
                )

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
                        // Compulsory Profile Photo Picker
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(96.dp)
                                    .clip(CircleShape)
                                    .border(
                                        width = 2.dp,
                                        color = if (previewBitmap != null) SrmPrimary else SrmMutedText.copy(alpha = 0.5f),
                                        shape = CircleShape
                                    )
                                    .background(SrmSurfaceVariant)
                            ) {
                                if (previewBitmap != null) {
                                    Image(
                                        bitmap = previewBitmap,
                                        contentDescription = "Selected profile photo",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Filled.Person,
                                        contentDescription = "No photo selected",
                                        tint = SrmMutedText,
                                        modifier = Modifier.size(40.dp)
                                    )
                                }
                            }
                            Text(
                                text = if (avatarBytes != null) {
                                    "PROFILE PHOTO READY *"
                                } else {
                                    "PROFILE PHOTO REQUIRED *"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = if (avatarBytes != null) MaterialTheme.colorScheme.onBackground else SrmPrimary
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Surface(
                                    color = SrmSurfaceVariant,
                                    shape = RoundedCornerShape(6.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable(onClick = openCamera)
                                        .testTag("register_camera_button")
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center,
                                        modifier = Modifier.padding(vertical = 12.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.CameraAlt,
                                            contentDescription = "Take photo with camera",
                                            tint = SrmPrimary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text("CAMERA", style = MaterialTheme.typography.labelLarge)
                                    }
                                }
                                Surface(
                                    color = SrmSurfaceVariant,
                                    shape = RoundedCornerShape(6.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable(onClick = openGallery)
                                        .testTag("register_gallery_button")
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center,
                                        modifier = Modifier.padding(vertical = 12.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.PhotoLibrary,
                                            contentDescription = "Pick photo from gallery",
                                            tint = SrmPrimary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text("GALLERY", style = MaterialTheme.typography.labelLarge)
                                    }
                                }
                            }
                        }

                        SrmTextField(
                            value = fullName,
                            onValueChange = { fullName = it },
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
                            placeholder = "6+ characters",
                            isPassword = true,
                            testTag = "register_password_input"
                        )
                        SrmTextField(
                            value = username,
                            onValueChange = { username = it },
                            label = "Username",
                            placeholder = "e.g. viper_srm",
                            testTag = "register_username_input"
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            SrmTextField(
                                value = ign,
                                onValueChange = { ign = it },
                                label = "Free Fire IGN",
                                modifier = Modifier.weight(1f),
                                testTag = "register_ign_input"
                            )
                            SrmTextField(
                                value = ffUid,
                                onValueChange = { ffUid = it.filter(Char::isDigit) },
                                label = "Free Fire UID",
                                placeholder = "8–12 digits",
                                keyboardType = KeyboardType.Number,
                                modifier = Modifier.weight(1f),
                                testTag = "register_uid_input"
                            )
                        }
                        SrmTextField(
                            value = mobile,
                            onValueChange = { mobile = it.filter { c -> c.isDigit() || c == '+' } },
                            label = "Mobile number",
                            placeholder = "+91XXXXXXXXXX",
                            keyboardType = KeyboardType.Phone,
                            testTag = "register_mobile_input"
                        )
                        GameplayRoleSelector(
                            selectedRole = gameplayRole,
                            onSelectRole = { gameplayRole = it }
                        )
                        SrmTextField(
                            value = bio,
                            onValueChange = { bio = it },
                            label = "Bio (optional)",
                            placeholder = "Aggressive rusher · Campus squad",
                            singleLine = false,
                            minLines = 2
                        )

                        SrmGradientButton(
                            text = if (isBusy) "Creating account..." else "Create account",
                            enabled = !isBusy,
                            onClick = {
                                onRegister(
                                    fullName,
                                    email,
                                    password,
                                    username,
                                    ign,
                                    ffUid,
                                    mobile,
                                    gameplayRole,
                                    bio,
                                    avatarBytes
                                )
                            },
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
    isBusy: Boolean,
    onShowError: (String) -> Unit,
    onShowMessage: (String) -> Unit,
    onUploadAvatar: (ByteArray) -> Unit,
    onSaveProfile: (username: String, ign: String, ffUid: String, gameplayRole: String, bio: String) -> Unit,
    onLeaveTeam: () -> Unit,
    onLogout: () -> Unit,
    onNavigateToLogin: () -> Unit,
    onNavigateToCreateTeam: () -> Unit,
    onNavigateToJoinTeam: () -> Unit,
    onNavigateToJoinedMatches: () -> Unit = {},
    onPlayerClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val userId = state.currentUserId
    val profile = state.currentProfile
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    if (userId == null) {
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

    val safeProfile = profile ?: ProfileRow(
        id = userId,
        username = state.currentUserEmail?.substringBefore("@"),
        ign = "Player",
        role = if (state.isAdmin) "admin" else "player",
        gameplayRole = state.currentUserGameplayRole
    )

    val team = state.teamForPlayer(userId)
    val lbEntry = state.leaderboard.find { it.playerId == userId }
    val stats = remember(state.results, lbEntry, userId) {
        Scoring.computePlayerStats(userId, state.results, lbEntry)
    }
    val badges = remember(
        state.playerBadges, state.results, state.matches, state.badgeRules, state.badgesTableReady, userId
    ) {
        state.badgesFor(userId)
    }
    val history = remember(state.results, state.matches, state.tournaments, userId) {
        buildPlayerHistory(userId, state, includeUnverified = true)
    }

    val effectiveRole = safeProfile.gameplayRole ?: state.currentUserGameplayRole ?: GameplaySpecialty.RUSHER.label
    var username by remember(safeProfile.id) { mutableStateOf(safeProfile.username ?: "") }
    var ign by remember(safeProfile.id) { mutableStateOf(safeProfile.ign ?: "") }
    var ffUid by remember(safeProfile.id) { mutableStateOf(safeProfile.ffUid ?: "") }
    var gameplayRole by remember(safeProfile.id) { mutableStateOf(effectiveRole) }
    var bio by remember(safeProfile.id) { mutableStateOf(safeProfile.bio ?: "") }

    LaunchedEffect(safeProfile, state.currentUserGameplayRole) {
        username = safeProfile.username ?: ""
        ign = safeProfile.ign ?: ""
        ffUid = safeProfile.ffUid ?: ""
        gameplayRole = safeProfile.gameplayRole ?: state.currentUserGameplayRole ?: GameplaySpecialty.RUSHER.label
        bio = safeProfile.bio ?: ""
    }

    val (openGallery, openCamera) = rememberPhotoPickers(
        onPhotoReady = onUploadAvatar,
        onError = onShowError
    )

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
                    eyebrow = Formatters.deriveSrmPlayerId(userId),
                    title = safeProfile.ign ?: safeProfile.username ?: "My Profile",
                    subtitle = state.currentUserFullName?.let { "$it · ${state.currentUserEmail ?: ""}" }
                        ?: state.currentUserEmail,
                    modifier = Modifier.weight(1f)
                )
                SrmOutlinedButton(
                    text = "Log out",
                    onClick = onLogout,
                    testTag = "profile_logout_button"
                )
            }
        }

        // Esports Player Performance Card (with badges beside photo & read-only official stats)
        item {
            EsportsPlayerCard(
                profile = safeProfile,
                team = team,
                stats = stats,
                badges = badges,
                gameplayRole = gameplayRole
            )
        }

        // Share Public Profile & Copy SRM Player ID
        item {
            ProfileShareActionsRow(
                onShare = {
                    sharePublicPlayerProfile(context, safeProfile, team, stats, badges)
                },
                onCopyId = {
                    val srmId = Formatters.deriveSrmPlayerId(userId)
                    clipboard.setText(AnnotatedString(srmId))
                    onShowMessage("Copied $srmId")
                }
            )
            Spacer(Modifier.height(10.dp))
            SrmGradientButton(
                text = "My Joined Matches & Proof Submissions",
                onClick = onNavigateToJoinedMatches,
                modifier = Modifier.fillMaxWidth(),
                testTag = "profile_joined_matches_button"
            )
        }

        // Achievement Badge Collection
        item {
            PlayerBadgeCollectionSection(badges = badges)
        }

        // Update Profile Photo
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                SrmOutlinedButton(
                    text = "Camera photo",
                    enabled = !isBusy,
                    onClick = openCamera,
                    modifier = Modifier.weight(1f)
                )
                SrmOutlinedButton(
                    text = "Gallery photo",
                    enabled = !isBusy,
                    onClick = openGallery,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Private Account Verification Summary (only shown to signed-in owner, never publicly)
        if (!state.currentUserFullName.isNullOrBlank() || !state.currentUserMobile.isNullOrBlank()) {
            item {
                Surface(
                    color = SrmSurface,
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(1.dp, SrmBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(14.dp)
                    ) {
                        Text(
                            text = "PRIVATE ACCOUNT INFO (VISIBLE ONLY TO YOU)",
                            style = MaterialTheme.typography.labelSmall,
                            color = SrmPrimary
                        )
                        state.currentUserFullName?.let {
                            Text("Full Name: $it", style = MaterialTheme.typography.bodyMedium)
                        }
                        state.currentUserEmail?.let {
                            Text("Email: $it", style = MaterialTheme.typography.bodyMedium, color = SrmMutedText)
                        }
                        state.currentUserMobile?.let {
                            Text("Mobile: $it", style = MaterialTheme.typography.bodyMedium, color = SrmMutedText)
                        }
                    }
                }
            }
        }

        // Editable Game Details (never stats, rating, badges, or account authorization role)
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
                        text = "PLAYER DETAILS",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    SrmTextField(
                        value = username,
                        onValueChange = { username = it },
                        label = "Username",
                        testTag = "profile_username_input"
                    )
                    SrmTextField(
                        value = ign,
                        onValueChange = { ign = it },
                        label = "Free Fire IGN",
                        testTag = "profile_ign_input"
                    )
                    SrmTextField(
                        value = ffUid,
                        onValueChange = { ffUid = it.filter(Char::isDigit) },
                        label = "Free Fire UID",
                        keyboardType = KeyboardType.Number,
                        testTag = "profile_uid_input"
                    )
                    GameplayRoleSelector(
                        selectedRole = gameplayRole,
                        onSelectRole = { gameplayRole = it }
                    )
                    SrmTextField(
                        value = bio,
                        onValueChange = { bio = it },
                        label = "Bio",
                        singleLine = false,
                        minLines = 2
                    )
                    SrmGradientButton(
                        text = if (isBusy) "Saving..." else "Save",
                        enabled = !isBusy,
                        onClick = { onSaveProfile(username, ign, ffUid, gameplayRole, bio) },
                        testTag = "profile_save_button"
                    )
                }
            }
        }

        // My Team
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
                        val isCaptain = state.isTeamCaptain(userId, team)
                        val members = state.teamMembers.filter { it.teamId == team.id }
                        Text(
                            text = "[${team.tag ?: "SRM"}] ${team.name}",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        if (isCaptain) {
                            Text(
                                text = "You are squad captain",
                                style = MaterialTheme.typography.bodyMedium,
                                color = SrmPrimary
                            )
                        }
                        Column {
                            members.forEach { m ->
                                val memberProfile = state.profiles.find { it.id == m.playerId }
                                val memberBadges = state.badgesFor(m.playerId)
                                HorizontalDivider(color = SrmBorder)
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onPlayerClick(m.playerId) }
                                        .padding(vertical = 10.dp)
                                ) {
                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(3.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(
                                            text = memberProfile?.ign ?: memberProfile?.username ?: "Player",
                                            style = MaterialTheme.typography.titleMedium
                                        )
                                        if (memberBadges.isNotEmpty()) {
                                            BadgeInlineStrip(badges = memberBadges, maxVisible = 2)
                                        }
                                    }
                                    Text(
                                        text = "UID ${memberProfile?.ffUid ?: "—"}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = SrmMutedText
                                    )
                                }
                            }
                        }
                        if (!isCaptain) {
                            Spacer(Modifier.height(4.dp))
                            SrmOutlinedButton(
                                text = "Leave team",
                                enabled = !isBusy,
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

        // Official Match History
        item {
            PlayerMatchHistorySection(history = history)
        }
    }
}

@Composable
fun PublicProfileScreen(
    playerId: String,
    state: SrmState,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    val profile = state.profiles.find { it.id == playerId } ?: run {
        val lb = state.leaderboard.find { it.playerId == playerId }
        if (lb != null) {
            ProfileRow(
                id = playerId,
                username = lb.username,
                ign = lb.ign,
                role = "player"
            )
        } else null
    }

    if (profile == null) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = modifier
                .fillMaxSize()
                .background(SrmBackground)
                .padding(24.dp)
        ) {
            Text(
                text = "Player profile not found.",
                style = MaterialTheme.typography.titleLarge,
                color = SrmMutedText
            )
        }
        return
    }

    val team = state.teamForPlayer(playerId)
    val lbEntry = state.leaderboard.find { it.playerId == playerId }
    val stats = remember(state.results, lbEntry, playerId) {
        Scoring.computePlayerStats(playerId, state.results, lbEntry)
    }
    val badges = remember(
        state.playerBadges, state.results, state.matches, state.badgeRules, state.badgesTableReady, playerId
    ) {
        state.badgesFor(playerId)
    }
    val history = remember(state.results, state.matches, state.tournaments, playerId) {
        buildPlayerHistory(playerId, state, includeUnverified = false)
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = modifier
            .fillMaxSize()
            .background(SrmBackground)
    ) {
        item {
            SrmPageHeader(
                eyebrow = "Public Player Card",
                title = profile.ign ?: profile.username ?: "Player"
            )
        }

        item {
            EsportsPlayerCard(
                profile = profile,
                team = team,
                stats = stats,
                badges = badges,
                gameplayRole = profile.gameplayRole
            )
        }

        item {
            ProfileShareActionsRow(
                onShare = {
                    sharePublicPlayerProfile(context, profile, team, stats, badges)
                },
                onCopyId = {
                    val srmId = Formatters.deriveSrmPlayerId(profile.id)
                    clipboard.setText(AnnotatedString(srmId))
                    onShowMessage("Copied $srmId")
                }
            )
        }

        item {
            PlayerBadgeCollectionSection(badges = badges)
        }

        item {
            PlayerMatchHistorySection(history = history)
        }
    }
}

@Composable
private fun GameplayRoleSelector(
    selectedRole: String,
    onSelectRole: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = "SQUAD ROLE / SPECIALTY",
            style = MaterialTheme.typography.labelMedium,
            color = SrmMutedText
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
        ) {
            GameplaySpecialty.options.forEach { role ->
                val selected = role.equals(selectedRole, ignoreCase = true)
                FilterChip(
                    selected = selected,
                    onClick = { onSelectRole(role) },
                    label = {
                        Text(
                            text = role.uppercase(),
                            style = MaterialTheme.typography.labelLarge
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = SrmPrimary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                        containerColor = SrmSurfaceVariant,
                        labelColor = SrmMutedText
                    ),
                    border = null,
                    modifier = Modifier.testTag("role_chip_${role.lowercase()}")
                )
            }
        }
    }
}

@Composable
private fun ProfileShareActionsRow(
    onShare: () -> Unit,
    onCopyId: () -> Unit
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Surface(
            color = SrmSurface,
            shape = RoundedCornerShape(6.dp),
            border = BorderStroke(1.dp, SrmPrimary.copy(alpha = 0.6f)),
            modifier = Modifier
                .weight(1f)
                .clickable(onClick = onShare)
                .testTag("share_profile_button")
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.padding(vertical = 12.dp, horizontal = 12.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Share,
                    contentDescription = "Share player profile",
                    tint = SrmPrimary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "SHARE PROFILE",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
        }
        Surface(
            color = SrmSurface,
            shape = RoundedCornerShape(6.dp),
            border = BorderStroke(1.dp, SrmBorder),
            modifier = Modifier
                .weight(1f)
                .clickable(onClick = onCopyId)
                .testTag("copy_srm_id_button")
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.padding(vertical = 12.dp, horizontal = 12.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.ContentCopy,
                    contentDescription = "Copy SRM Player ID",
                    tint = SrmMutedText,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "COPY SRM ID",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
        }
    }
}

private fun sharePublicPlayerProfile(
    context: Context,
    profile: ProfileRow,
    team: TeamRow?,
    stats: PlayerPerformanceStats,
    badges: List<PlayerBadgeDisplay>
) {
    val srmId = Formatters.deriveSrmPlayerId(profile.id)
    val badgeLine = if (badges.isNotEmpty()) {
        badges.joinToString(", ") { it.type.displayName }
    } else {
        "None yet"
    }
    // Public profile card summary ONLY (never includes private email, mobile number, or credentials)
    val shareBody = buildString {
        appendLine("SRM ESPORTS · OFFICIAL PLAYER CARD")
        appendLine("IGN: ${profile.ign ?: profile.username ?: "Player"} (@${profile.username ?: "player"})")
        appendLine("SRM Player ID: $srmId")
        appendLine("Free Fire UID: ${profile.ffUid ?: "—"}")
        appendLine("Squad: ${team?.let { "[${it.tag ?: "SRM"}] ${it.name}" } ?: "Free Agent"}")
        appendLine("Tier: ${stats.tier.label} · ${stats.starRating}/5★ (${stats.statusLabel})")
        appendLine("Stats: ${stats.matchesPlayed} Matches | ${stats.wins} Wins | ${stats.totalKills} Kills | ${stats.totalPoints} Pts")
        appendLine("Badges: $badgeLine")
    }
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "SRM ESPORTS · ${profile.ign ?: "Player"} ($srmId)")
        putExtra(Intent.EXTRA_TEXT, shareBody)
    }
    context.startActivity(Intent.createChooser(intent, "Share SRM Player Profile"))
}

private fun buildPlayerHistory(
    playerId: String,
    state: SrmState,
    includeUnverified: Boolean
): List<PlayerMatchHistoryItem> {
    val matchMap = state.matches.associateBy { it.id }
    val tournamentMap = state.tournaments.associateBy { it.id }
    return state.results
        .filter { it.playerId == playerId && (includeUnverified || it.isVerified) }
        .map { res ->
            val match = res.matchId?.let { matchMap[it] }
            val tournament = match?.tournamentId?.let { tournamentMap[it] }
            PlayerMatchHistoryItem(result = res, match = match, tournament = tournament)
        }
}
