package com.ade.bandnav

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import androidx.core.app.NotificationCompat

class MapsNavListener : NotificationListenerService() {

    private val CHANNEL_ID = "band_nav_channel"
    private var lastContent = ""

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        if (sbn.packageName != "com.google.android.apps.maps") return

        val extras = sbn.notification.extras
        val title = extras.getString("android.title") ?: ""
        val text = extras.getString("android.text") ?: ""
        val fullText = "$title $text".lowercase()

        if (fullText == lastContent) return
        lastContent = fullText

        val (arahLabel, arrowArt) = when {
            fullText.contains("kanan") || fullText.contains("right") -> {
                "KANAN" to """
                    ⬜⬜⬜🟨⬜⬜
                    ⬜⬜⬜🟨🟨⬜
                    🟦🟦🟦🟨🟨🟨
                    🟦🟦🟦🟨🟨🟨
                    ⬜⬜⬜🟨🟨⬜
                    ⬜⬜⬜🟨⬜⬜
                """.trimIndent()
            }
            fullText.contains("kiri") || fullText.contains("left") -> {
                "KIRI" to """
                    ⬜⬜🟨⬜⬜⬜
                    ⬜🟨🟨⬜⬜⬜
                    🟨🟨🟨🟦🟦🟦
                    🟨🟨🟨🟦🟦🟦
                    ⬜🟨🟨⬜⬜⬜
                    ⬜⬜🟨⬜⬜⬜
                """.trimIndent()
            }
            fullText.contains("lurus") || fullText.contains("straight") -> {
                "LURUS" to """
                    ⬜⬜🟨🟨⬜⬜
                    ⬜🟨🟨🟨🟨⬜
                    🟨🟨🟨🟨🟨🟨
                    ⬜⬜🟦🟦⬜⬜
                    ⬜⬜🟦🟦⬜⬜
                    ⬜⬜🟦🟦⬜⬜
                """.trimIndent()
            }
            fullText.contains("putar balik") || fullText.contains("u-turn") -> {
                "PUTAR BALIK" to """
                    ⬜🟦🟦🟦🟦⬜
                    ⬜🟦⬜⬜🟦⬜
                    🟨🟨🟨⬜🟦⬜
                    ⬜🟨⬜⬜🟦⬜
                    ⬜⬜⬜⬜🟦⬜
                """.trimIndent()
            }
            else -> return
        }

        val header = if (title.isNotBlank()) "$title • $arahLabel" else arahLabel
        val body = "$arrowArt\n$text"
        sendToBand(header, body)
    }

    private fun sendToBand(title: String, body: String) {
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Band Navigation",
                NotificationManager.IMPORTANCE_HIGH
            )
            manager.createNotificationChannel(channel)
        }

        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_menu_directions)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setOnlyAlertOnce(false)
            .build()

        manager.notify(1001, notification)
    }
}
