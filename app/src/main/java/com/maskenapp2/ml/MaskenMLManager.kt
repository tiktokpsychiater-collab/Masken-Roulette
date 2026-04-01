package com.maskenapp2.ml

// =============================================
// Masken-App ML-Integration - Semis XLR-Kabel Edition 🖤💀🧠
// =============================================

import android.content.Context
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import com.google.firebase.ml.modeldownloader.CustomModel
import com.google.firebase.ml.modeldownloader.CustomModelDownloadConditions
import com.google.firebase.ml.modeldownloader.DownloadType
import com.google.firebase.ml.modeldownloader.FirebaseModelDownloader
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import org.tensorflow.lite.Interpreter
import java.io.FileInputStream
import java.nio.MappedByteBuffer
import java.nio.channels.FileChannel
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt
import kotlin.random.Random

data class MlScoreBreakdown(
    val mlPredictedScore: Float,
    val ruleBasedScore: Float,
    val finalScore: Float,
    val boostPercent: Int,
    val mlActive: Boolean
)

data class LiveHypePrediction(
    val predictedHypeScore: Float,
    val willGoViral: Boolean,
    val confidence: Float
)

data class SimilarUserRecommendation(
    val userId: String,
    val affinity: Float
)

data class WiderspruchDetection(
    val widerspruchScore: Float,
    val label: String,
    val confidence: Float
)

data class KabelCutPrediction(
    val visionScore: Float,
    val communityVoteScore: Float,
    val finalKabelScore: Float
)

data class TrendingHashtagPrediction(
    val tag: String,
    val score24h: Float
)

data class MlRuntimeState(
    val ready: Boolean = false,
    val modelSource: String = "fallback",
    val xlrDebugMode: Boolean = false,
    val lastConfidence: Float = 0f
)

object MaskenMLManager {
    private const val TAG = "MaskenMLManager"
    private const val FEED_MODEL = "models/feed_ranker.tflite"
    private const val LIVE_MODEL = "models/live_hype.tflite"
    private const val HASHTAG_MODEL = "models/hashtag_predictor.tflite"

    private val maskenBoostTags = setOf("#maske", "#xlr", "#kabel", "#semis")
    private val firestore by lazy { Firebase.firestore }

    private val _runtimeState = MutableStateFlow(MlRuntimeState())
    val runtimeState: StateFlow<MlRuntimeState> = _runtimeState.asStateFlow()

    private var feedInterpreter: Interpreter? = null
    private var liveInterpreter: Interpreter? = null
    private var hashtagInterpreter: Interpreter? = null
    private var initialized = false

    // 🖤 Semis XLR-Kabel approved 🖤 - einmal initialisieren und das Syndikat steht.
    suspend fun initialize(context: Context) {
        if (initialized) return
        withContext(Dispatchers.IO) {
            initialized = true

            loadDownloadedModels(context)
            if (feedInterpreter == null) {
                feedInterpreter = loadInterpreterFromAssets(context, FEED_MODEL)
            }
            if (liveInterpreter == null) {
                liveInterpreter = loadInterpreterFromAssets(context, LIVE_MODEL)
            }
            if (hashtagInterpreter == null) {
                hashtagInterpreter = loadInterpreterFromAssets(context, HASHTAG_MODEL)
            }

            val mlReady = feedInterpreter != null || liveInterpreter != null || hashtagInterpreter != null
            _runtimeState.value = _runtimeState.value.copy(
                ready = mlReady,
                modelSource = if (mlReady) "tflite" else "fallback"
            )
        }
    }

    fun setXlrDebugMode(enabled: Boolean) {
        _runtimeState.value = _runtimeState.value.copy(xlrDebugMode = enabled)
    }

