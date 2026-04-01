package com.maskenapp2.data.model

import androidx.compose.runtime.Immutable
import kotlinx.serialization.Serializable

@Immutable
@Serializable
data class UserProfile(
    val id: String,
    val username: String,
    val nickname: String,
    val bio: String,
    val profileImageUrl: String = "",
    val location: String,
    val isVerified: Boolean,
    val verificationRequested: Boolean = false,
    val verificationNote: String = "",
    val isAdmin: Boolean = false,
    val adminBadgeLabel: String? = null,
    val isLive: Boolean,
    val coinBalance: Int,
    val followers: Int,
    val following: Int,
    val ageBracket: String,
    val birthDate: String = "",
    val nationality: String = "",
    val gender: String = "",
    val instagramUrl: String = "",
    val facebookUrl: String = "",
    val tiktokUrl: String = "",
    val snapchatUrl: String = "",
    val activeHours: String = ""
)

@Immutable
@Serializable
data class MockComment(
    val id: String,
    val author: String,
    val message: String,
    val likes: Int,
    val likedByCurrentUser: Boolean = false,
    val replies: List<MockComment> = emptyList()
)

@Immutable
@Serializable
data class MockFeedItem(
    val id: String,
    val author: UserProfile,
    val caption: String,
    val description: String,
    val hashtags: List<String>,
    val videoUrl: String = "",
    val mediaUrl: String,
    val thumbnailUrl: String = "",
    val isVideo: Boolean,
    val maskName: String,
    val maskenCount: Int = 0,
    val widerspruchScore: Float = 0f,
    val fakeProbability: Float = 0f,
    val kabelDurchgeschnittenScore: Float = 0f,
    val predictedMaskenScore: Float = 0f,
    val mlRankingScore: Float = 0f,
    val ruleBasedScore: Float = 0f,
    val watchTimeSeconds: Int = 0,
    val roastVelocity: Float = 0f,
    val location: String,
    val soundTitle: String,
    val likeCount: Int,
    val shareCount: Int,
    val likedByCurrentUser: Boolean = false,
    val comments: List<MockComment> = emptyList(),
    val maskenScore: Int = 0,
    val isWiderspruchVideo: Boolean = false,
    val isVerhoerClip: Boolean = false,
    val isPrivate: Boolean = false,
    val isDeletedFromPublic: Boolean = false,
    val isLive: Boolean = false,
    val liveCategory: String = "standard",
    val roastCategory: String = "Heute gerissen",
    val selfExposeMarked: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Immutable
@Serializable
data class MaskenChallenge(
    val id: String,
    val title: String,
    val description: String,
    val target: Int,
    val progress: Int,
    val rewardPoints: Int,
    val rewardCoins: Int,
    val actionKey: String,
    val isCompleted: Boolean = false
)

@Immutable
@Serializable
data class LeaderboardEntry(
    val username: String,
    val score: Int,
    val rank: Int
)

@Immutable
@Serializable
data class MaskenScoreEvent(
    val id: String,
    val username: String,
    val reason: String,
    val points: Int,
    val totalScore: Int
)

@Immutable
@Serializable
data class SearchSuggestion(
    val id: String,
    val label: String,
    val type: String
)

@Immutable
@Serializable
data class DirectMessage(
    val id: String,
    val senderName: String,
    val body: String,
    val timestampLabel: String,
    val isMine: Boolean,
    val isRead: Boolean,
    val cipherTextB64: String? = null,
    val ivB64: String? = null,
    val aadB64: String? = null,
    val algorithm: String? = null
)

@Immutable
@Serializable
data class DirectMessageThread(
    val id: String,
    val title: String,
    val participants: List<String>,
    val unreadCount: Int,
    val archived: Boolean,
    val hashtagSuggestions: List<String>,
    val messages: List<DirectMessage>
)

@Immutable
@Serializable
data class LiveGift(
    val id: String,
    val name: String,
    val coinCost: Int,
    val effectLabel: String,
    val durationSeconds: Float = 2.5f,
    val animationKey: String = id,
    val soundTrigger: String = "sfx_gift_generic"
)

@Immutable
@Serializable
data class ViewerStat(
    val id: String,
    val viewerName: String,
    val watchMinutes: Int,
    val city: String,
    val ageBracket: String,
    val forYouBoost: Int,
    val friendViews: Int
)

@Immutable
@Serializable
data class UploadDraft(
    val title: String = "",
    val description: String = "",
    val location: String = "",
    val hashtags: List<String> = emptyList(),
    val taggedUsers: List<String> = emptyList(),
    val musicTitle: String = "XLR Overload",
    val musicVolume: Float = 0.75f,
    val mediaUri: String = "",
    val maskIntensityA: Float = 0.55f,
    val maskIntensityB: Float = 0.45f
)

@Immutable
@Serializable
data class StatsSnapshot(
    val totalViews: Int,
    val forYouReach: Int,
    val friendViews: Int,
    val cityFocus: String,
    val ageFocus: String,
    val whoWatched: List<ViewerStat>
)