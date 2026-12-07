package com.arnex.diary;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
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

    private static String http(String urlStr, String method, String body, String token) throws Exception {
        URL url = new URL(urlStr);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod(method);
        conn.setRequestProperty("Accept", "application/json");
        conn.setRequestProperty("Platform", "web");
        if (token != null) {
            conn.setRequestProperty("Authorization", "Bearer " + token);
        }
        if (body != null) {
            conn.setRequestProperty("Content-Type", "application/json");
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
            try {
                JSONObject body = new JSONObject();
                body.put("login", login);
                body.put("password", password);
                String resp = http(AUTH_HOST + "/mobile/authorize", "POST", body.toString(), null);
                JSONObject obj = new JSONObject(resp);
                String token = obj.optString("access_token", obj.optString("token", ""));
                if (token.isEmpty()) {
                    cb.onError("Неверный логин или пароль");
                    return;
                }
                cb.onSuccess(obj);
            } catch (Exception e) {
                cb.onError(e.getMessage());
            }
        }).start();
    }

    public static void get(String path, String token, final Callback cb) {
        new Thread(() -> {
            try {
                String resp = http(API_HOST + path, "GET", null, token);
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
