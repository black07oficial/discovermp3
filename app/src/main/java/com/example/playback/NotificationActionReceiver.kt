package com.example.playback

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class NotificationActionReceiver : BroadcastReceiver() {
    companion object {
        // Simple bridge to forward player inputs
        var onActionReceived: ((String) -> Unit)? = null
    }

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        onActionReceived?.invoke(action)
    }
}
