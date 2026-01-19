package com.aayushKumarDev.fitlife.util

import android.content.Context
import android.content.Intent
import android.net.Uri

/**
 * Helper class for SMS-related functionality.
 */
object SmsHelper {

    /**
     * Opens the default SMS app with pre-filled message.
     *
     * @param context Android context
     * @param message The message to pre-fill
     * @param phoneNumber Optional phone number to send to
     */
    fun sendSms(context: Context, message: String, phoneNumber: String? = null) {
        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("smsto:${phoneNumber ?: ""}")
            putExtra("sms_body", message)
        }

        if (intent.resolveActivity(context.packageManager) != null) {
            context.startActivity(intent)
        }
    }

    /**
     * Opens a share sheet to share content via any app.
     *
     * @param context Android context
     * @param text The text to share
     * @param title The title for the share sheet
     */
    fun shareText(context: Context, text: String, title: String = "Share") {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }

        context.startActivity(Intent.createChooser(intent, title))
    }
}
