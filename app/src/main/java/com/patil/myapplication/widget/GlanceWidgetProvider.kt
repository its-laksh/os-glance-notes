package com.patil.myapplication.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.patil.myapplication.MainActivity
import com.patil.myapplication.R
import com.patil.myapplication.data.GlanceRepository

class GlanceWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        updateWidgets(context, appWidgetManager, appWidgetIds)
    }

    companion object {
        fun refreshAllWidgets(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val component = ComponentName(context, GlanceWidgetProvider::class.java)
            val ids = manager.getAppWidgetIds(component)
            if (ids.isNotEmpty()) {
                updateWidgets(context, manager, ids)
            }
        }

        private fun updateWidgets(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetIds: IntArray
        ) {
            val repo = GlanceRepository(context.applicationContext)
            val state = repo.loadState()
            val wall = state.activeWall

            val title = wall?.name ?: "O's glance notes"
            val notes = wall?.notes.orEmpty().filter { it.text.isNotBlank() }
            val doneCount = notes.count { it.isDone }
            val countLabel = if (doneCount > 0) "${notes.size} · $doneCount done" else "${notes.size} notes"

            val body = if (notes.isEmpty()) {
                "No notes yet. Tap to add one."
            } else {
                notes.take(8).joinToString("\n") { item ->
                    val mark = if (item.isDone) "✓" else "○"
                    "$mark  ${item.text}"
                }
            }

            val launchIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                0,
                launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            for (appWidgetId in appWidgetIds) {
                val views = RemoteViews(context.packageName, R.layout.glance_widget)
                views.setTextViewText(R.id.widget_wall_title, title)
                views.setTextViewText(R.id.widget_count, countLabel)
                views.setTextViewText(R.id.widget_notes_body, body)
                views.setOnClickPendingIntent(R.id.widget_root, pendingIntent)
                appWidgetManager.updateAppWidget(appWidgetId, views)
            }
        }
    }
}
