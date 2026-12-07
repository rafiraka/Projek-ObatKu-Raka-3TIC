package com.example.projek_rafiraka.notification

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import java.util.Calendar

object AlarmHelper {

    fun jadwalkanSemuaJam(
        context: Context,
        namaObat: String,
        dosis: String,
        anjuran: String,
        waktuGabungan: String
    ) {
        val daftarJam = waktuGabungan.split(",").map { it.trim() }.filter { it.contains(":") }
        for (jam in daftarJam) {
            jadwalkanAlarmTunggal(context, namaObat, dosis, anjuran, jam, besok = false)
        }
    }

    fun jadwalkanAlarmTunggal(
        context: Context,
        namaObat: String,
        dosis: String,
        anjuran: String,
        jam: String,
        besok: Boolean = false
    ) {
        val bagian = jam.split(":")
        val hour = bagian.getOrNull(0)?.toIntOrNull() ?: return
        val minute = bagian.getOrNull(1)?.toIntOrNull() ?: return

        val requestCode = buatRequestCode(namaObat, jam)

        val intent = Intent(context, ObatReminderReceiver::class.java).apply {
            putExtra("nama_obat", namaObat)
            putExtra("dosis", dosis)
            putExtra("anjuran", anjuran)
            putExtra("jam", jam)
            putExtra("notif_id", requestCode)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)

            // Jika jam hari ini sudah lewat atau dijadwalkan ulang setelah bunyi, geser ke besok
            if (besok || timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarmManager.canScheduleExactAlarms()) {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    calendar.timeInMillis,
                    pendingIntent
                )
            } else {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    calendar.timeInMillis,
                    pendingIntent
                )
            }
        } catch (e: SecurityException) {
            alarmManager.set(AlarmManager.RTC_WAKEUP, calendar.timeInMillis, pendingIntent)
        }
    }

    fun batalkanSemuaJam(context: Context, namaObat: String, waktuGabungan: String) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val daftarJam = waktuGabungan.split(",").map { it.trim() }.filter { it.contains(":") }

        for (jam in daftarJam) {
            val requestCode = buatRequestCode(namaObat, jam)
            val intent = Intent(context, ObatReminderReceiver::class.java)
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )
            if (pendingIntent != null) {
                alarmManager.cancel(pendingIntent)
                pendingIntent.cancel()
            }
        }
    }

    private fun buatRequestCode(namaObat: String, jam: String): Int {
        return "${namaObat.lowercase()}_$jam".hashCode()
    }
}