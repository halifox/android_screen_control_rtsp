package com.brigitttta.screencontrol

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.brigitttta.screencontrol.databinding.ActivityVlcVideoBinding
import org.videolan.libvlc.LibVLC
import org.videolan.libvlc.MediaPlayer
import org.videolan.libvlc.util.VLCVideoLayout

class VlcPlayActivity : AppCompatActivity() {

    private val mLibVLC by lazy { LibVLC(this, arrayListOf("-vvv", "--rtsp-tcp", "--live-caching=0", "--file-caching=0", "--network-caching=0")) }
    private val mMediaPlayer by lazy { MediaPlayer(mLibVLC) }
    private var uriString: String? = null
    private lateinit var binding: ActivityVlcVideoBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityVlcVideoBinding.inflate(layoutInflater)
        setContentView(binding.root)
        uriString = intent.getStringExtra(URL)
        mMediaPlayer.attachViews(binding.videoSurface, null, false, false)
        mMediaPlayer.videoScale = MediaPlayer.ScaleType.SURFACE_BEST_FIT
        mMediaPlayer.play(Uri.parse(uriString))
        mMediaPlayer.setEventListener {
            Log.d("mMediaPlayer", "Event: ${String.format("0x%x", it.type)}")
            when (it.type) {
                MediaPlayer.Event.Opening -> {}
                MediaPlayer.Event.Buffering -> {}
                MediaPlayer.Event.Playing -> {}
                MediaPlayer.Event.Paused -> {}
                MediaPlayer.Event.Stopped -> {}
                MediaPlayer.Event.Vout -> {}
                MediaPlayer.Event.EndReached -> {
                    AlertDialog.Builder(this)
                            .setTitle("流已关闭")
                            .setNegativeButton("确定") { _, _ ->
                                finish()
                            }
                            .create()
                            .show()
                }
                MediaPlayer.Event.EncounteredError -> {
                    AlertDialog.Builder(this)
                            .setTitle("播放出现错误,请检查URL或者网络.")
                            .setPositiveButton("重试") { _, _ ->
                                mMediaPlayer.stop()
                                mMediaPlayer.play(Uri.parse(uriString))
                            }
                            .setNegativeButton("退出") { _, _ ->
                                finish()
                            }
                            .create()
                            .show()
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