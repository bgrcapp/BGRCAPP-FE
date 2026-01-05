package com.bgrc.attendance.model;

/**
 * 사용자 정보
 */
public class UserInfo {
    private String name;
    private String birthDate;
    private boolean inRegistry;
    private String welcomeMessage;
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getBirthDate() {
        return birthDate;
    }
    
    public void setBirthDate(String birthDate) {
        this.birthDate = birthDate;
    }
    
    public boolean isInRegistry() {
        return inRegistry;
    }
    
    public void setInRegistry(boolean inRegistry) {
        this.inRegistry = inRegistry;
    }
    
    public String getWelcomeMessage() {
        return welcomeMessage;
    }
    
    public void setWelcomeMessage(String welcomeMessage) {
        this.welcomeMessage = welcomeMessage;
    }
}
