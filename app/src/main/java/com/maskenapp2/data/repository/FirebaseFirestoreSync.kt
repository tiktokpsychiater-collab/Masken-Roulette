package com.maskenapp2.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.maskenapp2.data.model.DirectMessageThread
import com.maskenapp2.data.model.LiveGift
import com.maskenapp2.data.model.MockComment
import com.maskenapp2.data.model.MockFeedItem
import com.maskenapp2.data.model.StatsSnapshot
import com.maskenapp2.data.model.UserProfile

object FirebaseFirestoreSync {
    fun isReady(): Boolean {
        return runCatching {
            FirebaseAuth.getInstance()
            FirebaseFirestore.getInstance()
            true
        }.getOrDefault(false)
    }

    fun currentUid(): String? {
        return runCatching { FirebaseAuth.getInstance().currentUser?.uid }.getOrNull()
    }

    fun upsertProfile(profile: UserProfile) {
        val uid = currentUid() ?: return
        val firestore = firestoreOrNull() ?: return
        firestore.collection("profiles").document(uid)
            .set(
                mapOf(
                    "id" to profile.id,
                    "username" to profile.username,
                    "nickname" to profile.nickname,
                    "bio" to profile.bio,
                    "profileImageUrl" to profile.profileImageUrl,
                    "location" to profile.location,
                    "isVerified" to profile.isVerified,
                    "verificationRequested" to profile.verificationRequested,
                    "verificationNote" to profile.verificationNote,
                    "isAdmin" to profile.isAdmin,
                    "adminBadgeLabel" to (profile.adminBadgeLabel ?: ""),
                    "isLive" to profile.isLive,
                    "coinBalance" to profile.coinBalance,
                    "followers" to profile.followers,
                    "following" to profile.following,
                    "ageBracket" to profile.ageBracket,
                    "birthDate" to profile.birthDate,
                    "nationality" to profile.nationality,
                    "gender" to profile.gender,
                    "instagramUrl" to profile.instagramUrl,
                    "facebookUrl" to profile.facebookUrl,
                    "tiktokUrl" to profile.tiktokUrl,
                    "snapchatUrl" to profile.snapchatUrl,
                    "activeHours" to profile.activeHours,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
    }

    fun upsertFeedItem(item: MockFeedItem) {
        val firestore = firestoreOrNull() ?: return
        firestore.collection("feed").document(item.id)
            .set(
                mapOf(
                    "id" to item.id,
                    "authorId" to item.author.id,
                    "authorUsername" to item.author.username,
                    "authorNickname" to item.author.nickname,
                    "caption" to item.caption,
                    "description" to item.description,
                    "hashtags" to item.hashtags,
                    "mediaUrl" to item.mediaUrl,
                    "thumbnailUrl" to item.thumbnailUrl,
                    "isVideo" to item.isVideo,
                    "maskName" to item.maskName,
                    "location" to item.location,
                    "soundTitle" to item.soundTitle,
                    "likeCount" to item.likeCount,
                    "shareCount" to item.shareCount,
                    "likedByCurrentUser" to item.likedByCurrentUser,
                    "comments" to item.comments.map { it.toMap() },
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
    }

    fun upsertThread(thread: DirectMessageThread) {
        val uid = currentUid() ?: return
        val firestore = firestoreOrNull() ?: return
        firestore.collection("users").document(uid)
            .collection("dmThreads")
            .document(thread.id)
            .set(
                mapOf(
                    "id" to thread.id,
                    "title" to thread.title,
                    "participants" to thread.participants,
                    "unreadCount" to thread.unreadCount,
                    "archived" to thread.archived,
                    "hashtagSuggestions" to thread.hashtagSuggestions,
                    "messages" to thread.messages.map {
                        mapOf(
                            "id" to it.id,
                            "senderName" to it.senderName,
                            "body" to it.body,
                            "timestampLabel" to it.timestampLabel,
                            "isMine" to it.isMine,
                            "isRead" to it.isRead,
                            "cipherTextB64" to (it.cipherTextB64 ?: ""),
                            "ivB64" to (it.ivB64 ?: ""),
                            "aadB64" to (it.aadB64 ?: ""),
                            "algorithm" to (it.algorithm ?: "")
                        )
                    },
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
    }

    fun upsertStats(stats: StatsSnapshot) {
        val uid = currentUid() ?: return
        val firestore = firestoreOrNull() ?: return
        firestore.collection("users").document(uid)
            .collection("stats").document("latest")
            .set(
                mapOf(
                    "totalViews" to stats.totalViews,
                    "forYouReach" to stats.forYouReach,
                    "friendViews" to stats.friendViews,
                    "cityFocus" to stats.cityFocus,
                    "ageFocus" to stats.ageFocus,
                    "whoWatched" to stats.whoWatched.map {
                        mapOf(
                            "id" to it.id,
                            "viewerName" to it.viewerName,
                            "watchMinutes" to it.watchMinutes,
                            "city" to it.city,
                            "ageBracket" to it.ageBracket,
                            "forYouBoost" to it.forYouBoost,
                            "friendViews" to it.friendViews
                        )
                    },
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
    }

    fun recordGift(gift: LiveGift) {
        val uid = currentUid() ?: return
        val firestore = firestoreOrNull() ?: return
        firestore.collection("users").document(uid)
            .collection("giftLedger")
            .add(
                mapOf(
                    "giftId" to gift.id,
                    "giftName" to gift.name,
                    "coinCost" to gift.coinCost,
                    "effectLabel" to gift.effectLabel,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
    }

    private fun firestoreOrNull(): FirebaseFirestore? {
        return runCatching { FirebaseFirestore.getInstance() }.getOrNull()
    }
}

private fun MockComment.toMap(): Map<String, Any> {
    return mapOf(
        "id" to id,
        "author" to author,
        "message" to message,
        "likes" to likes,
        "likedByCurrentUser" to likedByCurrentUser,
        "replies" to replies.map { it.toMap() }
    )
}