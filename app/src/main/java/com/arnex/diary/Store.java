package com.arnex.diary;

import android.content.Context;
import android.content.SharedPreferences;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.Random;

public class Store {

    private static final String PREFS = "diary";
    private static final String KEY_TOKEN = "token";
    private static final String KEY_LOGIN = "login";
    private static final String KEY_DEMO = "demo";

    public static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public static boolean isDemo(Context c) {
        return prefs(c).getBoolean(KEY_DEMO, false);
    }

    public static void setDemo(Context c, boolean demo) {
        prefs(c).edit().putBoolean(KEY_DEMO, demo).apply();
    }

    public static void setToken(Context c, String token, String login) {
        prefs(c).edit().putString(KEY_TOKEN, token).putString(KEY_LOGIN, login).apply();
    }

    public static String getToken(Context c) {
        return prefs(c).getString(KEY_TOKEN, null);
    }

    public static String getLogin(Context c) {
        return prefs(c).getString(KEY_LOGIN, null);
    }

    public static void setLogin(Context c, String login) {
        prefs(c).edit().putString(KEY_LOGIN, login).apply();
    }

    public static void logout(Context c) {
        prefs(c).edit().clear().apply();
    }

    public static List<String> subjects(Context c) {
        List<String> res = new ArrayList<>();
        java.util.Set<String> s = prefs(c).getStringSet("subjects", null);
        if (s != null) res.addAll(s);
        java.util.Collections.sort(res);
        if (res.isEmpty()) {
            for (String x : DEFAULT_SUBJECTS) res.add(x);
        }
        return res;
    }

    public static final String[] DEFAULT_SUBJECTS = {
            "Алгебра", "Английский язык", "Биология", "Геометрия", "География",
            "Информатика и ИКТ", "История России", "Всеобщая история", "Литература",
            "Обществознание", "Русский язык", "Физика", "Химия",
            "Физическая культура", "Технология", "ОБЗР", "Музыка", "Изобразительное искусство"
    };

    public static void setSubjects(Context c, List<String> list) {
        prefs(c).edit().putStringSet("subjects", new java.util.HashSet<>(list)).apply();
    }

    public static class Mark {
        public int value;
        public String date;
    }

    public static List<Mark> quarterMarks(Context c, String subject) {
        List<Mark> res = new ArrayList<>();
        long seed = Math.abs((long) subject.hashCode() * 1009L + 7L);
        Random r = new Random(seed);
        int count = 5 + (int) (seed % 9);
        Calendar base = Calendar.getInstance();
        base.set(Calendar.MONTH, Calendar.NOVEMBER);
        base.set(Calendar.DAY_OF_MONTH, 9);
        base.set(Calendar.HOUR_OF_DAY, 0);
        int span = 50;
        for (int i = 0; i < count; i++) {
            Mark m = new Mark();
            int p = r.nextInt(100);
            m.value = p < 52 ? 5 : (p < 84 ? 4 : (p < 95 ? 3 : 2));
            int off = count == 1 ? span / 2 : (int) (i * span / (float) (count - 1)) + r.nextInt(3) - 1;
            if (off < 0) off = 0;
            if (off > span) off = span;
            Calendar d = (Calendar) base.clone();
            d.add(Calendar.DAY_OF_YEAR, off);
            m.date = new SimpleDateFormat("dd.MM", Locale.US).format(d.getTime());
            res.add(m);
        }
        return res;
    }

    public static double avgFor(Context c, String subject) {
        List<Mark> marks = quarterMarks(c, subject);
        if (marks.isEmpty()) return 0;
        double sum = 0;
        for (Mark m : marks) sum += m.value;
        return sum / marks.size();
    }

    public static int trendFor(Context c, String subject) {
        List<Mark> marks = quarterMarks(c, subject);
        if (marks.size() < 4) return 0;
        int half = marks.size() / 2;
        double a = 0, b = 0;
        for (int i = 0; i < half; i++) a += marks.get(i).value;
        for (int i = half; i < marks.size(); i++) b += marks.get(i).value;
        a /= half;
        b /= (marks.size() - half);
        if (b > a + 0.15) return 1;
        if (b < a - 0.15) return -1;
        return 0;
    }

    public static int markFor(Context c, String subject, long day) {
        Random r = new Random(subject.hashCode() * 31 + day);
        return 4 + r.nextInt(2);
    }

    public static String hwFor(Context c, String subject, long day) {
        String[] tasks = {
                "§" + (1 + (int) (Math.abs(subject.hashCode() * 31 + day) % 40)) + ", вопросы после параграфа",
                "Упражнения " + (1 + (int) (Math.abs(subject.hashCode() * 17 + day) % 20)) + "–" + (3 + (int) (Math.abs(subject.hashCode() * 17 + day) % 25)),
                "Повторить конспект, подготовиться к опросу",
                "Выучить параграф, ответить на вопросы",
                "Задачи из рабочей тетради",
                "Написать эссе по теме урока",
                "Проект: подготовить презентацию к следующему уроку",
        };
        return tasks[(int) (Math.abs(subject.hashCode() * 13 + day) % tasks.length)];
    }

    public static boolean hasLesson(Context c, String subject, long day) {
        int dow = dowOf(day);
        int seed = Math.abs(subject.hashCode() * 7 + dow);
        return seed % 10 > 2;
    }

    public static int dowOf(long day) {
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(day * 1000L);
        int d = cal.get(Calendar.DAY_OF_WEEK);
        return d == Calendar.SUNDAY ? 7 : d - 1;
    }

    public static final String[] TIMES_START = {"08:30", "09:25", "10:20", "11:25", "12:20", "13:15", "14:10"};
    public static final String[] TIMES_END = {"09:15", "10:10", "11:05", "12:10", "13:05", "14:00", "14:55"};

    public static List<MesApi.Lesson> dayLessons(Context c, long day) {
        List<MesApi.Lesson> list = new ArrayList<>();
        int i = 1;
        for (String s : subjects(c)) {
            if (hasLesson(c, s, day)) {
                MesApi.Lesson l = new MesApi.Lesson();
                l.number = i;
                l.subject = s;
                l.startTime = TIMES_START[Math.min(i - 1, TIMES_START.length - 1)];
                l.endTime = TIMES_END[Math.min(i - 1, TIMES_END.length - 1)];
                l.room = String.valueOf(101 + i);
                l.homework = hwFor(c, s, day);
                int m = markFor(c, s, day);
                l.mark = (dowOf(day) % 3 == 0) ? String.valueOf(m) : "";
                i++;
                list.add(l);
            }
        }
        return list;
    }

    public static int streakOf(Context c) {
        return prefs(c).getInt("streak", 14);
    }

    public static String statusFor(List<MesApi.Lesson> lessons, int hour, int minute) {
        if (lessons.isEmpty()) return "Уроков сегодня нет";
        String now = String.format(Locale.US, "%02d:%02d", hour, minute);
        if (now.compareTo(lessons.get(lessons.size() - 1).endTime) > 0) return "Уроки окончены";
        for (MesApi.Lesson l : lessons) {
            if (now.compareTo(l.startTime) < 0) {
                return "До первого урока " + l.startTime;
            }
            if (now.compareTo(l.startTime) >= 0 && now.compareTo(l.endTime) < 0) {
                return "Идёт " + (l.number) + "-й урок";
            }
        }
        return "Уроки окончены";
    }

    public static String formatDay(Calendar cal) {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.getTime());
    }
}
