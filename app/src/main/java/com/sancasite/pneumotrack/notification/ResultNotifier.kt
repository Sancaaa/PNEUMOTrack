package com.sancasite.pneumotrack.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.sancasite.pneumotrack.MainActivity
import com.sancasite.pneumotrack.R

/**
 * Posts local notifications when a background analysis finishes. Fired by the
 * worker itself (not the UI) so it still reaches the user if the app was killed.
 */
object ResultNotifier {

    const val CHANNEL_ID = "upload_results"
    const val EXTRA_RECORDING_ID = "recordingId"

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.notif_channel_results),
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply { description = context.getString(R.string.notif_channel_results_desc) }
            context.getSystemService(NotificationManager::class.java)
                ?.createNotificationChannel(channel)
        }
    }

    fun notifySuccess(context: Context, recordingId: String, isPneumonia: Boolean) {
        val title = context.getString(R.string.notif_result_ready_title)
        val text = context.getString(
            if (isPneumonia) R.string.notif_result_pneumonia else R.string.notif_result_clear
        )
        post(context, recordingId, title, text)
    }

    fun notifyFailure(context: Context, recordingId: String) {
        post(
            context,
            recordingId,
            context.getString(R.string.notif_result_failed_title),
            context.getString(R.string.notif_result_failed_text)
        )
    }

    private fun post(context: Context, recordingId: String, title: String, text: String) {
        if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) return

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_RECORDING_ID, recordingId)
        }
        val pending = PendingIntent.getActivity(
            context,
            recordingId.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(text)
            .setAutoCancel(true)
            .setContentIntent(pending)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()

        runCatching {
            NotificationManagerCompat.from(context)
                .notify(recordingId.hashCode(), notification)
        }
    }
}
