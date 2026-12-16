package com.yasith.airx.device

import android.content.Context
import android.content.SharedPreferences
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import com.yasith.airx.widget.AirXWidgetProvider

data class LastConnectedDevice(val name: String, val timestampMillis: Long)

class LastConnectedStore(context: Context) {
    private val appContext = context.applicationContext
    private val prefs: SharedPreferences = appContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun save(name: String, timestampMillis: Long = System.currentTimeMillis()) {
        prefs.edit().putString(KEY_NAME, name).putLong(KEY_TIME, timestampMillis).apply()
        val manager = AppWidgetManager.getInstance(appContext)
        val ids = manager.getAppWidgetIds(ComponentName(appContext, AirXWidgetProvider::class.java))
        if (ids.isNotEmpty()) AirXWidgetProvider.updateAll(appContext, manager, ids)
    }

    fun read(): LastConnectedDevice? {
        val name = prefs.getString(KEY_NAME, null)?.takeIf { it.isNotBlank() } ?: return null
        val time = prefs.getLong(KEY_TIME, 0L)
        return LastConnectedDevice(name, time)
    }

    companion object {
        private const val PREFS = "airx_companion"
        private const val KEY_NAME = "last_connected_name"
        private const val KEY_TIME = "last_connected_time"
    }
}
