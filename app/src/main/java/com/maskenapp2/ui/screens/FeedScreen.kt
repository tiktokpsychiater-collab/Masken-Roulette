package com.maskenapp2.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Reply
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.maskenapp2.auth.SessionUser
import com.maskenapp2.data.model.MockComment
import com.maskenapp2.data.model.MockFeedItem
import com.maskenapp2.data.model.SearchSuggestion
import com.maskenapp2.data.repository.MaskenRepository
import com.maskenapp2.feature.moderation.ModHammerButton
import com.maskenapp2.ml.MaskenMLManager
import com.maskenapp2.ml.MlScoreBreakdown
import com.maskenapp2.ui.UiState
import com.maskenapp2.ui.design.ActiveReactionOverlay
import com.maskenapp2.ui.design.AnimationRegistryViewModel
import com.maskenapp2.ui.design.CommentDmFxOverlay
import com.maskenapp2.ui.design.LottieReactionKey
import com.maskenapp2.ui.design.ReactionPickerSheet
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FeedScreenState(
    val query: String = "",
    val suggestions: List<SearchSuggestion> = emptyList(),
    val commentDrafts: Map<String, String> = emptyMap(),
    val replyTargets: Map<String, String?> = emptyMap()
)

class FeedViewModel : ViewModel() {
    private val _feedState = MutableStateFlow<UiState<List<MockFeedItem>>>(UiState.Loading)
    val feedState: StateFlow<UiState<List<MockFeedItem>>> = _feedState.asStateFlow()

    private val _screenState = MutableStateFlow(FeedScreenState())
    val screenState: StateFlow<FeedScreenState> = _screenState.asStateFlow()

    init {
        viewModelScope.launch {
            MaskenRepository.feed.collect { items ->
                _feedState.value = UiState.Success(items)
            }
        }
    }

    fun updateQuery(query: String) {
        _screenState.update {
            it.copy(
                query = query,
                suggestions = MaskenRepository.searchSuggestions(query)
            )
        }
    }

    fun useSuggestion(suggestion: SearchSuggestion) {
        _screenState.update { it.copy(query = suggestion.label, suggestions = emptyList()) }
    }

    fun updateCommentDraft(itemId: String, value: String) {
        _screenState.update {
            it.copy(commentDrafts = it.commentDrafts + (itemId to value))
        }
    }

    fun setReplyTarget(itemId: String, commentId: String?) {
        _screenState.update {
            it.copy(replyTargets = it.replyTargets + (itemId to commentId))
        }
    }

    fun toggleLike(itemId: String, user: SessionUser): Boolean = MaskenRepository.toggleLike(itemId, user)

    fun toggleCommentLike(itemId: String, commentId: String, user: SessionUser): Boolean {
        return MaskenRepository.toggleCommentLike(itemId, commentId, user)
    }

    fun submitComment(itemId: String, user: SessionUser): Boolean {
        val draft = _screenState.value.commentDrafts[itemId].orEmpty()
        val replyTarget = _screenState.value.replyTargets[itemId]
        val success = MaskenRepository.addComment(itemId, draft, user, replyTarget)
        if (success) {
            _screenState.update {
                it.copy(
                    commentDrafts = it.commentDrafts + (itemId to ""),
                    replyTargets = it.replyTargets + (itemId to null)
                )
            }
        }
        return success
    }

