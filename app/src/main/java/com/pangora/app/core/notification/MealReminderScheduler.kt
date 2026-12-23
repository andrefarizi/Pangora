package com.pangora.app.core.notification

import com.pangora.app.core.data.PangoraMockData
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.pangora.app.MainActivity
import com.pangora.app.R
import com.pangora.app.core.model.MealReminderEntry
import java.util.Calendar

object MealReminderScheduler {
    const val CHANNEL_ID = "pangora_meal_reminders"
    const val EXTRA_TITLE = "extra_title"
    const val EXTRA_BODY = "extra_body"
    const val EXTRA_NOTIF_ID = "extra_notif_id"

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Pengingat Makan Pangora",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Pengingat jadwal makan sehat dan catat pengeluaran harian."
            }
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.createNotificationChannel(channel)
        }
    }

    private fun prefs(context: Context) = context.getSharedPreferences("pangora_reminders", Context.MODE_PRIVATE)

    private fun saveSchedule(context: Context, masterEnabled: Boolean, reminders: List<MealReminderEntry>) {
        prefs(context).edit()
            .putBoolean("master", masterEnabled)
            .putStringSet("enabled", reminders.filter { it.enabled }.map { it.id }.toSet())
            .apply()
    }

    /** Memasang ulang pengingat sesuai pilihan terakhir pengguna, misalnya setelah HP dinyalakan ulang. */
    fun rescheduleFromSaved(context: Context) {
        val saved = prefs(context)
        val enabledIds = saved.getStringSet("enabled", emptySet()).orEmpty()
        syncReminders(
            context,
            saved.getBoolean("master", false),
            PangoraMockData.mealReminders.map { it.copy(enabled = it.id in enabledIds) }
        )
    }

    fun syncReminders(context: Context, masterEnabled: Boolean, reminders: List<MealReminderEntry>) {
        ensureChannel(context)
        saveSchedule(context, masterEnabled, reminders)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        reminders.forEachIndexed { index, entry ->
            val requestCode = 4100 + index
            val intent = Intent(context, MealReminderReceiver::class.java).apply {
                putExtra(EXTRA_TITLE, entry.title)
                putExtra(EXTRA_BODY, entry.subtitle)
                putExtra(EXTRA_NOTIF_ID, requestCode)
            }
            val pending = PendingIntent.getBroadcast(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            if (!masterEnabled || !entry.enabled) {
                alarmManager.cancel(pending)
                return@forEachIndexed
            }

            val parts = entry.time.split(".", ":")
            val hour = parts.getOrNull(0)?.toIntOrNull() ?: 12
            val minute = parts.getOrNull(1)?.toIntOrNull() ?: 0

            val cal = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, hour)
                set(Calendar.MINUTE, minute)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
                if (timeInMillis <= System.currentTimeMillis()) {
                    add(Calendar.DAY_OF_YEAR, 1)
                }
            }

            runCatching {
                alarmManager.setInexactRepeating(
                    AlarmManager.RTC_WAKEUP,
                    cal.timeInMillis,
                    AlarmManager.INTERVAL_DAY,
                    pending
                )
            }
        }
    }
}

class MealReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        MealReminderScheduler.ensureChannel(context)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        val title = intent.getStringExtra(MealReminderScheduler.EXTRA_TITLE) ?: "Waktunya makan sehat"
        val body = intent.getStringExtra(MealReminderScheduler.EXTRA_BODY) ?: "Cek rekomendasi hematmu di Pangora."
        val id = intent.getIntExtra(MealReminderScheduler.EXTRA_NOTIF_ID, 4100)

        val openApp = PendingIntent.getActivity(
            context,
            id,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notif = NotificationCompat.Builder(context, MealReminderScheduler.CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setContentIntent(openApp)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()

        runCatching { NotificationManagerCompat.from(context).notify(id, notif) }
    }
}

class BootReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            MealReminderScheduler.ensureChannel(context)
            MealReminderScheduler.rescheduleFromSaved(context)
        }
    }
}
