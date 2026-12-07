package hu.mill.music

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.widget.RemoteViews

/** Kezdőképernyő-widget: borító, cím, előző / lejátszás / következő */
class MusicWidget : AppWidgetProvider() {

    companion object {
        var title = "MillMusic"
        var artist = "Koppints a megnyitáshoz"
        var playing = false
        var art: Bitmap? = null

        fun push(ctx: Context) {
            try {
                val mgr = AppWidgetManager.getInstance(ctx)
                val ids = mgr.getAppWidgetIds(ComponentName(ctx, MusicWidget::class.java))
                if (ids.isNotEmpty()) mgr.updateAppWidget(ids, views(ctx))
            } catch (_: Exception) {
            }
        }

        private fun svc(ctx: Context, act: String, req: Int): PendingIntent = PendingIntent.getForegroundService(
            ctx, req, Intent(ctx, PlaybackService::class.java).setAction(act),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        fun views(ctx: Context): RemoteViews {
            val v = RemoteViews(ctx.packageName, R.layout.widget)
            v.setTextViewText(R.id.w_title, title)
            v.setTextViewText(R.id.w_artist, artist)
            val a = art
            if (a != null) v.setImageViewBitmap(R.id.w_art, a) else v.setImageViewResource(R.id.w_art, R.mipmap.ic_launcher)
            v.setImageViewResource(R.id.w_play, if (playing) R.drawable.ic_pause else R.drawable.ic_play)
            v.setOnClickPendingIntent(R.id.w_prev, svc(ctx, "prev", 21))
            v.setOnClickPendingIntent(R.id.w_play, svc(ctx, "toggle", 22))
            v.setOnClickPendingIntent(R.id.w_next, svc(ctx, "next", 23))
            v.setOnClickPendingIntent(
                R.id.w_body, PendingIntent.getActivity(
                    ctx, 24, Intent(ctx, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
                    PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
                )
            )
            return v
        }
    }

    override fun onUpdate(ctx: Context, mgr: AppWidgetManager, ids: IntArray) {
        mgr.updateAppWidget(ids, views(ctx))
    }
}
