package com.abdurahman.videowallpaperengine

import android.app.Activity
import android.content.ComponentName
import android.content.Intent
import android.content.ServiceConnection
import android.net.Uri
import android.os.Bundle
import android.os.IBinder
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    private var engine: IVideoWallpaperEngine? = null
    private lateinit var status: TextView

    private val connection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            engine = IVideoWallpaperEngine.Stub.asInterface(service)
            status.text = "Engine ready. Install the matching Lawnchair build to show the video on the home screen."
            getSharedPreferences(PREFS, MODE_PRIVATE).getString(KEY_URI, null)?.let {
                engine?.setVideoUri(it)
            }
        }
        override fun onServiceDisconnected(name: ComponentName?) {
            engine = null
            status.text = "Engine disconnected."
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 48, 32, 32)
        }
        status = TextView(this).apply {
            text = "Choose a video. Playback is controlled by Lawnchair."
            textSize = 16f
        }
        val choose = Button(this).apply {
            text = "Choose video"
            setOnClickListener {
                val picker = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                    addCategory(Intent.CATEGORY_OPENABLE)
                    type = "video/*"
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
                }
                @Suppress("DEPRECATION")
                startActivityForResult(picker, PICK_VIDEO)
            }
        }
        layout.addView(status)
        layout.addView(choose)
        setContentView(layout)
        bindService(Intent(this, VideoPlaybackService::class.java), connection, BIND_AUTO_CREATE)
    }

    @Deprecated("Use of legacy result API keeps the app dependency-light")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != PICK_VIDEO || resultCode != RESULT_OK) return
        val uri: Uri = data?.data ?: return
        try {
            contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            getSharedPreferences(PREFS, MODE_PRIVATE).edit().putString(KEY_URI, uri.toString()).apply()
            engine?.setVideoUri(uri.toString())
            status.text = "Video selected. Waiting for Lawnchair background integration."
        } catch (_: SecurityException) {
            status.text = "Could not keep access to that video. Please choose it again."
        }
    }

    override fun onDestroy() {
        if (::status.isInitialized) {
            try { unbindService(connection) } catch (_: IllegalArgumentException) { }
        }
        super.onDestroy()
    }

    companion object {
        private const val PICK_VIDEO = 4102
        private const val PREFS = "video_wallpaper"
        private const val KEY_URI = "selected_uri"
    }
}
