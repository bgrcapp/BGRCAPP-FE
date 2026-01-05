package com.bgrc.attendance.network;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

import java.util.concurrent.TimeUnit;

/**
 * Retrofit 클라이언트
 */
public class ApiClient {
    
    private static String currentBaseUrl = "http://192.168.0.1:8080";
    
    private static Retrofit retrofit;
    private static ApiService apiService;
    
    // 타임아웃 설정 (5초)
    private static final int TIMEOUT_SECONDS = 5;
    
    /**
     * 현재 설정된 Base URL 가져오기
     */
    public static String getBaseUrl() {
        return currentBaseUrl;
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
        currentBaseUrl = baseUrl;
        retrofit = createRetrofit(baseUrl);
        apiService = retrofit.create(ApiService.class);
    }
    
    /**
     * Retrofit 객체 생성 공통 로직
     */
    private static Retrofit createRetrofit(String baseUrl) {
        HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
        logging.setLevel(HttpLoggingInterceptor.Level.BODY);
        
        OkHttpClient client = new OkHttpClient.Builder()
                .addInterceptor(logging)
                .connectTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS) // 연결 타임아웃 5초
                .readTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)    // 읽기 타임아웃 5초
                .writeTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)   // 쓰기 타임아웃 5초
                .build();
        
        return new Retrofit.Builder()
                .baseUrl(baseUrl)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build();
    }
}
