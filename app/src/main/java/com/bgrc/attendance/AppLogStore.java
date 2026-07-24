package com.bgrc.attendance;

import android.content.Context;
import android.util.Log;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * 앱 내부 저장소에 확인 가능한 로그를 남기는 저장소입니다.
 */
public final class AppLogStore {

    private static final String TAG = "AppLogStore";
    private static final String LOG_FILE_NAME = "app_logs.txt";
    private static final Object LOCK = new Object();

    private AppLogStore() {
    }

    /**
     * 로그 파일에 한 건을 추가합니다.
     */
    public static void append(Context context, String level, String message, Throwable throwable) {
        File logFile = getLogFile(context);
        String timestamp = new SimpleDateFormat(
                "yyyy-MM-dd HH:mm:ss.SSS", Locale.KOREA).format(new Date());

        synchronized (LOCK) {
            try (FileOutputStream outputStream = new FileOutputStream(logFile, true);
                 OutputStreamWriter writer = new OutputStreamWriter(
                         outputStream, StandardCharsets.UTF_8);
                 PrintWriter printWriter = new PrintWriter(writer)) {
                printWriter.println(timestamp + " [" + level + "] " + message);
                if (throwable != null) {
                    throwable.printStackTrace(printWriter);
                }
            } catch (IOException e) {
                Log.e(TAG, "로그 파일 저장 실패", e);
            }
        }
    }

    public static String read(Context context) {
        File logFile = getLogFile(context);
        if (!logFile.exists()) {
            return "저장된 로그가 없습니다.";
        }

        StringBuilder content = new StringBuilder();
        try (FileInputStream inputStream = new FileInputStream(logFile);
             BufferedReader reader = new BufferedReader(
                     new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                content.append(line).append('\n');
            }
            return content.length() == 0 ? "저장된 로그가 없습니다." : content.toString();
        } catch (IOException e) {
            Log.e(TAG, "로그 파일 읽기 실패", e);
            return "로그를 읽을 수 없습니다.\n" + e.getMessage();
        }
    }

    public static String getLogFilePath(Context context) {
        return getLogFile(context).getAbsolutePath();
    }

    /**
     * 파일 탐색기나 텍스트 뷰어에 공유할 로그 파일입니다.
     */
    public static File getLogFile(Context context) {
        return new File(context.getApplicationContext().getFilesDir(), LOG_FILE_NAME);
    }
}
