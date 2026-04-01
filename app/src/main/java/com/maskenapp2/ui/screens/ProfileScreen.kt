package com.maskenapp2.ui.screens

import android.media.AudioManager
import android.media.ToneGenerator
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.ElectricalServices
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.maskenapp2.auth.SessionUser
import com.maskenapp2.data.model.LeaderboardEntry
import com.maskenapp2.data.model.MaskenChallenge
import com.maskenapp2.data.model.MaskenScoreEvent
import com.maskenapp2.data.model.MockFeedItem
import com.maskenapp2.data.model.UserProfile
import com.maskenapp2.data.repository.MaskenRepository
import com.maskenapp2.ui.theme.NeonPink
import com.maskenapp2.ui.theme.ToxicGreen
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.text.DecimalFormat

data class ProfileUiState(
    val nickname: String = "Semis XLR-Kabel",
    val username: String = "semis_xlr_kabel",
    val bio: String = "Masken knacken, Widersprueche sammeln, Kabel ziehen.",
    val followers: Int = 182_400,
    val following: Int = 73,
    val isVerified: Boolean = true,
    val isAdmin: Boolean = false,
    val adminBadgeLabel: String? = null,
    val profileImageKey: String = "",
    val birthDate: String = "",
    val nationality: String = "",
    val gender: String = "",
    val instagramUrl: String = "",
    val facebookUrl: String = "",
    val tiktokUrl: String = "",
    val snapchatUrl: String = "",
    val activeHours: String = "",
    val isLive: Boolean = false,
    val mafiaMessage: String? = null
)

private enum class ProfileTab(val label: String) {
    Videos("Videos"),
    Archiv("Video-Archiv"),
    Geliked("Geroestet-Archiv"),
    GeheimeKabel("Geheime Kabel")
}

private enum class RoastFilter(val label: String) {
    Heute("Heute gerissen"),
    Widerspruch("Widerspruchs-Videos"),
    Breitschlaeger("Lebens-Breitschlaeger")
}

private data class ProfileBadge(
    val label: String,
    val icon: ImageVector,
    val color: Color
)

class ProfileViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    private val _privateVault = MutableStateFlow(
        listOf(
            buildPrivateClip(
                id = "private-1",
                caption = "Ich hab auch mal 'ne Maske getragen.",
                roastCategory = "Widerspruchs-Videos"
            ),
            buildPrivateClip(
                id = "private-2",
                caption = "Reserviert fuer Maske des Tages.",
                roastCategory = "Heute gerissen"
            )
        )
    )
    val privateVault: StateFlow<List<MockFeedItem>> = _privateVault.asStateFlow()

    fun bind(user: SessionUser) {
        val profile = MaskenRepository.profileForUser(user)
        if (user.isGuest) {
            _uiState.update {
                it.copy(
                    nickname = profile.nickname,
                    username = profile.username,
                    bio = profile.bio,
                    followers = profile.followers,
                    following = profile.following,
                    isVerified = profile.isVerified,
                    isAdmin = profile.isAdmin,
                    adminBadgeLabel = profile.adminBadgeLabel,
                    profileImageKey = profile.profileImageUrl,
                    birthDate = profile.birthDate,
                    nationality = profile.nationality,
                    gender = profile.gender,
                    instagramUrl = profile.instagramUrl,
                    facebookUrl = profile.facebookUrl,
                    tiktokUrl = profile.tiktokUrl,
                    snapchatUrl = profile.snapchatUrl,
                    activeHours = profile.activeHours,
                    isLive = profile.isLive
                )
            }
            return
        }

        _uiState.update {
            it.copy(
                nickname = profile.nickname,
                username = profile.username,
                bio = profile.bio + user.role.bioExtension,
                followers = profile.followers,
                following = profile.following,
                isVerified = profile.isVerified,
                isAdmin = user.isAdmin || profile.isAdmin,
                adminBadgeLabel = if (user.isAdmin) user.adminBadgeLabel else profile.adminBadgeLabel,
                profileImageKey = if (user.profileImageUrl.isNotBlank()) user.profileImageUrl else profile.profileImageUrl,
                birthDate = profile.birthDate,
                nationality = profile.nationality,
                gender = profile.gender,
                instagramUrl = profile.instagramUrl,
                facebookUrl = profile.facebookUrl,
                tiktokUrl = profile.tiktokUrl,
                snapchatUrl = profile.snapchatUrl,
                activeHours = profile.activeHours,
                isLive = profile.isLive
            )
        }
    }

    fun banUser(admin: SessionUser, username: String) {
        val ok = MaskenRepository.banUser(admin, username)
        _uiState.update {
            it.copy(mafiaMessage = if (ok) "@$username wurde gebannt." else "Ban fehlgeschlagen.")
        }
    }

    fun unbanUser(admin: SessionUser, username: String) {
        val ok = MaskenRepository.unbanUser(admin, username)
        _uiState.update {
            it.copy(mafiaMessage = if (ok) "@$username wurde entbannt." else "Entban fehlgeschlagen.")
        }
    }

    fun approveVerification(admin: SessionUser, username: String) {
        val ok = MaskenRepository.approveVerification(admin, username)
        _uiState.update {
            it.copy(mafiaMessage = if (ok) "Verifizierung fuer @$username freigegeben." else "Verifizierung konnte nicht freigegeben werden.")
        }
    }

    fun runAutoVerificationSweep(admin: SessionUser) {
        val updated = MaskenRepository.runAutomatedVerificationSweep(admin)
        _uiState.update {
            it.copy(mafiaMessage = "Auto-Verifizierung: $updated Profile aktualisiert.")
        }
    }

    fun clearCache() {
        MaskenRepository.clearCache()
        _uiState.update { it.copy(mafiaMessage = "Caches geloescht. Keine Fingerabdruecke mehr.") }
    }

    fun resetAccount(user: SessionUser): Boolean {
        val ok = MaskenRepository.resetProfileContent(user)
        if (ok) {
            _uiState.update { it.copy(mafiaMessage = "Meine Masken geloescht. Akte auf Null gesetzt.") }
        }
        return ok
    }

    fun cutCable(user: SessionUser): Boolean {
        val ok = MaskenRepository.deactivateAccount(user)
        if (ok) {
            _uiState.update { it.copy(mafiaMessage = "Kabel durchgeschnitten. Konto im Bunker versiegelt.") }
        }
        return ok
    }

    fun toggleKabelAlarm() {
        _uiState.update {
            it.copy(mafiaMessage = "Kabel-Alarm scharf. Beim naechsten Widerspruch knallt die Sirene.")
        }
    }

    fun publishPrivateClip(itemId: String) {
        _privateVault.update { clips ->
            clips.map { clip ->
                if (clip.id == itemId) clip.copy(isPrivate = false, isDeletedFromPublic = false) else clip
            }
        }
        _uiState.update { it.copy(mafiaMessage = "Clip freigegeben. Die Familie soll sehen, was Sache ist.") }
    }

    fun nominateMaskOfDay(itemId: String) {
        _privateVault.update { clips ->
            clips.map { clip ->
                if (clip.id == itemId) clip.copy(maskenScore = clip.maskenScore + 20) else clip
            }
        }
        _uiState.update { it.copy(mafiaMessage = "Als Maske des Tages vorgemerkt. Semis schaut drauf.") }
    }

    fun markSelfExpose(itemId: String, user: SessionUser) {
        _privateVault.update { clips ->
            clips.map { clip ->
                if (clip.id == itemId) clip.copy(selfExposeMarked = true, maskenScore = clip.maskenScore + 11) else clip
            }
        }
        MaskenRepository.rewardSelfExpose(user)
        _uiState.update { it.copy(mafiaMessage = "Selbst-Entlarvung markiert. Extra Troll-Punkte kassiert.") }
    }

    fun claimChallenge(user: SessionUser, challenge: MaskenChallenge) {
        if (challenge.actionKey == "verhoer" && !challenge.isCompleted) {
            MaskenRepository.registerVerhoerWin(user)
            _uiState.update { it.copy(mafiaMessage = "Verhoer-Challenge eingeloest. Punkte kassiert.") }
        }
    }

    fun dismissMessage() {
        _uiState.update { it.copy(mafiaMessage = null) }
    }

    private fun buildPrivateClip(id: String, caption: String, roastCategory: String): MockFeedItem {
        return MockFeedItem(
            id = id,
            author = UserProfile(
                id = "private-owner",
                username = "semis_xlr_kabel",
                nickname = "Semis XLR-Kabel",
                bio = "Privatarchiv",
                location = "Bunker",
                isVerified = true,
                isLive = false,
                coinBalance = 0,
                followers = 0,
                following = 0,
                ageBracket = "21-27"
            ),
            caption = caption,
            description = "Nur fuer den Paten. Nicht fuer den Feed.",
            hashtags = listOf("#privat", "#kabelbunker"),
            mediaUrl = "",
            isVideo = true,
            maskName = "Geheime Leitung",
            location = "Bunker",
            soundTitle = "Nur fuer dich, Pate",
            likeCount = 0,
            shareCount = 0,
            isPrivate = true,
            isDeletedFromPublic = false,
            maskenScore = 70,
            roastCategory = roastCategory
        )
    }
}

