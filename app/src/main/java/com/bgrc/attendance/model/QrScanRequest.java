package com.bgrc.attendance.model;

/**
 * QR 스캔 요청 데이터
 */
public class QrScanRequest {
    private String qrData;
    private String deviceId;
    
    public QrScanRequest(String qrData, String deviceId) {
        this.qrData = qrData;
        this.deviceId = deviceId;
    }
    
    public String getQrData() {
        return qrData;
    }
    
    public void setQrData(String qrData) {
        this.qrData = qrData;
    }
    
    public String getDeviceId() {
        return deviceId;
    }
    
    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }
}
