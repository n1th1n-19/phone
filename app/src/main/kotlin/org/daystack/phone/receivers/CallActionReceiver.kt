package org.daystack.phone.receivers

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import org.daystack.phone.activities.CallActivity
import org.daystack.phone.helpers.ACCEPT_CALL
import org.daystack.phone.helpers.CallManager
import org.daystack.commons.extensions.telecomManager
import org.daystack.phone.helpers.DECLINE_CALL
import org.daystack.phone.helpers.SILENCE_CALL

class CallActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            ACCEPT_CALL -> {
                context.startActivity(CallActivity.getStartIntent(context))
                CallManager.accept()
            }

            DECLINE_CALL -> CallManager.reject()
            SILENCE_CALL -> context.telecomManager.silenceRinger()
        }
    }
}