    fun buildUserEmbedding(
        userId: String,
        likedTags: List<String>,
        watchTimeSeconds: Int,
        followsCount: Int
    ): UserEmbedding {
        val base = FloatArray(16) { index ->
            ((watchTimeSeconds * 0.0008f) + (followsCount * 0.002f) + (index * 0.017f)).coerceIn(0f, 1f)
        }
        val boost = likedTags.count { it.lowercase() in maskenBoostTags } * 0.12f
        for (i in base.indices) {
            base[i] = (base[i] + boost).coerceIn(0f, 1f)
        }
        return UserEmbedding(
            userId = userId,
            vector = base,
            likedTags = likedTags,
            watchTimeSeconds = watchTimeSeconds,
            followsCount = followsCount
        )
    }

    fun buildPostEmbedding(
        postId: String,
        caption: String,
        hashtags: List<String>,
        videoSignals: FloatArray
    ): MaskenPostEmbedding {
        val tokens = caption.lowercase().split(" ").filter { it.isNotBlank() }
        val vector = FloatArray(16) { i ->
            val base = (tokens.size * 0.032f) + (hashtags.size * 0.048f) + (i * 0.013f)
            base.coerceIn(0f, 1f)
        }
        val xlrHits = hashtags.count { it.lowercase() in maskenBoostTags }
        for (i in vector.indices) {
            vector[i] = (vector[i] + xlrHits * 0.08f).coerceIn(0f, 1f)
        }
        return MaskenPostEmbedding(
            postId = postId,
            vector = vector,
            hashtags = hashtags,
            captionTokens = tokens,
            videoSignals = videoSignals
        )
    }

    // Maske auf, ML-Modell geladen! Hybrid-Scoring rollt jetzt als Boss.
    fun scoreForYou(userEmbedding: UserEmbedding, postEmbedding: MaskenPostEmbedding): MlScoreBreakdown {
        val mlScore = runFeedModel(userEmbedding, postEmbedding)
            ?: fallbackMlScore(userEmbedding, postEmbedding)

        val ruleScore = ruleBasedMaskenScore(postEmbedding)
        val finalScore = (0.7f * mlScore + 0.3f * ruleScore).coerceIn(0f, 1f)
        val boost = (((finalScore - ruleScore) * 100f).toInt()).coerceAtLeast(0)

        if (_runtimeState.value.xlrDebugMode) {
            _runtimeState.value = _runtimeState.value.copy(lastConfidence = finalScore)
        }

        return MlScoreBreakdown(
            mlPredictedScore = mlScore,
            ruleBasedScore = ruleScore,
            finalScore = finalScore,
            boostPercent = boost,
            mlActive = _runtimeState.value.ready
        )
    }

    fun scoreForYouHybrid(
        userEmbedding: UserEmbedding,
        postEmbedding: MaskenPostEmbedding,
        likes: Int,
        widerspruchScore: Float,
        maskenCount: Int
    ): MlScoreBreakdown {
        val mlScore = runFeedModel(userEmbedding, postEmbedding)
            ?: fallbackMlScore(userEmbedding, postEmbedding)
        val ruleScore = ruleBasedMaskenScoreFromSignals(likes, widerspruchScore, maskenCount)
        val finalScore = (0.7f * mlScore + 0.3f * ruleScore).coerceIn(0f, 1f)
        val boost = (((finalScore - ruleScore) * 100f).toInt()).coerceAtLeast(0)
        return MlScoreBreakdown(
            mlPredictedScore = mlScore,
            ruleBasedScore = ruleScore,
            finalScore = finalScore,
            boostPercent = boost,
            mlActive = _runtimeState.value.ready
        )
    }

    fun detectWiderspruch(
        previousSignalSeries: List<Float>,
        currentSignalSeries: List<Float>,
        correctionVote: Float = 0f
    ): WiderspruchDetection {
        val paired = min(previousSignalSeries.size, currentSignalSeries.size)
        if (paired == 0) {
            return WiderspruchDetection(0.12f, "Keine Daten", 0.4f)
        }
        var delta = 0f
        for (i in 0 until paired) {
            delta += abs(previousSignalSeries[i] - currentSignalSeries[i])
        }
        val lstmLikeScore = (delta / paired.toFloat()).coerceIn(0f, 1f)
        val corrected = (0.85f * lstmLikeScore + 0.15f * correctionVote).coerceIn(0f, 1f)
        val label = if (corrected >= 0.62f) "Heute arm - morgen Luxus" else "stabil"
        return WiderspruchDetection(
            widerspruchScore = corrected,
            label = label,
            confidence = if (_runtimeState.value.ready) 0.81f else 0.57f
        )
    }

