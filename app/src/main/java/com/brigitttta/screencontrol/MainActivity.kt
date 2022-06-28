package com.brigitttta.screencontrol

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.brigitttta.screencontrol.databinding.ActivityMainBinding
import java.io.ObjectInputStream
import java.net.ServerSocket
import java.time.LocalTime

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {}.launch(arrayOf(Manifest.permission.RECORD_AUDIO))

        binding.etUrl.setText("rtsp://192.168.31.210:8554/simple")
        val externalServiceLauncher = DisplayExternalService.register(this) { binding.etUrl.text.toString() }
        val builtInServiceLauncher = DisplayBuiltInService.register(this) { binding.etUrl.text.toString() }
        binding.btnPushExternal.setOnClickListener {
            DisplayExternalService.start(this, externalServiceLauncher)
        }
        binding.btnPushBuiltin.setOnClickListener {
            DisplayBuiltInService.start(this, builtInServiceLauncher)
        }
        binding.btnPushStop.setOnClickListener {
            DisplayExternalService.stop(this)
            DisplayBuiltInService.stop(this)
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
        Thread {
            val serverSocket = ServerSocket(8555)
            val socket = serverSocket.accept()
            val objectInputStream = ObjectInputStream(socket.getInputStream())
            while (true) {
                val readObject = objectInputStream.readObject()
                val motionModel = readObject as? MotionModel
            }
        }.start()
    }

    override fun onDestroy() {
        super.onDestroy()
        DisplayExternalService.stop(this)
        DisplayBuiltInService.stop(this)
    }
}