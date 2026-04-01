package com.maskenapp2.data.repository

import com.maskenapp2.auth.SessionUser
import com.maskenapp2.data.model.DirectMessage
import com.maskenapp2.data.model.DirectMessageThread
import com.maskenapp2.data.model.LiveGift
import com.maskenapp2.data.model.LiveGiftCatalog
import com.maskenapp2.data.model.LeaderboardEntry
import com.maskenapp2.data.model.MockComment
import com.maskenapp2.data.model.MockFeedItem
import com.maskenapp2.data.model.MaskenChallenge
import com.maskenapp2.data.model.MaskenScoreEvent
import com.maskenapp2.data.model.SearchSuggestion
import com.maskenapp2.data.model.StatsSnapshot
import com.maskenapp2.data.model.UploadDraft
import com.maskenapp2.data.model.UserProfile
import com.maskenapp2.data.model.ViewerStat
import com.maskenapp2.security.crypto.EncryptedPayload
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID
import kotlin.math.max

object MaskenRepository {
    private val adminProfile = UserProfile(
        id = "admin-semis-xlr",
        username = "admin",
        nickname = "Admin",
        bio = "Ich bin SEMIS-XLR-KABEL und der Entwickler dieser App.",
        profileImageUrl = "admin_mask_commander",
        location = "Essen HQ",
        isVerified = true,
        verificationRequested = false,
        verificationNote = "Admin verifiziert und global sichtbar.",
        isAdmin = true,
        adminBadgeLabel = "ADMIN",
        isLive = false,
        coinBalance = 999_999,
        followers = 250_000,
        following = 12,
        ageBracket = "28-34",
        birthDate = "1996-10-13",
        nationality = "Deutsch",
        gender = "Divers",
        instagramUrl = "https://instagram.com/semis_xlr_kabel",
        facebookUrl = "https://facebook.com/semis.xlr.kabel",
        tiktokUrl = "https://tiktok.com/@admin",
        snapchatUrl = "https://snapchat.com/add/semis_xlr_kabel",
        activeHours = "Mo-So 18:00-02:00"
    )

    private val semisProfile = UserProfile(
        id = "user-semis",
        username = "semis_xlr_kabel",
        nickname = "Semis XLR-Kabel",
        bio = "Kabel-Masken, XLR-Overlay und maximal trollige Community-Energie.",
        profileImageUrl = "semis_mask_rogue",
        location = "Essen Nord",
        isVerified = true,
        verificationRequested = true,
        verificationNote = "Echtheit pruefen fuer Creator-Badge",
        isAdmin = false,
        adminBadgeLabel = null,
        isLive = true,
        coinBalance = 1280,
        followers = 182_400,
        following = 73,
        ageBracket = "21-27",
        birthDate = "2000-04-20",
        nationality = "Deutsch",
        gender = "Maennlich",
        instagramUrl = "https://instagram.com/semis_xlr_kabel",
        facebookUrl = "https://facebook.com/semis.xlr",
        tiktokUrl = "https://tiktok.com/@semis_xlr_kabel",
        snapchatUrl = "https://snapchat.com/add/semis_xlr_kabel",
        activeHours = "Mo-So 20:00-01:00"
    )

    private val sampleProfiles = listOf(
        adminProfile,
        semisProfile,
        UserProfile(
            id = "user-mafia",
            username = "mafia_maskenboss",
            nickname = "Mafia-Fuck-Admin",
            bio = "Live-Raids, Kabel-Masken und zu wenig Schlaf.",
            profileImageUrl = "mafia_prism_ops",
            location = "Dortmund Hafen",
            isVerified = false,
            verificationRequested = true,
            verificationNote = "Echtheit unklar - manueller Check offen.",
            isAdmin = false,
            adminBadgeLabel = null,
            isLive = false,
            coinBalance = 450,
            followers = 54_200,
            following = 241,
            ageBracket = "28-34",
            birthDate = "1993-06-02",
            nationality = "Deutsch",
            gender = "Weiblich",
            instagramUrl = "https://instagram.com/mafia_maskenboss",
            facebookUrl = "https://facebook.com/mafia.maskenboss",
            tiktokUrl = "https://tiktok.com/@mafia_maskenboss",
            snapchatUrl = "https://snapchat.com/add/mafia_maskenboss",
            activeHours = "Di-So 19:00-00:00"
        ),
        UserProfile(
            id = "user-neon",
            username = "neon_cutter",
            nickname = "Neon Cutter",
            bio = "Schneidet Memes wie XLR-Kabel auf Tour.",
            profileImageUrl = "neon_cable_phantom",
            location = "Berlin Ost",
            isVerified = true,
            verificationRequested = false,
            verificationNote = "Verifiziert via Video- und Ausweisabgleich.",
            isAdmin = false,
            adminBadgeLabel = null,
            isLive = false,
            coinBalance = 860,
            followers = 89_100,
            following = 110,
            ageBracket = "18-24",
            birthDate = "2002-01-09",
            nationality = "Deutsch",
            gender = "Nicht-binaer",
            instagramUrl = "https://instagram.com/neon_cutter",
            facebookUrl = "https://facebook.com/neon.cutter",
            tiktokUrl = "https://tiktok.com/@neon_cutter",
            snapchatUrl = "https://snapchat.com/add/neon_cutter",
            activeHours = "Mo-Sa 16:00-23:00"
        )
    )

