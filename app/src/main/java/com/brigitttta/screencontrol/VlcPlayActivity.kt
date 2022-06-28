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
import org.videolan.libvlc.Media
import org.videolan.libvlc.MediaPlayer
import org.videolan.libvlc.util.VLCVideoLayout
import java.io.ObjectOutputStream
import java.net.Socket

class VlcPlayActivity : AppCompatActivity() {
    private val options = arrayListOf("--file-caching=2000", "-vvv")

    //    private val options = arrayListOf("-vvv", "--live-caching=0", "--file-caching=0", "--network-caching=0", "--drop-late-frames", "--skip-frames")
//    private val options = arrayListOf("--file-caching=150", "--network-caching=150", "--clock-jitter=0", "--live-caching=150", "--clock-synchro=0", "-vvv", "--drop-late-frames", "--skip-frames")
    private val mLibVLC by lazy { LibVLC(this, options) }
    private val mMediaPlayer by lazy { MediaPlayer(mLibVLC) }
    private lateinit var binding: ActivityVlcVideoBinding

    @SuppressLint("ClickableViewAccessibility")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityVlcVideoBinding.inflate(layoutInflater)
        setContentView(binding.root)
        val uriString = intent.getStringExtra(URL)
        val uri = Uri.parse(uriString)
        val media = Media(mLibVLC, uri).apply {
            //编码压缩需要时间，到了显示端，解码又需要时间
            setHWDecoderEnabled(true, false)
            addOption(":network-caching=150")
            addOption(":clock-jitter=0")
            addOption(":clock-synchro=0")
        }
        mMediaPlayer.attachViews(binding.videoSurface, null, false, false)
        mMediaPlayer.videoScale = MediaPlayer.ScaleType.SURFACE_BEST_FIT
        mMediaPlayer.media = media
        mMediaPlayer.play()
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
                                mMediaPlayer.play()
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
            runCatching {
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
            }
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