@Composable
fun ProfileScreen(
    user: SessionUser,
    onLoginClick: () -> Unit,
    onLogoutClick: () -> Unit,
    onOpenMlBible: () -> Unit,
    onOpenModeratorPortal: () -> Unit,
    onOpenTicketsCenter: () -> Unit,
    viewModel: ProfileViewModel = viewModel()
) {
    val feedItems by MaskenRepository.feed.collectAsStateWithLifecycle()
    val scoreBoard by MaskenRepository.scoreBoard.collectAsStateWithLifecycle()
    val challenges by MaskenRepository.dailyChallenges.collectAsStateWithLifecycle()
    val leaderboard by MaskenRepository.weeklyLeaderboard.collectAsStateWithLifecycle()
    val scoreEvent by MaskenRepository.scoreEvents.collectAsStateWithLifecycle()
    val inviteMessage by MaskenRepository.verhoerInviteMessage.collectAsStateWithLifecycle()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val privateVault by viewModel.privateVault.collectAsStateWithLifecycle()

    val targetUsername = if (user.isGuest) "semis_xlr_kabel" else user.username
    val isForeignProfile = user.isGuest || targetUsername != user.username
    val ownVideos = feedItems.filter { it.author.username == targetUsername && !it.isDeletedFromPublic && !it.isPrivate }
    val archiveVideos = (feedItems.filter { it.author.username == targetUsername } + privateVault).distinctBy { it.id }
    val currentScore = scoreBoard[targetUsername] ?: 0
    val scoreLevel = MaskenRepository.levelFor(currentScore)
    val rewardLine = rewardsForLevel(currentScore)

    val visibleTabs = if (user.isGuest) {
        listOf(ProfileTab.Videos, ProfileTab.Archiv, ProfileTab.Geliked)
    } else {
        ProfileTab.entries.toList()
    }

    var selectedTab by remember { mutableStateOf(ProfileTab.Videos) }
    var selectedFilter by remember { mutableStateOf(RoastFilter.Heute) }
    var showLoginOverlay by remember { mutableStateOf(false) }
    var menuExpanded by remember { mutableStateOf(false) }
    var moderationTarget by remember { mutableStateOf("mafia_maskenboss") }
    var verificationTarget by remember { mutableStateOf("mafia_maskenboss") }
    var scorePopup by remember { mutableStateOf<MaskenScoreEvent?>(null) }
    var invitePopup by remember { mutableStateOf<String?>(null) }

    val flickerAlpha by animateFloatAsState(
        targetValue = if (selectedTab == ProfileTab.GeheimeKabel && !user.isGuest) 0.22f else 0f,
        animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing),
        label = "private-flicker"
    )

    val likedArchive = feedItems.filter {
        it.likedByCurrentUser && when (selectedFilter) {
            RoastFilter.Heute -> it.roastCategory == "Heute gerissen"
            RoastFilter.Widerspruch -> it.roastCategory == "Widerspruchs-Videos"
            RoastFilter.Breitschlaeger -> it.roastCategory == "Lebens-Breitschlaeger"
        }
    }

    val badges = remember(uiState.username) {
        mutableStateListOf(
            ProfileBadge("Goldener Stecker", Icons.Default.ElectricalServices, Color(0xFFFFD54F)),
            ProfileBadge("Durchgeschnittenes Kabel", Icons.Default.DeleteForever, NeonPink),
            ProfileBadge("Neon-Krone", Icons.Default.Star, ToxicGreen)
        )
    }

    LaunchedEffect(user.id) {
        viewModel.bind(user)
    }

    LaunchedEffect(visibleTabs, selectedTab) {
        if (!visibleTabs.contains(selectedTab)) {
            selectedTab = ProfileTab.Videos
        }
    }

    LaunchedEffect(scoreEvent?.id) {
        val event = scoreEvent ?: return@LaunchedEffect
        if (event.username == targetUsername) {
            scorePopup = event
            delay(1300)
            scorePopup = null
            MaskenRepository.acknowledgeScoreEvent()
        }
    }

    LaunchedEffect(inviteMessage) {
        val message = inviteMessage ?: return@LaunchedEffect
        invitePopup = message
        delay(1800)
        invitePopup = null
        MaskenRepository.consumeVerhoerInviteMessage()
    }

    DisposableEffect(selectedTab, user.isGuest) {
        val tone = ToneGenerator(AudioManager.STREAM_MUSIC, 72)
        if (selectedTab == ProfileTab.GeheimeKabel && !user.isGuest) {
            tone.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 180)
        }
        onDispose {
            tone.release()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ProfileHeader(
                uiState = uiState,
                score = currentScore,
                level = scoreLevel,
                rewards = rewardLine,
                badges = badges,
                usePinkFrame = badges.any { it.label == "Durchgeschnittenes Kabel" },
                onOpenMenu = { menuExpanded = true },
                onOpenMlBible = onOpenMlBible,
                onOpenModeratorPortal = onOpenModeratorPortal,
                onOpenTicketsCenter = onOpenTicketsCenter,
                onKabelAlarm = {
                    if (user.isGuest) {
                        showLoginOverlay = true
                    } else {
                        viewModel.toggleKabelAlarm()
                    }
                },
                onInviteVerhoer = { anonymous ->
                    if (user.isGuest) {
                        showLoginOverlay = true
                    } else {
                        MaskenRepository.inviteToVerhoer(user, targetUsername, anonymous)
                    }
                },
                showInviteButton = isForeignProfile,
                showKabelAlarm = user.isGuest,
                onLogoutClick = onLogoutClick
            )

            ProfileIdentityPanel(uiState = uiState)

            if (uiState.isAdmin && !user.isGuest) {
                AdminSettingsPanel(
                    moderationTarget = moderationTarget,
                    verificationTarget = verificationTarget,
                    onModerationTargetChange = { moderationTarget = it },
                    onVerificationTargetChange = { verificationTarget = it },
                    onBan = { viewModel.banUser(user, moderationTarget) },
                    onUnban = { viewModel.unbanUser(user, moderationTarget) },
                    onApproveVerification = { viewModel.approveVerification(user, verificationTarget) },
                    onRunAutoVerification = { viewModel.runAutoVerificationSweep(user) }
                )
            }

            DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                DropdownMenuItem(
                    text = { Text("Einstellungen") },
                    leadingIcon = { Icon(Icons.Default.Settings, contentDescription = null) },
                    onClick = {
                        viewModel.dismissMessage()
                        menuExpanded = false
                    }
                )
                DropdownMenuItem(
                    text = { Text("Caches loeschen") },
                    leadingIcon = { Icon(Icons.Default.DeleteForever, contentDescription = null) },
                    onClick = {
                        viewModel.clearCache()
                        menuExpanded = false
                    }
                )
                DropdownMenuItem(
                    text = { Text("Meine Masken loeschen") },
                    leadingIcon = { Icon(Icons.Default.DeleteForever, contentDescription = null) },
                    onClick = {
                        if (user.isGuest) {
                            showLoginOverlay = true
                        } else {
                            viewModel.resetAccount(user)
                        }
                        menuExpanded = false
                    }
                )
                DropdownMenuItem(
                    text = { Text("Kabel durchschneiden") },
                    leadingIcon = { Icon(Icons.Default.PowerSettingsNew, contentDescription = null, tint = Color.Red) },
                    onClick = {
                        if (user.isGuest) {
                            showLoginOverlay = true
                        } else if (viewModel.cutCable(user)) {
                            onLogoutClick()
                        }
                        menuExpanded = false
                    }
                )
            }

            StatsStrip(
                followers = uiState.followers,
                following = uiState.following,
                maskenGerissen = ownVideos.size
            )

            ChallengeBoard(
                challenges = challenges,
                user = user,
                onClaimVerhoer = { challenge ->
                    if (user.isGuest) {
                        showLoginOverlay = true
                    } else {
                        viewModel.claimChallenge(user, challenge)
                    }
                }
            )

            LeaderboardBoard(entries = leaderboard)

            PrimaryTabRow(selectedTabIndex = visibleTabs.indexOf(selectedTab).coerceAtLeast(0)) {
                visibleTabs.forEach { tab ->
                    Tab(
                        selected = selectedTab == tab,
                        onClick = {
                            if (tab == ProfileTab.GeheimeKabel && user.isGuest) {
                                showLoginOverlay = true
                            } else {
                                selectedTab = tab
                            }
                        },
                        text = { Text(tab.label) }
                    )
                }
            }

            when (selectedTab) {
                ProfileTab.Videos -> VideoList(
                    title = "Oeffentliche Entlarvungs-Videos",
                    emptyLabel = "Noch keine oeffentlichen Treffer.",
                    items = ownVideos,
                    badge = "Maske gerissen"
                )

                ProfileTab.Archiv -> VideoList(
                    title = "Beweismittel gesichert",
                    emptyLabel = "Archiv ist leer.",
                    items = archiveVideos,
                    badge = "Beweismittel gesichert"
                )

                ProfileTab.Geliked -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        RoastFilter.entries.forEach { filter ->
                            FilterChip(
                                label = filter.label,
                                selected = selectedFilter == filter,
                                onClick = { selectedFilter = filter }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    VideoList(
                        title = "Masken, die du mitentlarvt hast",
                        emptyLabel = "Kein Treffer fuer den Filter.",
                        items = likedArchive,
                        badge = "Geroestet"
                    )
                }

                ProfileTab.GeheimeKabel -> PrivateVaultList(
                    items = privateVault,
                    onPublish = { viewModel.publishPrivateClip(it) },
                    onNominate = { viewModel.nominateMaskOfDay(it) },
                    onSelfExpose = {
                        if (user.isGuest) {
                            showLoginOverlay = true
                        } else {
                            viewModel.markSelfExpose(it, user)
                        }
                    }
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .alpha(flickerAlpha)
                .background(Color.White)
        )

        AnimatedVisibility(
            visible = scorePopup != null,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 20.dp)
        ) {
            Surface(
                color = Color(0xFF100B10),
                shape = RoundedCornerShape(18.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, NeonPink)
            ) {
                Text(
                    text = "+${scorePopup?.points ?: 0} Masken-Score | ${scorePopup?.reason.orEmpty()}",
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    color = ToxicGreen,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }

        AnimatedVisibility(
            visible = invitePopup != null,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 72.dp)
        ) {
            Surface(
                color = Color(0xFF0F0F0F),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, ToxicGreen)
            ) {
                Text(
                    text = invitePopup.orEmpty(),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    color = Color.White,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        AnimatedVisibility(
            visible = uiState.mafiaMessage != null,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 26.dp)
        ) {
            Surface(
                color = Color(0xFF111111),
                shape = RoundedCornerShape(20.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, ToxicGreen)
            ) {
                Text(
                    text = uiState.mafiaMessage.orEmpty(),
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    color = Color.White,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        LoginRequiredOverlay(
            visible = showLoginOverlay,
            message = "Nur eingeloggte Paten duerfen hier Kabel ziehen.",
            onLoginClick = {
                showLoginOverlay = false
                onLoginClick()
            }
        )
    }
}

@Composable
private fun ProfileHeader(
    uiState: ProfileUiState,
    score: Int,
    level: String,
    rewards: String,
    badges: List<ProfileBadge>,
    usePinkFrame: Boolean,
    onOpenMenu: () -> Unit,
    onOpenMlBible: () -> Unit,
    onOpenModeratorPortal: () -> Unit,
    onOpenTicketsCenter: () -> Unit,
    onKabelAlarm: () -> Unit,
    onInviteVerhoer: (Boolean) -> Unit,
    showInviteButton: Boolean,
    showKabelAlarm: Boolean,
    onLogoutClick: () -> Unit
) {
    val liveBlinkTransition = rememberInfiniteTransition(label = "live-frame")
    val liveBorderAlpha by liveBlinkTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 700, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "live-frame-alpha"
    )

    SectionCard(title = "Profil-Header") {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    modifier = Modifier
                        .size(112.dp)
                ) {
                        Box(
                            modifier = Modifier
                                .size(112.dp)
                                .clip(CircleShape)
                                .background(Color.Black)
                                .border(
                                    width = 3.dp,
                                    brush = Brush.linearGradient(
                                        colors = if (usePinkFrame) {
                                            listOf(NeonPink, Color(0xFFFF4D9B))
                                        } else {
                                            listOf(ToxicGreen, Color(0xFF72FFCE))
                                        }
                                    ),
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (uiState.isAdmin) "AD" else uiState.nickname.take(2).uppercase(),
                                color = Color.White,
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }

                        if (uiState.isLive) {
                            Box(
                                modifier = Modifier
                                    .size(112.dp)
                                    .clip(CircleShape)
                                    .border(
                                        width = 4.dp,
                                        color = NeonPink.copy(alpha = liveBorderAlpha),
                                        shape = CircleShape
                                    )
                            )
                        }
                    }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(uiState.nickname, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
                        if (uiState.isVerified) {
                            Icon(
                                imageVector = Icons.Default.Verified,
                                contentDescription = "Verifiziert",
                                tint = Color(0xFF1E90FF),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        if (uiState.isAdmin) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color(0x441E90FF),
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1E90FF))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Default.Shield, contentDescription = null, tint = Color(0xFF6EBBFF), modifier = Modifier.size(14.dp))
                                    Text(uiState.adminBadgeLabel ?: "ADMIN", color = Color(0xFF6EBBFF), style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color(0x2200FF9F),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF00FF9F))
                        ) {
                            Text(
                                text = userRoleLabel(uiState = uiState),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                color = Color(0xFF00FF9F),
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                    Text("@${uiState.username}", color = MaterialTheme.colorScheme.secondary)
                    Text(uiState.bio, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        badges.forEach { badge ->
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = badge.color.copy(alpha = 0.16f),
                                border = androidx.compose.foundation.BorderStroke(1.dp, badge.color)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(badge.icon, contentDescription = null, tint = badge.color, modifier = Modifier.size(14.dp))
                                    Text(badge.label, color = badge.color, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                IconButton(onClick = onOpenMenu) {
                    Icon(
                        imageVector = Icons.Default.PowerSettingsNew,
                        contentDescription = "Kabel-Menue",
                        tint = Color.Red
                    )
                }
                Button(onClick = onOpenMlBible) {
                    Text("ML Bible")
                }
                Button(onClick = onOpenModeratorPortal) {
                    Text("Moderator Portal")
                }
                Button(onClick = onOpenTicketsCenter) {
                    Text("Tickets Center")
                }
                Button(onClick = onLogoutClick) {
                    Text("Logout")
                }
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = Color(0xFF150014),
            border = androidx.compose.foundation.BorderStroke(1.dp, NeonPink)
        ) {
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                Text(
                    text = "Masken-Score: ${formatScore(score)}",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color(0xFF00FF9F),
                    fontWeight = FontWeight.Black
                )
                Text("Level: $level", color = NeonPink, fontWeight = FontWeight.Bold)
                Text("Rewards: $rewards", color = Color(0xFFECECEC), style = MaterialTheme.typography.labelMedium)
            }
        }

        if (showKabelAlarm) {
            Button(onClick = onKabelAlarm, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.NotificationsActive, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Kabel-Alarm auf diesem Profil")
            }
        }

        if (showInviteButton) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { onInviteVerhoer(false) }, modifier = Modifier.weight(1f)) {
                    Text("Zum Verhoer einladen")
                }
                Button(onClick = { onInviteVerhoer(true) }, modifier = Modifier.weight(1f)) {
                    Text("Anonymer Kabel-Alarm")
                }
            }
        }
    }
}

@Composable
private fun StatsStrip(followers: Int, following: Int, maskenGerissen: Int) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = Color(0xFF121212),
        border = androidx.compose.foundation.BorderStroke(1.dp, ToxicGreen.copy(alpha = 0.8f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            StatCell(value = followers, label = "in der Familie")
            StatCell(value = following, label = "auf dem Radar")
            StatCell(value = maskenGerissen, label = "Masken gerissen")
        }
    }
}