    private val _feed = MutableStateFlow(
        listOf(
            MockFeedItem(
                id = "feed-1",
                author = semisProfile,
                caption = "Doppel-Maske an, XLR-Kabel stramm, Feed auf Angriff.",
                description = "Semis XLR-Kabel mixt zwei Kabel-Masken mit vollem Neon-Biss.",
                hashtags = listOf("#maskenshow", "#xlrkabel", "#mafiaspirit"),
                videoUrl = "https://storage.googleapis.com/exoplayer-test-media-0/play.mp3",
                mediaUrl = "https://storage.googleapis.com/exoplayer-test-media-0/play.mp3",
                isVideo = true,
                maskName = "XLR Hydra",
                maskenCount = 184,
                widerspruchScore = 0.42f,
                fakeProbability = 0.77f,
                kabelDurchgeschnittenScore = 0.68f,
                predictedMaskenScore = 0.74f,
                location = "Bochum Underground",
                soundTitle = "Bass im Bunker",
                likeCount = 88_400,
                shareCount = 3_200,
                likedByCurrentUser = false,
                maskenScore = 247,
                isWiderspruchVideo = true,
                isVerhoerClip = true,
                roastCategory = "Widerspruchs-Videos",
                comments = listOf(
                    MockComment(
                        id = "comment-1",
                        author = "toxische_zange",
                        message = "Diese Kabel-Maske ist komplett geisteskrank.",
                        likes = 920,
                        replies = listOf(
                            MockComment(
                                id = "comment-1-1",
                                author = "semis_xlr_kabel",
                                message = "Warte bis die zweite Leitung glueht.",
                                likes = 140
                            )
                        )
                    ),
                    MockComment(
                        id = "comment-2",
                        author = "mafia_maskenboss",
                        message = "Mafia-Fuck-Approved.",
                        likes = 666
                    )
                )
            ),
            MockFeedItem(
                id = "feed-2",
                author = sampleProfiles[2],
                caption = "Neon-Gruen trifft Asphalt. Heute wird live gehostet.",
                description = "Co-Host-Slot offen, Coins bereit, Overlay maximal uebertrieben.",
                hashtags = listOf("#livekrieg", "#coins", "#kabelfresse"),
                videoUrl = "",
                mediaUrl = "",
                isVideo = false,
                maskName = "Mafia Prism",
                maskenCount = 97,
                widerspruchScore = 0.63f,
                fakeProbability = 0.69f,
                kabelDurchgeschnittenScore = 0.58f,
                predictedMaskenScore = 0.62f,
                location = "Koeln Ehrenfeld",
                soundTitle = "Static Rage",
                likeCount = 41_200,
                shareCount = 1_180,
                likedByCurrentUser = true,
                maskenScore = 121,
                isVerhoerClip = true,
                roastCategory = "Lebens-Breitschlaeger",
                comments = listOf(
                    MockComment(
                        id = "comment-3",
                        author = "neon_cutter",
                        message = "Das Thumbnail schreit nach Double-Tap.",
                        likes = 203
                    )
                )
            ),
            MockFeedItem(
                id = "feed-3",
                author = sampleProfiles[3],
                caption = "Wer hat den Semis XLR-Kabel Overlay schon nachgebaut?",
                description = "Upload-Drop mit giftgruenem Face-Mesh und blacklight glow.",
                hashtags = listOf("#forYou", "#semisxlrkabel", "#memeattacke"),
                videoUrl = "",
                mediaUrl = "",
                isVideo = false,
                maskName = "Cable Venom",
                maskenCount = 45,
                widerspruchScore = 0.24f,
                fakeProbability = 0.37f,
                kabelDurchgeschnittenScore = 0.28f,
                predictedMaskenScore = 0.41f,
                location = "Hamburg Speicherstadt",
                soundTitle = "Kabelpeitsche",
                likeCount = 19_850,
                shareCount = 700,
                maskenScore = 77,
                isVerhoerClip = false,
                roastCategory = "Heute gerissen",
                comments = emptyList()
            ),
            MockFeedItem(
                id = "admin-feed-1",
                author = adminProfile,
                caption = "Admin-Ansage: Masken-Roulette startet mit XLR-Randomizer.",
                description = "Offizieller Admin-Clip mit Moderations-Overlay und Verifizierungsstatus im HUD.",
                hashtags = listOf("#admin", "#maskenroulette", "#semisxlrkabel", "#entwickler"),
                videoUrl = "https://storage.googleapis.com/exoplayer-test-media-0/play.mp3",
                mediaUrl = "https://storage.googleapis.com/exoplayer-test-media-0/play.mp3",
                isVideo = true,
                maskName = "Admin Hydra",
                maskenCount = 321,
                widerspruchScore = 0.81f,
                fakeProbability = 0.18f,
                kabelDurchgeschnittenScore = 0.88f,
                predictedMaskenScore = 0.93f,
                location = "Essen Admin-HQ",
                soundTitle = "Moderation Alarm",
                likeCount = 120_000,
                shareCount = 7_400,
                maskenScore = 420,
                roastCategory = "Widerspruchs-Videos"
            ),
            MockFeedItem(
                id = "admin-feed-2",
                author = adminProfile,
                caption = "Foto-Drop: Admin-Maske mit blauem Haken.",
                description = "Beispielbild fuer Profil-Galerie inkl. Admin-Symbolik.",
                hashtags = listOf("#adminfoto", "#blauerhaken", "#xlr"),
                mediaUrl = "https://images.unsplash.com/photo-1550745165-9bc0b252726f?auto=format&fit=crop&w=1200&q=60",
                isVideo = false,
                maskName = "Badge Commander",
                maskenCount = 145,
                widerspruchScore = 0.39f,
                fakeProbability = 0.22f,
                kabelDurchgeschnittenScore = 0.51f,
                predictedMaskenScore = 0.62f,
                location = "Admin Studio",
                soundTitle = "Photo Grid",
                likeCount = 77_500,
                shareCount = 2_040,
                maskenScore = 242,
                roastCategory = "Heute gerissen"
            ),
            MockFeedItem(
                id = "admin-feed-3",
                author = adminProfile,
                caption = "Verifizierungs-Check live: Echtheit in 30 Sekunden.",
                description = "Admin zeigt den Auto-Flow fuer Creator-Pruefungen.",
                hashtags = listOf("#verification", "#admincontrol", "#maskenshow"),
                videoUrl = "https://storage.googleapis.com/exoplayer-test-media-0/play.mp3",
                mediaUrl = "https://storage.googleapis.com/exoplayer-test-media-0/play.mp3",
                isVideo = true,
                maskName = "Trust Scanner",
                maskenCount = 95,
                widerspruchScore = 0.19f,
                fakeProbability = 0.12f,
                kabelDurchgeschnittenScore = 0.37f,
                predictedMaskenScore = 0.79f,
                location = "Trust Room",
                soundTitle = "Audit Pulse",
                likeCount = 63_300,
                shareCount = 1_530,
                maskenScore = 211,
                roastCategory = "Lebens-Breitschlaeger"
            ),
            MockFeedItem(
                id = "admin-feed-4",
                author = adminProfile,
                caption = "Foto-Board: Ban/Unban Kontrollzentrum.",
                description = "Screenshot-artiger Demo-Post fuer Moderation im Profil.",
                hashtags = listOf("#banhammer", "#adminpanel", "#communitysafety"),
                mediaUrl = "https://images.unsplash.com/photo-1518773553398-650c184e0bb3?auto=format&fit=crop&w=1200&q=60",
                isVideo = false,
                maskName = "Control Deck",
                maskenCount = 112,
                widerspruchScore = 0.48f,
                fakeProbability = 0.16f,
                kabelDurchgeschnittenScore = 0.56f,
                predictedMaskenScore = 0.68f,
                location = "Moderation Bay",
                soundTitle = "Control Snapshot",
                likeCount = 48_900,
                shareCount = 980,
                maskenScore = 176,
                roastCategory = "Heute gerissen"
            ),
            MockFeedItem(
                id = "user-feed-1",
                author = semisProfile,
                caption = "Foto: XLR-Kabel-Maske im Neonregen.",
                description = "User-Profil Beispielbild mit Hashtags und Beschreibung.",
                hashtags = listOf("#userfoto", "#xlrstyle", "#maskenapp"),
                mediaUrl = "https://images.unsplash.com/photo-1515879218367-8466d910aaa4?auto=format&fit=crop&w=1200&q=60",
                isVideo = false,
                maskName = "Rain Wire",
                location = "Essen City",
                soundTitle = "City Hiss",
                likeCount = 12_100,
                shareCount = 260,
                maskenScore = 88,
                roastCategory = "Heute gerissen"
            ),
            MockFeedItem(
                id = "user-feed-2",
                author = sampleProfiles[3],
                caption = "Creator Clip: Zwei Masken, ein Slider, kompletter Ausraster.",
                description = "Normales User-Profil mit vollwertigem Beispielvideo.",
                hashtags = listOf("#creator", "#dualmask", "#forYou"),
                videoUrl = "https://storage.googleapis.com/exoplayer-test-media-0/play.mp3",
                mediaUrl = "https://storage.googleapis.com/exoplayer-test-media-0/play.mp3",
                isVideo = true,
                maskName = "Dual Riot",
                location = "Berlin Ost",
                soundTitle = "Riot Static",
                likeCount = 25_900,
                shareCount = 610,
                maskenScore = 109,
                roastCategory = "Widerspruchs-Videos"
            )
        )
    )
    val feed: StateFlow<List<MockFeedItem>> = _feed.asStateFlow()

