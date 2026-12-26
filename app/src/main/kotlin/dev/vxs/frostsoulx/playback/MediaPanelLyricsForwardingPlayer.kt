/*
 * ArchiveTune (2026)
 * © Rukamori — github.com/rukamori
 * GPL-3.0 License | Contributors: see git history
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */
package dev.vxs.frostsoulx.playback

import android.os.Handler
import android.os.Looper
import androidx.media3.common.FlagSet
import androidx.media3.common.ForwardingPlayer
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import dev.vxs.frostsoulx.lyrics.core.LyricsSyncState
import java.util.concurrent.CopyOnWriteArrayList

/**
 * Lightweight [ForwardingPlayer] passed exclusively to Media3's [androidx.media3.session.MediaLibrarySession].
 *
 * When enabled and playing with an active synced lyric line, exposes that lyric as the platform
 * media panel title (`title` / `displayTitle`) and moves `Song • Artist` into `artist` / `subtitle`,
 * matching QQ Music's live media-panel lyrics on Android 13–17 without mutating the underlying
 * ExoPlayer metadata used by queue, history, downloads, or scrobbling.
 */
@UnstableApi
internal class MediaPanelLyricsForwardingPlayer(
    private val rawPlayer: Player,
) : ForwardingPlayer(rawPlayer) {
    private val mainHandler = Handler(rawPlayer.applicationLooper)
    private val directListeners = CopyOnWriteArrayList<Player.Listener>()
    private val metadataEvents = Player.Events(
        FlagSet.Builder().add(Player.EVENT_MEDIA_METADATA_CHANGED).build(),
    )

    @Volatile
    private var enabled = false

    @Volatile
    private var activeLyric = ""

    @Volatile
    private var lastMediaItemId: String? = rawPlayer.currentMediaItem?.mediaId

    private var lastEmittedKey: String = ""

    private val stateObserver = object : Player.Listener {
        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
            val newId = mediaItem?.mediaId
            if (newId != lastMediaItemId) {
                lastMediaItemId = newId
                activeLyric = ""
                notifyIfEffectiveMetadataChanged(force = true)
            }
        }

        override fun onIsPlayingChanged(isPlaying: Boolean) {
            notifyIfEffectiveMetadataChanged(force = false)
        }

        override fun onMediaMetadataChanged(mediaMetadata: MediaMetadata) {
            if (enabled && rawPlayer.isPlaying && activeLyric.isNotBlank()) {
                notifyIfEffectiveMetadataChanged(force = true)
            }
        }
    }

    init {
        rawPlayer.addListener(stateObserver)
    }

    fun setEnabled(isEnabled: Boolean) {
        if (enabled == isEnabled) return
        enabled = isEnabled
        notifyIfEffectiveMetadataChanged(force = true)
    }

    fun updateLyricState(state: LyricsSyncState): Boolean {
        val nextLyric = state.currentLine?.text?.trim().orEmpty()
        if (nextLyric == activeLyric) return false
        activeLyric = nextLyric
        if (!enabled) return false
        return notifyIfEffectiveMetadataChanged(force = false)
    }

    fun release() {
        rawPlayer.removeListener(stateObserver)
        directListeners.clear()
    }

    override fun getMediaMetadata(): MediaMetadata =
        buildEffectiveMetadata(rawMediaMetadata())

    override fun addListener(listener: Player.Listener) {
        directListeners.addIfAbsent(listener)
        super.addListener(listener)
    }

    override fun removeListener(listener: Player.Listener) {
        directListeners.remove(listener)
        super.removeListener(listener)
    }

    private fun rawMediaMetadata(): MediaMetadata = super.getMediaMetadata()

    private fun buildEffectiveMetadata(base: MediaMetadata): MediaMetadata {
        val lyric = activeLyric
        if (!enabled || !rawPlayer.isPlaying || lyric.isBlank()) {
            return base
        }
        val realTitle = base.displayTitle?.toString()?.trim()?.takeIf { it.isNotEmpty() }
            ?: base.title?.toString()?.trim().orEmpty()
        val realArtist = base.artist?.toString()?.trim().orEmpty()
        val subtitle =
            listOf(realTitle, realArtist)
                .filter { it.isNotEmpty() }
                .joinToString(" • ")
                .ifBlank { base.subtitle?.toString().orEmpty() }
        return base
            .buildUpon()
            .setTitle(lyric)
            .setDisplayTitle(lyric)
            .setArtist(subtitle)
            .setSubtitle(subtitle)
            .build()
    }

    private fun notifyIfEffectiveMetadataChanged(force: Boolean): Boolean {
        val emit = Runnable {
            val effective = buildEffectiveMetadata(rawMediaMetadata())
            val key = "${effective.title}\u0000${effective.artist}\u0000${effective.displayTitle}"
            if (!force && key == lastEmittedKey) return@Runnable
            lastEmittedKey = key
            for (listener in directListeners) {
                listener.onMediaMetadataChanged(effective)
                listener.onEvents(this@MediaPanelLyricsForwardingPlayer, metadataEvents)
            }
        }
        return if (Looper.myLooper() == rawPlayer.applicationLooper) {
            val previousKey = lastEmittedKey
            emit.run()
            lastEmittedKey != previousKey || force
        } else {
            mainHandler.post(emit)
            true
        }
    }
}
