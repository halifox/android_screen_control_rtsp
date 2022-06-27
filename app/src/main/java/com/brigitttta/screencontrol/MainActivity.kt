package com.brigitttta.screencontrol

import android.Manifest
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.brigitttta.screencontrol.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {}.launch(
                arrayOf(
                        Manifest.permission.RECORD_AUDIO,
                        Manifest.permission.CAMERA,
                        Manifest.permission.WRITE_EXTERNAL_STORAGE
                )
        )
        binding.btnPush.setOnClickListener {
            DisplayService.start(this)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        DisplayService.stop(this)
    }
}