    private val _threads = MutableStateFlow(
        listOf(
            DirectMessageThread(
                id = "dm-1",
                title = "Semis XLR-Kabel",
                participants = listOf("semis_xlr_kabel", "guest_masken"),
                unreadCount = 3,
                archived = false,
                hashtagSuggestions = listOf("#maskenraid", "#xlrduett", "#kabellive"),
                messages = listOf(
                    DirectMessage("msg-1", "Semis XLR-Kabel", "Schick den Kabel-Clip rein.", "11:41", false, false),
                    DirectMessage("msg-2", "Du", "Maske ist fast fertig.", "11:42", true, true)
                )
            ),
            DirectMessageThread(
                id = "dm-2",
                title = "Mafia-Fuck-Admin",
                participants = listOf("mafia_maskenboss", "guest_masken"),
                unreadCount = 0,
                archived = false,
                hashtagSuggestions = listOf("#coinstorm", "#livegift"),
                messages = listOf(
                    DirectMessage("msg-3", "Mafia-Fuck-Admin", "Heute 23 Uhr Co-Host.", "Gestern", false, true)
                )
            )
        )
    )
    val threads: StateFlow<List<DirectMessageThread>> = _threads.asStateFlow()

    private val _gifts = MutableStateFlow(LiveGiftCatalog.gifts)
    val gifts: StateFlow<List<LiveGift>> = _gifts.asStateFlow()

