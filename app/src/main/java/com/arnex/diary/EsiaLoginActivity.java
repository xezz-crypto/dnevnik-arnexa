package com.arnex.diary;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.webkit.CookieManager;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.net.URI;

@SuppressLint("SetJavaScriptEnabled")
public class EsiaLoginActivity extends Activity {

    private WebView web;
    private boolean done = false;
    private boolean errorShown = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        LinearLayout root = new LinearLayout(this);
        root.setBackgroundColor(Color.BLACK);
        web = new WebView(this);
        root.addView(web, new LinearLayout.LayoutParams(-1, -1));
        setContentView(root);

        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setDomStorageEnabled(true);
        CookieManager.getInstance().setAcceptCookie(true);

        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                return handle(request.getUrl().toString());
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                return handle(url);
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                if (url.contains("error=") || url.contains("/error")) {
                    showError();
                    return;
                }
                view.evaluateJavascript("document.title", v -> {
                    if (v != null && (v.contains("Ошибка") || v.contains("ошибк")
                            || v.toLowerCase().contains("error"))) {
                        showError();
                    }
                });
            }
        });

        web.loadUrl(MesApi.buildEsiaUrl("diary_" + System.currentTimeMillis()));
    }

    private void showError() {
        if (errorShown) return;
        errorShown = true;

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.BLACK);
        root.setGravity(android.view.Gravity.CENTER);
        int pad = (int) (28 * getResources().getDisplayMetrics().density);
        root.setPadding(pad, pad, pad, pad);

        TextView icon = new TextView(this);
        icon.setText("✕");
        icon.setTextColor(0xFFFF7A6F);
        icon.setTextSize(30);
        icon.setGravity(android.view.Gravity.CENTER);
        android.graphics.drawable.GradientDrawable g = new android.graphics.drawable.GradientDrawable();
        g.setShape(android.graphics.drawable.GradientDrawable.OVAL);
        g.setColor(0x26FF7A6F);
        icon.setBackground(g);
        LinearLayout.LayoutParams ip = new LinearLayout.LayoutParams(
                (int) (72 * getResources().getDisplayMetrics().density),
                (int) (72 * getResources().getDisplayMetrics().density));
        ip.gravity = android.view.Gravity.CENTER;
        root.addView(icon, ip);

        TextView title = new TextView(this);
        title.setText("Вход через Госуслуги недоступен");
        title.setTextColor(Color.WHITE);
        title.setTextSize(19);
        title.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        title.setGravity(android.view.Gravity.CENTER);
        LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(-2, -2);
        tp.topMargin = (int) (20 * getResources().getDisplayMetrics().density);
        root.addView(title, tp);

        TextView msg = new TextView(this);
        msg.setText("ЕСИА принимает только приложения, зарегистрированные в Госуслугах (client_id + подпись). Сторонние дневники так подключить нельзя.\n\nРаботает прямой вход по логину/паролю и демо-режим.");
        msg.setTextColor(0x8CFFFFFF);
        msg.setTextSize(13);
        msg.setGravity(android.view.Gravity.CENTER);
        LinearLayout.LayoutParams mp = new LinearLayout.LayoutParams(-2, -2);
        mp.topMargin = (int) (12 * getResources().getDisplayMetrics().density);
        root.addView(msg, mp);

        TextView ok = new TextView(this);
        ok.setText("ПОНЯТНО");
        ok.setTextColor(Color.BLACK);
        ok.setTextSize(13);
        ok.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        ok.setLetterSpacing(0.08f);
        ok.setGravity(android.view.Gravity.CENTER);
        android.graphics.drawable.GradientDrawable bg = new android.graphics.drawable.GradientDrawable();
        bg.setCornerRadius(20 * getResources().getDisplayMetrics().density);
        bg.setColor(0xFFC6FF6F);
        ok.setBackground(bg);
        LinearLayout.LayoutParams op = new LinearLayout.LayoutParams(-1,
                (int) (52 * getResources().getDisplayMetrics().density));
        op.topMargin = (int) (28 * getResources().getDisplayMetrics().density);
        ok.setOnClickListener(v -> finish());
        root.addView(ok, op);

        setContentView(root);
    }

    private boolean handle(String url) {
        if (done) return true;
        if (url.startsWith(MesApi.ESIA_REDIRECT) || url.contains("arnex://diary/esia")) {
            done = true;
            String code = param(url, "code");
            String token = param(url, "access_token");
            if (!token.isEmpty()) {
                Store.setToken(this, token, "Госуслуги");
                Store.setDemo(this, false);
                ok();
                return true;
            }
            if (!code.isEmpty()) {
                MesApi.exchangeEsiaCode(code, new MesApi.Callback() {
                    @Override
                    public void onSuccess(org.json.JSONObject json) {
                        String t = json.optString("access_token", "");
                        runOnUiThread(() -> {
                            if (!t.isEmpty()) {
                                Store.setToken(EsiaLoginActivity.this, t, "Госуслуги");
                                Store.setDemo(EsiaLoginActivity.this, false);
                                ok();
                            } else {
                                fail();
                            }
                        });
                    }

                    @Override
                    public void onError(String message) {
                        runOnUiThread(EsiaLoginActivity.this::fail);
                    }
                });
                return true;
            }
            fail();
            return true;
        }
        return false;
    }

    private void ok() {
        Toast.makeText(this, "Вход выполнен", Toast.LENGTH_SHORT).show();
        startActivity(new android.content.Intent(this, MainActivity.class));
        finish();
    }

    private void fail() {
        Toast.makeText(this, "ЕСИА не отдала токен: приложение должно быть зарегистрировано в Госуслугах (client_id). Используй прямой вход или демо.", Toast.LENGTH_LONG).show();
        finish();
    }

    private static String param(String url, String name) {
        try {
            URI u = URI.create(url);
            String q = u.getQuery();
            if (q == null) return "";
            for (String p : q.split("&")) {
                int i = p.indexOf('=');
                if (i > 0 && p.substring(0, i).equals(name)) {
                    return android.net.Uri.decode(p.substring(i + 1));
                }
            }
        } catch (Exception ignored) {
        }
        return "";
    }

    @Override
    public void onBackPressed() {
        if (web.canGoBack()) {
            web.goBack();
        } else {
            super.onBackPressed();
        }
    }
}
