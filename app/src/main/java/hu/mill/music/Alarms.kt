package hu.mill.music

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import java.util.Calendar

/** Ébresztő: a beállítások a natív oldalon is megvannak, hogy újraindítás után is működjön. */
object Alarms {
    const val ACTION = "hu.mill.music.ALARM"

    fun prefs(ctx: Context) = ctx.getSharedPreferences("mm", Context.MODE_PRIVATE)

    fun save(ctx: Context, on: Boolean, h: Int, m: Int, wd: Boolean, list: String) {
        prefs(ctx).edit()
            .putBoolean("al_on", on).putInt("al_h", h).putInt("al_m", m)
            .putBoolean("al_wd", wd).putString("al_list", list).apply()
        schedule(ctx)
    }

    fun schedule(ctx: Context) {
        val p = prefs(ctx)
        val am = ctx.getSystemService(AlarmManager::class.java) ?: return
        val pi = PendingIntent.getBroadcast(
            ctx, 77, Intent(ctx, AlarmReceiver::class.java).setAction(ACTION),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        am.cancel(pi)
        if (!p.getBoolean("al_on", false)) return
        val at = nextTime(p.getInt("al_h", 7), p.getInt("al_m", 0), p.getBoolean("al_wd", false))
        val show = PendingIntent.getActivity(
            ctx, 78, Intent(ctx, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        try {
            am.setAlarmClock(AlarmManager.AlarmClockInfo(at, show), pi)
        } catch (_: SecurityException) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi)
        }
    }

    private fun nextTime(h: Int, m: Int, weekdaysOnly: Boolean): Long {
        val c = Calendar.getInstance()
        c.set(Calendar.HOUR_OF_DAY, h)
        c.set(Calendar.MINUTE, m)
        c.set(Calendar.SECOND, 0)
        c.set(Calendar.MILLISECOND, 0)
        if (c.timeInMillis <= System.currentTimeMillis() + 1000) c.add(Calendar.DAY_OF_YEAR, 1)
        if (weekdaysOnly) {
            while (c.get(Calendar.DAY_OF_WEEK) == Calendar.SATURDAY || c.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY) {
                c.add(Calendar.DAY_OF_YEAR, 1)
            }
        }
        return c.timeInMillis
    }
}

/** Ébresztő elsülése + újraütemezés telefon-újraindítás / frissítés után */
class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        when (intent.action) {
            Alarms.ACTION -> {
                val list = Alarms.prefs(ctx).getString("al_list", "") ?: ""
                Alarms.schedule(ctx) // következő alkalom
                try {
                    ctx.startForegroundService(
                        Intent(ctx, PlaybackService::class.java).setAction("alarm").putExtra("list", list)
                    )
                } catch (_: Exception) {
                }
            }
            else -> Alarms.schedule(ctx)
        }
    }
}
