package com.arnex.diary;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

public class LoginActivity extends Activity {

    private static final int GREEN = 0xFFC6FF6F;
    private static final int CARD = 0xFF15181D;
    private EditText loginField;
    private EditText passField;
    private TextView loginBtn;

    private int dp(float v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (Store.getToken(this) != null || Store.isDemo(this)) {
            startActivity(new Intent(this, MainActivity.class));
            finish();
            return;
        }

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.BLACK);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setPadding(dp(28), dp(48), dp(28), dp(28));

        TextView logo = new TextView(this);
        logo.setText("💧");
        logo.setTextSize(44);
        logo.setGravity(Gravity.CENTER);
        root.addView(logo, lp(-2, -2, 0, 0, 0, 0));

        TextView title = new TextView(this);
        title.setText("Дневник ArneX'a");
        title.setTextColor(Color.WHITE);
        title.setTextSize(26);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        root.addView(title, lp(-2, -2, 0, 18, 0, 0));

        TextView sub = new TextView(this);
        sub.setText("Вход через Госуслуги");
        sub.setTextColor(0x8CFFFFFF);
        sub.setTextSize(14);
        root.addView(sub, lp(-2, -2, 0, 26, 0, 0));

        loginField = field("Логин или e-mail");
        root.addView(loginField, lp(-1, dp(52), 0, 14, 0, 0));
        passField = field("Пароль");
        passField.setTransformationMethod(new android.text.method.PasswordTransformationMethod());
        root.addView(passField, lp(-1, dp(52), 0, 12, 0, 0));

        loginBtn = button("ВОЙТИ", true);
        loginBtn.setOnClickListener(v -> doLogin());
        root.addView(loginBtn, lp(-1, dp(56), 0, 22, 0, 0));

        TextView esiaBtn = button("ВОЙТИ ЧЕРЕЗ ГOСУСЛУГИ", false);
        esiaBtn.setOnClickListener(v ->
                startActivity(new Intent(this, EsiaLoginActivity.class)));
        root.addView(esiaBtn, lp(-1, dp(56), 0, 12, 0, 0));

        TextView demoBtn = button("ДЕМО-РЕЖИМ", false);
        demoBtn.setOnClickListener(v -> enterDemo());
        root.addView(demoBtn, lp(-1, dp(56), 0, 12, 0, 0));

        TextView hint = new TextView(this);
        hint.setText("Прямой вход в API ЭЖД работает не во всех регионах.\nЕсли не получится — используй демо-режим.");
        hint.setTextColor(0x59FFFFFF);
        hint.setTextSize(12);
        hint.setGravity(Gravity.CENTER);
        root.addView(hint, lp(-2, -2, 0, 24, 0, 0));

        setContentView(root);

        if (getIntent().getBooleanExtra("esia_failed", false)) {
            Toast.makeText(this, "Вход через Госуслуги недоступен: нужен зарегистрированный client_id", Toast.LENGTH_LONG).show();
        }
    }

    private LinearLayout.LayoutParams lp(int w, int h, int l, int t, int r, int b) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(w, h);
        p.setMargins(dp(l), dp(t), dp(r), dp(b));
        return p;
    }

    private EditText field(String hint) {
        EditText e = new EditText(this);
        e.setHint(hint);
        e.setTextColor(Color.WHITE);
        e.setHintTextColor(0x59FFFFFF);
        e.setTextSize(15);
        e.setPadding(dp(18), 0, dp(18), 0);
        e.setBackground(round(0xFF101318, 0xFF2A2F38, dp(18), dp(1)));
        return e;
    }

    private TextView button(String text, boolean primary) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setGravity(Gravity.CENTER);
        t.setTextSize(14);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setLetterSpacing(0.08f);
        if (primary) {
            t.setTextColor(Color.BLACK);
            t.setBackground(round(GREEN, GREEN, dp(20), 0));
        } else {
            t.setTextColor(Color.WHITE);
            t.setBackground(round(0x14FFFFFF, 0x40FFFFFF, dp(20), dp(1)));
        }
        return t;
    }

    private GradientDrawable round(int fill, int stroke, float radius, float strokeW) {
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.RECTANGLE);
        g.setCornerRadius(radius);
        g.setColor(fill);
        if (strokeW > 0) {
            g.setStroke((int) strokeW, stroke);
        }
        return g;
    }

    private void doLogin() {
        String login = loginField.getText().toString().trim();
        String pass = passField.getText().toString();
        if (login.isEmpty() || pass.isEmpty()) {
            Toast.makeText(this, "Заполни логин и пароль", Toast.LENGTH_SHORT).show();
            return;
        }
        setBusy(true);
        MesApi.login(login, pass, new MesApi.Callback() {
            @Override
            public void onSuccess(org.json.JSONObject json) {
                String token = json.optString("access_token", json.optString("token", ""));
                runOnUiThread(() -> {
                    setBusy(false);
                    if (token.isEmpty()) {
                        fail("Сервер не вернул токен");
                        return;
                    }
                    Store.setToken(LoginActivity.this, token, login);
                    Store.setDemo(LoginActivity.this, false);
                    go();
                });
            }

            @Override
            public void onError(String message) {
                runOnUiThread(() -> {
                    setBusy(false);
                    fail(message);
                });
            }
        });
    }

    private void setBusy(boolean busy) {
        loginBtn.setEnabled(!busy);
        loginBtn.setText(busy ? "ВХОД…" : "ВОЙТИ");
    }

    private void fail(String message) {
        Toast.makeText(this, "Не удалось войти: " + message + "\nОткрываю демо-режим", Toast.LENGTH_LONG).show();
        enterDemo();
    }

    private void enterDemo() {
        Store.setDemo(this, true);
        Store.setLogin(this, "Демо-ученик");
        go();
    }

    private void go() {
        startActivity(new Intent(this, MainActivity.class));
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        finish();
    }
}