private fun userRoleLabel(uiState: ProfileUiState): String {
    return when {
        uiState.isAdmin -> "Mafia-Boss"
        uiState.isVerified -> "Verifizierter Psycho"
        else -> "Masken-Troll"
    }
}

@Composable
private fun StatCell(value: Int, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value.toString(), color = NeonPink, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
        Text(label, color = ToxicGreen, style = MaterialTheme.typography.labelMedium)
    }
}

@Composable
private fun ChallengeBoard(
    challenges: List<MaskenChallenge>,
    user: SessionUser,
    onClaimVerhoer: (MaskenChallenge) -> Unit
) {
    SectionCard(title = "Taegliche Challenges") {
        challenges.forEach { challenge ->
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFF101010),
                border = androidx.compose.foundation.BorderStroke(1.dp, NeonPink.copy(alpha = 0.4f))
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(challenge.title, color = Color.White, fontWeight = FontWeight.Bold)
                    Text(challenge.description, color = Color(0xFFDADADA), style = MaterialTheme.typography.bodySmall)
                    Text(
                        "Progress: ${challenge.progress}/${challenge.target} | Reward: +${challenge.rewardPoints} Punkte, +${challenge.rewardCoins} Coins",
                        color = ToxicGreen,
                        style = MaterialTheme.typography.labelMedium
                    )
                    if (challenge.actionKey == "verhoer" && !challenge.isCompleted) {
                        Button(onClick = { onClaimVerhoer(challenge) }, enabled = !user.isGuest) {
                            Text("Verhoer-Sieg einloesen")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LeaderboardBoard(entries: List<LeaderboardEntry>) {
    SectionCard(title = "Top 10 Paten") {
        entries.forEach { entry ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("#${entry.rank} @${entry.username}", color = Color.White, fontWeight = FontWeight.Bold)
                Text(formatScore(entry.score), color = ToxicGreen, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun ProfileIdentityPanel(uiState: ProfileUiState) {
    SectionCard(title = "Profilinformationen") {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFF111111),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0x331E90FF))
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text("Geburtsdatum: ${uiState.birthDate.ifBlank { "Nicht gesetzt" }}", color = Color.White)
                Text("Nationalitaet: ${uiState.nationality.ifBlank { "Nicht gesetzt" }}", color = Color.White)
                Text("Geschlecht: ${uiState.gender.ifBlank { "Nicht gesetzt" }}", color = Color.White)
                Text("Aktive Zeiten: ${uiState.activeHours.ifBlank { "Nicht gesetzt" }}", color = ToxicGreen)
                Text("Instagram: ${uiState.instagramUrl.ifBlank { "-" }}", color = Color(0xFFBBD7FF), style = MaterialTheme.typography.bodySmall)
                Text("Facebook: ${uiState.facebookUrl.ifBlank { "-" }}", color = Color(0xFFBBD7FF), style = MaterialTheme.typography.bodySmall)
                Text("TikTok: ${uiState.tiktokUrl.ifBlank { "-" }}", color = Color(0xFFBBD7FF), style = MaterialTheme.typography.bodySmall)
                Text("Snapchat: ${uiState.snapchatUrl.ifBlank { "-" }}", color = Color(0xFFBBD7FF), style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
private fun AdminSettingsPanel(
    moderationTarget: String,
    verificationTarget: String,
    onModerationTargetChange: (String) -> Unit,
    onVerificationTargetChange: (String) -> Unit,
    onBan: () -> Unit,
    onUnban: () -> Unit,
    onApproveVerification: () -> Unit,
    onRunAutoVerification: () -> Unit
) {
    SectionCard(title = "Admin Einstellungen") {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFF0D1624),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1E90FF))
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.Gavel, contentDescription = null, tint = Color(0xFF6EBBFF))
                    Text("Moderation", color = Color.White, fontWeight = FontWeight.ExtraBold)
                }

                OutlinedTextField(
                    value = moderationTarget,
                    onValueChange = onModerationTargetChange,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Username fuer Ban/Entban") },
                    singleLine = true
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = onBan, modifier = Modifier.weight(1f)) { Text("User bannen") }
                    Button(onClick = onUnban, modifier = Modifier.weight(1f)) { Text("User entbannen") }
                }

                OutlinedTextField(
                    value = verificationTarget,
                    onValueChange = onVerificationTargetChange,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Username Verifizierung") },
                    singleLine = true
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = onApproveVerification, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.Verified, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Blauen Haken freigeben")
                    }
                    Button(onClick = onRunAutoVerification, modifier = Modifier.weight(1f)) {
                        Text("Auto-Check starten")
                    }
                }
            }
        }
    }
}

