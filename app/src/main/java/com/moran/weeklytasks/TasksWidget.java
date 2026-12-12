package com.moran.weeklytasks;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.widget.RemoteViews;
import java.util.List;

public class TasksWidget extends AppWidgetProvider {
    public static final String ACTION_TOGGLE = "com.moran.weeklytasks.TOGGLE";

    @Override
    public void onUpdate(Context c, AppWidgetManager m, int[] ids) {
        for (int id : ids) update(c, m, id);
        m.notifyAppWidgetViewDataChanged(ids, R.id.list);
    }

    @Override
    public void onReceive(Context c, Intent i) {
        super.onReceive(c, i);
        if (ACTION_TOGGLE.equals(i.getAction())) {
            String id = i.getStringExtra("id");
            if (id != null) TaskStore.toggle(c, id);
            refreshAll(c);
        }
    }

    public static void refreshAll(Context c) {
        AppWidgetManager m = AppWidgetManager.getInstance(c);
        int[] ids = m.getAppWidgetIds(new ComponentName(c, TasksWidget.class));
        for (int id : ids) update(c, m, id);
        m.notifyAppWidgetViewDataChanged(ids, R.id.list);
    }

    static void update(Context c, AppWidgetManager m, int wid) {
        RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.widget);
        List<TaskStore.Task> l = TaskStore.load(c);
        int n = l.size(), d = 0;
        for (TaskStore.Task t : l) if (t.done) d++;
        int p = n == 0 ? 0 : Math.round(d * 100f / n);
        v.setTextViewText(R.id.pct, p + "%");
        v.setTextViewText(R.id.sub, n == 0 ? "אין משימות כרגע" : (d == n ? "הכל בוצע, סופ״ש רגוע" : d + " מתוך " + n + " בוצעו"));
        v.setProgressBar(R.id.bar, 100, p, false);

        Intent svc = new Intent(c, WidgetService.class);
        svc.putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, wid);
        svc.setData(Uri.parse(svc.toUri(Intent.URI_INTENT_SCHEME)));
        v.setRemoteAdapter(R.id.list, svc);
        v.setEmptyView(R.id.list, R.id.empty);

        Intent t = new Intent(c, TasksWidget.class).setAction(ACTION_TOGGLE);
        v.setPendingIntentTemplate(R.id.list, PendingIntent.getBroadcast(c, 0, t,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_MUTABLE));

        Intent open = new Intent(c, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent po = PendingIntent.getActivity(c, 1, open, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        v.setOnClickPendingIntent(R.id.add, po);
        v.setOnClickPendingIntent(R.id.head, po);
        v.setOnClickPendingIntent(R.id.empty, po);
        m.updateAppWidget(wid, v);
    }
}
