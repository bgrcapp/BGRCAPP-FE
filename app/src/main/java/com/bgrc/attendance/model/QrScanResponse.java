package com.bgrc.attendance.model;

/**
 * QR 스캔 응답 데이터 (BE API 명세서 기준)
 */
public class QrScanResponse {
    private int code;
    private boolean success;
    private String message;
    private ResponseData data;
    
    public int getCode() {
        return code;
    }
    
    public void setCode(int code) {
        this.code = code;
    }
    
    public boolean isSuccess() {
        return success;
    }
    
    public void setSuccess(boolean success) {
        this.success = success;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
    
    public ResponseData getData() {
        return data;
    }
    
    public void setData(ResponseData data) {
        this.data = data;
    }
    
    /**
     * 응답 데이터 객체
     */
    public static class ResponseData {
        private UserInfo userInfo;
        private String welcomeMessage;
        
        public UserInfo getUserInfo() {
            return userInfo;
        }
        
        public void setUserInfo(UserInfo userInfo) {
            this.userInfo = userInfo;
        }
        
        public String getWelcomeMessage() {
            return welcomeMessage;
        }
        
        public void setWelcomeMessage(String welcomeMessage) {
            this.welcomeMessage = welcomeMessage;
        }
    }
}
