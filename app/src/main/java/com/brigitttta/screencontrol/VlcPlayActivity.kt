package com.brigitttta.screencontrol

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.View
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.brigitttta.screencontrol.databinding.ActivityVlcVideoBinding
import org.videolan.libvlc.LibVLC
import org.videolan.libvlc.MediaPlayer
import org.videolan.libvlc.util.VLCVideoLayout
import java.io.ObjectOutputStream
import java.net.Socket

class VlcPlayActivity : AppCompatActivity() {

    private val mLibVLC by lazy { LibVLC(this, arrayListOf("-vvv", "--rtsp-tcp", "--live-caching=0", "--file-caching=0", "--network-caching=0")) }
    private val mMediaPlayer by lazy { MediaPlayer(mLibVLC) }
    private var uri = Uri.EMPTY
    private lateinit var binding: ActivityVlcVideoBinding

    @SuppressLint("ClickableViewAccessibility")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityVlcVideoBinding.inflate(layoutInflater)
        setContentView(binding.root)
        val uriString = intent.getStringExtra(URL)
        uri = Uri.parse(uriString)
        mMediaPlayer.attachViews(binding.videoSurface, null, false, false)
        mMediaPlayer.videoScale = MediaPlayer.ScaleType.SURFACE_BEST_FIT
        mMediaPlayer.play(uri)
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
                                mMediaPlayer.play(uri)
                            }
                            .setNegativeButton("退出") { _, _ ->
                                finish()
                            }
                            .create()
                            .show()
                }
            }
        }

        Thread {
            val socket = Socket(uri.host, 8555)
            val outputStream = ObjectOutputStream(socket.getOutputStream())
            Looper.prepare()
            val handler = Handler()
            binding.videoSurface.setOnTouchListener(View.OnTouchListener { v, event ->
                handler.post {
                    val model = MotionModel(event, v.width, v.height)
                    outputStream.writeObject(model)
                    outputStream.flush()
                }
                return@OnTouchListener true
            })
            Looper.loop()
        }.start()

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