    private val _stats = MutableStateFlow(
        StatsSnapshot(
            totalViews = 402_500,
            forYouReach = 266_200,
            friendViews = 54_900,
            cityFocus = "Ruhrpott",
            ageFocus = "21-27",
            whoWatched = listOf(
                ViewerStat("viewer-1", "toxische_zange", 87, "Essen", "21-27", 96, 14),
                ViewerStat("viewer-2", "masken_ratte", 54, "Bochum", "18-24", 83, 9),
                ViewerStat("viewer-3", "cable_havoc", 38, "Duisburg", "28-34", 74, 7)
            )
        )
    )
    val stats: StateFlow<StatsSnapshot> = _stats.asStateFlow()

    private val _scoreBoard = MutableStateFlow(
        mapOf(
            "admin" to 2_500,
            "semis_xlr_kabel" to 1247,
            "mafia_maskenboss" to 985,
            "neon_cutter" to 612,
            "guest_masken" to 0
        )
    )
    val scoreBoard: StateFlow<Map<String, Int>> = _scoreBoard.asStateFlow()

    private val _dailyChallenges = MutableStateFlow(
        listOf(
            MaskenChallenge(
                id = "challenge-masken-5",
                title = "Reiss 5 Masken runter",
                description = "Fuehre 5 Entlarvungs-Aktionen aus.",
                target = 5,
                progress = 0,
                rewardPoints = 200,
                rewardCoins = 75,
                actionKey = "vote"
            ),
            MaskenChallenge(
                id = "challenge-verhoer-win",
                title = "Gewinne ein Verhoer",
                description = "Raeume einen Live-Verhoer-Raum ab.",
                target = 1,
                progress = 0,
                rewardPoints = 500,
                rewardCoins = 200,
                actionKey = "verhoer"
            ),
            MaskenChallenge(
                id = "challenge-like-10",
                title = "Lass 10 Herzen knallen",
                description = "Setze 10 Likes im Feed.",
                target = 10,
                progress = 0,
                rewardPoints = 150,
                rewardCoins = 50,
                actionKey = "like"
            )
        )
    )
    val dailyChallenges: StateFlow<List<MaskenChallenge>> = _dailyChallenges.asStateFlow()