    fun predictKabelDurchgeschnitten(
        visionFakeProbability: Float,
        communityVoteScore: Float,
        engagementVelocity: Float
    ): KabelCutPrediction {
        val vision = visionFakeProbability.coerceIn(0f, 1f)
        val community = communityVoteScore.coerceIn(0f, 1f)
        val velocityBoost = (engagementVelocity * 0.2f).coerceIn(0f, 0.2f)
        val final = (0.55f * vision + 0.45f * community + velocityBoost).coerceIn(0f, 1f)
        return KabelCutPrediction(
            visionScore = vision,
            communityVoteScore = community,
            finalKabelScore = final
        )
    }

    fun predictTrendingHashtags24h(
        candidates: List<String>,
        captionContext: String
    ): List<TrendingHashtagPrediction> {
        return candidates
            .distinct()
            .map { tag ->
                val modelScore = runHashtagModel(captionContext, tag)
                    ?: (if (tag in maskenBoostTags) 0.89f else 0.58f)
                val textBoost = if (captionContext.lowercase().contains(tag.removePrefix("#").lowercase())) 0.08f else 0f
                TrendingHashtagPrediction(tag = tag, score24h = (modelScore + textBoost).coerceIn(0f, 1f))
            }
            .sortedByDescending { it.score24h }
            .take(8)
    }

    fun predictLiveHype(
        viewerCount: Int,
        giftValue: Int,
        chatSpeedPerMinute: Int,
        coHosts: Int,
        maskenThemeFlag: Boolean,
        messageSeriesPerMinute: List<Float>
    ): LiveHypePrediction {
        val mlScore = runLiveModel(
            viewerCount = viewerCount,
            giftValue = giftValue,
            chatSpeedPerMinute = chatSpeedPerMinute,
            coHosts = coHosts,
            maskenThemeFlag = maskenThemeFlag,
            messageSeriesPerMinute = messageSeriesPerMinute
        )

        val fallbackScore = (
            viewerCount * 0.0007f +
                giftValue * 0.0004f +
                chatSpeedPerMinute * 0.008f +
                coHosts * 0.07f +
                if (maskenThemeFlag) 0.14f else 0f
            ).coerceIn(0f, 1f)

        val final = (mlScore ?: fallbackScore).coerceIn(0f, 1f)
        val confidence = if (_runtimeState.value.ready) 0.82f else 0.58f
        return LiveHypePrediction(
            predictedHypeScore = final,
            willGoViral = final >= 0.68f,
            confidence = confidence
        )
    }

    fun recommendSimilarUsers(source: UserEmbedding, candidates: List<UserEmbedding>): List<SimilarUserRecommendation> {
        return candidates
            .filter { it.userId != source.userId }
            .map { candidate ->
                SimilarUserRecommendation(candidate.userId, cosineSimilarity(source.vector, candidate.vector))
            }
            .sortedByDescending { it.affinity }
            .take(8)
    }

    fun suggestHashtags(
        caption: String,
        currentTags: List<String>
    ): List<Pair<String, Float>> {
        val baseline = listOf("#maske", "#xlr", "#kabel", "#semis", "#maskenapp", "#neonraub")
        val suggested = baseline
            .filterNot { it in currentTags }
            .map { tag ->
                val score = runHashtagModel(caption, tag)
                    ?: (if (tag in maskenBoostTags) 0.91f else 0.63f)
                tag to score
            }
            .sortedByDescending { it.second }
            .take(6)
        return suggested
    }

