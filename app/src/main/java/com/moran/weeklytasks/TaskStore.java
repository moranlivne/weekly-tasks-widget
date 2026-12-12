package com.moran.weeklytasks;

import android.content.Context;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class TaskStore {
    public static class Task {
        public String id, date, text;
        public int day;
        public boolean done;
    }

    static final String P = "tasks", K = "list";

    public static List<Task> load(Context c) {
        List<Task> out = new ArrayList<>();
        String s = c.getSharedPreferences(P, 0).getString(K, null);
        if (s == null) {
            out = Parser.parse(Parser.SAMPLE, Parser.sampleBase());
            save(c, out);
            return out;
        }
        try {
            JSONArray a = new JSONArray(s);
            for (int i = 0; i < a.length(); i++) {
                JSONObject o = a.getJSONObject(i);
                Task t = new Task();
                t.id = o.getString("id");
                t.day = o.optInt("day", -1);
                t.date = o.optString("date", "");
                t.text = o.getString("text");
                t.done = o.optBoolean("done", false);
                out.add(t);
            }
        } catch (JSONException e) { /* ignore */ }
        return out;
    }

    public static void save(Context c, List<Task> l) {
        JSONArray a = new JSONArray();
        try {
            for (Task t : l) {
                JSONObject o = new JSONObject();
                o.put("id", t.id);
                o.put("day", t.day);
                o.put("date", t.date);
                o.put("text", t.text);
                o.put("done", t.done);
                a.put(o);
            }
        } catch (JSONException e) { /* ignore */ }
        c.getSharedPreferences(P, 0).edit().putString(K, a.toString()).commit();
    }

    public static void toggle(Context c, String id) {
        List<Task> l = load(c);
        for (Task t : l) if (t.id.equals(id)) t.done = !t.done;
        save(c, l);
    }

    public static String key(Task t) {
        return (t.date == null || t.date.isEmpty()) ? "zz" : t.date;
    }

    public static List<Task> sorted(List<Task> l) {
        List<Task> s = new ArrayList<>(l);
        Collections.sort(s, (a, b) -> key(a).compareTo(key(b)));
        return s;
    }
}
