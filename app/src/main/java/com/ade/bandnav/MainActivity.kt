package com.ade.bandnav

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 64, 48, 48)
        }

        val info = TextView(this).apply {
            text = "1. Berikan izin Notifikasi\n2. Aktifkan 'BandNav Maps Listener' di Akses Notifikasi\n3. Aktifkan notifikasi BandNav di Huawei Health"
            textSize = 16f
            setPadding(0, 0, 0, 32)
        }

        val btnNotif = Button(this).apply {
            text = "1. Izinkan Notifikasi (Android 13+)"
            setOnClickListener {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                        ActivityCompat.requestPermissions(this@MainActivity, arrayOf(Manifest.permission.POST_NOTIFICATIONS), 101)
                    }
                }
            }
        }

        val btnAccess = Button(this).apply {
            text = "2. Buka Akses Notifikasi"
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
            }
        }

        layout.addView(info)
        layout.addView(btnNotif)
        layout.addView(btnAccess)
        setContentView(layout)
    }
}