    private val _weeklyLeaderboard = MutableStateFlow(emptyList<LeaderboardEntry>())
    val weeklyLeaderboard: StateFlow<List<LeaderboardEntry>> = _weeklyLeaderboard.asStateFlow()

    private val _scoreEvents = MutableStateFlow<MaskenScoreEvent?>(null)
    val scoreEvents: StateFlow<MaskenScoreEvent?> = _scoreEvents.asStateFlow()

    private val _verhoerInviteMessage = MutableStateFlow<String?>(null)
    val verhoerInviteMessage: StateFlow<String?> = _verhoerInviteMessage.asStateFlow()

    init {
        refreshLeaderboard()
        if (FirebaseFirestoreSync.isReady()) {
            _feed.value.forEach { FirebaseFirestoreSync.upsertFeedItem(it) }
            _stats.value.let { FirebaseFirestoreSync.upsertStats(it) }
            _threads.value.forEach { FirebaseFirestoreSync.upsertThread(it) }
        }
    }

    fun searchSuggestions(query: String): List<SearchSuggestion> {
        if (query.isBlank()) return emptyList()
        val normalized = query.trim().lowercase()
        val hashtagMatches = _feed.value.flatMap { it.hashtags }
            .distinct()
            .filter { it.lowercase().contains(normalized) }
            .map { SearchSuggestion(id = it, label = it, type = "Hashtag") }
        val userMatches = sampleProfiles
            .filter {
                it.username.lowercase().contains(normalized) ||
                    it.nickname.lowercase().contains(normalized)
            }
            .map { SearchSuggestion(id = it.id, label = "@${it.username}", type = "User") }
        return (hashtagMatches + userMatches).take(6)
    }

    fun searchProfiles(query: String): List<UserProfile> {
        if (query.isBlank()) return sampleProfiles
        val normalized = query.lowercase()
        return sampleProfiles.filter {
            it.username.lowercase().contains(normalized) ||
                it.nickname.lowercase().contains(normalized) ||
                it.bio.lowercase().contains(normalized)
        }
    }

    fun profileForUser(user: SessionUser): UserProfile {
        if (user.isAdmin || user.username == "admin") return adminProfile
        return sampleProfiles.firstOrNull { it.username == user.username } ?: semisProfile.copy(
            id = user.id,
            username = user.username,
            nickname = user.nickname,
            isVerified = user.verified,
            profileImageUrl = user.profileImageUrl
        )
    }

    fun banUser(admin: SessionUser?, username: String): Boolean {
        if (admin == null || admin.isGuest || !admin.isAdmin) return false
        _feed.update { items ->
            items.map { item ->
                if (item.author.username == username) {
                    item.copy(
                        isDeletedFromPublic = true,
                        caption = "[Gesperrt] ${item.caption}",
                        description = "Dieser Beitrag wurde durch die Admin-Moderation temporär deaktiviert."
                    )
                } else {
                    item
                }
            }
        }
        return true
    }

    fun unbanUser(admin: SessionUser?, username: String): Boolean {
        if (admin == null || admin.isGuest || !admin.isAdmin) return false
        _feed.update { items ->
            items.map { item ->
                if (item.author.username == username) {
                    item.copy(isDeletedFromPublic = false)
                } else {
                    item
                }
            }
        }
        return true
    }

    fun approveVerification(admin: SessionUser?, username: String): Boolean {
        if (admin == null || admin.isGuest || !admin.isAdmin) return false
        _feed.update { items ->
            items.map { item ->
                if (item.author.username == username) {
                    item.copy(author = item.author.copy(isVerified = true, verificationRequested = false))
                } else {
                    item
                }
            }
        }
        return true
    }

