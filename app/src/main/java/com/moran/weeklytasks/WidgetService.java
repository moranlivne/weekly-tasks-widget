package com.moran.weeklytasks;

import android.content.Context;
import android.content.Intent;
import android.text.SpannableString;
import android.text.style.StrikethroughSpan;
import android.view.View;
import android.widget.RemoteViews;
import android.widget.RemoteViewsService;
import java.util.ArrayList;
import java.util.List;

public class WidgetService extends RemoteViewsService {
    @Override
    public RemoteViewsFactory onGetViewFactory(Intent intent) {
        return new Factory(getApplicationContext());
    }

    static class Row {
        boolean header;
        int day;
        String date;
        TaskStore.Task t;
    }

    static class Factory implements RemoteViewsFactory {
        final Context c;
        final List<Row> rows = new ArrayList<>();

        Factory(Context c) { this.c = c; }

        public void onCreate() {}
        public void onDestroy() {}

        public void onDataSetChanged() {
            rows.clear();
            String last = null;
            for (TaskStore.Task t : TaskStore.sorted(TaskStore.load(c))) {
                String k = TaskStore.key(t);
                if (!k.equals(last)) {
                    Row h = new Row();
                    h.header = true; h.day = t.day; h.date = t.date;
                    rows.add(h);
                    last = k;
                }
                Row r = new Row();
                r.t = t; r.day = t.day;
                rows.add(r);
            }
        }

        public int getCount() { return rows.size(); }

        public RemoteViews getViewAt(int pos) {
            if (pos >= rows.size()) return null;
            Row r = rows.get(pos);
            int col = r.day < 0 ? 0xFFA59FBD : Parser.COLORS[r.day];
            if (r.header) {
                RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.row_header);
                v.setTextViewText(R.id.title, r.day < 0 ? "כללי" : "יום " + Parser.DAYS[r.day]);
                v.setInt(R.id.dot, "setColorFilter", col);
                v.setTextViewText(R.id.date, Parser.shortDate(r.date));
                v.setTextViewText(R.id.tag, Parser.relTag(r.date));
                v.setTextColor(R.id.tag, col);
                return v;
            }
            RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.row_task);
            v.setImageViewResource(R.id.ring, r.t.done ? R.drawable.check_fill : R.drawable.check_ring);
            v.setInt(R.id.ring, "setColorFilter", col);
            v.setViewVisibility(R.id.tick, r.t.done ? View.VISIBLE : View.GONE);
            if (r.t.done) {
                SpannableString s = new SpannableString(r.t.text);
                s.setSpan(new StrikethroughSpan(), 0, s.length(), 0);
                v.setTextViewText(R.id.text, s);
                v.setTextColor(R.id.text, 0x80FFFFFF);
            } else {
                v.setTextViewText(R.id.text, r.t.text);
                v.setTextColor(R.id.text, 0xFFFFFFFF);
            }
            Intent fill = new Intent();
            fill.putExtra("id", r.t.id);
            v.setOnClickFillInIntent(R.id.row, fill);
            return v;
        }

        public RemoteViews getLoadingView() { return null; }
        public int getViewTypeCount() { return 2; }
        public long getItemId(int p) { return p; }
        public boolean hasStableIds() { return false; }
    }
}
