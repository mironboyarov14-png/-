package com.example.schedulewidget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.os.Bundle

class ScheduleWidgetSmallProvider : AppWidgetProvider() {

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        WidgetUpdateReceiver.start(context)
    }

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        WidgetUpdateReceiver.start(context)
        appWidgetIds.forEach { id ->
            ScheduleWidgetProvider.updateWidget(
                context,
                appWidgetManager,
                id,
                R.layout.widget_tall
            )
        }
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle
    ) {
        super.onAppWidgetOptionsChanged(context, appWidgetManager, appWidgetId, newOptions)
        ScheduleWidgetProvider.updateWidget(
            context,
            appWidgetManager,
            appWidgetId,
            R.layout.widget_tall
        )
    }
}
