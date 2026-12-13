package ru.school.schedulewidget;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.widget.RemoteViews;
import java.util.Locale;

public class ScheduleWidgetProvider extends AppWidgetProvider {
    private static final String ACTION_PREVIOUS = "ru.school.schedulewidget.PREVIOUS";
    private static final String ACTION_NEXT = "ru.school.schedulewidget.NEXT";
    private static final String ACTION_TODAY = "ru.school.schedulewidget.TODAY";
    private static final String PREFS = "schedule_widget";
    private static final String DAY_PREFIX = "widget_day_";

    @Override
    public void onUpdate(Context context, AppWidgetManager manager, int[] appWidgetIds) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        for (int widgetId : appWidgetIds) {
            int day = prefs.getInt(DAY_PREFIX + widgetId, ScheduleData.currentDayIndex());
            updateWidget(context, manager, widgetId, day);
        }
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        String action = intent.getAction();
        if (ACTION_PREVIOUS.equals(action) || ACTION_NEXT.equals(action) || ACTION_TODAY.equals(action)) {
            int widgetId = intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID,
                    AppWidgetManager.INVALID_APPWIDGET_ID);
            if (widgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
                SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
                int day = prefs.getInt(DAY_PREFIX + widgetId, ScheduleData.currentDayIndex());
                if (ACTION_PREVIOUS.equals(action)) {
                    day = (day + 4) % 5;
                } else if (ACTION_NEXT.equals(action)) {
                    day = (day + 1) % 5;
                } else {
                    day = ScheduleData.currentDayIndex();
                }
                prefs.edit().putInt(DAY_PREFIX + widgetId, day).apply();
                updateWidget(context, AppWidgetManager.getInstance(context), widgetId, day);
            }
            return;
        }

        if (Intent.ACTION_DATE_CHANGED.equals(action) || Intent.ACTION_TIMEZONE_CHANGED.equals(action)) {
            AppWidgetManager manager = AppWidgetManager.getInstance(context);
            int[] ids = manager.getAppWidgetIds(new ComponentName(context, ScheduleWidgetProvider.class));
            SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
            int today = ScheduleData.currentDayIndex();
            SharedPreferences.Editor editor = prefs.edit();
            for (int id : ids) {
                editor.putInt(DAY_PREFIX + id, today);
            }
            editor.apply();
            for (int id : ids) {
                updateWidget(context, manager, id, today);
            }
            return;
        }
        super.onReceive(context, intent);
    }

    @Override
    public void onDeleted(Context context, int[] appWidgetIds) {
        SharedPreferences.Editor editor = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit();
        for (int id : appWidgetIds) {
            editor.remove(DAY_PREFIX + id);
        }
        editor.apply();
        super.onDeleted(context, appWidgetIds);
    }

    private static void updateWidget(Context context, AppWidgetManager manager, int widgetId, int dayIndex) {
        dayIndex = Math.max(0, Math.min(4, dayIndex));
        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_schedule);
        views.setTextViewText(R.id.widget_title, ScheduleData.DAYS[dayIndex].toUpperCase(new Locale("ru")));
        views.setTextViewText(R.id.widget_subtitle, "Только уроки • без ДЗ");
        views.setTextViewText(R.id.widget_lessons, ScheduleData.lessonsStyled(dayIndex));
        views.setTextViewText(R.id.widget_footer, "‹ › — сменить день");
        views.setOnClickPendingIntent(R.id.widget_prev, pending(context, widgetId, ACTION_PREVIOUS, 1));
        views.setOnClickPendingIntent(R.id.widget_next, pending(context, widgetId, ACTION_NEXT, 2));
        views.setOnClickPendingIntent(R.id.widget_today, pending(context, widgetId, ACTION_TODAY, 3));
        manager.updateAppWidget(widgetId, views);
    }

    private static PendingIntent pending(Context context, int widgetId, String action, int requestSuffix) {
        Intent intent = new Intent(context, ScheduleWidgetProvider.class);
        intent.setAction(action);
        intent.putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId);
        intent.setData(Uri.parse("schedulewidget://widget/" + widgetId + "/" + requestSuffix));
        return PendingIntent.getBroadcast(context, widgetId * 10 + requestSuffix, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }
}
