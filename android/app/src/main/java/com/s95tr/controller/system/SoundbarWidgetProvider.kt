package com.s95tr.controller.system

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.s95tr.controller.MainActivity
import com.s95tr.controller.R
import com.s95tr.controller.protocol.TemescalOneShot
import java.util.concurrent.Executors

/**
 * Widget 4x1 de tela inicial para controle rápido local da Soundbar LG:
 * Vol-, Vol+, Mudo, Modo Noturno e Power.
 */
class SoundbarWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        appWidgetIds.forEach { id ->
            updateWidgetView(context, appWidgetManager, id, null)
        }
        refreshStatusAsync(context)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        val action = intent.action ?: return
        if (action !in ALL_ACTIONS) return

        val pendingResult = goAsync()
        executor.execute {
            try {
                val statusText = when (action) {
                    ACTION_VOL_DOWN -> TemescalOneShot.stepVolume(context, -2)?.let { "Vol: $it" }
                    ACTION_VOL_UP -> TemescalOneShot.stepVolume(context, 2)?.let { "Vol: $it" }
                    ACTION_MUTE -> TemescalOneShot.toggleMute(context)?.let { if (it) "MUDO" else "Som ativo" }
                    ACTION_NIGHT -> TemescalOneShot.toggleNightMode(context)?.let { if (it) "Noturno: ON" else "Noturno: OFF" }
                    ACTION_POWER -> TemescalOneShot.togglePower(context)?.let { if (it) "Ligada" else "Standby" }
                    else -> null
                } ?: "Offline"
                pushTextToAllWidgets(context, statusText)
            } finally {
                pendingResult.finish()
            }
        }
    }

    private fun refreshStatusAsync(context: Context) {
        executor.execute {
            val ip = TemescalOneShot.getSavedIp(context)
            val data = TemescalOneShot.query(ip, "SPK_LIST_VIEW_INFO")?.optJSONObject("data")
            val text = if (data != null) {
                val vol = data.optInt("i_vol", 0)
                val muted = data.optBoolean("b_mute", false)
                if (muted) "MUDO" else "Vol: $vol"
            } else {
                "Toque p/ conectar"
            }
            pushTextToAllWidgets(context, text)
        }
    }

    private fun pushTextToAllWidgets(context: Context, statusText: String) {
        val manager = AppWidgetManager.getInstance(context)
        val ids = manager.getAppWidgetIds(ComponentName(context, SoundbarWidgetProvider::class.java))
        ids.forEach { id -> updateWidgetView(context, manager, id, statusText) }
    }

    private fun updateWidgetView(
        context: Context,
        manager: AppWidgetManager,
        widgetId: Int,
        statusText: String?
    ) {
        val views = RemoteViews(context.packageName, R.layout.widget_soundbar)
        if (statusText != null) {
            views.setTextViewText(R.id.widget_status, statusText)
        }

        val openApp = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(R.id.widget_title, openApp)
        views.setOnClickPendingIntent(R.id.widget_btn_vol_down, actionIntent(context, ACTION_VOL_DOWN, 1))
        views.setOnClickPendingIntent(R.id.widget_btn_vol_up, actionIntent(context, ACTION_VOL_UP, 2))
        views.setOnClickPendingIntent(R.id.widget_btn_mute, actionIntent(context, ACTION_MUTE, 3))
        views.setOnClickPendingIntent(R.id.widget_btn_night, actionIntent(context, ACTION_NIGHT, 4))
        views.setOnClickPendingIntent(R.id.widget_btn_power, actionIntent(context, ACTION_POWER, 5))

        manager.updateAppWidget(widgetId, views)
    }

    private fun actionIntent(context: Context, action: String, reqCode: Int): PendingIntent {
        val intent = Intent(context, SoundbarWidgetProvider::class.java).apply {
            this.action = action
        }
        return PendingIntent.getBroadcast(
            context,
            reqCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    companion object {
        private val executor = Executors.newSingleThreadExecutor()
        private const val ACTION_VOL_DOWN = "com.s95tr.controller.WIDGET_VOL_DOWN"
        private const val ACTION_VOL_UP = "com.s95tr.controller.WIDGET_VOL_UP"
        private const val ACTION_MUTE = "com.s95tr.controller.WIDGET_MUTE"
        private const val ACTION_NIGHT = "com.s95tr.controller.WIDGET_NIGHT"
        private const val ACTION_POWER = "com.s95tr.controller.WIDGET_POWER"
        private val ALL_ACTIONS = setOf(ACTION_VOL_DOWN, ACTION_VOL_UP, ACTION_MUTE, ACTION_NIGHT, ACTION_POWER)
    }
}