    fun voteMaskeRunter(itemId: String, user: SessionUser): Boolean {
        return MaskenRepository.voteMaskeRunter(itemId, user)
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FeedScreen(
    user: SessionUser,
    onLoginRequired: () -> Unit,
    viewModel: FeedViewModel = viewModel(),
    animationRegistryViewModel: AnimationRegistryViewModel = viewModel()
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val feedState by viewModel.feedState.collectAsStateWithLifecycle()
    val screenState by viewModel.screenState.collectAsStateWithLifecycle()
    val animationRegistryState by animationRegistryViewModel.state.collectAsStateWithLifecycle()
    val runtimeState by MaskenMLManager.runtimeState.collectAsStateWithLifecycle()
    var showLoginOverlay by remember { mutableStateOf(false) }
    var scoreMap by remember { mutableStateOf<Map<String, MlScoreBreakdown>>(emptyMap()) }
    var rankedItems by remember { mutableStateOf(emptyList<MockFeedItem>()) }

    val items = (feedState as? UiState.Success)?.data.orEmpty()
    val pagerState = rememberPagerState(initialPage = Int.MAX_VALUE / 2, pageCount = { Int.MAX_VALUE })

    LaunchedEffect(items, user.id, runtimeState.xlrDebugMode) {
        // 🖤 XLR-Kabel defense – LaunchedEffect crasht nie wieder, du Sau! 🖤
        runCatching {
            MaskenMLManager.initialize(context)
            val userEmbedding = MaskenMLManager.buildUserEmbedding(
                userId = user.id,
                likedTags = listOf("#maske", "#xlr", "#semis"),
                watchTimeSeconds = 1340,
                followsCount = 73
            )

            val localScores = items.associate { item ->
                val postEmbedding = MaskenMLManager.buildPostEmbedding(
                    postId = item.id,
                    caption = item.caption,
                    hashtags = item.hashtags,
                    videoSignals = floatArrayOf(
                        (item.likeCount / 100000f).coerceIn(0f, 1f),
                        (item.shareCount / 10000f).coerceIn(0f, 1f),
                        if (item.isVideo) 1f else 0.45f
                    )
                )
                item.id to MaskenMLManager.scoreForYouHybrid(
                    userEmbedding = userEmbedding,
                    postEmbedding = postEmbedding,
                    likes = item.likeCount,
                    widerspruchScore = item.widerspruchScore,
                    maskenCount = item.maskenCount
                )
            }

            scoreMap = localScores
            rankedItems = items.sortedByDescending { localScores[it.id]?.finalScore ?: 0f }
            MaskenMLManager.uploadAnonymousUserEmbedding(userEmbedding)
        }.onFailure { android.util.Log.w("FeedScreen", "ML-Init-Fehler abgefangen – App laeuft weiter", it) }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            SectionCard(title = "ML-Status") {
                Text("ML-Modell geladen - Maske wird entlarvt!", color = MaterialTheme.colorScheme.secondary)
                Text("Hybrid-Scoring: 70% ML + 30% Rule-Based", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    "Sticker-Cache: ${animationRegistryState.loadedCount}/${animationRegistryState.totalCount}",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            OutlinedTextField(
                value = screenState.query,
                onValueChange = viewModel::updateQuery,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Videos + Hashtags durchsuchen") },
                singleLine = true,
                leadingIcon = {
                    Icon(Icons.Default.Search, contentDescription = null)
                }
            )

            if (screenState.suggestions.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                        screenState.suggestions.forEach { suggestion ->
                            Text(
                                text = "${suggestion.type}: ${suggestion.label}",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp)
                                    .pointerInput(suggestion.id) {
                                        detectTapGestures(onTap = { viewModel.useSuggestion(suggestion) })
                                    },
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            if (rankedItems.isNotEmpty()) {
                VerticalPager(
                    state = pagerState,
                    beyondViewportPageCount = 1,
                    modifier = Modifier.fillMaxSize()
                ) { page ->
                    val item = rankedItems[page % rankedItems.size]
                    val score = scoreMap[item.id]
                    FeedPage(
                        item = item,
                        user = user,
                        score = score,
                        commentDraft = screenState.commentDrafts[item.id].orEmpty(),
                        activeReplyTarget = screenState.replyTargets[item.id],
                        onDraftChanged = { viewModel.updateCommentDraft(item.id, it) },
                        onReplyRequested = { viewModel.setReplyTarget(item.id, it) },
                        onSubmitComment = {
                            if (!viewModel.submitComment(item.id, user)) {
                                showLoginOverlay = true
                                false
                            } else {
                                true
                            }
                        },
                        onToggleLike = {
                            if (!viewModel.toggleLike(item.id, user)) {
                                showLoginOverlay = true
                            }
                        },
                        onMaskeRunter = {
                            if (!viewModel.voteMaskeRunter(item.id, user)) {
                                showLoginOverlay = true
                            }
                        },
                        onToggleCommentLike = { commentId ->
                            if (!viewModel.toggleCommentLike(item.id, commentId, user)) {
                                showLoginOverlay = true
                            }
                        }
                    )
                }
            }
        }

        LoginRequiredOverlay(
            visible = showLoginOverlay,
            message = "Double-Tap-Herzen, Kommentare und Antworten laufen nur mit Login. Guest-Modus bleibt zuschauen.",
            onLoginClick = {
                showLoginOverlay = false
                onLoginRequired()
            }
        )
    }
}

@Composable
private fun FeedPage(
    item: MockFeedItem,
    user: SessionUser,
    score: MlScoreBreakdown?,
    commentDraft: String,
    activeReplyTarget: String?,
    onDraftChanged: (String) -> Unit,
    onReplyRequested: (String?) -> Unit,
    onSubmitComment: () -> Boolean,
    onToggleLike: () -> Unit,
    onMaskeRunter: () -> Unit,
    onToggleCommentLike: (String) -> Unit
) {
    var showHeart by remember(item.id) { mutableStateOf(false) }
    var showReactionPicker by remember(item.id) { mutableStateOf(false) }
    var activeReaction by remember(item.id) { mutableStateOf<LottieReactionKey?>(null) }
    var commentFxTrigger by remember(item.id) { mutableStateOf(0) }

    LaunchedEffect(showHeart) {
        if (showHeart) {
            kotlinx.coroutines.delay(700)
            showHeart = false
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(28.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFF090909), Color(0xFF250015), Color(0xFF003320))
                )
            )
            .pointerInput(item.id) {
                detectTapGestures(
                    onDoubleTap = {
                        onToggleLike()
                        showHeart = true
                    },
                    onLongPress = {
                        onMaskeRunter()
                    }
                )
            }
            .padding(14.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(item.author.nickname, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onSurface)
                    ModHammerButton(
                        contentId = item.id,
                        contentType = "post",
                        currentUser = user,
                        reportedUserUid = item.author.id,
                        reportedUsername = item.author.username
                    )
                }
                if (score != null) {
                    MlBoostBadge(boostPercent = score.boostPercent, isActive = score.mlActive)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                XlrTag(label = item.maskName)
                XlrTag(label = item.location)
                XlrTag(label = "Maske runter: ${item.maskenCount}")
            }

            FeedMediaSurface(item = item, modifier = Modifier.weight(1f).fillMaxWidth())

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(item.caption, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                    Text(item.description, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(item.hashtags.joinToString(" "), color = MaterialTheme.colorScheme.secondary)
                }
                Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(onClick = onToggleLike) {
                        Icon(
                            imageVector = Icons.Default.Favorite,
                            contentDescription = null,
                            tint = if (item.likedByCurrentUser) Color.Red else MaterialTheme.colorScheme.onSurface
                        )
                    }
                    IconButton(onClick = { showReactionPicker = true }) {
                        Icon(
                            imageVector = Icons.Default.Face,
                            contentDescription = "Reaction Picker",
                            tint = MaterialTheme.colorScheme.secondary
                        )
                    }
                    Text(item.likeCount.toString(), color = MaterialTheme.colorScheme.onSurface)
                    Text(item.shareCount.toString(), color = MaterialTheme.colorScheme.secondary)
                }
            }

            SectionCard(title = "Kommentare + Antworten") {
                LazyColumn(modifier = Modifier.height(180.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(item.comments, key = { it.id }) { comment ->
                        CommentItem(
                            comment = comment,
                            user = user,
                            parentContentId = item.id,
                            activeReplyTarget = activeReplyTarget,
                            onReplyRequested = onReplyRequested,
                            onToggleLike = onToggleCommentLike,
                            level = 0
                        )
                    }
                }
                OutlinedTextField(
                    value = commentDraft,
                    onValueChange = onDraftChanged,
                    modifier = Modifier.fillMaxWidth(),
                    label = {
                        Text(if (activeReplyTarget != null) "Antwort schreiben" else "Kommentar schreiben")
                    },
                    singleLine = false,
                    maxLines = 3
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    androidx.compose.material3.Button(onClick = {
                        if (onSubmitComment()) {
                            commentFxTrigger += 1
                        }
                    }) {
                        Text("Abschicken")
                    }
                    androidx.compose.material3.TextButton(onClick = { showReactionPicker = true }) {
                        Text("Sticker feuern")
                    }
                    if (activeReplyTarget != null) {
                        androidx.compose.material3.TextButton(onClick = { onReplyRequested(null) }) {
                            Text("Antwort abbrechen")
                        }
                    }
                }
            }
        }

        CommentDmFxOverlay(
            newEventTrigger = commentFxTrigger,
            modifier = Modifier.fillMaxSize()
        )

        ActiveReactionOverlay(
            reactionKey = activeReaction,
            modifier = Modifier.fillMaxSize(),
            onFinished = { activeReaction = null }
        )

        ReactionPickerSheet(
            visible = showReactionPicker,
            onDismiss = { showReactionPicker = false },
            onReactionSelected = { key ->
                activeReaction = key
                commentFxTrigger += 1
            }
        )

        AnimatedVisibility(
            visible = showHeart,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.Center)
        ) {
            Icon(
                Icons.Default.Favorite,
                contentDescription = null,
                tint = Color.Red,
                modifier = Modifier.size(110.dp)
            )
        }
    }
}

@Composable
private fun FeedMediaSurface(item: MockFeedItem, modifier: Modifier = Modifier) {
    val context = androidx.compose.ui.platform.LocalContext.current

    if (item.mediaUrl.isNotBlank()) {
        val player = remember(item.id) {
            ExoPlayer.Builder(context).build().apply {
                setMediaItem(MediaItem.fromUri(item.mediaUrl))
                prepare()
                playWhenReady = false
                volume = 0f
            }
        }
        androidx.compose.runtime.DisposableEffect(player) {
            onDispose { player.release() }
        }

        AndroidView(
            modifier = modifier.clip(RoundedCornerShape(24.dp)),
            factory = { viewContext ->
                PlayerView(viewContext).apply {
                    useController = false
                    this.player = player
                }
            }
        )
    } else {
        Box(
            modifier = modifier
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(Color(0xFF171717), Color(0xFFFF00AA).copy(alpha = 0.24f), Color(0xFF00FF9F).copy(alpha = 0.24f))
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("KABEL-MASKE PREVIEW", style = MaterialTheme.typography.headlineMedium)
                Text(item.soundTitle, color = MaterialTheme.colorScheme.secondary)
            }
        }
    }
}

