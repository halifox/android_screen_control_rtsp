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

import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.media.projection.MediaProjectionManager
import android.os.IBinder
import androidx.activity.result.ActivityResult
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationChannelGroupCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.getSystemService
import com.blankj.utilcode.util.ScreenUtils
import com.pedro.rtplibrary.rtsp.RtspDisplay
import com.pedro.rtsp.utils.ConnectCheckerRtsp


/**
 * Basic RTMP/RTSP service streaming implementation with camera2
 */
class DisplayService : Service() {
    companion object {
        private const val DATA = "DATA"
        private const val URL = "URL"

        @JvmStatic
        fun register(context: AppCompatActivity, url: String): ActivityResultLauncher<Intent> {
            val registerForActivityResult = context.registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
                val intent = Intent(context, DisplayService::class.java)
                intent.putExtra(DATA, result)
                intent.putExtra(URL, url)
                context.startService(intent)
            }
            return registerForActivityResult
        }

        @JvmStatic
        fun start(context: AppCompatActivity, registerForActivityResult: ActivityResultLauncher<Intent>) {
            val mediaProjectionManager = context.getSystemService<MediaProjectionManager>()
            registerForActivityResult.launch(mediaProjectionManager?.createScreenCaptureIntent())
        }

        @JvmStatic
        fun stop(context: AppCompatActivity) {
            context.stopService(Intent(context, DisplayService::class.java))
        }
    }

    private val notificationManager by lazy { getSystemService<NotificationManager>() }
    private val rtspDisplay by lazy { RtspDisplay(baseContext, true, checkerRtsp) }
    private val groupId = "groupId"
    private val channelId = "channelId"


    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val result = intent?.getParcelableExtra<ActivityResult>(DATA)
        val url = intent?.getStringExtra(URL)
        result!!

        val notificationManager = NotificationManagerCompat.from(this)
        val notificationChannelGroup = NotificationChannelGroupCompat.Builder(groupId)
                .setName("music group")
                .setDescription("music group description")
                .build()
        notificationManager.createNotificationChannelGroup(notificationChannelGroup)
        val notificationChannel = NotificationChannelCompat.Builder(channelId, 2)
                .setName("music channel")
                .setDescription("music channel description")
                .setGroup(groupId)
                .build()
        notificationManager.createNotificationChannelsCompat(mutableListOf(notificationChannel))
        val notification = NotificationCompat.Builder(this, channelId)
                .setSmallIcon(R.drawable.ic_baseline_notifications_24)
                .setSilent(true)
                .setOngoing(false)
                .build()
        startForeground(1, notification)

        rtspDisplay.glInterface?.setForceRender(true)
        rtspDisplay.setIntentResult(result.resultCode, result.data)
        rtspDisplay.prepareVideo(ScreenUtils.getAppScreenWidth(), ScreenUtils.getAppScreenHeight(), 60, 1024 * 1024, 0, ScreenUtils.getScreenDensityDpi())
//        rtspDisplay.prepareAudio()
        rtspDisplay.startStream(url)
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