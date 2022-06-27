package com.brigitttta.screencontrol

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.addTextChangedListener
import com.brigitttta.screencontrol.databinding.ActivityMainBinding
import java.time.LocalTime

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {}.launch(arrayOf(Manifest.permission.RECORD_AUDIO))

        binding.etUrl.setText("rtsp://192.168.31.210:8554/simple")
        var activityResultLauncher = DisplayService.register(this, binding.etUrl.text.toString())
        binding.etUrl.addTextChangedListener {
            activityResultLauncher = DisplayService.register(this, it.toString())
        }
        binding.btnPush.setOnClickListener {
            DisplayService.start(this, activityResultLauncher)
        }
        binding.btnPull.setOnClickListener {
            VlcPlayActivity.start(this, binding.etUrl.text.toString())
        }
        Thread {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                while (true) {
                    runOnUiThread {
                        binding.tvTime.text = LocalTime.now().toString()
                    }
                    Thread.sleep(10)
                }
            }
        }.start()
    }

    override fun onDestroy() {
        super.onDestroy()
        DisplayService.stop(this)
    }
}