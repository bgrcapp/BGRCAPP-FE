package com.bgrc.attendance.network;

import android.content.Context;
import android.util.Log;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

/**
 * 앱 내부 저장소에 서버 설정을 JSON으로 저장하고 읽는 저장소입니다.
 */
public class ServerConfigStore {

    private static final String TAG = "ServerConfigStore";
    private static final String CONFIG_FILE_NAME = "server_config.json";
    private static final String BASE_URL_KEY = "baseUrl";

    private final Context context;
    private boolean hasSavedBaseUrl;

    public ServerConfigStore(Context context) {
        this.context = context.getApplicationContext();
    }

    /**
     * 저장된 서버 주소를 읽습니다.
     * 파일이 없거나 JSON이 손상된 경우 전달받은 기본 주소를 반환합니다.
     */
    public String loadBaseUrl(String defaultBaseUrl) {
        StringBuilder content = new StringBuilder();
        hasSavedBaseUrl = false;

        try (FileInputStream inputStream = context.openFileInput(CONFIG_FILE_NAME);
             BufferedReader reader = new BufferedReader(
                     new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                content.append(line);
            }

            String savedBaseUrl = new JSONObject(content.toString()).optString(BASE_URL_KEY, "").trim();
            if (savedBaseUrl.isEmpty()) {
                return defaultBaseUrl;
            }
            hasSavedBaseUrl = true;
            return savedBaseUrl;
        } catch (IOException | JSONException e) {
            Log.i(TAG, "저장된 서버 설정이 없어 기본 주소를 사용합니다", e);
            return defaultBaseUrl;
        }
    }

    public boolean hasSavedBaseUrl() {
        return hasSavedBaseUrl;
    }

    /**
     * 서버 주소를 JSON 파일에 저장합니다.
     */
    public boolean saveBaseUrl(String baseUrl) {
        JSONObject config = new JSONObject();
        try {
            config.put(BASE_URL_KEY, baseUrl);
        } catch (JSONException e) {
            Log.e(TAG, "서버 설정 JSON 생성 실패", e);
            return false;
        }

        try (OutputStream outputStream = context.openFileOutput(CONFIG_FILE_NAME, Context.MODE_PRIVATE)) {
            outputStream.write(config.toString().getBytes(StandardCharsets.UTF_8));
            hasSavedBaseUrl = true;
            return true;
        } catch (IOException e) {
            Log.e(TAG, "서버 설정 저장 실패", e);
            return false;
        }
    }
}
