package com.arnex.diary;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {

    private static final int GREEN = 0xFFC6FF6F;
    private static final int GREEN_DIM = 0xFF9FE83F;
    private static final int RED = 0xFFFF7A6F;
    private static final int ORANGE = 0xFFFFB36F;
    private static final int TEXT = 0xFFFFFFFF;
    private static final int TEXT_DIM = 0x8CFFFFFF;
    private static final int TEXT_FAINT = 0x59FFFFFF;
    private static final int CARD = 0xFF14171C;
    private static final int CARD_STROKE = 0x1FFFFFFF;

    private static final String[] TABS = {"НЕДЕЛЯ", "ОЦЕНКИ", "ДОМАШКА", "НАСТРОЙКИ"};

    private FrameLayout pageHost;
    private final TextView[] tabViews = new TextView[TABS.length];
    private ScrollView[] pages = new ScrollView[TABS.length];
    private int current = -1;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private TextView digitalClock;
    private int expandedIndex = -1;

    private int dp(float v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (Store.getToken(this) == null && !Store.isDemo(this)) {
            startActivity(new android.content.Intent(this, LoginActivity.class));
            finish();
            return;
        }

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.BLACK);

        pageHost = new FrameLayout(this);
        root.addView(pageHost, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));

        root.addView(buildBottomNav(), new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                (int) (dp(66) + dp(22))));

        setContentView(root);
        switchTab(0);
        tick();
    }

    private void tick() {
        if (digitalClock != null) {
            Calendar c = Calendar.getInstance();
            digitalClock.setText(String.format(Locale.US, "%02d:%02d",
                    c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE)));
        }
        handler.postDelayed(this::tick, 1000);
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }

    private LinearLayout buildBottomNav() {
        LinearLayout panelWrap = new LinearLayout(this);
        panelWrap.setOrientation(LinearLayout.VERTICAL);
        panelWrap.setPadding(dp(12), dp(8), dp(12), dp(14));

        GradientDrawable glow = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{0x26C6FF6F, 0x00000000});
        panelWrap.setBackground(glow);

        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.HORIZONTAL);
        GradientDrawable glass = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{0x2EFFFFFF, 0x14FFFFFF, 0x0DFFFFFF});
        glass.setCornerRadius(dp(26));
        glass.setStroke(dp(1), 0x46FFFFFF);
        panel.setBackground(glass);
        panel.setPadding(dp(6), dp(6), dp(6), dp(6));

        for (int i = 0; i < TABS.length; i++) {
            final int idx = i;
            TextView t = new TextView(this);
            t.setText(TABS[i]);
            t.setTextSize(13);
            t.setTypeface(Typeface.DEFAULT_BOLD);
            t.setLetterSpacing(0.06f);
            t.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, (int) dp(54), 1f);
            p.setMargins(dp(3), 0, dp(3), 0);
            panel.addView(t, p);
            t.setOnClickListener(v -> switchTab(idx));
            tabViews[i] = t;
        }
        panelWrap.addView(panel, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        return panelWrap;
    }

    private void restyleTabs() {
        for (int i = 0; i < tabViews.length; i++) {
            TextView t = tabViews[i];
            if (i == current) {
                t.setTextColor(Color.BLACK);
                GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                        new int[]{GREEN, GREEN_DIM});
                g.setCornerRadius(dp(20));
                t.setBackground(g);
            } else {
                t.setTextColor(0xB3FFFFFF);
                GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                        new int[]{0x24FFFFFF, 0x0FFFFFFF});
                g.setCornerRadius(dp(20));
                g.setStroke(dp(1), 0x33FFFFFF);
                t.setBackground(g);
            }
            t.setPressed(false);
        }
    }

    private void switchTab(int idx) {
        if (idx == current) return;
        int prev = current;
        current = idx;
        restyleTabs();
        final ScrollView oldPage = prev >= 0 ? pages[prev] : null;
        pages[idx] = buildPage(idx);
        pageHost.addView(pages[idx], new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        View newPage = pages[idx];
        newPage.setAlpha(0f);
        newPage.setTranslationX(idx > prev ? dp(24) : -dp(24));
        if (oldPage != null) {
            oldPage.animate().alpha(0f).translationX(idx > prev ? -dp(18) : dp(18)).setDuration(170)
                    .withEndAction(() -> pageHost.removeView(oldPage));
        }
        newPage.animate().alpha(1f).translationX(0f).setDuration(220)
                .setInterpolator(new DecelerateInterpolator());
    }

    private ScrollView buildPage(int idx) {
        switch (idx) {
            case 0: return buildWeek();
            case 1: return buildGrades();
            case 2: return buildHomework();
            default: return buildSettings();
        }
    }

    private ScrollView scroll(LinearLayout content) {
        ScrollView sc = new ScrollView(this);
        sc.setFillViewport(true);
        sc.setOverScrollMode(View.OVER_SCROLL_NEVER);
        sc.addView(content, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT));
        sc.setBackgroundColor(Color.BLACK);
        return sc;
    }

    private LinearLayout column() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setPadding(dp(20), dp(24), dp(20), dp(24));
        return l;
    }

    private GradientDrawable cardBg(int fill) {
        GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{fill, 0xFF101318});
        g.setCornerRadius(dp(22));
        g.setStroke(dp(1), CARD_STROKE);
        return g;
    }

    private LinearLayout card() {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setBackground(cardBg(CARD));
        c.setPadding(dp(18), dp(16), dp(18), dp(16));
        pressAnim(c);
        return c;
    }

    private void pressAnim(View v) {
        v.setOnTouchListener((view, ev) -> {
            switch (ev.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    view.animate().scaleX(0.975f).scaleY(0.975f).setDuration(90).start();
                    break;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    view.animate().scaleX(1f).scaleY(1f).setDuration(140)
                            .setInterpolator(new DecelerateInterpolator()).start();
                    break;
            }
            return false;
        });
    }

    private void add(LinearLayout parent, View v, int l, int t, int r, int b) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        p.setMargins(dp(l), dp(t), dp(r), dp(b));
        parent.addView(v, p);
    }

    private TextView text(String s, float size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
        return t;
    }

    private TextView label(String s) {
        TextView t = text(s, 11, TEXT_FAINT, true);
        t.setLetterSpacing(0.14f);
        return t;
    }

    private String dateLine() {
        Calendar c = Calendar.getInstance();
        String[] months = {"ЯНВАРЯ", "ФЕВРАЛЯ", "МАРТА", "АПРЕЛЯ", "МАЯ", "ИЮНЯ", "ИЮЛЯ",
                "АВГУСТА", "СЕНТЯБРЯ", "ОКТЯБРЯ", "НОЯБРЯ", "ДЕКАБРЯ"};
        String[] dows = {"ПН", "ВТ", "СР", "ЧТ", "ПТ", "СБ", "ВС"};
        int week = c.get(Calendar.WEEK_OF_YEAR);
        return String.format(Locale.US, "%s, %d %s • НЕДЕЛЯ %d",
                dows[(c.get(Calendar.DAY_OF_WEEK) + 5) % 7],
                c.get(Calendar.DAY_OF_MONTH), months[c.get(Calendar.MONTH)], week);
    }

    private View gradeCircle(int value) {
        TextView t = text(String.valueOf(value), 14, Color.BLACK, true);
        t.setGravity(Gravity.CENTER);
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.OVAL);
        g.setColor(colorFor(value));
        t.setBackground(g);
        return t;
    }

    private int colorFor(int v) {
        switch (v) {
            case 5: return GREEN;
            case 4: return 0xFFB5E86F;
            case 3: return ORANGE;
            default: return RED;
        }
    }

    private View avgBadge(double avg) {
        LinearLayout wrap = new LinearLayout(this);
        wrap.setOrientation(LinearLayout.HORIZONTAL);
        wrap.setGravity(Gravity.CENTER_VERTICAL);
        int trend = trendArrow(avg);
        String arrow = trend > 0 ? "▲" : (trend < 0 ? "▼" : "—");
        TextView a = text(arrow, 12, trend > 0 ? GREEN : (trend < 0 ? RED : TEXT_DIM), true);
        String avgStr = String.format(Locale.US, "%.2f", avg).replace('.', ',');
        TextView v = text(avgStr, 15, Color.WHITE, true);
        wrap.addView(a);
        wrap.addView(v, margin(dp(4), 0, 0, 0));
        return wrap;
    }

    private LinearLayout.LayoutParams margin(int l, int t, int r, int b) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        p.setMargins(dp(l), dp(t), dp(r), dp(b));
        return p;
    }

    private int trendArrow(double avg) {
        if (avg >= 4.5) return 1;
        if (avg >= 3.5) return 0;
        return -1;
    }

    private ScrollView buildWeek() {
        LinearLayout content = column();

        add(content, label(dateLine()), 2, 0, 0, 10);

        LinearLayout clockCard = card();
        clockCard.setGravity(Gravity.CENTER_HORIZONTAL);
        clockCard.setPadding(dp(20), dp(26), dp(20), dp(26));

        digitalClock = text("00:00", 54, TEXT, true);
        digitalClock.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        digitalClock.setLetterSpacing(0.04f);
        clockCard.addView(digitalClock, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        Calendar c = Calendar.getInstance();
        List<MesApi.Lesson> today = Store.dayLessons(this, todayDay());
        TextView status = text("СЕЙЧАС " + Store.statusFor(today, c.get(Calendar.HOUR_OF_DAY),
                c.get(Calendar.MINUTE)).toUpperCase(), 11, TEXT_DIM, true);
        status.setLetterSpacing(0.12f);
        status.setGravity(Gravity.CENTER);
        clockCard.addView(status, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        ((LinearLayout.LayoutParams) status.getLayoutParams()).topMargin = dp(10);
        add(content, clockCard, 0, 0, 0, 12);

        add(content, assistantCard(), 0, 0, 0, 12);

        LinearLayout capsRow = new LinearLayout(this);
        capsRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout capCard = statCard("КАПЛИ • СЕРИЯ", String.valueOf(Store.streakOf(this)), "подряд с дз 💧");
        capsRow.addView(capCard, new LinearLayout.LayoutParams(0, -2, 1f));
        LinearLayout lesCard = statCard("УРОКОВ", String.valueOf(today.size()), "сегодня");
        LinearLayout.LayoutParams lp2 = new LinearLayout.LayoutParams(0, -2, 1f);
        lp2.setMargins(dp(10), 0, 0, 0);
        capsRow.addView(lesCard, lp2);
        add(content, capsRow, 0, 0, 0, 16);

        add(content, label("ДОМАШКА НА ЗАВТРА"), 2, 0, 0, 10);
        List<MesApi.Lesson> tomorrow = Store.dayLessons(this, todayDay() + 86400);
        if (tomorrow.isEmpty()) {
            add(content, text("ДЗ на завтра нет — отдыхай 🎉", 13, TEXT_DIM, false), 4, 2, 0, 8);
        } else {
            for (MesApi.Lesson l : tomorrow) {
                add(content, homeworkPill(l, 1), 0, 0, 0, 8);
            }
        }

        add(content, label("СЕГОДНЯ"), 2, 14, 0, 10);
        if (today.isEmpty()) {
            add(content, text("Уроков сегодня нет", 13, TEXT_DIM, false), 4, 2, 0, 8);
        } else {
            for (MesApi.Lesson l : today) {
                add(content, lessonRow(l), 0, 0, 0, 8);
            }
        }
        return scroll(content);
    }

    private LinearLayout statCard(String title, String value, String sub) {
        LinearLayout c = card();
        c.addView(label(title));
        TextView v = text(value, 30, TEXT, true);
        c.addView(v, margin(0, dp(6), 0, 0));
        c.addView(text(sub, 12, TEXT_FAINT, false), margin(0, dp(2), 0, 0));
        return c;
    }

    private LinearLayout assistantCard() {
        LinearLayout a = card();
        a.setOrientation(LinearLayout.HORIZONTAL);
        a.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout txt = new LinearLayout(this);
        txt.setOrientation(LinearLayout.VERTICAL);
        txt.addView(text("Ассистент", 16, TEXT, true));
        txt.addView(text("спроси или поручь что угодно", 12, TEXT_FAINT, false), margin(0, dp(3), 0, 0));
        a.addView(txt, new LinearLayout.LayoutParams(0, -2, 1f));
        TextView arrow = text("↑", 20, TEXT_DIM, true);
        a.addView(arrow);
        return a;
    }

    private LinearLayout homeworkPill(MesApi.Lesson l, int daysLeft) {
        LinearLayout c = card();
        c.setOrientation(LinearLayout.HORIZONTAL);
        c.setGravity(Gravity.CENTER_VERTICAL);
        ((GradientDrawable) c.getBackground()).setCornerRadius(dp(999));
        c.setPadding(dp(20), dp(13), dp(14), dp(13));
        TextView subj = text(shorten(l.subject), 16, TEXT, true);
        c.addView(subj, new LinearLayout.LayoutParams(0, -2, 1f));
        c.addView(text(daysLeft + " дн", 13, TEXT_DIM, false));
        return c;
    }

    private String shorten(String s) {
        if (s == null) return "";
        s = s.trim();
        if (s.length() <= 6) return s;
        return s.split(" ")[0].substring(0, 6);
    }

    private LinearLayout lessonRow(MesApi.Lesson l) {
        LinearLayout c = card();
        c.setOrientation(LinearLayout.HORIZONTAL);
        c.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout left = new LinearLayout(this);
        left.setOrientation(LinearLayout.VERTICAL);
        left.addView(text(l.subject, 14, TEXT, true));
        left.addView(text(l.startTime + " – " + l.endTime + " • каб. " + l.room,
                11, TEXT_FAINT, false), margin(0, dp(3), 0, 0));
        c.addView(left, new LinearLayout.LayoutParams(0, -2, 1f));
        if (!l.mark.isEmpty()) {
            c.addView(gradeCircle(Integer.parseInt(l.mark)),
                    new LinearLayout.LayoutParams((int) dp(30), (int) dp(30)));
        }
        return c;
    }

    private ScrollView buildGrades() {
        expandedIndex = -1;
        LinearLayout content = column();

        add(content, label("ОЦЕНКИ"), 2, 0, 0, 6);
        add(content, text("2 четверть", 26, TEXT, true), 2, 0, 0, 2);
        add(content, text("9 ноября – 30 декабря", 12, TEXT_FAINT, false), 2, 0, 0, 18);

        List<String> subjects = Store.subjects(this);
        for (int i = 0; i < subjects.size(); i++) {
            add(content, subjectCard(subjects.get(i), i), 0, 0, 0, 10);
        }
        return scroll(content);
    }

    private LinearLayout subjectCard(final String subject, final int index) {
        final LinearLayout card = card();
        final double avg = Store.avgFor(this, subject);
        final List<Store.Mark> marks = Store.quarterMarks(this, subject);

        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout left = new LinearLayout(this);
        left.setOrientation(LinearLayout.VERTICAL);
        TextView name = text(subject, 15, TEXT, true);
        left.addView(name);
        left.addView(text(marks.isEmpty() ? "нет оценок"
                        : ("2 четверть • " + marks.size() + " оценок"),
                11, marks.isEmpty() ? TEXT_FAINT : TEXT_FAINT, false), margin(0, dp(3), 0, 0));
        head.addView(left, new LinearLayout.LayoutParams(0, -2, 1f));
        head.addView(avgBadge(avg));

        final LinearLayout detail = new LinearLayout(this);
        detail.setOrientation(LinearLayout.VERTICAL);
        detail.setVisibility(View.GONE);
        detail.setPadding(0, dp(14), 0, 0);
        HorizontalScrollView hs = new HorizontalScrollView(this);
        hs.setHorizontalScrollBarEnabled(false);
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        for (Store.Mark m : marks) {
            LinearLayout cell = new LinearLayout(this);
            cell.setOrientation(LinearLayout.VERTICAL);
            cell.setGravity(Gravity.CENTER_HORIZONTAL);
            View circle = gradeCircle(m.value);
            int cd = (int) dp(34);
            LinearLayout.LayoutParams cpl = new LinearLayout.LayoutParams(cd, cd);
            cpl.setMargins(dp(3), 0, dp(3), 0);
            cell.addView(circle, cpl);
            cell.addView(text(m.date, 9, TEXT_FAINT, false), margin(0, dp(4), 0, 0));
            row.addView(cell);
        }
        hs.addView(row);
        detail.addView(hs);

        card.addView(head);
        card.addView(detail);
        card.setOnClickListener(v -> toggleSubject(card, detail, index));
        return card;
    }

    private void toggleSubject(final LinearLayout card, final LinearLayout detail, final int index) {
        boolean show = detail.getVisibility() != View.VISIBLE;
        if (show) {
            expandedIndex = index;
            detail.setVisibility(View.VISIBLE);
            detail.measure(View.MeasureSpec.UNSPECIFIED, View.MeasureSpec.UNSPECIFIED);
            final int target = detail.getMeasuredHeight();
            ValueAnimator a = ValueAnimator.ofInt(0, target);
            a.setDuration(260);
            a.setInterpolator(new DecelerateInterpolator());
            a.addUpdateListener(anim -> {
                int val = (int) anim.getAnimatedValue();
                LinearLayout.LayoutParams p = (LinearLayout.LayoutParams) detail.getLayoutParams();
                p.height = val;
                detail.setLayoutParams(p);
                detail.setAlpha(val / (float) target);
            });
            a.addListener(new android.animation.AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(android.animation.Animator animation) {
                    LinearLayout.LayoutParams p = (LinearLayout.LayoutParams) detail.getLayoutParams();
                    p.height = LinearLayout.LayoutParams.WRAP_CONTENT;
                    detail.setLayoutParams(p);
                }
            });
            a.start();
            card.animate().scaleY(1.012f).setDuration(260).setInterpolator(new DecelerateInterpolator())
                    .withEndAction(() -> card.animate().scaleY(1f).setDuration(160).start()).start();
        } else {
            if (expandedIndex == index) expandedIndex = -1;
            final int from = detail.getHeight();
            ValueAnimator a = ValueAnimator.ofInt(from, 0);
            a.setDuration(220);
            a.setInterpolator(new DecelerateInterpolator());
            a.addUpdateListener(anim -> {
                int val = (int) anim.getAnimatedValue();
                LinearLayout.LayoutParams p = (LinearLayout.LayoutParams) detail.getLayoutParams();
                p.height = val;
                detail.setLayoutParams(p);
                detail.setAlpha(val / (float) from);
            });
            a.addListener(new android.animation.AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(android.animation.Animator animation) {
                    detail.setVisibility(View.GONE);
                    detail.setAlpha(1f);
                }
            });
            a.start();
        }
    }

    private long todayDay() {
        return Calendar.getInstance().getTimeInMillis() / 1000;
    }

    private ScrollView buildHomework() {
        LinearLayout content = column();
        add(content, label("ДОМАШКА"), 2, 0, 0, 6);
        add(content, text("Задания на неделю", 26, TEXT, true), 2, 0, 0, 18);

        String[] days = {"ПН", "ВТ", "СР", "ЧТ", "ПТ", "СБ", "ВС"};
        String[] months = {"янв", "фев", "мар", "апр", "мая", "июн", "июл", "авг", "сен", "окт", "ноя", "дек"};
        long base = todayDay();
        int added = 0;
        for (int d = 0; d < 7; d++) {
            long day = base + d * 86400L;
            List<MesApi.Lesson> lessons = Store.dayLessons(this, day);
            if (lessons.isEmpty()) continue;
            added++;
            Calendar cal = Calendar.getInstance();
            cal.setTimeInMillis(day * 1000L);
            String head = d == 0 ? "СЕГОДНЯ" : (d == 1 ? "ЗАВТРА"
                    : days[(cal.get(Calendar.DAY_OF_WEEK) + 5) % 7] + ", "
                    + cal.get(Calendar.DAY_OF_MONTH) + " " + months[cal.get(Calendar.MONTH)]);
            add(content, label(head), 2, d == 0 ? 0 : 14, 0, 10);
            for (MesApi.Lesson l : lessons) {
                add(content, hwCard(l), 0, 0, 0, 8);
            }
        }
        if (added == 0) {
            add(content, text("Заданий на неделю нет 💧", 14, TEXT_DIM, false), 4, 4, 0, 0);
        }
        return scroll(content);
    }

    private LinearLayout hwCard(MesApi.Lesson l) {
        LinearLayout c = card();
        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setGravity(Gravity.CENTER_VERTICAL);
        TextView subj = text(l.subject, 15, TEXT, true);
        subj.setMaxLines(2);
        head.addView(subj, new LinearLayout.LayoutParams(0, -2, 1f));
        if (!l.mark.isEmpty()) {
            head.addView(gradeCircle(Integer.parseInt(l.mark)),
                    new LinearLayout.LayoutParams((int) dp(28), (int) dp(28)));
        }
        c.addView(head);
        TextView hw = text(l.homework, 13, TEXT_DIM, false);
        c.addView(hw, margin(0, dp(8), 0, 0));
        c.addView(text("Урок " + l.number + " • " + l.startTime, 11, TEXT_FAINT, false),
                margin(0, dp(8), 0, 0));
        return c;
    }

    private ScrollView buildSettings() {
        LinearLayout content = column();
        add(content, label("НАСТРОЙКИ"), 2, 0, 0, 6);
        add(content, text("Профиль", 26, TEXT, true), 2, 0, 0, 18);

        LinearLayout prof = card();
        TextView avatar = text("A", 22, Color.BLACK, true);
        avatar.setGravity(Gravity.CENTER);
        GradientDrawable av = new GradientDrawable();
        av.setShape(GradientDrawable.OVAL);
        av.setColor(GREEN);
        avatar.setBackground(av);
        prof.addView(avatar, new LinearLayout.LayoutParams((int) dp(56), (int) dp(56)));
        prof.addView(text(Store.getLogin(this) != null ? Store.getLogin(this) : "Ученик",
                17, TEXT, true), margin(0, dp(12), 0, 0));
        prof.addView(text(Store.isDemo(this) ? "Демо-режим" : "Вход через Госуслуги",
                12, Store.isDemo(this) ? ORANGE : GREEN, false), margin(0, dp(3), 0, 0));
        add(content, prof, 0, 0, 0, 14);

        LinearLayout info = card();
        info.addView(label("О ПРИЛОЖЕНИИ"));
        info.addView(text("Дневник ArneX'a 2.0", 14, TEXT, true), margin(0, dp(8), 0, 0));
        info.addView(text("Оценки, домашка и расписание. Прямой вход в ЭЖД и через Госуслуги (ЕСИА). В демо-режиме данные генерируются локально.", 12, TEXT_DIM, false), margin(0, dp(6), 0, 0));
        add(content, info, 0, 0, 0, 14);

        LinearLayout exit = card();
        exit.setOnClickListener(v -> {
            Store.logout(MainActivity.this);
            Toast.makeText(this, "Вышел из аккаунта", Toast.LENGTH_SHORT).show();
            startActivity(new android.content.Intent(this, LoginActivity.class));
            finish();
        });
        TextView exitT = text("ВЫЙТИ ИЗ АККАУНТА", 14, RED, true);
        exitT.setGravity(Gravity.CENTER);
        exit.addView(exitT);
        add(content, exit, 0, 0, 0, 8);

        TextView ver = text("v2.0 • сделано для ArneX", 11, TEXT_FAINT, false);
        ver.setGravity(Gravity.CENTER);
        add(content, ver, 0, 12, 0, 0);
        return scroll(content);
    }
}