    // XLR-Overlay aktiviert - Score boosted! Embeddings gehen anonym in den Bunker.
    suspend fun uploadAnonymousUserEmbedding(embedding: UserEmbedding): Result<Unit> {
        return try {
            val anonymizedId = embedding.userId.hashCode().toString()
            firestore.collection("user_embeddings")
                .document(anonymizedId)
                .set(
                    mapOf(
                        "vector" to embedding.vector.map { it.toDouble() },
                        "likedTags" to embedding.likedTags,
                        "watchTimeSeconds" to embedding.watchTimeSeconds,
                        "followsCount" to embedding.followsCount,
                        "updatedAt" to System.currentTimeMillis()
                    )
                )
                .await()
            Result.success(Unit)
        } catch (t: Throwable) {
            Log.w(TAG, "Embedding upload failed", t)
            Result.failure(t)
        }
    }

    fun simulateLocalTraining(sampleSize: Int = 120): Float {
        val base = 0.71f + (sampleSize / 1000f)
        val noise = Random.nextFloat() * 0.09f
        return (base + noise).coerceIn(0.72f, 0.95f)
    }

    private fun ruleBasedMaskenScore(postEmbedding: MaskenPostEmbedding): Float {
        val tagBoost = postEmbedding.hashtags.count { it.lowercase() in maskenBoostTags } * 0.1f
        val signalBoost = postEmbedding.videoSignals.sum() * 0.04f
        val captionBoost = min(0.2f, postEmbedding.captionTokens.size * 0.01f)
        return (0.34f + tagBoost + signalBoost + captionBoost).coerceIn(0f, 1f)
    }

    private fun ruleBasedMaskenScoreFromSignals(likes: Int, widerspruchScore: Float, maskenCount: Int): Float {
        val likesPart = likes * 12f
        val widerspruchPart = widerspruchScore.coerceIn(0f, 1f) * 35f
        val maskenPart = maskenCount * 50f
        val raw = likesPart + widerspruchPart + maskenPart
        return (raw / (raw + 200_000f)).coerceIn(0f, 1f)
    }

    private fun fallbackMlScore(userEmbedding: UserEmbedding, postEmbedding: MaskenPostEmbedding): Float {
        val affinity = cosineSimilarity(userEmbedding.vector, postEmbedding.vector)
        val tagBonus = postEmbedding.hashtags.count { it.lowercase() in maskenBoostTags } * 0.12f
        return (0.5f * affinity + tagBonus + 0.2f).coerceIn(0f, 1f)
    }

    private fun runFeedModel(userEmbedding: UserEmbedding, postEmbedding: MaskenPostEmbedding): Float? {
        val interpreter = feedInterpreter ?: return null
        return runCatching {
            val input = Array(1) {
                FloatArray(32).also { features ->
                    System.arraycopy(userEmbedding.vector, 0, features, 0, min(16, userEmbedding.vector.size))
                    System.arraycopy(postEmbedding.vector, 0, features, 16, min(16, postEmbedding.vector.size))
                }
            }
            val output = Array(1) { FloatArray(1) }
            interpreter.run(input, output)
            output[0][0].coerceIn(0f, 1f)
        }.getOrNull()
    }

    private fun runLiveModel(
        viewerCount: Int,
        giftValue: Int,
        chatSpeedPerMinute: Int,
        coHosts: Int,
        maskenThemeFlag: Boolean,
        messageSeriesPerMinute: List<Float>
    ): Float? {
        val interpreter = liveInterpreter ?: return null
        return runCatching {
            val sequence = FloatArray(12)
            val clippedSeries = messageSeriesPerMinute.takeLast(8)
            clippedSeries.forEachIndexed { index, value ->
                sequence[index] = (value / 100f).coerceIn(0f, 1f)
            }
            sequence[8] = (viewerCount / 5000f).coerceIn(0f, 1f)
            sequence[9] = (giftValue / 4000f).coerceIn(0f, 1f)
            sequence[10] = (chatSpeedPerMinute / 300f).coerceIn(0f, 1f)
            sequence[11] = (coHosts / 5f).coerceIn(0f, 1f) + if (maskenThemeFlag) 0.2f else 0f
            val output = Array(1) { FloatArray(1) }
            interpreter.run(arrayOf(sequence), output)
            output[0][0].coerceIn(0f, 1f)
        }.getOrNull()
    }

