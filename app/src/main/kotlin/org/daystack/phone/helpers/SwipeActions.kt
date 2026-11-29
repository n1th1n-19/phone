package org.daystack.phone.helpers

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import org.daystack.commons.extensions.launchSendSMSIntent
import org.daystack.commons.extensions.toast
import org.daystack.phone.R
import org.daystack.phone.extensions.startCallWithConfirmationCheck

/** What a swipe on a Home card does. Stored as an int in Config. */
object SwipeActions {
    const val NONE = 0
    const val CALL = 1
    const val SMS = 2
    const val WHATSAPP = 3
    const val TELEGRAM = 4

    val all = listOf(CALL, SMS, WHATSAPP, TELEGRAM, NONE)

    fun label(action: Int) = when (action) {
        CALL -> R.string.swipe_action_call
        SMS -> R.string.swipe_action_sms
        WHATSAPP -> R.string.swipe_action_whatsapp
        TELEGRAM -> R.string.swipe_action_telegram
        else -> R.string.swipe_action_none
    }

    fun perform(activity: Activity, action: Int, number: String, name: String) {
        val digits = number.filter(Char::isDigit)
        when (action) {
            CALL -> (activity as? org.daystack.phone.activities.SimpleActivity)?.startCallWithConfirmationCheck(number, name)
            SMS -> activity.launchSendSMSIntent(number)
            WHATSAPP -> openApp(activity, Uri.parse("https://wa.me/$digits"), "com.whatsapp", "com.whatsapp.w4b", R.string.swipe_app_missing_whatsapp)
            TELEGRAM -> openApp(activity, Uri.parse("tg://resolve?phone=$digits"), "org.telegram.messenger", "org.telegram.messenger.web", R.string.swipe_app_missing_telegram)
        }
    }

    // Package visibility on Android 11+ hides other apps from resolveActivity, so just try and catch.
    private fun openApp(activity: Activity, uri: Uri, pkg: String, altPkg: String, missing: Int) {
        for (p in listOf(pkg, altPkg)) {
            try {
                activity.startActivity(Intent(Intent.ACTION_VIEW, uri).setPackage(p))
                return
            } catch (_: ActivityNotFoundException) {
            }
        }
        activity.toast(missing)
    }
}