    fun runAutomatedVerificationSweep(admin: SessionUser?): Int {
        if (admin == null || admin.isGuest || !admin.isAdmin) return 0
        var updatedCount = 0
        _feed.update { items ->
            items.map { item ->
                val shouldVerify = item.author.verificationRequested && item.likeCount >= 20_000
                if (shouldVerify) {
                    updatedCount += 1
                    item.copy(author = item.author.copy(isVerified = true, verificationRequested = false))
                } else {
                    item
                }
            }
        }
        return updatedCount
    }

    fun toggleLike(itemId: String, user: SessionUser?): Boolean {
        if (user == null || user.isGuest) return false
        var changedItem: MockFeedItem? = null
        var gainedPoint = false
        _feed.update { current ->
            current.map { item ->
                if (item.id != itemId) {
                    item
                } else {
                    val nextLiked = !item.likedByCurrentUser
                    gainedPoint = nextLiked
                    item.copy(
                        likedByCurrentUser = nextLiked,
                        likeCount = if (nextLiked) item.likeCount + 1 else (item.likeCount - 1).coerceAtLeast(0)
                    ).also { changedItem = it }
                }
            }
        }
        changedItem?.let { FirebaseFirestoreSync.upsertFeedItem(it) }
        if (gainedPoint) {
            awardScore(user, 25, "Like gesetzt")
            updateChallengeProgress(user, "like")
        }
        return true
    }

    fun toggleCommentLike(itemId: String, commentId: String, user: SessionUser?): Boolean {
        if (user == null || user.isGuest) return false
        var changedItem: MockFeedItem? = null
        _feed.update { current ->
            current.map { item ->
                if (item.id != itemId) {
                    item
                } else {
                    item.copy(
                        comments = updateCommentTree(item.comments, commentId) { comment ->
                            val liked = !comment.likedByCurrentUser
                            comment.copy(
                                likedByCurrentUser = liked,
                                likes = if (liked) comment.likes + 1 else (comment.likes - 1).coerceAtLeast(0)
                            )
                        }
                    ).also { changedItem = it }
                }
            }
        }
        changedItem?.let { FirebaseFirestoreSync.upsertFeedItem(it) }
        return true
    }

    fun addComment(itemId: String, message: String, user: SessionUser?, replyToId: String? = null): Boolean {
        if (user == null || user.isGuest || message.isBlank()) return false
        val newComment = MockComment(
            id = UUID.randomUUID().toString(),
            author = user.username,
            message = message.trim(),
            likes = 0
        )
        var changedItem: MockFeedItem? = null
        _feed.update { current ->
            current.map { item ->
                if (item.id != itemId) {
                    item
                } else if (replyToId == null) {
                    item.copy(comments = item.comments + newComment).also { changedItem = it }
                } else {
                    item.copy(
                        comments = updateCommentTree(item.comments, replyToId) { existing ->
                            existing.copy(replies = existing.replies + newComment)
                        }
                    ).also { changedItem = it }
                }
            }
        }
        changedItem?.let { FirebaseFirestoreSync.upsertFeedItem(it) }
        return true
    }

    fun voteMaskeRunter(itemId: String, user: SessionUser?): Boolean {
        if (user == null || user.isGuest) return false
        var changedItem: MockFeedItem? = null
        _feed.update { current ->
            current.map { item ->
                if (item.id != itemId) {
                    item
                } else {
                    val nextMaskenCount = item.maskenCount + 1
                    val denominator = max(1, nextMaskenCount + item.likeCount).toFloat()
                    val nextCommunityVote = nextMaskenCount / denominator
                    item.copy(
                        maskenCount = nextMaskenCount,
                        kabelDurchgeschnittenScore = (0.5f * item.kabelDurchgeschnittenScore + 0.5f * nextCommunityVote)
                            .coerceIn(0f, 1f)
                    ).also { changedItem = it }
                }
            }
        }
        changedItem?.let { FirebaseFirestoreSync.upsertFeedItem(it) }
        awardScore(user, 60, "Maske runtergerissen")
        updateChallengeProgress(user, "vote")
        return true
    }

    fun updateKabelCutScore(itemId: String, score: Float) {
        _feed.update { current ->
            current.map { item ->
                if (item.id == itemId) item.copy(kabelDurchgeschnittenScore = score.coerceIn(0f, 1f)) else item
            }
        }
        _feed.value.firstOrNull { it.id == itemId }?.let { FirebaseFirestoreSync.upsertFeedItem(it) }
    }

