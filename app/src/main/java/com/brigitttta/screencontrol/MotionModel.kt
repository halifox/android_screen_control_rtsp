package com.brigitttta.screencontrol

import android.os.Build
import android.view.MotionEvent
import java.io.Serializable

class MotionModel() : Serializable {
    companion object {
        private const val serialVersionUID = -1188549698363555384L
    }

    var action = 0
    var actionButton = 0
    var pointerCount = 0
    var pointerSet = mutableListOf<Pair<Float, Float>>()
    var buttonState = 0
    var metaState = 0
    var flags = 0
    var edgeFlags = 0
    var historySize = 0
    var downTime = 0L
    var deviceId = 0
    var source = 0
    var displayId = 0
    var id = 0

    var remoteHeight = 0
    var remoteWidth = 0

    constructor(event: MotionEvent, width: Int, height: Int) : this() {
        updataByMotionEvent(event)
        remoteWidth = width
        remoteHeight = height
    }

    fun updataByMotionEvent(event: MotionEvent) {
        action = event.action
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            actionButton = event.actionButton
        }
        pointerCount = event.pointerCount
        for (index in 0 until pointerCount) {
            val pointerId = event.getPointerId(index)
            val x = event.getX(pointerId)
            val y = event.getY(pointerId)
            pointerSet.add(index, Pair(x, y))
        }
        buttonState = event.buttonState
        metaState = event.metaState
        flags = event.flags
        edgeFlags = event.edgeFlags
        historySize = event.historySize
        downTime = event.downTime
        deviceId = event.deviceId
        source = event.source
//            displayId = event.getDisplayId()
//            id = event.getId()
    }
}