@Composable
private fun CommentItem(
    comment: MockComment,
    user: SessionUser,
    parentContentId: String,
    activeReplyTarget: String?,
    onReplyRequested: (String?) -> Unit,
    onToggleLike: (String) -> Unit,
    level: Int
) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(start = (level * 14).dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text("@${comment.author}", color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
        Text(comment.message, color = MaterialTheme.colorScheme.onSurface)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            androidx.compose.material3.TextButton(onClick = { onToggleLike(comment.id) }) {
                Text(if (comment.likedByCurrentUser) "Unlike ${comment.likes}" else "Like ${comment.likes}")
            }
            androidx.compose.material3.TextButton(onClick = { onReplyRequested(comment.id) }) {
                Icon(Icons.AutoMirrored.Filled.Reply, contentDescription = null)
                Text(if (activeReplyTarget == comment.id) "Antwort aktiv" else "Antworten")
            }
            ModHammerButton(
                contentId = "$parentContentId:${comment.id}",
                contentType = "comment",
                currentUser = user,
                reportedUsername = comment.author
            )
        }

        comment.replies.forEach { reply ->
            CommentItem(
                comment = reply,
                user = user,
                parentContentId = parentContentId,
                activeReplyTarget = activeReplyTarget,
                onReplyRequested = onReplyRequested,
                onToggleLike = onToggleLike,
                level = level + 1
            )
        }
    }
}