    fun sendGift(user: SessionUser?, gift: LiveGift): Boolean {
        if (user == null || user.isGuest) return false
        _stats.update { snapshot ->
            snapshot.copy(
                totalViews = snapshot.totalViews + gift.coinCost,
                whoWatched = snapshot.whoWatched.mapIndexed { index, stat ->
                    if (index == 0) stat.copy(friendViews = stat.friendViews + gift.coinCost / 10) else stat
                }
            )
        }
        FirebaseFirestoreSync.recordGift(gift)
        FirebaseFirestoreSync.upsertStats(_stats.value)
        return true
    }

    fun archiveThread(threadId: String, user: SessionUser?): Boolean {
        if (user == null || user.isGuest) return false
        _threads.update { threads ->
            threads.map { if (it.id == threadId) it.copy(archived = !it.archived) else it }
        }
        _threads.value.firstOrNull { it.id == threadId }?.let { FirebaseFirestoreSync.upsertThread(it) }
        return true
    }

    fun toggleRead(threadId: String, user: SessionUser?): Boolean {
        if (user == null || user.isGuest) return false
        _threads.update { threads ->
            threads.map {
                if (it.id == threadId) it.copy(unreadCount = if (it.unreadCount == 0) 1 else 0) else it
            }
        }
        _threads.value.firstOrNull { it.id == threadId }?.let { FirebaseFirestoreSync.upsertThread(it) }
        return true
    }

    fun sendDirectMessage(
        threadId: String,
        body: String,
        user: SessionUser?,
        encryptedPayload: EncryptedPayload? = null
    ): Boolean {
        if (user == null || user.isGuest || body.isBlank()) return false
        _threads.update { threads ->
            threads.map { thread ->
                if (thread.id != threadId) {
                    thread
                } else {
                    thread.copy(
                        messages = thread.messages + DirectMessage(
                            id = UUID.randomUUID().toString(),
                            senderName = user.nickname,
                            body = if (encryptedPayload == null) body.trim() else "[E2EE] Nachricht entsperrt",
                            timestampLabel = "Jetzt",
                            isMine = true,
                            isRead = true,
                            cipherTextB64 = encryptedPayload?.cipherTextB64,
                            ivB64 = encryptedPayload?.ivB64,
                            aadB64 = encryptedPayload?.aadB64,
                            algorithm = encryptedPayload?.algorithm
                        )
                    )
                }
            }
        }
        _threads.value.firstOrNull { it.id == threadId }?.let { FirebaseFirestoreSync.upsertThread(it) }
        return true
    }

    fun upload(draft: UploadDraft, user: SessionUser?): Boolean {
        if (user == null || user.isGuest || draft.title.isBlank()) return false
        val uploader = profileForUser(user).copy(isLive = false)
        var uploadedItem: MockFeedItem? = null
        _feed.update { current ->
            listOf(
                MockFeedItem(
                    id = UUID.randomUUID().toString(),
                    author = uploader,
                    caption = draft.title,
                    description = draft.description,
                    hashtags = draft.hashtags,
                    videoUrl = draft.mediaUri,
                    mediaUrl = draft.mediaUri,
                    isVideo = true,
                    maskName = "Kabel Mixer ${draft.maskIntensityA.toPercent()}-${draft.maskIntensityB.toPercent()}",
                    maskenCount = 0,
                    widerspruchScore = 0.2f,
                    fakeProbability = 0.35f,
                    kabelDurchgeschnittenScore = 0.18f,
                    predictedMaskenScore = 0.3f,
                    location = draft.location.ifBlank { "Neon-Bunker" },
                    soundTitle = draft.musicTitle,
                    likeCount = 0,
                    shareCount = 0,
                    maskenScore = 10,
                    roastCategory = "Heute gerissen"
                ).also { uploadedItem = it }
            ) + current
        }
        uploadedItem?.let { FirebaseFirestoreSync.upsertFeedItem(it) }
        awardScore(user, 40, "Beweismittel hochgeladen")
        return true
    }

    fun updateProfile(user: SessionUser?, nickname: String, bio: String, verified: Boolean): Boolean {
        if (user == null || user.isGuest) return false
        val updated = semisProfile.copy(
            nickname = nickname.ifBlank { semisProfile.nickname },
            bio = bio.take(350),
            isVerified = verified
        )
        _feed.update { items ->
            items.map { if (it.author.id == updated.id) it.copy(author = updated) else it }
        }
        FirebaseFirestoreSync.upsertProfile(updated)
        return true
    }