    private fun runHashtagModel(caption: String, candidateTag: String): Float? {
        val interpreter = hashtagInterpreter ?: return null
        return runCatching {
            val features = FloatArray(10)
            features[0] = (caption.length / 280f).coerceIn(0f, 1f)
            features[1] = if (candidateTag in maskenBoostTags) 1f else 0f
            features[2] = if (caption.lowercase().contains("maske")) 1f else 0f
            features[3] = if (caption.lowercase().contains("xlr")) 1f else 0f
            val output = Array(1) { FloatArray(1) }
            interpreter.run(arrayOf(features), output)
            output[0][0].coerceIn(0f, 1f)
        }.getOrNull()
    }

    private fun cosineSimilarity(a: FloatArray, b: FloatArray): Float {
        val size = min(a.size, b.size)
        var dot = 0f
        var normA = 0f
        var normB = 0f
        for (i in 0 until size) {
            dot += a[i] * b[i]
            normA += a[i] * a[i]
            normB += b[i] * b[i]
        }
        val denominator = sqrt(normA) * sqrt(normB)
        if (denominator == 0f) return 0f
        return (dot / denominator).coerceIn(0f, 1f)
    }

    private suspend fun loadDownloadedModels(context: Context) {
        runCatching {
            val conditions = CustomModelDownloadConditions.Builder().requireWifi().build()
            val feedModel = FirebaseModelDownloader.getInstance()
                .getModel("masken_feed_ranker", DownloadType.LOCAL_MODEL_UPDATE_IN_BACKGROUND, conditions)
                .await()
            val liveModel = FirebaseModelDownloader.getInstance()
                .getModel("masken_live_hype", DownloadType.LOCAL_MODEL_UPDATE_IN_BACKGROUND, conditions)
                .await()
            val hashtagModel = FirebaseModelDownloader.getInstance()
                .getModel("masken_hashtag_predictor", DownloadType.LOCAL_MODEL_UPDATE_IN_BACKGROUND, conditions)
                .await()

            feedInterpreter = feedInterpreter ?: feedModel?.file?.let { Interpreter(it) }
            liveInterpreter = liveInterpreter ?: liveModel?.file?.let { Interpreter(it) }
            hashtagInterpreter = hashtagInterpreter ?: hashtagModel?.file?.let { Interpreter(it) }
            if (feedInterpreter != null || liveInterpreter != null || hashtagInterpreter != null) {
                _runtimeState.value = _runtimeState.value.copy(modelSource = "firebase-downloader")
            }
        }.onFailure {
            Log.w(TAG, "No remote model – Fallback-Engine springt ein, Boss!", it)
            // 🖤 XLR-Kabel Fallback – lokale Assets als Backup! 🖤
            if (feedInterpreter == null) feedInterpreter = loadInterpreterFromAssets(context, FEED_MODEL)
            if (liveInterpreter == null) liveInterpreter = loadInterpreterFromAssets(context, LIVE_MODEL)
            if (hashtagInterpreter == null) hashtagInterpreter = loadInterpreterFromAssets(context, HASHTAG_MODEL)
        }
    }

    private fun loadInterpreterFromAssets(context: Context, assetPath: String): Interpreter? {
        return runCatching {
            context.assets.openFd(assetPath).use { fd ->
                FileInputStream(fd.fileDescriptor).channel.use { channel ->
                    val mapped = channel.map(FileChannel.MapMode.READ_ONLY, fd.startOffset, fd.declaredLength)
                    Interpreter(mapped)
                }
            }
        }.onFailure {
            Log.w(TAG, "Could not load $assetPath", it)
        }.getOrNull()
    }
}

