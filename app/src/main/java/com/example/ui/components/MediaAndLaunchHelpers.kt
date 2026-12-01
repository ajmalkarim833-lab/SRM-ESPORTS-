package com.example.ui.components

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
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BrokenImage
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import com.example.data.MatchLifecycleStatus
import com.example.data.MatchRow
import com.example.data.TournamentRules
import com.example.ui.theme.OrbitronFontFamily
import com.example.ui.theme.SrmBackground
import com.example.ui.theme.SrmBorder
import com.example.ui.theme.SrmMutedText
import com.example.ui.theme.SrmPrimary
import com.example.ui.theme.SrmSuccess
import com.example.ui.theme.SrmSurface
import com.example.ui.theme.SrmSurfaceVariant
import kotlinx.coroutines.delay
import java.io.ByteArrayOutputStream
import java.io.File

private fun createTempCaptureUri(context: Context, prefix: String): Uri {
    val dir = File(context.cacheDir, "camera").apply { mkdirs() }
    val file = File(dir, "${prefix}_${System.currentTimeMillis()}.jpg")
    return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
}

fun readAndCompressImageBytes(context: Context, uri: Uri, maxDim: Int = 1080): ByteArray? {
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
fun rememberSrmImagePickers(
    maxDim: Int = 1080,
    capturePrefix: String = "srm_img",
    onImageReady: (ByteArray) -> Unit,
    onError: (String) -> Unit
): Pair<() -> Unit, () -> Unit> {
    val context = androidx.compose.ui.platform.LocalContext.current
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val bytes = readAndCompressImageBytes(context, uri, maxDim = maxDim)
            if (bytes != null) onImageReady(bytes)
            else onError("Could not read selected image.")
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val uri = pendingCameraUri
        if (success && uri != null) {
            val bytes = readAndCompressImageBytes(context, uri, maxDim = maxDim)
            if (bytes != null) onImageReady(bytes)
            else onError("Could not read captured photo.")
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val uri = createTempCaptureUri(context, capturePrefix)
            pendingCameraUri = uri
            cameraLauncher.launch(uri)
        } else {
            onError("Camera permission is required to capture a photo.")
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
            val uri = createTempCaptureUri(context, capturePrefix)
            pendingCameraUri = uri
            cameraLauncher.launch(uri)
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    return openGallery to openCamera
}

data class FreeFireLaunchResult(
    val launched: Boolean,
    val message: String
)

private val FREE_FIRE_PACKAGES = listOf(
    "com.dts.freefiremax" to "Free Fire MAX",
    "com.dts.freefireth" to "Free Fire"
)

fun launchFreeFireGame(context: Context): FreeFireLaunchResult {
    val pm = context.packageManager
    for ((pkg, displayName) in FREE_FIRE_PACKAGES) {
        val launchIntent = pm.getLaunchIntentForPackage(pkg)
        if (launchIntent != null) {
            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            return try {
                context.startActivity(launchIntent)
                FreeFireLaunchResult(
                    launched = true,
                    message = "Opening $displayName. Paste the Room ID & Password inside Custom Rooms manually."
                )
            } catch (e: Exception) {
                FreeFireLaunchResult(
                    launched = false,
                    message = "Could not launch $displayName: ${e.message ?: "unknown error"}"
                )
            }
        }
    }
    return FreeFireLaunchResult(
        launched = false,
        message = "Free Fire or Free Fire MAX is not installed on this device."
    )
}

@Composable
fun rememberLiveNowMillis(tickMillis: Long = 1000L): Long {
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(tickMillis) {
        while (true) {
            now = System.currentTimeMillis()
            delay(tickMillis)
        }
    }
    return now
}

@Composable
fun LiveMatchCountdownBanner(
    match: MatchRow,
    nowMillis: Long,
    modifier: Modifier = Modifier
) {
    val lifecycle = TournamentRules.resolveMatchStatus(match, nowMillis)
    val text = TournamentRules.countdownBannerText(match, nowMillis)
    val accent = when (lifecycle) {
        MatchLifecycleStatus.LIVE -> SrmPrimary
        MatchLifecycleStatus.UPCOMING -> Color(0xFFFFD54F)
        MatchLifecycleStatus.COMPLETED -> SrmMutedText
    }
    val container = when (lifecycle) {
        MatchLifecycleStatus.LIVE -> SrmPrimary.copy(alpha = 0.16f)
        MatchLifecycleStatus.UPCOMING -> Color(0xFFFFD54F).copy(alpha = 0.10f)
        MatchLifecycleStatus.COMPLETED -> SrmSurfaceVariant
    }

    Surface(
        color = container,
        shape = RoundedCornerShape(4.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Schedule,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = text,
                fontFamily = OrbitronFontFamily,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.labelSmall,
                color = accent
            )
        }
    }
}

@Composable
fun OpenFreeFireButton(
    onLaunchFeedback: (FreeFireLaunchResult) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    Surface(
        color = Color(0xFF1F1209),
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(1.dp, Color(0xFFFFB300).copy(alpha = 0.7f)),
        modifier = modifier
            .fillMaxWidth()
            .clickable { onLaunchFeedback(launchFreeFireGame(context)) }
            .testTag("open_free_fire_button")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 13.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.SportsEsports,
                contentDescription = "Open Free Fire",
                tint = Color(0xFFFFD54F),
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(10.dp))
            Column {
                Text(
                    text = "OPEN FREE FIRE",
                    fontFamily = OrbitronFontFamily,
                    fontWeight = FontWeight.Black,
                    style = MaterialTheme.typography.labelLarge,
                    color = Color(0xFFFFF8E1)
                )
                Text(
                    text = "Launches Free Fire / FF MAX (enter Room ID & Password manually)",
                    style = MaterialTheme.typography.labelSmall,
                    color = SrmMutedText
                )
            }
        }
    }
}

