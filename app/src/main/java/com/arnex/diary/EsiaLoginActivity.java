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
import android.widget.Toast;

import java.net.URI;

@SuppressLint("SetJavaScriptEnabled")
public class EsiaLoginActivity extends Activity {

    private WebView web;
    private boolean done = false;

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
        });

        web.loadUrl(MesApi.buildEsiaUrl("diary_" + System.currentTimeMillis()));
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
