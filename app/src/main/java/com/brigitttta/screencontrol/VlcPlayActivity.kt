package com.brigitttta.screencontrol

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import org.videolan.libvlc.LibVLC
import org.videolan.libvlc.MediaPlayer
import org.videolan.libvlc.util.VLCVideoLayout

class VlcPlayActivity : AppCompatActivity() {
    private val mLibVLC by lazy { LibVLC(this, arrayListOf("-vvv", "--rtsp-tcp", "--live-caching=0", "--file-caching=0", "--network-caching=0")) }
    private val mMediaPlayer by lazy { MediaPlayer(mLibVLC) }
    private var uriString: String? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_vlc_video)
        uriString = intent.getStringExtra(URL)
        val mVideoLayout = findViewById<VLCVideoLayout>(R.id.video_surface)
//        mVideoLayout.visibility = View.INVISIBLE
        mMediaPlayer.attachViews(mVideoLayout, null, false, false)
        mMediaPlayer.videoScale = MediaPlayer.ScaleType.SURFACE_BEST_FIT
        mMediaPlayer.play(Uri.parse(uriString))
        mMediaPlayer.setEventListener {
            Log.d("mMediaPlayer", "Event: ${String.format("0x%x", it.type)}")
            when (it.type) {
                MediaPlayer.Event.Opening -> {}
                MediaPlayer.Event.Buffering -> {}
                MediaPlayer.Event.Playing -> {}
                MediaPlayer.Event.Paused -> {}
                MediaPlayer.Event.Stopped -> {
                    Toast.makeText(this, "播放已停止", Toast.LENGTH_LONG).show()
                }
                MediaPlayer.Event.Vout -> {}
                MediaPlayer.Event.EndReached -> {
                    Toast.makeText(this, "播放完成", Toast.LENGTH_LONG).show()
                }
                MediaPlayer.Event.EncounteredError -> {
                    Toast.makeText(this, "播放出现错误,请检查URL或者网络.", Toast.LENGTH_LONG).show()
                }
            }
        }
    }


    override fun onRestart() {
        super.onRestart()
        val mVideoLayout = findViewById<VLCVideoLayout>(R.id.video_surface)
        mMediaPlayer.attachViews(mVideoLayout, null, false, false)
        mMediaPlayer.play()
    }

    override fun onStop() {
        mMediaPlayer.vlcVout.detachViews()
        mMediaPlayer.pause()
        super.onStop()
    }

    override fun onDestroy() {
        mMediaPlayer.stop()
        mMediaPlayer.release()
        super.onDestroy()
    }

    companion object {
        private const val URL = "URL"

        @JvmStatic
        fun start(context: Context, url: String) {
            val starter = Intent(context, VlcPlayActivity::class.java)
                    .putExtra(URL, url)
            context.startActivity(starter)
        }
    }
}