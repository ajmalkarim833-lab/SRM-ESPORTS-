package com.example.ui.screens

import android.graphics.BitmapFactory
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.Formatters
import com.example.data.MatchLifecycleStatus
import com.example.data.MatchRow
import com.example.data.RegistrationRow
import com.example.data.Scoring
import com.example.data.SrmState
import com.example.data.TournamentRow
import com.example.data.TournamentRules
import com.example.ui.components.LiveMatchCountdownBanner
import com.example.ui.components.ProofImagePreviewDialog
import com.example.ui.components.ProofThumbnail
import com.example.ui.components.SrmGradientButton
import com.example.ui.components.SrmOutlinedButton
import com.example.ui.components.SrmPageHeader
import com.example.ui.components.SrmTextField
import com.example.ui.components.StatusBadge
import com.example.ui.components.VerificationStatusPill
import com.example.ui.components.rememberLiveNowMillis
import com.example.ui.components.rememberSrmImagePickers
import com.example.ui.theme.OrbitronFontFamily
import com.example.ui.theme.SrmBackground
import com.example.ui.theme.SrmBorder
import com.example.ui.theme.SrmMutedText
import com.example.ui.theme.SrmPrimary
import com.example.ui.theme.SrmSuccess
import com.example.ui.theme.SrmSurface
import com.example.ui.theme.SrmSurfaceVariant

private enum class JoinedMatchFilter(val label: String, val lifecycle: MatchLifecycleStatus?) {
    ALL("All", null),
    UPCOMING("Upcoming", MatchLifecycleStatus.UPCOMING),
    LIVE("Live", MatchLifecycleStatus.LIVE),
    COMPLETED("Completed", MatchLifecycleStatus.COMPLETED)
}

private data class JoinedMatchEntry(
    val match: MatchRow,
    val tournament: TournamentRow,
    val registration: RegistrationRow,
    val lifecycle: MatchLifecycleStatus
)

