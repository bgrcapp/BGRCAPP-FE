package com.bgrc.attendance.network;

import android.content.Context;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

import java.util.concurrent.TimeUnit;

/**
 * Retrofit 클라이언트
 */
public class ApiClient {

    private static final String DEFAULT_BASE_URL = "http://192.168.0.1:8080/";

    private static String currentBaseUrl = DEFAULT_BASE_URL;
    private static ServerConfigStore serverConfigStore;
    private static boolean hasSavedBaseUrl;
    
    private static Retrofit retrofit;
    private static ApiService apiService;
    
    // QR 출석은 Excel 파일을 안전하게 교체한 뒤 응답한다. 읽기 응답만 넉넉하게 허용한다.
    private static final int CONNECT_TIMEOUT_SECONDS = 5;
    private static final int READ_TIMEOUT_SECONDS = 30;
    private static final int WRITE_TIMEOUT_SECONDS = 10;

    /**
     * 앱 시작 시 내부 JSON 설정을 읽어 현재 서버 주소를 초기화합니다.
     */
    public static void initialize(Context context) {
        serverConfigStore = new ServerConfigStore(context);
        currentBaseUrl = normalizeBaseUrl(
                serverConfigStore.loadBaseUrl(DEFAULT_BASE_URL));
        hasSavedBaseUrl = serverConfigStore.hasSavedBaseUrl();
        retrofit = null;
        apiService = null;
    }
    
    /**
     * 현재 설정된 Base URL 가져오기
     */
    public static String getBaseUrl() {
        return currentBaseUrl;
    }

    /**
     * 현재 주소가 내부 JSON 설정에서 읽힌 값인지 확인합니다.
     */
    public static boolean hasSavedBaseUrl() {
        return hasSavedBaseUrl;
    }
    
    /**
     * Retrofit 인스턴스 생성
     */
    public static Retrofit getRetrofit() {
        if (retrofit == null) {
            retrofit = createRetrofit(currentBaseUrl);
        }
        return retrofit;
    }
    
    /**
     * API 서비스 가져오기
     */
    public static ApiService getApiService() {
        if (apiService == null) {
            apiService = getRetrofit().create(ApiService.class);
        }
        return apiService;
    }
    
    /**
     * 서버 URL 변경
     */
    public static void setBaseUrl(String baseUrl) {
        currentBaseUrl = normalizeBaseUrl(baseUrl);
        if (serverConfigStore != null) {
            hasSavedBaseUrl = serverConfigStore.saveBaseUrl(currentBaseUrl);
        }
        retrofit = createRetrofit(currentBaseUrl);
        apiService = retrofit.create(ApiService.class);
    }

    private static String normalizeBaseUrl(String baseUrl) {
        String normalizedUrl = baseUrl == null ? "" : baseUrl.trim();
        if (normalizedUrl.isEmpty()) {
            return DEFAULT_BASE_URL;
        }
        return normalizedUrl.endsWith("/") ? normalizedUrl : normalizedUrl + "/";
    }
    
    /**
     * Retrofit 객체 생성 공통 로직
     */
    private static Retrofit createRetrofit(String baseUrl) {
        HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
        logging.setLevel(HttpLoggingInterceptor.Level.BODY);
        
        OkHttpClient client = new OkHttpClient.Builder()
                .addInterceptor(logging)
                .connectTimeout(CONNECT_TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .readTimeout(READ_TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .writeTimeout(WRITE_TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .build();
        
        return new Retrofit.Builder()
                .baseUrl(baseUrl)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build();
    }
}
