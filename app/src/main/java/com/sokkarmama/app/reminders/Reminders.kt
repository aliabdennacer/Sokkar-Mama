package com.sokkarmama.app.reminders

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.sokkarmama.app.MainActivity
import com.sokkarmama.app.R
import com.sokkarmama.app.data.Store
import java.util.Calendar

/**
 * Medicine reminders tied to the clock (e.g. 08:00, 14:00).
 * "due"   → rings at the time, as a full-screen alarm.
 * "check" → 30 minutes later, reminds again if Mom hasn't tapped "شربتو".
 */
object Reminders {
    const val CHANNEL = "medicine_alarm"
    private const val KEYS = "scheduled_keys"

    fun createChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val sound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
        val channel = NotificationChannel(CHANNEL, "تذكير الدوا", NotificationManager.IMPORTANCE_HIGH).apply {
            description = "Medicine reminders"
            enableVibration(true)
            setSound(sound, AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).build())
        }
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    /** Cancels every alarm we set before and schedules the next one for each medicine time. */
    fun scheduleAll(context: Context) {
        Store.init(context)
        val am = context.getSystemService(AlarmManager::class.java)
        val prefs = context.getSharedPreferences("sokkar_alarms", Context.MODE_PRIVATE)
        prefs.getStringSet(KEYS, emptySet())?.forEach { key ->
            val parts = key.split("|")
            if (parts.size == 3) am.cancel(pending(context, parts[0], parts[1], parts[2]))
        }
        val keys = mutableSetOf<String>()
        for (med in Store.data.value.medicines) {
            for (time in med.times) {
                val at = nextTrigger(time) ?: continue
                set(am, at, pending(context, "due", med.id, time))
                keys += "due|${med.id}|$time"
            }
        }
        prefs.edit().putStringSet(KEYS, keys).apply()
    }

    fun schedule(context: Context, kind: String, medId: String, time: String, at: Long) {
        val am = context.getSystemService(AlarmManager::class.java)
        set(am, at, pending(context, kind, medId, time))
    }

    fun nextTrigger(time: String): Long? {
        val parts = time.trim().split(":")
        if (parts.size != 2) return null
        val h = parts[0].toIntOrNull() ?: return null
        val m = parts[1].toIntOrNull() ?: return null
        if (h !in 0..23 || m !in 0..59) return null
        val c = Calendar.getInstance()
        c.set(Calendar.HOUR_OF_DAY, h)
        c.set(Calendar.MINUTE, m)
        c.set(Calendar.SECOND, 0)
        c.set(Calendar.MILLISECOND, 0)
        if (c.timeInMillis <= System.currentTimeMillis()) c.add(Calendar.DAY_OF_YEAR, 1)
        return c.timeInMillis
    }

    private fun pending(context: Context, kind: String, medId: String, time: String): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            action = "sokkar.$kind.$medId.$time"
            putExtra("kind", kind)
            putExtra("med", medId)
            putExtra("time", time)
        }
        return PendingIntent.getBroadcast(
            context, "$kind|$medId|$time".hashCode(), intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun set(am: AlarmManager, at: Long, pi: PendingIntent) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !am.canScheduleExactAlarms()) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi)
        } else {
            am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi)
        }
    }

    fun notify(context: Context, medId: String, time: String, missed: Boolean) {
        val med = Store.data.value.medicines.firstOrNull { it.id == medId } ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) return
        val open = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra("med", medId)
            putExtra("time", time)
        }
        val pi = PendingIntent.getActivity(
            context, "open|$medId|$time".hashCode(), open,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val title = if (missed) "ما شربتيش الدوا ديال $time" else "جا وقت الدوا · $time"
        val notification = NotificationCompat.Builder(context, CHANNEL)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText("${med.name} · ${med.dose}")
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setContentIntent(pi)
            .setFullScreenIntent(pi, true)
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(context).notify("$medId|$time".hashCode(), notification)
    }
}

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        Store.init(context)
        val kind = intent.getStringExtra("kind") ?: return
        val medId = intent.getStringExtra("med") ?: return
        val time = intent.getStringExtra("time") ?: return
        when (kind) {
            "due" -> {
                if (!Store.isTaken(medId, time)) {
                    Reminders.notify(context, medId, time, missed = false)
                    Reminders.schedule(context, "check", medId, time, System.currentTimeMillis() + 30 * 60_000L)
                }
                Reminders.nextTrigger(time)?.let { Reminders.schedule(context, "due", medId, time, it) }
            }
            "snooze" -> if (!Store.isTaken(medId, time)) Reminders.notify(context, medId, time, missed = false)
            "check" -> if (!Store.isTaken(medId, time)) Reminders.notify(context, medId, time, missed = true)
        }
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) Reminders.scheduleAll(context)
    }
}