    fun clearCache() {
        _stats.update { it.copy(totalViews = 0, forYouReach = 0, friendViews = 0) }
        FirebaseFirestoreSync.upsertStats(_stats.value)
    }

    fun registerVerhoerWin(user: SessionUser?): Boolean {
        if (user == null || user.isGuest) return false
        awardScore(user, 500, "Verhoer gewonnen")
        updateChallengeProgress(user, "verhoer")
        return true
    }

    fun inviteToVerhoer(inviter: SessionUser?, targetUsername: String, anonymous: Boolean): Boolean {
        if (inviter == null || inviter.isGuest) return false
        val displayName = if (anonymous) "Anonymer Kabel-Alarm" else "Semis XLR-Kabel"
        _verhoerInviteMessage.value = "$displayName will @$targetUsername live ans Kabel nehmen - 5 Minuten Verhoer"
        return true
    }

    fun consumeVerhoerInviteMessage() {
        _verhoerInviteMessage.value = null
    }

    fun rewardSelfExpose(user: SessionUser?, points: Int = 90): Boolean {
        if (user == null || user.isGuest) return false
        awardScore(user, points, "Selbst-Entlarvung")
        return true
    }

    fun acknowledgeScoreEvent() {
        _scoreEvents.value = null
    }

    fun levelFor(score: Int): String {
        return when {
            score >= 1000 -> "Pate der Entlarvung"
            score >= 500 -> "Masken-Reisser"
            score >= 100 -> "Stecker-Profi"
            else -> "Kabel-Anfaenger"
        }
    }

    private fun awardScore(user: SessionUser, points: Int, reason: String) {
        val username = user.username
        val next = (_scoreBoard.value[username] ?: 0) + points
        _scoreBoard.update { it + (username to next) }
        _scoreEvents.value = MaskenScoreEvent(
            id = UUID.randomUUID().toString(),
            username = username,
            reason = reason,
            points = points,
            totalScore = next
        )
        refreshLeaderboard()
    }

    private fun updateChallengeProgress(user: SessionUser, actionKey: String) {
        var awardedPoints = 0
        var challengeName = ""
        _dailyChallenges.update { challenges ->
            challenges.map { challenge ->
                if (challenge.actionKey != actionKey || challenge.isCompleted) {
                    challenge
                } else {
                    val nextProgress = (challenge.progress + 1).coerceAtMost(challenge.target)
                    val completed = nextProgress >= challenge.target
                    if (completed) {
                        awardedPoints += challenge.rewardPoints
                        challengeName = challenge.title
                    }
                    challenge.copy(progress = nextProgress, isCompleted = completed)
                }
            }
        }
        if (awardedPoints > 0) {
            awardScore(user, awardedPoints, "Challenge: $challengeName")
        }
    }

    private fun refreshLeaderboard() {
        _weeklyLeaderboard.value = _scoreBoard.value
            .toList()
            .sortedByDescending { it.second }
            .take(10)
            .mapIndexed { index, entry ->
                LeaderboardEntry(
                    username = entry.first,
                    score = entry.second,
                    rank = index + 1
                )
            }
    }

    fun resetProfileContent(user: SessionUser?): Boolean {
        if (user == null || user.isGuest) return false
        _feed.update { items ->
            items.filterNot { it.author.username == user.username }
        }
        return true
    }

    fun deactivateAccount(user: SessionUser?): Boolean {
        if (user == null || user.isGuest) return false
        _feed.update { items ->
            items.map { item ->
                if (item.author.username == user.username) {
                    item.copy(
                        isPrivate = true,
                        isDeletedFromPublic = true,
                        caption = "Kabel durchgeschnitten. Akte versiegelt.",
                        description = "Semis XLR-Kabel hat das Konto in den Bunker verlegt."
                    )
                } else {
                    item
                }
            }
        }
        return true
    }

    private fun updateCommentTree(
        comments: List<MockComment>,
        commentId: String,
        transform: (MockComment) -> MockComment
    ): List<MockComment> {
        return comments.map { comment ->
            when {
                comment.id == commentId -> transform(comment)
                comment.replies.isNotEmpty() -> comment.copy(
                    replies = updateCommentTree(comment.replies, commentId, transform)
                )
                else -> comment
            }
        }
    }
}

private fun Float.toPercent(): Int = (this * 100).toInt()