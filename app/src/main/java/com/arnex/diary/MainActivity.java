package com.arnex.diary;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.Calendar;
import java.util.List;

public class MainActivity extends Activity {

    private static final int[] DOW_LETTER = {0, 6, 0, 1, 2, 3, 4, 5};

    private LinearLayout page;
    private ScrollView scroller;
    private LinearLayout[] navBtns = new LinearLayout[4];
    private String[] navNames = {"НЕДЕЛЯ", "ОЦЕНКИ", "ДОМАШКА", "НАСТРОЙКИ"};
    private int current = 0;
    private LinearLayout clock;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(Color.BLACK);
        getWindow().setNavigationBarColor(Color.BLACK);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.BLACK);

        scroller = new ScrollView(this);
        scroller.setFillViewport(true);
        scroller.setBackgroundColor(Color.BLACK);
        page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        scroller.addView(page, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        root.addView(scroller, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        root.addView(navbar());
        setContentView(root);

        showPage(0);
    }

    private View navbar() {
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setBackgroundColor(0xFF0D0D0D);
        bar.setPadding(dp(12), dp(10), dp(12), dp(10));
        for (int i = 0; i < 4; i++) {
            final int idx = i;
            LinearLayout b = new LinearLayout(this);
            b.setOrientation(LinearLayout.VERTICAL);
            b.setGravity(Gravity.CENTER);
            b.setBackground(round(0x00000000, dp(24)));
            TextView t = new TextView(this);
            t.setText(navNames[i]);
            t.setTextSize(11);
            t.setLetterSpacing(0.08f);
            t.setGravity(Gravity.CENTER);
            t.setTypeface(Typeface.DEFAULT_BOLD);
            b.addView(t, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            lp.setMargins(dp(4), 0, dp(4), 0);
            b.setLayoutParams(lp);
            b.setOnClickListener(v -> showPage(idx));
            bar.addView(b);
            navBtns[i] = b;
        }
        return bar;
    }

    private void showPage(int idx) {
        current = idx;
        page.removeAllViews();
        page.setPadding(dp(20), dp(12), dp(20), dp(20));
        switch (idx) {
            case 0: buildHome(); break;
            case 1: buildMarks(); break;
            case 2: buildHomework(); break;
            default: buildSettings(); break;
        }
        for (int i = 0; i < 4; i++) {
            boolean on = i == idx;
            TextView t = (TextView) navBtns[i].getChildAt(0);
            t.setTextColor(on ? Color.WHITE : 0xFF666666);
            if (on) {
                navBtns[i].setBackground(round(0xFF1C1C1C, dp(24)));
            } else {
                navBtns[i].setBackground(round(0x00000000, dp(24)));
            }
        }
    }

    private LinearLayout clockHeader(long day) {
        List<MesApi.Lesson> lessons = Store.dayLessons(this, day);
        Calendar now = Calendar.getInstance();
        String status = Store.statusFor(lessons,
                now.get(Calendar.HOUR_OF_DAY), now.get(Calendar.MINUTE));

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER_HORIZONTAL);
        card.setBackground(round(0xFF101010, dp(28)));
        card.setPadding(dp(20), dp(24), dp(20), dp(24));

        java.util.Calendar cal = java.util.Calendar.getInstance();
        cal.setTimeInMillis(day * 1000L);
        String[] MONTHS = {"ЯНВАРЯ", "ФЕВРАЛЯ", "МАРТА", "АПРЕЛЯ", "МАЯ", "ИЮНЯ", "ИЮЛЯ", "АВГУСТА", "СЕНТЯБРЯ", "ОКТЯБРЯ", "НОЯБРЯ", "ДЕКАБРЯ"};
        String[] DOWS = {"ПН", "ВТ", "СР", "ЧТ", "ПТ", "СБ", "ВС"};
        int dow = Store.dowOf(day);

        TextView date = new TextView(this);
        String weekNum = String.format(java.util.Locale.US, "%02d",
                cal.get(java.util.Calendar.WEEK_OF_YEAR));
        date.setText(DOWS[dow - 1] + ", " + cal.get(Calendar.DAY_OF_MONTH) + " " + MONTHS[cal.get(Calendar.MONTH)]
                + "   •   НЕДЕЛЯ " + weekNum);
        date.setTextColor(0xFF888888);
        date.setTextSize(12);
        date.setLetterSpacing(0.1f);
        card.addView(date, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        clock = new LinearLayout(this);
        clock.setOrientation(LinearLayout.HORIZONTAL);
        clock.setGravity(Gravity.CENTER);
        clock.setPadding(0, dp(8), 0, dp(8));
        TextView clockText = new TextView(this);
        clockText.setText(String.format(java.util.Locale.US, "%02d:%02d",
                now.get(Calendar.HOUR_OF_DAY), now.get(Calendar.MINUTE)));
        clockText.setTextColor(Color.WHITE);
        clockText.setTextSize(52);
        clockText.setTypeface(android.graphics.Typeface.MONOSPACE, Typeface.BOLD);
        clock.addView(clockText);
        card.addView(clock, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView st = new TextView(this);
        st.setText("СЕЙЧАС " + status.toUpperCase());
        st.setTextColor(0xFFAAAAAA);
        st.setTextSize(12);
        st.setLetterSpacing(0.08f);
        card.addView(st, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return card;
    }

    private View assistant() {
        LinearLayout a = new LinearLayout(this);
        a.setOrientation(LinearLayout.HORIZONTAL);
        a.setGravity(Gravity.CENTER_VERTICAL);
        a.setBackground(round(0xFF161616, dp(28)));
        a.setPadding(dp(20), dp(14), dp(20), dp(14));
        LinearLayout txt = new LinearLayout(this);
        txt.setOrientation(LinearLayout.VERTICAL);
        TextView t1 = new TextView(this);
        t1.setText("Ассистент");
        t1.setTextColor(Color.WHITE);
        t1.setTextSize(16);
        t1.setTypeface(Typeface.DEFAULT_BOLD);
        txt.addView(t1);
        TextView t2 = new TextView(this);
        t2.setText("спроси или поручь что угодно");
        t2.setTextColor(0xFF777777);
        t2.setTextSize(12);
        txt.addView(t2);
        a.addView(txt, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView arrow = new TextView(this);
        arrow.setText("↑");
        arrow.setTextColor(0xFF555555);
        arrow.setTextSize(20);
        a.addView(arrow);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(12);
        a.setLayoutParams(lp);
        return a;
    }

    private void buildHome() {
        long today = System.currentTimeMillis() / 1000L;
        page.addView(clockHeader(today));

        LinearLayout capsRow = new LinearLayout(this);
        capsRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout capCard = statCard("КАПЛИ", String.valueOf(Store.streakOf(this)), "подряд с дз");
        capCard.setLayoutParams(new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        capsRow.addView(capCard);
        LinearLayout capCard2 = statCard("УРОКОВ", String.valueOf(Store.dayLessons(this, today).size()), "сегодня");
        LinearLayout.LayoutParams lp2 = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lp2.setMargins(dp(10), 0, 0, 0);
        capCard2.setLayoutParams(lp2);
        capsRow.addView(capsRow.getChildCount() == 0 ? capCard2 : capCard2);
        page.addView(capsRow, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        ((LinearLayout.LayoutParams) capsRow.getLayoutParams()).topMargin = dp(12);

        TextView hwTitle = new TextView(this);
        hwTitle.setText("ДОМАШКА НА ЗАВТРА");
        hwTitle.setTextColor(0xFF888888);
        hwTitle.setTextSize(12);
        hwTitle.setLetterSpacing(0.1f);
        hwTitle.setPadding(0, dp(20), 0, dp(10));
        page.addView(hwTitle);

        long tomorrow = today + 86400;
        List<MesApi.Lesson> tomorrowLessons = Store.dayLessons(this, tomorrow);
        if (tomorrowLessons.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText("ДЗ на завтра нет — отдыхай 🎉");
            empty.setTextColor(0xFF666666);
            empty.setTextSize(14);
            empty.setPadding(dp(4), dp(8), 0, 0);
            page.addView(empty);
        } else {
            for (MesApi.Lesson l : tomorrowLessons) {
                page.addView(homeworkCard(l, 1));
            }
        }
    }

    private LinearLayout statCard(String label, String value, String sub) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(round(0xFF101010, dp(28)));
        card.setPadding(dp(20), dp(18), dp(20), dp(18));
        TextView l = new TextView(this);
        l.setText(label);
        l.setTextColor(0xFF888888);
        l.setTextSize(11);
        l.setLetterSpacing(0.1f);
        card.addView(l);
        TextView v = new TextView(this);
        v.setText(value);
        v.setTextColor(Color.WHITE);
        v.setTextSize(30);
        v.setTypeface(Typeface.DEFAULT_BOLD);
        v.setPadding(0, dp(6), 0, 0);
        card.addView(v);
        TextView s = new TextView(this);
        s.setText(sub);
        s.setTextColor(0xFF555555);
        s.setTextSize(12);
        card.addView(s);
        return card;
    }

    private View homeworkCard(MesApi.Lesson l, int daysLeft) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setBackground(round(0xFF141414, dp(999)));
        card.setPadding(dp(20), dp(14), dp(14), dp(14));

        TextView subj = new TextView(this);
        subj.setText(shorten(l.subject));
        subj.setTextColor(Color.WHITE);
        subj.setTextSize(16);
        subj.setTypeface(Typeface.DEFAULT_BOLD);
        card.addView(subj, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView days = new TextView(this);
        days.setText(daysLeft + " дн");
        days.setTextColor(0xFF777777);
        days.setTextSize(13);
        card.addView(days);

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(8);
        card.setLayoutParams(lp);
        return card;
    }

    private String shorten(String s) {
        if (s == null) return "";
        s = s.trim();
        if (s.length() <= 6) return s;
        String[] words = s.split(" ");
        String w = words[0];
        if (w.length() > 6) w = w.substring(0, 6);
        return w;
    }

    private void buildHomework() {
        TextView title = new TextView(this);
        title.setText("ДОМАШКА");
        title.setTextColor(Color.WHITE);
        title.setTextSize(26);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        page.addView(title);

        long today = System.currentTimeMillis() / 1000L;
        for (int d = 0; d < 7; d++) {
            long day = today + d * 86400L;
            List<MesApi.Lesson> lessons = Store.dayLessons(this, day);
            if (lessons.isEmpty()) continue;
            java.util.Calendar cal = java.util.Calendar.getInstance();
            cal.setTimeInMillis(day * 1000L);
            String[] DOWS = {"ПН", "ВТ", "СР", "ЧТ", "ПТ", "СБ", "ВС"};
            int dow = Store.dowOf(day);
            TextView sub = new TextView(this);
            sub.setText(DOWS[dow - 1] + ", " + cal.get(Calendar.DAY_OF_MONTH));
            sub.setTextColor(0xFF888888);
            sub.setTextSize(12);
            sub.setLetterSpacing(0.1f);
            sub.setPadding(0, dp(18), 0, dp(4));
            page.addView(sub);
            for (MesApi.Lesson l : lessons) {
                LinearLayout row = new LinearLayout(this);
                row.setOrientation(LinearLayout.VERTICAL);
                row.setBackground(round(0xFF141414, dp(20)));
                row.setPadding(dp(18), dp(14), dp(18), dp(14));
                TextView head = new TextView(this);
                head.setText(l.subject + "   •   " + l.startTime);
                head.setTextColor(Color.WHITE);
                head.setTextSize(15);
                head.setTypeface(Typeface.DEFAULT_BOLD);
                row.addView(head);
                TextView hw = new TextView(this);
                hw.setText(l.homework);
                hw.setTextColor(0xFF999999);
                hw.setTextSize(13);
                hw.setPadding(0, dp(4), 0, 0);
                row.addView(hw);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                lp.topMargin = dp(8);
                row.setLayoutParams(lp);
                page.addView(row);
            }
        }
    }

    private void buildMarks() {
        TextView title = new TextView(this);
        title.setText("ОЦЕНКИ");
        title.setTextColor(Color.WHITE);
        title.setTextSize(26);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        page.addView(title);

        long today = System.currentTimeMillis() / 1000L;
        for (String subject : Store.subjects(this)) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.VERTICAL);
            row.setBackground(round(0xFF141414, dp(20)));
            row.setPadding(dp(18), dp(14), dp(18), dp(14));
            TextView s = new TextView(this);
            s.setText(subject);
            s.setTextColor(Color.WHITE);
            s.setTextSize(15);
            s.setTypeface(Typeface.DEFAULT_BOLD);
            row.addView(s);

            LinearLayout marks = new LinearLayout(this);
            marks.setOrientation(LinearLayout.HORIZONTAL);
            int count = 0;
            int sum = 0;
            for (int d = 0; d < 60; d++) {
                long day = today - d * 86400L;
                if (!Store.hasLesson(this, subject, day)) continue;
                int m = Store.markFor(this, subject, day);
                if (m <= 0) continue;
                count++;
                sum += m;
                TextView mv = new TextView(this);
                mv.setText(String.valueOf(m));
                mv.setTextSize(12);
                mv.setTypeface(Typeface.DEFAULT_BOLD);
                mv.setGravity(Gravity.CENTER);
                int color = m >= 5 ? 0xFF4CAF50 : (m >= 4 ? 0xFF8BC34A : 0xFFFF7043);
                GradientDrawable circle = new GradientDrawable();
                circle.setShape(GradientDrawable.OVAL);
                circle.setColor(color);
                mv.setBackground(circle);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(24), dp(24));
                lp.setMargins(dp(4), dp(6), 0, 0);
                mv.setTextColor(Color.BLACK);
                mv.setLayoutParams(lp);
                marks.addView(mv);
            }
            row.addView(marks);
            TextView avg = new TextView(this);
            avg.setText(count == 0 ? "нет оценок" : "средний: " +
                    String.format(java.util.Locale.US, "%.2f", (double) sum / count));
            avg.setTextColor(0xFF777777);
            avg.setTextSize(12);
            avg.setPadding(0, dp(6), 0, 0);
            row.addView(avg);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.topMargin = dp(8);
            row.setLayoutParams(lp);
            page.addView(row);
        }
    }

    private void buildSettings() {
        TextView title = new TextView(this);
        title.setText("НАСТРОЙКИ");
        title.setTextColor(Color.WHITE);
        title.setTextSize(26);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        page.addView(title);

        LinearLayout info = new LinearLayout(this);
        info.setOrientation(LinearLayout.VERTICAL);
        info.setBackground(round(0xFF141414, dp(20)));
        info.setPadding(dp(18), dp(14), dp(18), dp(14));
        TextView l1 = new TextView(this);
        l1.setText("Аккаунт");
        l1.setTextColor(Color.WHITE);
        l1.setTextSize(15);
        l1.setTypeface(Typeface.DEFAULT_BOLD);
        info.addView(l1);
        TextView l2 = new TextView(this);
        l2.setText(Store.isDemo(this) ? "Демо-режим (данные тестовые)" : "Госуслуги");
        l2.setTextColor(0xFF777777);
        l2.setTextSize(13);
        l2.setPadding(0, dp(4), 0, 0);
        info.addView(l2);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(12);
        info.setLayoutParams(lp);
        page.addView(info);

        Button out = new Button(this);
        out.setText("Выйти");
        out.setTextColor(Color.WHITE);
        out.setAllCaps(false);
        out.setTextSize(15);
        out.setBackground(round(0xFF2A1214, dp(28)));
        LinearLayout.LayoutParams olp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(52));
        olp.topMargin = dp(12);
        out.setLayoutParams(olp);
        page.addView(out);
        out.setOnClickListener(v -> {
            Store.logout(this);
            startActivity(new android.content.Intent(this, LoginActivity.class));
            finish();
        });

        TextView ver = new TextView(this);
        ver.setText("Дневник ArneX'a • v1.0");
        ver.setTextColor(0xFF555555);
        ver.setTextSize(12);
        ver.setGravity(Gravity.CENTER);
        ver.setPadding(0, dp(24), 0, 0);
        page.addView(ver);
    }

    private GradientDrawable round(int color, float radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(radius);
        return d;
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }
}
