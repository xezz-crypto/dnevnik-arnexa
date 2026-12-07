package com.arnex.diary;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class LoginActivity extends Activity {

    private EditText login;
    private EditText password;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(Color.BLACK);
        getWindow().setNavigationBarColor(Color.BLACK);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.BLACK);
        root.setPadding(dp(28), dp(80), dp(28), dp(28));

        TextView title = new TextView(this);
        title.setText("Дневник ArneX'a");
        title.setTextColor(Color.WHITE);
        title.setTextSize(30);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        root.addView(title);

        TextView sub = new TextView(this);
        sub.setText("Вход через Госуслуги");
        sub.setTextColor(0xFF9E9E9E);
        sub.setTextSize(15);
        sub.setPadding(0, dp(8), 0, dp(32));
        root.addView(sub);

        login = field(root, "Логин Госуслуг");
        password = field(root, "Пароль");
        password.setTransformationMethod(android.text.method.PasswordTransformationMethod.getInstance());

        Button btn = new Button(this);
        btn.setText("Войти");
        btn.setTextColor(Color.BLACK);
        btn.setTextSize(16);
        btn.setTypeface(Typeface.DEFAULT_BOLD);
        btn.setBackground(round(0xFFFFFFFF, dp(28)));
        btn.setElevation(0);
        LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(56));
        bp.topMargin = dp(24);
        btn.setLayoutParams(bp);
        root.addView(btn);

        Button demo = new Button(this);
        demo.setText("Демо-режим");
        demo.setTextColor(Color.WHITE);
        demo.setTextSize(15);
        demo.setAllCaps(false);
        demo.setBackground(round(0xFF1A1A1A, dp(28)));
        demo.setElevation(0);
        LinearLayout.LayoutParams dp2 = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(56));
        dp2.topMargin = dp(12);
        demo.setLayoutParams(dp2);
        root.addView(demo);

        TextView note = new TextView(this);
        note.setText("Данные хранятся только на устройстве. Если API Госуслуг недоступно, включится демо-режим с тестовыми данными.");
        note.setTextColor(0xFF666666);
        note.setTextSize(12);
        note.setPadding(0, dp(28), 0, 0);
        root.addView(note);

        setContentView(root);

        btn.setOnClickListener(v -> tryLogin(false));
        demo.setOnClickListener(v -> enterDemo());
    }

    private void tryLogin(boolean force) {
        String l = login.getText().toString().trim();
        String p = password.getText().toString();
        if (l.isEmpty() || p.isEmpty()) {
            Toast.makeText(this, "Введите логин и пароль", Toast.LENGTH_SHORT).show();
            return;
        }
        MesApi.login(l, p, new MesApi.Callback() {
            @Override
            public void onSuccess(org.json.JSONObject json) {
                runOnUiThread(() -> {
                    String token = json.optString("access_token", json.optString("token", "demo-token"));
                    Store.setToken(LoginActivity.this, token, l);
                    Store.setDemo(LoginActivity.this, false);
                    startActivity(new Intent(LoginActivity.this, MainActivity.class));
                    finish();
                });
            }

            @Override
            public void onError(String message) {
                runOnUiThread(() -> {
                    Store.setToken(LoginActivity.this, "demo-token", l);
                    Store.setDemo(LoginActivity.this, true);
                    Toast.makeText(LoginActivity.this,
                            "Сервис недоступен, включён демо-режим", Toast.LENGTH_LONG).show();
                    startActivity(new Intent(LoginActivity.this, MainActivity.class));
                    finish();
                });
            }
        });
    }

    private void enterDemo() {
        Store.setToken(this, "demo-token", "demo");
        Store.setDemo(this, true);
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }

    private EditText field(LinearLayout root, String hint) {
        EditText et = new EditText(this);
        et.setHint(hint);
        et.setHintTextColor(0xFF666666);
        et.setTextColor(Color.WHITE);
        et.setTextSize(16);
        et.setBackground(round(0xFF141414, dp(16)));
        et.setPadding(dp(20), dp(16), dp(20), dp(16));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(12);
        et.setLayoutParams(lp);
        root.addView(et);
        return et;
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