@Composable
fun JoinedMatchesScreen(
    state: SrmState,
    isBusy: Boolean,
    onShowError: (String) -> Unit,
    onSubmitResult: (matchId: String, placement: String, kills: String, proofBytes: ByteArray?, onSuccess: () -> Unit) -> Unit,
    onOpenMatchRoom: (String) -> Unit,
    onOpenTournament: (String) -> Unit,
    onBrowseTournaments: () -> Unit,
    onNavigateToLogin: () -> Unit,
    onResolveProofUrl: suspend (String, Boolean) -> Result<String> = { ref, _ -> Result.success(ref) },
    modifier: Modifier = Modifier
) {
    val userId = state.currentUserId
    if (userId == null) {
        Box(
            contentAlignment = Alignment.TopCenter,
            modifier = modifier
                .fillMaxSize()
                .background(SrmBackground)
                .padding(16.dp)
        ) {
            Column(modifier = Modifier.widthIn(max = 520.dp)) {
                SrmPageHeader(
                    eyebrow = "My Schedule",
                    title = "Joined Matches",
                    subtitle = "Log in to view your registered tournaments, room access status, and result submissions."
                )
                SrmGradientButton(text = "Log in", onClick = onNavigateToLogin)
            }
        }
        return
    }

    val nowMillis = rememberLiveNowMillis()
    var selectedFilter by remember { mutableStateOf(JoinedMatchFilter.ALL) }
    var submittingMatch by remember { mutableStateOf<MatchRow?>(null) }
    var inspectedProofUrl by remember { mutableStateOf<Pair<String, String>?>(null) }

    val myTeam = state.teamForPlayer(userId)
    val myRegistrations = remember(state.registrations, state.tournaments, userId, myTeam?.id) {
        state.registrations
            .filter { reg ->
                reg.playerId == userId || (myTeam != null && reg.teamId == myTeam.id)
            }
            .sortedByDescending { it.createdAt ?: "" }
    }

    val joinedTournamentIds = remember(myRegistrations) {
        myRegistrations.mapNotNull { it.tournamentId }.toSet()
    }

    val regByTournament = remember(myRegistrations, joinedTournamentIds, userId, myTeam?.id) {
        joinedTournamentIds.mapNotNull { tid ->
            val best = TournamentRules.findUserRegistrationForTournament(
                registrations = myRegistrations,
                tournamentId = tid,
                userId = userId,
                userTeamId = myTeam?.id
            )
            if (best != null) tid to best else null
        }.toMap()
    }

    val tournamentMap = remember(state.tournaments) {
        state.tournaments.associateBy { it.id }
    }

    val joinedMatchEntries = remember(state.matches, regByTournament, tournamentMap, nowMillis) {
        state.matches.mapNotNull { match ->
            val tid = match.tournamentId ?: return@mapNotNull null
            val reg = regByTournament[tid] ?: return@mapNotNull null
            val tournament = tournamentMap[tid] ?: return@mapNotNull null
            JoinedMatchEntry(
                match = match,
                tournament = tournament,
                registration = reg,
                lifecycle = TournamentRules.resolveMatchStatus(match, nowMillis)
            )
        }
    }

    val filteredMatches = remember(joinedMatchEntries, selectedFilter) {
        joinedMatchEntries.filter { entry ->
            selectedFilter.lifecycle == null || entry.lifecycle == selectedFilter.lifecycle
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = modifier
            .fillMaxSize()
            .background(SrmBackground)
    ) {
        item {
            SrmPageHeader(
                eyebrow = Formatters.deriveSrmPlayerId(userId),
                title = "Joined Matches",
                subtitle = "Your registered tournaments, approval statuses, live countdowns, room access & proof submissions."
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
            ) {
                JoinedMatchFilter.entries.forEach { filter ->
                    val count = if (filter.lifecycle == null) {
                        joinedMatchEntries.size
                    } else {
                        joinedMatchEntries.count { it.lifecycle == filter.lifecycle }
                    }
                    FilterChip(
                        selected = filter == selectedFilter,
                        onClick = { selectedFilter = filter },
                        label = {
                            Text(
                                text = "${filter.label.uppercase()} ($count)",
                                style = MaterialTheme.typography.labelLarge
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SrmPrimary,
                            selectedLabelColor = Color.White,
                            containerColor = SrmSurfaceVariant,
                            labelColor = SrmMutedText
                        ),
                        border = null,
                        modifier = Modifier.testTag("joined_filter_${filter.name.lowercase()}")
                    )
                }
            }
        }

        // Registered Tournaments Overview
        if (regByTournament.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "MY TOURNAMENT REGISTRATIONS (${regByTournament.size})",
                        style = MaterialTheme.typography.labelLarge,
                        color = SrmMutedText
                    )
                    regByTournament.values.forEach { reg ->
                        val tournament = tournamentMap[reg.tournamentId]
                        if (tournament != null) {
                            val regStatus = (reg.status ?: "pending").lowercase()
                            val statusColor = when (regStatus) {
                                "confirmed" -> SrmSuccess
                                "rejected" -> SrmPrimary
                                else -> Color(0xFFFFD54F)
                            }
                            Surface(
                                color = SrmSurface,
                                shape = RoundedCornerShape(6.dp),
                                border = BorderStroke(1.dp, statusColor.copy(alpha = 0.45f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenTournament(tournament.id) }
                                    .testTag("joined_tournament_reg_${tournament.id}")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.padding(14.dp)
                                ) {
                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(3.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(
                                            text = tournament.name,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onBackground
                                        )
                                        Text(
                                            text = "${TournamentRules.normalizeFormat(tournament.mode).label} · ${tournament.map ?: "Bermuda"} · ${Formatters.formatDate(tournament.startTime)}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = SrmMutedText
                                        )
                                        Text(
                                            text = when (regStatus) {
                                                "confirmed" -> "Approved by Admin — Room credentials & result submission unlocked."
                                                "rejected" -> "Rejected — Does not occupy a slot. Room credentials locked."
                                                else -> "Pending Admin approval — Room ID & Password remain locked until approved."
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = statusColor
                                        )
                                    }
                                    Spacer(Modifier.width(10.dp))
                                    RegistrationStatusChip(status = regStatus)
                                }
                            }
                        }
                    }
                }
            }
        }

        if (regByTournament.isEmpty()) {
            item {
                Surface(
                    color = SrmSurface,
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(1.dp, SrmBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.EmojiEvents,
                            contentDescription = null,
                            tint = SrmPrimary,
                            modifier = Modifier.size(36.dp)
                        )
                        Text(
                            text = "You haven't joined any tournaments yet.",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Register in a BR Solo, Duo, or Squad event to track your matches and custom room access here.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SrmMutedText
                        )
                        SrmGradientButton(
                            text = "Browse tournaments",
                            onClick = onBrowseTournaments,
                            testTag = "joined_browse_tournaments_btn"
                        )
                    }
                }
            }
        } else if (filteredMatches.isEmpty()) {
            item {
                Surface(
                    color = SrmSurface,
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(1.dp, SrmBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (joinedMatchEntries.isEmpty()) {
                            "No matches have been scheduled for your registered tournaments yet."
                        } else {
                            "No ${selectedFilter.label.lowercase()} matches found."
                        },
                        style = MaterialTheme.typography.bodyLarge,
                        color = SrmMutedText,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            item {
                Text(
                    text = "MATCH SCHEDULE (${filteredMatches.size})",
                    style = MaterialTheme.typography.labelLarge,
                    color = SrmMutedText
                )
            }
            filteredMatches.forEach { entry ->
                item(key = entry.match.id) {
                    val mySubmission = state.results.firstOrNull {
                        it.matchId == entry.match.id && it.playerId == userId
                    }
                    val roomEligible = TournamentRules.canAccessMatchRoom(
                        match = entry.match,
                        isAdmin = state.isAdmin,
                        userId = userId,
                        userTeamId = myTeam?.id,
                        registrations = state.registrations
                    )

                    Surface(
                        color = SrmSurface,
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (entry.lifecycle == MatchLifecycleStatus.LIVE) {
                                SrmPrimary.copy(alpha = 0.65f)
                            } else {
                                SrmBorder
                            }
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("joined_match_card_${entry.match.id}")
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.padding(14.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = entry.tournament.name.uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SrmPrimary
                                    )
                                    Text(
                                        text = entry.match.matchName,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                    Text(
                                        text = "${entry.match.map ?: entry.tournament.map ?: "Bermuda"} · ${Formatters.formatDate(entry.match.scheduledAt)}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = SrmMutedText
                                    )
                                }
                                StatusBadge(status = entry.lifecycle.label)
                            }

                            LiveMatchCountdownBanner(
                                match = entry.match,
                                nowMillis = nowMillis,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                if (roomEligible) {
                                    SrmGradientButton(
                                        text = "Room ID & Pass",
                                        onClick = { onOpenMatchRoom(entry.match.id) },
                                        modifier = Modifier.weight(1f),
                                        testTag = "joined_open_room_${entry.match.id}"
                                    )
                                } else {
                                    Surface(
                                        color = SrmSurfaceVariant,
                                        shape = RoundedCornerShape(6.dp),
                                        border = BorderStroke(1.dp, SrmBorder),
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable { onOpenMatchRoom(entry.match.id) }
                                            .testTag("joined_locked_room_${entry.match.id}")
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center,
                                            modifier = Modifier.padding(vertical = 12.dp, horizontal = 10.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Lock,
                                                contentDescription = "Room locked",
                                                tint = SrmMutedText,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(Modifier.width(6.dp))
                                            Text(
                                                text = "ROOM LOCKED (${(entry.registration.status ?: "PENDING").uppercase()})",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = SrmMutedText
                                            )
                                        }
                                    }
                                }

                                if (roomEligible) {
                                    val canSubmitNew = mySubmission == null || mySubmission.isRejected
                                    if (canSubmitNew) {
                                        SrmOutlinedButton(
                                            text = if (mySubmission?.isRejected == true) "Resubmit Proof" else "Submit Result",
                                            onClick = { submittingMatch = entry.match },
                                            modifier = Modifier.weight(1f),
                                            testTag = "joined_submit_result_${entry.match.id}"
                                        )
                                    }
                                }
                            }

                            if (mySubmission != null) {
                                HorizontalDivider(color = SrmBorder)
                                val pts = mySubmission.totalPoints ?: Scoring.totalPoints(
                                    mySubmission.placement ?: 99,
                                    mySubmission.kills ?: 0
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(3.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            VerificationStatusPill(status = mySubmission.verificationStatus)
                                            Text(
                                                text = "#${mySubmission.placement ?: "-"} · ${mySubmission.kills ?: 0} kills · $pts pts",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = MaterialTheme.colorScheme.onBackground
                                            )
                                        }
                                        if (mySubmission.isPendingVerification) {
                                            Text(
                                                text = "Awaiting admin verification before affecting leaderboard & badges.",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color(0xFFFFD54F)
                                            )
                                        } else if (mySubmission.isRejected && !mySubmission.rejectionReason.isNullOrBlank()) {
                                            Text(
                                                text = "Rejection reason: ${mySubmission.rejectionReason}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = SrmPrimary
                                            )
                                        }
                                    }
                                    if (!mySubmission.proofUrl.isNullOrBlank()) {
                                        Spacer(Modifier.width(8.dp))
                                        ProofThumbnail(
                                            proofRef = mySubmission.proofUrl,
                                            contentDescription = "Submitted proof screenshot",
                                            resolveSignedUrl = onResolveProofUrl,
                                            onClick = {
                                                inspectedProofUrl = entry.match.matchName to mySubmission.proofUrl
                                            },
                                            modifier = Modifier.size(48.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    submittingMatch?.let { match ->
        PlayerResultSubmissionDialog(
            match = match,
            isBusy = isBusy,
            onShowError = onShowError,
            onDismiss = { submittingMatch = null },
            onSubmit = { placement, kills, proofBytes ->
                onSubmitResult(match.id, placement, kills, proofBytes) {
                    submittingMatch = null
                }
            }
        )
    }

    inspectedProofUrl?.let { (title, url) ->
        ProofImagePreviewDialog(
            proofUrl = url,
            title = "$title · Proof",
            resolveSignedUrl = onResolveProofUrl,
            onDismiss = { inspectedProofUrl = null }
        )
    }
}

@Composable
private fun RegistrationStatusChip(status: String) {
    val clean = status.trim().lowercase()
    val (label, color) = when (clean) {
        "confirmed" -> "CONFIRMED" to SrmSuccess
        "rejected" -> "REJECTED" to SrmPrimary
        else -> "PENDING" to Color(0xFFFFD54F)
    }
    Surface(
        color = color.copy(alpha = 0.16f),
        shape = RoundedCornerShape(4.dp),
        border = BorderStroke(1.dp, color.copy(alpha = 0.65f))
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            if (clean == "confirmed") {
                Icon(
                    imageVector = Icons.Filled.VpnKey,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(12.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = color,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun PlayerResultSubmissionDialog(
    match: MatchRow,
    isBusy: Boolean,
    onShowError: (String) -> Unit,
    onDismiss: () -> Unit,
    onSubmit: (placement: String, kills: String, proofBytes: ByteArray?) -> Unit
) {
    var placement by remember { mutableStateOf("1") }
    var kills by remember { mutableStateOf("0") }
    var proofBytes by remember { mutableStateOf<ByteArray?>(null) }

    val previewBitmap = remember(proofBytes) {
        proofBytes?.let { BitmapFactory.decodeByteArray(it, 0, it.size)?.asImageBitmap() }
    }

    val (openGallery, openCamera) = rememberSrmImagePickers(
        maxDim = 1280,
        capturePrefix = "proof_${match.id.take(8)}",
        onImageReady = { bytes -> proofBytes = bytes },
        onError = onShowError
    )

    val pNum = placement.toIntOrNull()
    val kNum = kills.toIntOrNull()
    val previewPoints = if (pNum != null && pNum >= 1 && kNum != null && kNum >= 0) {
        Scoring.totalPoints(pNum, kNum)
    } else null

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SrmSurface,
        title = {
            Column {
                Text(
                    text = "SUBMIT MATCH RESULT",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = match.matchName,
                    style = MaterialTheme.typography.bodyMedium,
                    color = SrmPrimary
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Upload your post-match Free Fire scoreboard screenshot. Admins verify submissions before updating rankings.",
                    style = MaterialTheme.typography.bodySmall,
                    color = SrmMutedText
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SrmTextField(
                        value = placement,
                        onValueChange = { placement = it.filter(Char::isDigit) },
                        label = "Placement (#)",
                        keyboardType = KeyboardType.Number,
                        modifier = Modifier.weight(1f),
                        testTag = "submit_result_placement"
                    )
                    SrmTextField(
                        value = kills,
                        onValueChange = { kills = it.filter(Char::isDigit) },
                        label = "Kills",
                        keyboardType = KeyboardType.Number,
                        modifier = Modifier.weight(1f),
                        testTag = "submit_result_kills"
                    )
                }

                if (previewPoints != null && pNum != null && kNum != null) {
                    Text(
                        text = "Estimated Score: $previewPoints pts (Placement ${Scoring.placementPoints(pNum)} + $kNum kills)",
                        fontFamily = OrbitronFontFamily,
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFFFFD54F)
                    )
                }

                Text(
                    text = if (proofBytes != null) "PROOF SCREENSHOT READY *" else "PROOF SCREENSHOT REQUIRED *",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (proofBytes != null) SrmSuccess else SrmPrimary
                )

                if (previewBitmap != null) {
                    Image(
                        bitmap = previewBitmap,
                        contentDescription = "Selected match proof screenshot",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 150.dp)
                            .clip(RoundedCornerShape(6.dp))
                    )
                } else {
                    Surface(
                        color = SrmBackground,
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, SrmBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.UploadFile,
                                contentDescription = null,
                                tint = SrmMutedText,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Select match scoreboard screenshot",
                                style = MaterialTheme.typography.bodyMedium,
                                color = SrmMutedText
                            )
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    SrmOutlinedButton(
                        text = "Camera",
                        onClick = openCamera,
                        modifier = Modifier.weight(1f),
                        testTag = "submit_result_camera_btn"
                    )
                    SrmOutlinedButton(
                        text = "Gallery",
                        onClick = openGallery,
                        modifier = Modifier.weight(1f),
                        testTag = "submit_result_gallery_btn"
                    )
                }
            }
        },
        confirmButton = {
            SrmGradientButton(
                text = if (isBusy) "Uploading..." else "Submit for review",
                enabled = !isBusy,
                onClick = { onSubmit(placement, kills, proofBytes) },
                testTag = "submit_result_confirm_btn"
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isBusy) {
                Text("CANCEL", color = SrmMutedText)
            }
        }
    )
}
