package com.yasith.airx.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.yasith.airx.MainActivity
import com.yasith.airx.R
import com.yasith.airx.device.LastConnectedStore
import java.text.DateFormat
import java.util.Date

class AirXWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, appWidgetIds: IntArray) {
        updateAll(context, manager, appWidgetIds)
    }

    companion object {
        fun updateAll(context: Context, manager: AppWidgetManager, ids: IntArray) {
            val last = LastConnectedStore(context).read()
            ids.forEach { id ->
                val views = RemoteViews(context.packageName, R.layout.airx_widget)
                views.setTextViewText(R.id.widget_title, "AIRX")
                views.setTextViewText(R.id.widget_device, last?.name ?: "No recent device")
                val detail = last?.let {
                    "Last seen · " + DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(Date(it.timestampMillis))
                } ?: "Connect an accessory to see recent activity"
                views.setTextViewText(R.id.widget_detail, detail)
                views.setTextViewText(R.id.widget_battery, "BATTERY  ·  Waiting for verified data")
                val openIntent = Intent(context, MainActivity::class.java)
                val pendingIntent = PendingIntent.getActivity(
                    context, 701, openIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                views.setOnClickPendingIntent(R.id.widget_root, pendingIntent)
                manager.updateAppWidget(id, views)
            }
        }
    }
}
