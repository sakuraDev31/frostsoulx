/*
 * ArchiveTune (2026)
 * © Rukamori — github.com/rukamori
 * GPL-3.0 License | Contributors: see git history
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package dev.vxs.frostsoulx.playback

import android.content.Context
import android.net.ConnectivityManager
import androidx.core.content.getSystemService
import androidx.core.net.toUri
import androidx.media3.database.DatabaseProvider
import androidx.media3.datasource.ResolvingDataSource
import androidx.media3.datasource.cache.Cache
import androidx.media3.datasource.cache.CacheDataSink
import androidx.media3.datasource.cache.CacheDataSource
import androidx.media3.datasource.okhttp.OkHttpDataSource
import androidx.media3.exoplayer.offline.Download
import androidx.media3.exoplayer.offline.DownloadManager
import androidx.media3.exoplayer.offline.DownloadNotificationHelper
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineExceptionHandler
import dev.vxs.frostsoulx.utils.reportException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import dev.vxs.frostsoulx.constants.AudioQuality
import dev.vxs.frostsoulx.constants.AudioQualityKey
import dev.vxs.frostsoulx.db.MusicDatabase
import dev.vxs.frostsoulx.db.entities.FormatEntity
import dev.vxs.frostsoulx.db.entities.SongEntity
import dev.vxs.frostsoulx.di.DownloadCache
import dev.vxs.frostsoulx.di.PlayerCache
import dev.vxs.frostsoulx.innertube.YouTube
import dev.vxs.frostsoulx.utils.AuthScopedCacheValue
import dev.vxs.frostsoulx.utils.StreamClientUtils
import dev.vxs.frostsoulx.utils.YTPlayerUtils
import dev.vxs.frostsoulx.utils.enumPreference
import dev.vxs.frostsoulx.utils.isLowDataModeActive
import dev.vxs.frostsoulx.utils.retryWithoutPlaybackLoginContext
import okhttp3.ConnectionPool
import okhttp3.OkHttpClient
import okhttp3.Protocol
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import java.time.LocalDateTime
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DownloadUtil
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
        val database: MusicDatabase,
        val databaseProvider: DatabaseProvider,
        @DownloadCache val downloadCache: Cache,
        @PlayerCache val playerCache: Cache,
    ) {
        private val connectivityManager = context.getSystemService<ConnectivityManager>()!!
        private val audioQuality by enumPreference(context, AudioQualityKey, AudioQuality.AUTO)
        private val downloadScope = CoroutineScope(SupervisorJob() + Dispatchers.IO +
            CoroutineExceptionHandler { _, error -> reportException(error) })
        private val songUrlCache = ConcurrentHashMap<String, AuthScopedCacheValue>()
        // Prevent duplicate stream-resolution requests when multiple download workers open the same media item.
        // This mirrors the upstream resolver's in-flight deduplication without changing stream selection.
        private val songUrlResolutionLocks = Array(64) { Mutex() }
        private val prewarmingKeys = ConcurrentHashMap.newKeySet<String>()
        private val prewarmSemaphore = Semaphore(MAX_PREWARM_CONCURRENCY)
        private val downloadExecutor = Executors.newFixedThreadPool(DEFAULT_MAX_PARALLEL_DOWNLOADS)

        private val mediaOkHttpClient: OkHttpClient by lazy {
            OkHttpClient
                .Builder()
                .proxy(YouTube.streamOkHttpProxy)
                .protocols(listOf(Protocol.HTTP_2, Protocol.HTTP_1_1))
                .followRedirects(true)
                .followSslRedirects(true)
                .retryOnConnectionFailure(true)
                .connectTimeout(12, TimeUnit.SECONDS)
                .readTimeout(20, TimeUnit.SECONDS)
                .writeTimeout(20, TimeUnit.SECONDS)
                .dispatcher(
                    okhttp3.Dispatcher().apply {
                        maxRequests = MAX_DOWNLOAD_HTTP_REQUESTS
                        maxRequestsPerHost = MAX_DOWNLOAD_HTTP_REQUESTS_PER_HOST
                    },
                ).connectionPool(
                    ConnectionPool(
                        MAX_IDLE_DOWNLOAD_CONNECTIONS,
                        DOWNLOAD_CONNECTION_KEEP_ALIVE_MINUTES,
                        TimeUnit.MINUTES,
                    ),
                ).addInterceptor { chain ->
                    val request = chain.request()
                    val host = request.url.host
                    val isYouTubeMediaHost =
                        host.endsWith("googlevideo.com") ||
                            host.endsWith("googleusercontent.com") ||
                            host.endsWith("youtube.com") ||
                            host.endsWith("youtube-nocookie.com") ||
                            host.endsWith("ytimg.com")

                    if (!isYouTubeMediaHost) return@addInterceptor chain.proceed(request)

                    val requestProfile = StreamClientUtils.resolveRequestProfile(request.url)
                    chain.proceed(
                        StreamClientUtils
                            .applyRequestProfile(
                                request.newBuilder(),
                                requestProfile,
                            ).build(),
                    )
                }.build()
        }

        val downloads = MutableStateFlow<Map<String, Download>>(emptyMap())

        private data class ParsedDownloadKey(
            val mediaId: String,
            val explicitQuality: AudioQuality?,
        )

        private fun parseDownloadKey(downloadKey: String): ParsedDownloadKey {
            val qualityMarker = "|quality="
            val markerIndex = downloadKey.indexOf(qualityMarker)
            val mediaId = if (markerIndex >= 0) downloadKey.substring(0, markerIndex) else downloadKey
            val explicitQuality =
                if (markerIndex >= 0) {
                    runCatching { AudioQuality.valueOf(downloadKey.substring(markerIndex + qualityMarker.length)) }.getOrNull()
                } else {
                    null
                }
            return ParsedDownloadKey(mediaId = mediaId, explicitQuality = explicitQuality)
        }

        private suspend fun resolveOrGetCachedStreamUrl(
            mediaId: String,
            explicitQuality: AudioQuality?,
        ): String {
            val lowDataModeActive = context.isLowDataModeActive()
            val requestedAudioQuality = explicitQuality ?: resolveDownloadAudioQuality(lowDataModeActive)
            val streamCacheKey = buildSongUrlCacheKey(mediaId, requestedAudioQuality)
            val resolutionLock =
                songUrlResolutionLocks[(streamCacheKey.hashCode() and Int.MAX_VALUE) % songUrlResolutionLocks.size]
            return resolutionLock.withLock {
                val authFingerprint = YouTube.currentPlaybackAuthState().fingerprint
                songUrlCache[streamCacheKey]
                    ?.takeIf {
                        it.isValidFor(
                            authFingerprint = authFingerprint,
                            minimumRemainingMs = YTPlayerUtils.STREAM_URL_EXPIRY_SAFETY_MS,
                        )
                    }?.url
                    ?: run {
                        val playbackData =
                            context.retryWithoutPlaybackLoginContext {
                                YTPlayerUtils.playerResponseForDownload(
                                    mediaId,
                                    audioQuality = requestedAudioQuality,
                                    connectivityManager = connectivityManager,
                                    networkMetered = lowDataModeActive && explicitQuality == null,
                                )
                            }.getOrThrow()
                        persistPlaybackMetadata(mediaId, playbackData)
                        val resolvedUrl = playbackData.streamUrl
                        songUrlCache.entries.removeIf { (_, cached) ->
                            !cached.isValidFor(
                                playbackData.authFingerprint,
                                minimumRemainingMs = YTPlayerUtils.STREAM_URL_EXPIRY_SAFETY_MS,
                            )
                        }
                        if (songUrlCache.size >= 256) songUrlCache.clear()
                        if (playbackData.authFingerprint == YouTube.currentPlaybackAuthState().fingerprint) {
                            songUrlCache[streamCacheKey] = AuthScopedCacheValue(
                                url = resolvedUrl,
                                expiresAtMs = System.currentTimeMillis() + (playbackData.streamExpiresInSeconds * 1000L),
                                authFingerprint = playbackData.authFingerprint,
                            )
                        }
                        resolvedUrl
                    }
            }
        }

        private fun prewarmDownloadUrl(download: Download) {
            if (download.state != Download.STATE_QUEUED) return
            val downloadKey = download.request.customCacheKey ?: download.request.id
            if (prewarmingKeys.size >= MAX_PREWARM_QUEUE_BACKLOG) return
            if (!prewarmingKeys.add(downloadKey)) return
            downloadScope.launch {
                try {
                    prewarmSemaphore.withPermit {
                        val parsed = parseDownloadKey(downloadKey)
                        runCatching {
                            resolveOrGetCachedStreamUrl(
                                mediaId = parsed.mediaId,
                                explicitQuality = parsed.explicitQuality,
                            )
                        }
                    }
                } finally {
                    prewarmingKeys.remove(downloadKey)
                }
            }
        }

        private val dataSourceFactory =
            ResolvingDataSource.Factory(
                CacheDataSource
                    .Factory()
                    .setCache(playerCache)
                    .setUpstreamDataSourceFactory(
                        OkHttpDataSource.Factory(
                            mediaOkHttpClient,
                        ),
                    ).setCacheWriteDataSinkFactory(null),
            ) { dataSpec ->
                val downloadKey = dataSpec.key ?: error("No media id")
                val parsed = parseDownloadKey(downloadKey)
                val length = if (dataSpec.length >= 0) dataSpec.length else 1
                if (parsed.explicitQuality == null && playerCache.isCached(parsed.mediaId, dataSpec.position, length)) {
                    return@Factory dataSpec
                }
                val streamUrl =
                    runBlocking(Dispatchers.IO) {
                        resolveOrGetCachedStreamUrl(
                            mediaId = parsed.mediaId,
                            explicitQuality = parsed.explicitQuality,
                        )
                    }
                dataSpec.withUri(streamUrl.toUri())
            }

        val downloadNotificationHelper =
            DownloadNotificationHelper(context, ExoDownloadService.CHANNEL_ID)

        val downloadManager: DownloadManager =
            DownloadManager(
                context,
                databaseProvider,
                downloadCache,
                dataSourceFactory,
                downloadExecutor,
            ).apply {
                maxParallelDownloads = DEFAULT_MAX_PARALLEL_DOWNLOADS
                addListener(
                    object : DownloadManager.Listener {
                        override fun onDownloadChanged(
                            downloadManager: DownloadManager,
                            download: Download,
                            finalException: Exception?,
                        ) {
                            downloads.update { map ->
                                map.toMutableMap().apply {
                                    set(download.request.id, download)
                                }
                            }
                            prewarmDownloadUrl(download)
                        }

                        override fun onDownloadRemoved(
                            downloadManager: DownloadManager,
                            download: Download,
                        ) {
                            downloads.update { map -> map - download.request.id }
                        }
                    },
                )
            }

        init {
            downloadScope.launch {
                val result = mutableMapOf<String, Download>()
                downloadManager.downloadIndex.getDownloads().use { cursor ->
                    while (cursor.moveToNext()) {
                        result[cursor.download.request.id] = cursor.download
                    }
                }
                downloads.update { current -> result + current }
            }
            downloadScope.launch {
                var previousFingerprint: String? = null
                YouTube.authStateFlow
                    .map { it.fingerprint }
                    .distinctUntilChanged()
                    .collect { fingerprint ->
                        if (previousFingerprint != null && previousFingerprint != fingerprint) {
                            songUrlCache.clear()
                        }
                        previousFingerprint = fingerprint
                    }
            }
        }

        fun getDownload(songId: String): Flow<Download?> = downloads.map { it[songId] }

        private fun resolveDownloadAudioQuality(lowDataModeActive: Boolean): AudioQuality =
            if (lowDataModeActive) AudioQuality.LOW else audioQuality

        private fun buildSongUrlCacheKey(
            mediaId: String,
            requestedAudioQuality: AudioQuality,
        ): String = "$mediaId:${requestedAudioQuality.name}"

        private fun persistPlaybackMetadata(
            mediaId: String,
            playbackData: YTPlayerUtils.PlaybackData,
        ) {
            downloadScope.launch {
                runCatching {
                    val format = playbackData.format
                    val contentLength = format.contentLength ?: 0L
                    val resolvedCodecs =
                        format.mimeType
                            .substringAfter("codecs=", "")
                            .removeSurrounding("\"")
                            .substringBefore("\"")

                    database.query {
                        upsert(
                            FormatEntity(
                                id = mediaId,
                                itag = format.itag,
                                mimeType = format.mimeType.split(";")[0],
                                codecs = resolvedCodecs,
                                bitrate = format.bitrate,
                                sampleRate = format.audioSampleRate,
                                contentLength = contentLength,
                                loudnessDb = playbackData.audioConfig?.loudnessDb,
                                perceptualLoudnessDb = playbackData.audioConfig?.perceptualLoudnessDb,
                                playbackUrl = playbackData.playbackTracking?.videostatsPlaybackUrl?.baseUrl,
                            ),
                        )

                        val now = LocalDateTime.now()
                        val existing = getSongByIdBlocking(mediaId)?.song
                        val resolvedThumbnailUrl =
                            playbackData.videoDetails
                                ?.thumbnail
                                ?.thumbnails
                                ?.lastOrNull()
                                ?.url
                                ?.takeIf { it.isNotBlank() }

                        val updatedSong =
                            if (existing != null) {
                                existing.copy(
                                    thumbnailUrl = existing.thumbnailUrl?.takeIf { it.isNotBlank() } ?: resolvedThumbnailUrl,
                                    dateDownload = existing.dateDownload ?: now,
                                )
                            } else {
                                SongEntity(
                                    id = mediaId,
                                    title = playbackData.videoDetails?.title ?: "Unknown",
                                    duration = playbackData.videoDetails?.lengthSeconds?.toIntOrNull() ?: 0,
                                    thumbnailUrl = resolvedThumbnailUrl,
                                    dateDownload = now,
                                )
                            }

                        upsert(updatedSong)
                    }
                }
            }
        }

        companion object {
            private const val DEFAULT_MAX_PARALLEL_DOWNLOADS = 8
            private const val MAX_IDLE_DOWNLOAD_CONNECTIONS = 16
            private const val MAX_DOWNLOAD_HTTP_REQUESTS = 32
            private const val MAX_DOWNLOAD_HTTP_REQUESTS_PER_HOST = 12
            private const val MAX_PREWARM_CONCURRENCY = 4
            private const val MAX_PREWARM_QUEUE_BACKLOG = 24
            private const val DOWNLOAD_CONNECTION_KEEP_ALIVE_MINUTES = 5L
        }
    }
