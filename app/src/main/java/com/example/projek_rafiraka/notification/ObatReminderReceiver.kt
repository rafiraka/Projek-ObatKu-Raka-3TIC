package com.example.projek_rafiraka.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.projek_rafiraka.MainActivity
import com.example.projek_rafiraka.R

class ObatReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val namaObat = intent.getStringExtra("nama_obat") ?: "Obat"
        val dosis = intent.getStringExtra("dosis") ?: ""
        val anjuran = intent.getStringExtra("anjuran") ?: ""
        val jam = intent.getStringExtra("jam") ?: ""
        val notifId = intent.getIntExtra("notif_id", System.currentTimeMillis().toInt())

        tampilkanNotifikasi(context, notifId, namaObat, dosis, anjuran, jam)

        // Jadwalkan ulang otomatis untuk jam yang sama besok hari
        if (jam.contains(":")) {
            AlarmHelper.jadwalkanAlarmTunggal(context, namaObat, dosis, anjuran, jam, besok = true)
        }
    }

    private fun tampilkanNotifikasi(
        context: Context,
        notifId: Int,
        namaObat: String,
        dosis: String,
        anjuran: String,
        jam: String
    ) {
        val channelId = "obatku_reminder_channel"
        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Pengingat Minum Obat",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifikasi pengingat jadwal minum obat harian ObatKu"
                enableVibration(true)
            }
            notificationManager.createNotificationChannel(channel)
        }

        val tapIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingTapIntent = PendingIntent.getActivity(
            context,
            notifId,
            tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val pesan = "Pukul $jam • Dosis: $dosis ($anjuran). Segera minum obat Anda!!"

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("Waktunya Minum Obat: $namaObat")
            .setContentText(pesan)
            .setStyle(NotificationCompat.BigTextStyle().bigText(pesan))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setContentIntent(pendingTapIntent)

        notificationManager.notify(notifId, builder.build())
    }
}