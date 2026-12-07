package com.arnex.diary;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class MesApi {

    public interface Callback {
        void onSuccess(JSONObject json);

        void onError(String message);
    }

    public static final String AUTH_HOST = "https://api.gosuslugi.ru";
    public static final String API_HOST = "https://api.mes.gosuslugi.ru";

    public static final String ESIA_AUTH = "https://esia.gosuslugi.ru/aas/oauth2/ac";
    public static final String ESIA_TOKEN = "https://esia.gosuslugi.ru/aas/oauth2/te";
    public static final String ESIA_CLIENT_ID = "DIARY_ARNEX";
    public static final String ESIA_REDIRECT = "arnex://diary/esia";

    public static String buildEsiaUrl(String state) {
        String ts = new java.text.SimpleDateFormat("yyyy.MM.dd HH:mm:ss Z", java.util.Locale.US)
                .format(new java.util.Date());
        try {
            return ESIA_AUTH
                    + "?client_id=" + URLEncoder.encode(ESIA_CLIENT_ID, "UTF-8")
                    + "&response_type=code"
                    + "&redirect_uri=" + URLEncoder.encode(ESIA_REDIRECT, "UTF-8")
                    + "&scope=" + URLEncoder.encode("openid fullname birthdate", "UTF-8")
                    + "&state=" + URLEncoder.encode(state, "UTF-8")
                    + "&timestamp=" + URLEncoder.encode(ts, "UTF-8")
                    + "&access_type=offline";
        } catch (Exception e) {
            return ESIA_AUTH;
        }
    }

    private static String http(String urlStr, String method, String body, String token,
                               boolean formBody) throws Exception {
        URL url = new URL(urlStr);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setConnectTimeout(10000);
        conn.setReadTimeout(15000);
        conn.setRequestMethod(method);
        conn.setRequestProperty("Accept", "application/json");
        conn.setRequestProperty("Platform", "web");
        if (token != null) {
            conn.setRequestProperty("Authorization", "Bearer " + token);
        }
        if (body != null) {
            conn.setRequestProperty("Content-Type", formBody
                    ? "application/x-www-form-urlencoded" : "application/json");
            conn.setDoOutput(true);
            try (OutputStream os = conn.getOutputStream()) {
                os.write(body.getBytes(StandardCharsets.UTF_8));
            }
        }
        int code = conn.getResponseCode();
        java.io.InputStream is = code >= 400 ? conn.getErrorStream() : conn.getInputStream();
        StringBuilder sb = new StringBuilder();
        if (is != null) {
            try (BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
                String line;
                while ((line = br.readLine()) != null) sb.append(line);
            }
        }
        if (code >= 400) {
            throw new Exception("HTTP " + code + ": " + sb);
        }
        return sb.toString();
    }

    public static void login(String login, String password, final Callback cb) {
        new Thread(() -> {
            String[] endpoints = {
                    AUTH_HOST + "/mobile/authorize",
                    API_HOST + "/api/mobile/v2/auth/login",
                    "https://school.gosuslugi.ru/api/auth/login",
            };
            Exception last = null;
            for (String ep : endpoints) {
                try {
                    JSONObject body = new JSONObject();
                    body.put("login", login);
                    body.put("password", password);
                    String resp = http(ep, "POST", body.toString(), null, false);
                    JSONObject obj = new JSONObject(resp);
                    String token = obj.optString("access_token", obj.optString("token", ""));
                    if (!token.isEmpty()) {
                        cb.onSuccess(obj);
                        return;
                    }
                    last = new Exception("no token in response");
                } catch (Exception e) {
                    last = e;
                }
            }
            cb.onError(last != null ? last.getMessage() : "login failed");
        }).start();
    }

    public static void exchangeEsiaCode(String code, final Callback cb) {
        new Thread(() -> {
            try {
                StringBuilder form = new StringBuilder();
                form.append("client_id=").append(URLEncoder.encode(ESIA_CLIENT_ID, "UTF-8"));
                form.append("&code=").append(URLEncoder.encode(code, "UTF-8"));
                form.append("&grant_type=authorization_code");
                form.append("&redirect_uri=").append(URLEncoder.encode(ESIA_REDIRECT, "UTF-8"));
                String resp = http(ESIA_TOKEN, "POST", form.toString(), null, true);
                cb.onSuccess(new JSONObject(resp));
            } catch (Exception e) {
                cb.onError(e.getMessage());
            }
        }).start();
    }

    public static void get(String path, String token, final Callback cb) {
        new Thread(() -> {
            try {
                String resp = http(API_HOST + path, "GET", null, token, false);
                cb.onSuccess(new JSONObject(resp));
            } catch (Exception e) {
                cb.onError(e.getMessage());
            }
        }).start();
    }

    public static List<Lesson> parseLessons(JSONObject root, String dateKey) {
        List<Lesson> list = new ArrayList<>();
        try {
            JSONObject days = root.optJSONObject("days");
            JSONArray arr = days != null ? days.optJSONArray(dateKey) : null;
            if (arr == null) arr = root.optJSONArray("lessons");
            if (arr == null) return list;
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                Lesson l = new Lesson();
                l.number = o.optInt("number", i + 1);
                l.subject = o.optString("subject", o.optString("subject_name", ""));
                l.room = o.optString("room", "");
                l.teacher = o.optString("teacher", "");
                l.startTime = o.optString("start_time", "");
                l.endTime = o.optString("end_time", "");
                l.homework = o.optString("homework", "");
                JSONObject m = o.optJSONObject("marks");
                if (m == null) m = o.optJSONObject("mark");
                if (m != null) l.mark = m.optString("value", m.optString("mark", ""));
                list.add(l);
            }
        } catch (Exception ignored) {
        }
        return list;
    }

    public static List<MesApi.Lesson> parseHomework(JSONObject root) {
        List<MesApi.Lesson> list = new ArrayList<>();
        try {
            JSONArray arr = root.optJSONArray("homeworks");
            if (arr == null) arr = root.optJSONArray("assignments");
            if (arr == null) return list;
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                Lesson l = new Lesson();
                l.number = i + 1;
                l.subject = o.optString("subject", o.optString("subject_name", ""));
                l.homework = o.optString("homework", o.optString("description", ""));
                l.startTime = o.optString("due_date", o.optString("date", ""));
                list.add(l);
            }
        } catch (Exception ignored) {
        }
        return list;
    }

    public static class Lesson {
        public int number;
        public String subject = "";
        public String room = "";
        public String teacher = "";
        public String startTime = "";
        public String endTime = "";
        public String homework = "";
        public String mark = "";
    }
}
