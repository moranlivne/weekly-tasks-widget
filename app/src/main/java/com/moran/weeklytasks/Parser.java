package com.moran.weeklytasks;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Parser {
    public static final String[] DAYS = {"ראשון", "שני", "שלישי", "רביעי", "חמישי", "שישי", "שבת"};
    public static final int[] COLORS = {0xFFFF5C5C, 0xFFFF9F43, 0xFF4FA3FF, 0xFF3DDC97, 0xFFB47CFF, 0xFFFFD166, 0xFF5EE0E6};
    public static final String SAMPLE = "סיכום שבועי לקראת סופש\n• ראשון- עד הבוקר משימה לשגיא על פי הנחיות שהוא שלח במייל\n• וגםםם חמש-שש קופסאות שהפכתם לאלמנטים לרן ארט\n• שני- הגשת אמצע לילנה- להביא את כל שבע הסקיצות על דפים (גם מי שעושה באייפד צריך להביא מודפס) על פי כל התיקונים שניתנו ודיוקים, בלי צבע אבל שיהיה יפה ומפורט\n• שלישי- מצגת לעידו על פי ההנחיות המפורטות שהוא שלח בקבוצה איתו\n• וגםםם תוכנית אולפן לעידו\n• רביעי- הגשת מאקט 1:50 לכנרת, כולל תוכנית רצפה שמונחת על המאקט והכל בתלת מימד, אפשר גרסאות מושטחות ולא מפורטות אבל הכל צריך לעמוד פיזית בתוך קופסת המאקט וכן מבוסס רפרנסים";

    static final Pattern BULLET = Pattern.compile("^\\s*([•\\-\\*·▪◦●]|\\d+[.)])\\s+");
    static final Pattern BULLET_STRIP = Pattern.compile("^\\s*([•\\-\\*·▪◦●]|\\d+[.)])\\s*");
    static final Pattern DAY = Pattern.compile("^(?:יום\\s+)?(ראשון|שני|שלישי|רביעי|חמישי|שישי|שבת)(?![\\u05D0-\\u05EA])");
    static final Pattern ALSO = Pattern.compile("^וגם+\\s*[-–:]?\\s*");

    public static Calendar sampleBase() {
        Calendar c = Calendar.getInstance();
        c.set(2026, Calendar.DECEMBER, 12, 12, 0, 0);
        return c;
    }

    static String fmt(Calendar c) {
        return String.format(Locale.US, "%04d-%02d-%02d", c.get(Calendar.YEAR), c.get(Calendar.MONTH) + 1, c.get(Calendar.DAY_OF_MONTH));
    }

    public static String dateFor(int di, Calendar from) {
        Calendar c = (Calendar) from.clone();
        int dow = c.get(Calendar.DAY_OF_WEEK) - 1;
        c.add(Calendar.DAY_OF_MONTH, (di - dow + 7) % 7);
        return fmt(c);
    }

    public static String shortDate(String d) {
        if (d == null || d.length() < 10) return "";
        return Integer.parseInt(d.substring(8, 10)) + "." + Integer.parseInt(d.substring(5, 7));
    }

    public static String relTag(String d) {
        if (d == null || d.isEmpty()) return "";
        Calendar c = Calendar.getInstance();
        String today = fmt(c);
        c.add(Calendar.DAY_OF_MONTH, 1);
        String tom = fmt(c);
        if (d.equals(today)) return "היום";
        if (d.equals(tom)) return "מחר";
        if (d.compareTo(today) < 0) return "עבר";
        return "";
    }

    static String clean(String s) {
        StringBuilder b = new StringBuilder();
        int i = 0;
        while (i < s.length()) {
            int cp = s.codePointAt(i);
            i += Character.charCount(cp);
            int t = Character.getType(cp);
            if (cp == 0xFE0F || cp == 0x200D || cp >= 0x1F000 || t == Character.OTHER_SYMBOL) continue;
            b.appendCodePoint(cp);
        }
        String r = b.toString();
        int j = 0;
        while (j < r.length()) {
            int cp = r.codePointAt(j);
            if (Character.isLetterOrDigit(cp) || cp == '(') break;
            j += Character.charCount(cp);
        }
        return r.substring(j).trim();
    }

    public static List<TaskStore.Task> parse(String text, Calendar now) {
        List<TaskStore.Task> out = new ArrayList<>();
        int day = -1;
        TaskStore.Task cur = null;
        boolean blank = false;
        for (String raw : text.split("\\r?\\n")) {
            if (raw.trim().isEmpty()) { blank = true; cur = null; continue; }
            boolean bullet = BULLET.matcher(raw).find();
            String l = clean(BULLET_STRIP.matcher(raw).replaceFirst(""));
            boolean found = false;
            Matcher m = DAY.matcher(l);
            if (m.find()) {
                day = Arrays.asList(DAYS).indexOf(m.group(1));
                found = true;
                l = l.substring(m.end()).replaceFirst("^[\\s\\-–—:,]+", "");
            }
            boolean also = l.startsWith("וגם");
            if (also) l = ALSO.matcher(l).replaceFirst("");
            if (found || also || bullet) {
                if (l.isEmpty()) continue;
                cur = new TaskStore.Task();
                cur.id = UUID.randomUUID().toString().substring(0, 8);
                cur.day = day;
                cur.date = day < 0 ? "" : dateFor(day, now);
                cur.text = l;
                out.add(cur);
                blank = false;
            } else if (cur != null && !blank) {
                cur.text += " " + l;
            }
        }
        return out;
    }
}
