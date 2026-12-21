package com.example.schedulewidget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.RemoteViews

class ScheduleWidgetProvider : AppWidgetProvider() {

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        WidgetUpdateReceiver.start(context)
    }

    override fun onDisabled(context: Context) {
        super.onDisabled(context)
        WidgetUpdateReceiver.stop(context)
    }

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        WidgetUpdateReceiver.start(context)
        appWidgetIds.forEach { id ->
            updateWidget(context, appWidgetManager, id, R.layout.widget_wide)
        }
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle
    ) {
        super.onAppWidgetOptionsChanged(context, appWidgetManager, appWidgetId, newOptions)
        updateWidget(context, appWidgetManager, appWidgetId, R.layout.widget_wide)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_REFRESH) {
            refreshAll(context)
        }
    }

    companion object {
        const val ACTION_REFRESH = "com.example.schedulewidget.ACTION_REFRESH"

        fun refreshAll(ctx: Context) {
            val mgr = AppWidgetManager.getInstance(ctx)
            val wide = ComponentName(ctx, ScheduleWidgetProvider::class.java)
            val tall = ComponentName(ctx, ScheduleWidgetSmallProvider::class.java)

            mgr.getAppWidgetIds(wide).forEach {
                updateWidget(ctx, mgr, it, R.layout.widget_wide)
            }
            mgr.getAppWidgetIds(tall).forEach {
                updateWidget(ctx, mgr, it, R.layout.widget_tall)
            }
        }

        fun updateWidget(ctx: Context, mgr: AppWidgetManager, id: Int, layoutRes: Int) {
            val state = ScheduleRepository.computeState(ctx)
            val views = RemoteViews(ctx.packageName, layoutRes)

            if (state.isHome) {
                views.setTextViewText(R.id.widget_status, "ДОМОЙ")
                views.setTextViewText(R.id.widget_current, "Домой")
                views.setTextViewText(R.id.widget_next, "")
                views.setViewVisibility(R.id.widget_next, View.GONE)
            } else if (state.currentLesson != null) {
                views.setTextViewText(R.id.widget_status, "СЕЙЧАС ИДЁТ")
                views.setTextViewText(R.id.widget_current, state.currentLesson.name)
                val next = state.nextLessonName
                if (!next.isNullOrBlank()) {
                    views.setViewVisibility(R.id.widget_next, View.VISIBLE)
                    views.setTextViewText(R.id.widget_next, "Далее: $next")
                } else {
                    views.setViewVisibility(R.id.widget_next, View.GONE)
                }
            } else {
                views.setTextViewText(R.id.widget_status, "СКОРО")
                views.setTextViewText(R.id.widget_current, state.nextLessonName ?: "—")
                views.setViewVisibility(R.id.widget_next, View.GONE)
            }

            mgr.updateAppWidget(id, views)
        }
    }
}
