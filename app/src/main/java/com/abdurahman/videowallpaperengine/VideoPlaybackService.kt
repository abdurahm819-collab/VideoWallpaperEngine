package com.abdurahman.videowallpaperengine

import android.app.Service
import android.content.Intent
import android.net.Uri
import android.os.Binder
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.view.Surface
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer

/** Plays a selected video into the host launcher's Surface. */
class VideoPlaybackService : Service() {
    private val mainHandler = Handler(Looper.getMainLooper())
    private var player: ExoPlayer? = null
    private var selectedUri: String? = null
    private var playbackEnabled = false
    private var attachedSurface: Surface? = null

    private fun isAllowedCaller(): Boolean {
        val packages = packageManager.getPackagesForUid(Binder.getCallingUid()) ?: return false
        return packages.any { it == "app.lawnchair" || it.startsWith("app.lawnchair.") }
    }

    private fun enforceCaller() {
        check(isAllowedCaller()) { "Only Lawnchair may control this service" }
    }

    private val binder = object : IVideoWallpaperEngine.Stub() {
        override fun attachSurface(surface: Surface) {
            enforceCaller()
            mainHandler.post {
                attachedSurface = surface
                ensurePlayer().setVideoSurface(surface)
                updatePlayback()
            }
        }

        override fun clearSurface() {
            enforceCaller()
            mainHandler.post {
                player?.setVideoSurface(null)
                attachedSurface = null
                updatePlayback()
            }
        }

        override fun setVideoUri(uri: String) {
            enforceCaller()
            mainHandler.post {
                selectedUri = uri
                ensurePlayer().apply {
                    setMediaItem(MediaItem.fromUri(Uri.parse(uri)))
                    prepare()
                }
                updatePlayback()
            }
        }

        override fun setPlaybackEnabled(enabled: Boolean) {
            enforceCaller()
            mainHandler.post {
                playbackEnabled = enabled
                updatePlayback()
            }
        }

        override fun getSelectedUri(): String? {
            enforceCaller()
            return selectedUri
        }
    }

    private fun ensurePlayer(): ExoPlayer = player ?: ExoPlayer.Builder(this).build().also {
        it.repeatMode = Player.REPEAT_MODE_ONE
        it.volume = 0f
        it.playWhenReady = false
        player = it
    }

    private fun updatePlayback() {
        val exo = player ?: return
        val shouldPlay = playbackEnabled && attachedSurface?.isValid == true && selectedUri != null
        exo.volume = 0f
        exo.playWhenReady = shouldPlay
        if (!shouldPlay) exo.pause()
    }

    override fun onBind(intent: Intent?): IBinder = binder

    override fun onDestroy() {
        player?.release()
        player = null
        attachedSurface = null
        super.onDestroy()
    }
}
