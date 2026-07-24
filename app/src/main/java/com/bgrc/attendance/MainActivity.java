package com.bgrc.attendance;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.speech.tts.TextToSpeech;
import android.util.Log;
import android.util.Size;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.ImageAnalysis;
import androidx.camera.core.ImageProxy;
import androidx.camera.core.Preview;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.bgrc.attendance.model.QrScanRequest;
import com.bgrc.attendance.model.QrScanResponse;
import com.bgrc.attendance.network.ApiClient;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.zxing.BinaryBitmap;
import com.google.zxing.MultiFormatReader;
import com.google.zxing.PlanarYUVLuminanceSource;
import com.google.zxing.Result;
import com.google.zxing.common.HybridBinarizer;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.util.Locale;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import okhttp3.ResponseBody;

/**
 * QR 스캔 메인 화면
 */
public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";
    private static final int CAMERA_PERMISSION_CODE = 100;

    private PreviewView previewView;
    private TextView tvStatus;
    private android.view.View btnSettings;
    private Button btnMockTest;
    private android.view.View btnViewLogs;

    private ExecutorService cameraExecutor;
    private TextToSpeech tts;
    private final Handler uiHandler = new Handler(Looper.getMainLooper());
    private boolean isTtsReady = false;
    private String pendingWelcomeMessage;
    private boolean isProcessing = false;

    private static final String QR_SCAN_PATH = "api/qr/scan";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        ApiClient.initialize(this);
        setContentView(R.layout.activity_main);

        previewView = findViewById(R.id.previewView);
        tvStatus = findViewById(R.id.tvStatus);
        btnSettings = findViewById(R.id.btnSettings);
        btnMockTest = findViewById(R.id.btnMockTest);
        btnViewLogs = findViewById(R.id.btnViewLogs);

        cameraExecutor = Executors.newSingleThreadExecutor();

        tts = new TextToSpeech(this,
                status -> uiHandler.post(() -> handleTtsInitialization(status)));

        if (btnSettings != null) {
            btnSettings.setOnClickListener(v -> showServerSettingsDialog());
        }

        if (btnViewLogs != null) {
            btnViewLogs.setOnClickListener(v -> showLogsDialog());
        }

        if (btnMockTest != null) {
            btnMockTest.setOnClickListener(v -> sendMockData());
        }

        if (checkCameraPermission()) {
            startCamera();
        } else {
            requestCameraPermission();
        }
    }

    private boolean checkCameraPermission() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED;
    }

    private void requestCameraPermission() {
        ActivityCompat.requestPermissions(this,
                new String[] { Manifest.permission.CAMERA },
                CAMERA_PERMISSION_CODE);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
            @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == CAMERA_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                startCamera();
            } else {
                Toast.makeText(this, "카메라 권한이 필요합니다", Toast.LENGTH_SHORT).show();
                finish();
            }
        }
    }

    private void startCamera() {
        ListenableFuture<ProcessCameraProvider> cameraProviderFuture = ProcessCameraProvider.getInstance(this);

        cameraProviderFuture.addListener(() -> {
            try {
                ProcessCameraProvider cameraProvider = cameraProviderFuture.get();
                bindCameraUseCases(cameraProvider);
            } catch (ExecutionException | InterruptedException e) {
                Log.e(TAG, "카메라 시작 실패", e);
            }
        }, ContextCompat.getMainExecutor(this));
    }

    private void bindCameraUseCases(ProcessCameraProvider cameraProvider) {
        Preview preview = new Preview.Builder().build();
        preview.setSurfaceProvider(previewView.getSurfaceProvider());

        ImageAnalysis imageAnalysis = new ImageAnalysis.Builder()
                .setTargetResolution(new Size(1280, 720))
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .build();

        imageAnalysis.setAnalyzer(cameraExecutor, this::analyzeImage);

        CameraSelector cameraSelector = CameraSelector.DEFAULT_FRONT_CAMERA;

        try {
            cameraProvider.unbindAll();
            cameraProvider.bindToLifecycle(this, cameraSelector, preview, imageAnalysis);
        } catch (Exception e) {
            Log.e(TAG, "카메라 바인딩 실패", e);
        }
    }

    private void analyzeImage(ImageProxy image) {
        if (isProcessing) {
            image.close();
            return;
        }

        try {
            ByteBuffer buffer = image.getPlanes()[0].getBuffer();
            byte[] bytes = new byte[buffer.remaining()];
            buffer.get(bytes);

            PlanarYUVLuminanceSource source = new PlanarYUVLuminanceSource(
                    bytes, image.getWidth(), image.getHeight(), 0, 0,
                    image.getWidth(), image.getHeight(), false);

            BinaryBitmap bitmap = new BinaryBitmap(new HybridBinarizer(source));
            MultiFormatReader reader = new MultiFormatReader();

            Result result = reader.decode(bitmap);
            String qrData = result.getText();

            isProcessing = true;
            runOnUiThread(() -> processQrCode(qrData));

        } catch (Exception e) {
            // No QR found
        } finally {
            image.close();
        }
    }

    private void processQrCode(String qrData) {
        showProcessingStatus();

        String deviceId = Settings.Secure.getString(getContentResolver(),
                Settings.Secure.ANDROID_ID);

        QrScanRequest request = new QrScanRequest(qrData, deviceId);

        ApiClient.getApiService().scanQr(request).enqueue(new Callback<QrScanResponse>() {
            @Override
            public void onResponse(Call<QrScanResponse> call, Response<QrScanResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    QrScanResponse result = response.body();
                    if (result.isSuccess()) {
                        showSuccess(result);
                    } else {
                        showError(result.getMessage());
                    }
                } else if (response.isSuccessful()) {
                    showError("서버 응답 형식 오류: 응답 본문이 없습니다.");
                } else {
                    showError(getHttpErrorMessage(response));
                }
                resetProcessing();
            }

            @Override
            public void onFailure(Call<QrScanResponse> call, Throwable t) {
                showError(getNetworkErrorMessage(t), t);
                resetProcessing();
            }
        });
    }

    private void showSuccess(QrScanResponse response) {
        if (response.getData() != null && response.getData().getUserInfo() != null) {
            String name = response.getData().getUserInfo().getName();
            String message = response.getData().getWelcomeMessage();
            hideStatus();
            speakWelcome(name + "님 반갑습니다");

            Intent intent = new Intent(this, ResultActivity.class);
            intent.putExtra("success", true);
            intent.putExtra("message", message);
            intent.putExtra("name", name);
            startActivity(intent);
        } else {
            showError("서버 응답 형식 오류: 성공 데이터가 없습니다.");
        }
    }

    private void speakWelcome(String message) {
        if (tts == null || !isTtsReady) {
            pendingWelcomeMessage = message;
            Log.i(TAG, "TTS 준비 완료 전 안내 문구를 대기열에 저장했습니다.");
            return;
        }

        int speakResult = tts.speak(message, TextToSpeech.QUEUE_FLUSH, null, "welcome_message");
        if (speakResult == TextToSpeech.ERROR) {
            logTtsIssue("TTS 재생 요청 실패", null);
        }
    }

    private void handleTtsInitialization(int status) {
        if (isDestroyed() || tts == null) {
            return;
        }
        if (status != TextToSpeech.SUCCESS) {
            logTtsIssue("TTS 초기화 실패: " + status, null);
            return;
        }

        int languageResult = tts.setLanguage(Locale.KOREAN);
        isTtsReady = languageResult != TextToSpeech.LANG_MISSING_DATA
                && languageResult != TextToSpeech.LANG_NOT_SUPPORTED;
        if (!isTtsReady) {
            logTtsIssue("한국어 TTS를 사용할 수 없습니다: " + languageResult, null);
            return;
        }

        if (pendingWelcomeMessage != null) {
            String message = pendingWelcomeMessage;
            pendingWelcomeMessage = null;
            speakWelcome(message);
        }
    }

    private void logTtsIssue(String message, Throwable throwable) {
        AppLogStore.append(this, "WARN", message, throwable);
        if (throwable == null) {
            Log.w(TAG, message);
        } else {
            Log.w(TAG, message, throwable);
        }
    }

    private void showError(String message) {
        showError(message, null);
    }

    private void showError(String message, Throwable throwable) {
        hideStatus();
        String displayMessage = message == null || message.trim().isEmpty()
                ? "알 수 없는 오류"
                : message;
        String requestUrl = ApiClient.getBaseUrl() + QR_SCAN_PATH;
        String logMessage = "오류: " + displayMessage + "\n요청 경로: " + requestUrl;

        AppLogStore.append(this, "ERROR", logMessage, throwable);
        if (throwable == null) {
            Log.e(TAG, logMessage);
        } else {
            Log.e(TAG, logMessage, throwable);
        }

        Toast.makeText(this, displayMessage, Toast.LENGTH_SHORT).show();
    }

    private String getHttpErrorMessage(Response<?> response) {
        String fallbackMessage = "서버 응답 오류 (HTTP " + response.code() + ")";
        ResponseBody errorBody = response.errorBody();
        if (errorBody == null) {
            return fallbackMessage;
        }

        try {
            String errorContent = errorBody.string();
            String message = new JSONObject(errorContent).optString("message", "").trim();
            return message.isEmpty() ? fallbackMessage : message;
        } catch (IOException | JSONException e) {
            Log.w(TAG, "HTTP 오류 본문을 읽지 못했습니다.", e);
            return fallbackMessage;
        }
    }

    private String getNetworkErrorMessage(Throwable throwable) {
        if (throwable instanceof SocketTimeoutException) {
            return "서버 응답 시간 초과 (5초)";
        }
        if (throwable instanceof UnknownHostException) {
            return "서버 주소를 찾을 수 없습니다";
        }
        if (throwable instanceof ConnectException) {
            return "서버 연결에 실패했습니다";
        }
        if (throwable instanceof IOException) {
            return "네트워크 연결이 불안정합니다";
        }
        return "서버 응답 형식 오류";
    }

    private void showLogsDialog() {
        TextView pathView = new TextView(this);
        pathView.setText("로그 파일 경로\n" + AppLogStore.getLogFilePath(this));
        pathView.setTextSize(12);
        pathView.setPadding(24, 16, 24, 16);

        TextView logView = new TextView(this);
        String logs = AppLogStore.read(this);
        int maxDisplayLength = 30000;
        if (logs.length() > maxDisplayLength) {
            logs = "... (오래된 로그 일부 생략) ...\n"
                    + logs.substring(logs.length() - maxDisplayLength);
        }
        logView.setText(logs);
        logView.setTextIsSelectable(true);
        logView.setTextSize(12);
        logView.setPadding(24, 16, 24, 16);

        ScrollView scrollView = new ScrollView(this);
        scrollView.addView(logView);

        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.addView(pathView);
        container.addView(scrollView, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                (int) (getResources().getDisplayMetrics().heightPixels * 0.55f)));

        new AlertDialog.Builder(this)
                .setTitle("앱 로그")
                .setView(container)
                .setPositiveButton("닫기", null)
                .show();
    }

    private void resetProcessing() {
        uiHandler.postDelayed(() -> {
            isProcessing = false;
            hideStatus();
        }, 3000);
    }

    private void showProcessingStatus() {
        if (tvStatus != null) {
            tvStatus.setText("처리 중...");
            tvStatus.setVisibility(android.view.View.VISIBLE);
        }
    }

    private void hideStatus() {
        if (tvStatus != null) {
            tvStatus.setText("");
            tvStatus.setVisibility(android.view.View.GONE);
        }
    }

    /**
     * 서버 설정 다이얼로그 (버튼 및 여백 개선)
     */
    private void showServerSettingsDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("서버 IP 설정");
        builder.setMessage("서버 IP 주소만 입력하세요 (http://와 :8080은 자동 추가됩니다)");

        // EditText에 여백 주기 위한 컨테이너 생성
        final EditText input = new EditText(this);
        input.setHint("예: 192.168.0.100");
        input.setSingleLine(true);
        String savedServerIp = getSavedServerIp();
        if (!savedServerIp.isEmpty()) {
            input.setText(savedServerIp);
            input.setSelection(input.length());
        }

        FrameLayout container = new FrameLayout(this);
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT);
        params.leftMargin = 60; // 여백 추가
        params.rightMargin = 60;
        params.topMargin = 20;
        input.setLayoutParams(params);
        container.addView(input);

        builder.setView(container);

        builder.setPositiveButton("저장", (dialog, which) -> {
            String ip = input.getText().toString().trim();
            if (!ip.isEmpty()) {
                // IP만 받아서 http://와 :8080 자동 추가
                String url = "http://" + ip + ":8080";
                ApiClient.setBaseUrl(url);
                Toast.makeText(this, "서버 주소가 저장되었습니다", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("취소", null);

        AlertDialog dialog = builder.create();
        dialog.show();

        // 버튼 색상을 명시적으로 파란색으로 변경 (안 보임 방지)
        dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setTextColor(ContextCompat.getColor(this, android.R.color.holo_blue_dark));
        dialog.getButton(AlertDialog.BUTTON_NEGATIVE)
                .setTextColor(ContextCompat.getColor(this, android.R.color.darker_gray));
    }

    private String getSavedServerIp() {
        if (!ApiClient.hasSavedBaseUrl()) {
            return "";
        }
        String host = Uri.parse(ApiClient.getBaseUrl()).getHost();
        return host == null ? "" : host;
    }

    private void sendMockData() {
        if (isProcessing) {
            Toast.makeText(this, "처리 중입니다...", Toast.LENGTH_SHORT).show();
            return;
        }
        String mockQrCode = "홍길동/1990-01-15/북구장애인종합복지관";
        processQrCode(mockQrCode);
    }

    @Override
    protected void onResume() {
        super.onResume();
        isProcessing = false;
        hideStatus();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        cameraExecutor.shutdown();
        if (tts != null) {
            isTtsReady = false;
            pendingWelcomeMessage = null;
            tts.stop();
            tts.shutdown();
        }
    }
}
