/*
 * Copyright (C) 2021 pedroSG94.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.brigitttta.screencontrol

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.IBinder
import androidx.activity.result.ActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.NotificationCompat
import androidx.core.content.getSystemService
import com.blankj.utilcode.util.ScreenUtils
import com.pedro.rtplibrary.rtsp.RtspDisplay
import com.pedro.rtsp.utils.ConnectCheckerRtsp


/**
 * Basic RTMP/RTSP service streaming implementation with camera2
 */
class DisplayService : Service() {
    companion object {
        const val DATA = "DATA"

        @JvmStatic
        fun start(context: AppCompatActivity) {
            val mediaProjectionManager = context.getSystemService<MediaProjectionManager>()
            context.registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { it: ActivityResult ->
                val intent = Intent(context, DisplayService::class.java)
                intent.putExtra(DATA, it)
                context.startService(intent)
            }.launch(mediaProjectionManager?.createScreenCaptureIntent())
        }

        @JvmStatic
        fun stop(context: AppCompatActivity) {
            context.stopService(Intent(context, DisplayService::class.java))
        }
    }

    private val notificationManager by lazy { getSystemService<NotificationManager>() }
    private val rtspDisplay by lazy { RtspDisplay(baseContext, true, checkerRtsp) }
    private val channelId = "channelId"


    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val result = intent?.getParcelableExtra<ActivityResult>(DATA)
        result!!
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(channelId, channelId, NotificationManager.IMPORTANCE_LOW)
            notificationManager?.createNotificationChannel(channel)
        }
        val notification = NotificationCompat.Builder(this, channelId)
                .setSmallIcon(R.drawable.ic_baseline_notifications_24)
                .setSilent(true)
                .setOngoing(false)
                .build()
        startForeground(1, notification)

        rtspDisplay.glInterface?.setForceRender(true)
        rtspDisplay.setIntentResult(result.resultCode, result.data)
        rtspDisplay.prepareVideo(ScreenUtils.getAppScreenWidth(), ScreenUtils.getAppScreenHeight(), 60, 1024 * 1024, 0, ScreenUtils.getScreenDensityDpi())
        rtspDisplay.prepareAudio()
        rtspDisplay.startStream("rtsp://192.168.31.210:8554/simple")
        return super.onStartCommand(intent, flags, startId)
    }


    private val checkerRtsp = object : ConnectCheckerRtsp {
        override fun onAuthErrorRtsp() {
        }

        override fun onAuthSuccessRtsp() {
        }

        override fun onConnectionFailedRtsp(reason: String) {
        }

        override fun onConnectionStartedRtsp(rtspUrl: String) {
        }

        override fun onConnectionSuccessRtsp() {
        }

        override fun onDisconnectRtsp() {
        }

        override fun onNewBitrateRtsp(bitrate: Long) {
        }
    }


    override fun onDestroy() {
        super.onDestroy()
        rtspDisplay.stopStream()
        stopForeground(true)
    }

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }


}