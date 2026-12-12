package com.moran.weeklytasks;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class MainActivity extends Activity {
    EditText msg;
    CheckBox replace;
    LinearLayout list;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(0xFF0B0A14);
        getWindow().setNavigationBarColor(0xFF0B0A14);
        getWindow().getDecorView().setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        setContentView(R.layout.activity_main);
        msg = findViewById(R.id.msg);
        replace = findViewById(R.id.replace);
        list = findViewById(R.id.tasks);
        findViewById(R.id.parse).setOnClickListener(v -> doParse());
        findViewById(R.id.clear).setOnClickListener(v -> new AlertDialog.Builder(this)
                .setMessage("למחוק את כל המשימות?")
                .setPositiveButton("מחיקה", (d, w) -> { TaskStore.save(this, new ArrayList<>()); changed(); })
                .setNegativeButton("ביטול", null).show());
        handleShare(getIntent());
    }

    @Override
    protected void onNewIntent(Intent i) {
        super.onNewIntent(i);
        handleShare(i);
    }

    @Override
    protected void onResume() {
        super.onResume();
        render();
    }

    void handleShare(Intent i) {
        if (i != null && Intent.ACTION_SEND.equals(i.getAction())) {
            String t = i.getStringExtra(Intent.EXTRA_TEXT);
            if (t != null) msg.setText(t);
        }
    }

    void doParse() {
        List<TaskStore.Task> got = Parser.parse(msg.getText().toString(), Calendar.getInstance());
        if (got.isEmpty()) {
            Toast.makeText(this, "לא מצאתי משימות בהודעה", Toast.LENGTH_SHORT).show();
            return;
        }
        List<TaskStore.Task> l = replace.isChecked() ? new ArrayList<>() : TaskStore.load(this);
        l.addAll(got);
        TaskStore.save(this, l);
        msg.setText("");
        Toast.makeText(this, "נוספו " + got.size() + " משימות", Toast.LENGTH_SHORT).show();
        changed();
    }

    void changed() {
        TasksWidget.refreshAll(this);
        render();
    }

    void render() {
        list.removeAllViews();
        float dp = getResources().getDisplayMetrics().density;
        String last = null;
        List<TaskStore.Task> all = TaskStore.sorted(TaskStore.load(this));
        if (all.isEmpty()) {
            TextView e = new TextView(this);
            e.setText("אין משימות כרגע");
            e.setTextColor(0xB3FFFFFF);
            list.addView(e);
        }
        for (TaskStore.Task t : all) {
            int col = t.day < 0 ? 0xFFA59FBD : Parser.COLORS[t.day];
            String k = TaskStore.key(t);
            if (!k.equals(last)) {
                TextView h = new TextView(this);
                String tag = Parser.relTag(t.date);
                h.setText((t.day < 0 ? "כללי" : "יום " + Parser.DAYS[t.day]) + "   " + Parser.shortDate(t.date) + (tag.isEmpty() ? "" : "   · " + tag));
                h.setTextColor(col);
                h.setTextSize(18);
                h.setTypeface(Typeface.DEFAULT_BOLD);
                h.setPadding(0, (int) (14 * dp), 0, (int) (4 * dp));
                list.addView(h);
                last = k;
            }
            CheckBox cb = new CheckBox(this);
            cb.setText(t.text);
            cb.setChecked(t.done);
            cb.setTextSize(16);
            cb.setTextColor(t.done ? 0x80FFFFFF : 0xFFFFFFFF);
            cb.setButtonTintList(ColorStateList.valueOf(col));
            cb.setPadding((int) (8 * dp), (int) (8 * dp), 0, (int) (8 * dp));
            if (t.done) cb.setPaintFlags(cb.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            final String id = t.id;
            cb.setOnClickListener(v -> { TaskStore.toggle(this, id); changed(); });
            cb.setOnLongClickListener(v -> {
                new AlertDialog.Builder(this).setMessage("למחוק את המשימה?")
                        .setPositiveButton("מחיקה", (d, w) -> {
                            List<TaskStore.Task> l = TaskStore.load(this);
                            l.removeIf(x -> x.id.equals(id));
                            TaskStore.save(this, l);
                            changed();
                        })
                        .setNegativeButton("ביטול", null).show();
                return true;
            });
            list.addView(cb);
        }
    }
}
