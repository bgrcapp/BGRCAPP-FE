package com.bgrc.attendance.network;

import com.bgrc.attendance.model.QrScanRequest;
import com.bgrc.attendance.model.QrScanResponse;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;

/**
 * API 서비스 인터페이스
 */
public interface ApiService {
    
    /**
     * QR 스캔 처리
     */
    @POST("/api/qr/scan")
    Call<QrScanResponse> scanQr(@Body QrScanRequest request);
    
    /**
     * 서버 상태 확인
     */
    @GET("/api/qr/status")
    Call<Object> getStatus();
}