@Composable
fun ProofThumbnail(
    proofRef: String,
    contentDescription: String,
    resolveSignedUrl: suspend (String, Boolean) -> Result<String> = { ref, _ -> Result.success(ref) },
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var resolvedUrl by remember(proofRef) { mutableStateOf<String?>(null) }
    var isLoading by remember(proofRef) { mutableStateOf(true) }
    var hasError by remember(proofRef) { mutableStateOf(false) }

    LaunchedEffect(proofRef) {
        isLoading = true
        hasError = false
        resolveSignedUrl(proofRef, false)
            .onSuccess { url ->
                resolvedUrl = url
                isLoading = false
            }
            .onFailure {
                resolvedUrl = null
                hasError = true
                isLoading = false
            }
    }

    Surface(
        color = SrmSurfaceVariant,
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(1.dp, if (hasError) SrmPrimary.copy(alpha = 0.6f) else SrmBorder),
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .clickable(onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center) {
            val activeUrl = resolvedUrl
            if (activeUrl != null && !hasError) {
                AsyncImage(
                    model = activeUrl,
                    contentDescription = contentDescription,
                    contentScale = ContentScale.Crop,
                    onError = { hasError = true },
                    modifier = Modifier.matchParentSize()
                )
            } else if (isLoading) {
                CircularProgressIndicator(
                    strokeWidth = 2.dp,
                    color = SrmPrimary,
                    modifier = Modifier.size(18.dp)
                )
            } else {
                Icon(
                    imageVector = Icons.Filled.BrokenImage,
                    contentDescription = "Tap to retry loading proof",
                    tint = SrmPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun ProofImagePreviewDialog(
    proofUrl: String,
    title: String = "Match Result Proof",
    resolveSignedUrl: suspend (String, Boolean) -> Result<String> = { ref, _ -> Result.success(ref) },
    onDismiss: () -> Unit
) {
    var refreshNonce by remember(proofUrl) { mutableIntStateOf(0) }
    var isSigning by remember(proofUrl) { mutableStateOf(true) }
    var isImageLoading by remember(proofUrl) { mutableStateOf(false) }
    var signedUrl by remember(proofUrl) { mutableStateOf<String?>(null) }
    var errorMessage by remember(proofUrl) { mutableStateOf<String?>(null) }

    LaunchedEffect(proofUrl, refreshNonce) {
        isSigning = true
        isImageLoading = false
        errorMessage = null
        resolveSignedUrl(proofUrl, refreshNonce > 0)
            .onSuccess { url ->
                signedUrl = url
                isSigning = false
                isImageLoading = true
            }
            .onFailure { err ->
                signedUrl = null
                isSigning = false
                isImageLoading = false
                errorMessage = err.message ?: "Unable to authorize private match proof."
            }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SrmSurface,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = title.uppercase(),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = "Close preview", tint = SrmMutedText)
                }
            }
        },
        text = {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 200.dp, max = 420.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(SrmBackground)
            ) {
                val activeUrl = signedUrl
                when {
                    isSigning -> {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.padding(20.dp)
                        ) {
                            CircularProgressIndicator(color = SrmPrimary, modifier = Modifier.size(28.dp))
                            Text(
                                text = "Authorizing private proof link...",
                                style = MaterialTheme.typography.bodySmall,
                                color = SrmMutedText
                            )
                        }
                    }
                    errorMessage != null -> {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.padding(20.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.BrokenImage,
                                contentDescription = "Proof load error",
                                tint = SrmPrimary,
                                modifier = Modifier.size(32.dp)
                            )
                            Text(
                                text = errorMessage ?: "Failed to load proof image.",
                                style = MaterialTheme.typography.bodySmall,
                                color = SrmMutedText
                            )
                            OutlinedButton(
                                onClick = { refreshNonce++ },
                                border = BorderStroke(1.dp, SrmPrimary.copy(alpha = 0.7f)),
                                modifier = Modifier.testTag("proof_refresh_link_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Refresh,
                                    contentDescription = null,
                                    tint = SrmPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text("Refresh Link", color = SrmPrimary)
                            }
                        }
                    }
                    activeUrl != null -> {
                        AsyncImage(
                            model = activeUrl,
                            contentDescription = title,
                            contentScale = ContentScale.Fit,
                            onLoading = { isImageLoading = true },
                            onSuccess = { isImageLoading = false },
                            onError = {
                                isImageLoading = false
                                errorMessage = "Proof link expired or image unavailable. Tap Refresh Link to retry."
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 420.dp)
                        )
                        if (isImageLoading) {
                            CircularProgressIndicator(color = SrmPrimary, modifier = Modifier.size(28.dp))
                        }
                    }
                }
            }
        },
        dismissButton = {
            if (!isSigning) {
                TextButton(
                    onClick = { refreshNonce++ },
                    modifier = Modifier.testTag("proof_dialog_refresh_btn")
                ) {
                    Text("REFRESH LINK", color = SrmMutedText)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("CLOSE", color = SrmPrimary)
            }
        }
    )
}

@Composable
fun VerificationStatusPill(
    status: String?,
    modifier: Modifier = Modifier
) {
    val clean = status?.trim()?.lowercase() ?: "verified"
    val (label, accent) = when (clean) {
        "pending" -> "PENDING REVIEW" to Color(0xFFFFD54F)
        "rejected" -> "REJECTED" to SrmPrimary
        else -> "VERIFIED" to SrmSuccess
    }
    Surface(
        color = accent.copy(alpha = 0.14f),
        shape = RoundedCornerShape(4.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.6f)),
        modifier = modifier
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = accent,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
        )
    }
}