@Composable
private fun VideoList(title: String, emptyLabel: String, items: List<MockFeedItem>, badge: String) {
    Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    Spacer(modifier = Modifier.height(6.dp))

    if (items.isEmpty()) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = Color(0xFF111111)
        ) {
            Text(emptyLabel, modifier = Modifier.padding(14.dp), color = Color(0xFFCACACA))
        }
        return
    }

    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items(items, key = { it.id }) { item ->
            ClipRow(item = item, badge = badge)
        }
    }
}

@Composable
private fun ClipRow(item: MockFeedItem, badge: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFF0F0F0F),
        border = androidx.compose.foundation.BorderStroke(1.dp, NeonPink.copy(alpha = 0.55f))
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(item.caption, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Color.White)
            Text(item.description, style = MaterialTheme.typography.bodySmall, color = Color(0xFFE1E1E1))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TagPill(text = badge, color = ToxicGreen)
                TagPill(text = item.roastCategory, color = NeonPink)
            }
        }
    }
}

@Composable
private fun PrivateVaultList(
    items: List<MockFeedItem>,
    onPublish: (String) -> Unit,
    onNominate: (String) -> Unit,
    onSelfExpose: (String) -> Unit
) {
    Text("Nur fuer dich, Pate", style = MaterialTheme.typography.titleMedium, color = ToxicGreen, fontWeight = FontWeight.ExtraBold)
    Spacer(modifier = Modifier.height(6.dp))

    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items(items, key = { it.id }) { item ->
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFF080808),
                border = androidx.compose.foundation.BorderStroke(1.dp, ToxicGreen.copy(alpha = 0.7f))
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(item.caption, color = Color.White, fontWeight = FontWeight.Bold)
                    Text("Niemand sieht diesen Clip. Keine Likes. Keine Kommentare.", color = Color(0xFFD0FFD8))
                    Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        TagPill(text = "Privat", color = ToxicGreen)
                        if (item.selfExposeMarked) {
                            TagPill(text = "Ich hab auch mal 'ne Maske getragen", color = NeonPink)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { onPublish(item.id) }) {
                            Text("Spaeter oeffentlich machen")
                        }
                        Button(onClick = { onNominate(item.id) }) {
                            Text("Als Maske des Tages vorschlagen")
                        }
                    }
                    Button(onClick = { onSelfExpose(item.id) }) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Selbst-Entlarvung markieren")
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val borderColor = if (selected) NeonPink else Color(0xFF444444)
    val textColor = if (selected) Color.White else Color(0xFFBBBBBB)
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(if (selected) Color(0x33FF00AA) else Color(0xFF191919))
            .border(1.dp, borderColor, RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 7.dp)
    ) {
        Text(label, color = textColor, style = MaterialTheme.typography.labelMedium)
    }
}

@Composable
private fun TagPill(text: String, color: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(color.copy(alpha = 0.16f))
            .border(1.dp, color, RoundedCornerShape(50))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(text, color = color, style = MaterialTheme.typography.labelSmall)
    }
}

private fun formatScore(value: Int): String {
    return DecimalFormat("#,###").format(value).replace(',', '.')
}

private fun rewardsForLevel(score: Int): String {
    return when {
        score >= 1000 -> "Extra Coins + For-You Prioritaet + Exklusive Badges + x2 Multiplier"
        score >= 500 -> "Extra Coins + For-You Push + Exklusive Badges"
        score >= 100 -> "Coins Bonus + leichter For-You Boost"
        else -> "Starter-Boost und Challenge-Multiplikator x1.2"
    }
}
