package com.auvalys.music.feature.wotaku

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.media3.common.AudioAttributes
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.auvalys.music.R

/** Plays one member's live stream. Taking audio focus pauses the music while it is open. */
class LiveActivity : ComponentActivity() {
    private var player: ExoPlayer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val url = intent.getStringExtra(URL)
        if (url == null) {
            finish()
            return
        }
        title = intent.getStringExtra(NAME)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        val exo = ExoPlayer.Builder(this).setAudioAttributes(AudioAttributes.DEFAULT, true).build()
        exo.addListener(
            object : Player.Listener {
                override fun onPlayerError(error: PlaybackException) {
                    Toast.makeText(this@LiveActivity, R.string.wk_live_error, Toast.LENGTH_LONG).show()
                }
            },
        )
        exo.setMediaItem(MediaItem.fromUri(url))
        exo.prepare()
        exo.playWhenReady = true
        player = exo
        setContentView(PlayerView(this).apply { this.player = exo })
    }

    override fun onStop() {
        super.onStop()
        player?.pause()
    }

    override fun onDestroy() {
        player?.release()
        player = null
        super.onDestroy()
    }

    companion object {
        private const val URL = "url"
        private const val NAME = "name"

        fun open(context: Context, url: String, name: String) {
            context.startActivity(Intent(context, LiveActivity::class.java).putExtra(URL, url).putExtra(NAME, name))
        }
    }
}
