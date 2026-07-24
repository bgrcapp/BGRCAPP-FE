# BGRCAPP-FE

> 북구장애인종합복지관 - 무료급식사업 출석 관리 시스템

## 🛠️ Tech Stack

- Android SDK 23+ (Android 6.0+)
- Target SDK 34 (Android 14)
- Java
- CameraX 1.3.1
- ZXing 3.5.3
- Retrofit 2.9.0

## 📋 Features

- **실시간 QR 스캔**: CameraX + ZXing 기반 빠른 QR 코드 인식
- **서버 연동**: Retrofit을 통한 백엔드 API 통신
- **음성 안내**: TTS를 활용한 환영 메시지 음성 출력
- **중복 방지**: 3초 대기를 통한 중복 스캔 방지
- **서버 설정**: 앱 내에서 서버 URL 동적 변경 가능
- **화면 유지**: 앱 실행 중 화면 자동 꺼짐 방지
- **오류 로그**: 오류를 Toast와 앱 내부 로그 파일에 기록하고 화면에서 확인 가능

## ☁️ How to Run

1. **Clone project**

   ```bash
   git clone https://github.com/your-repo/bgrcapp_fe.git
   cd bgrcapp_fe
   ```

2. **서버 URL 설정**
   
   `app/src/main/java/com/bgrc/attendance/network/ApiClient.java`에서 기본 서버 주소 설정:
   
   ```java
   private static final String DEFAULT_BASE_URL = "http://192.168.0.1:8080/";
   ```
   
   또는 앱 실행 후 **서버 설정** 버튼으로 동적 변경 가능하며, 저장된 주소는 앱 내부의
   `server_config.json`에 저장되고 다음 실행 시 자동으로 읽힙니다.

3. **Build & Run**

   ```bash
   # Android Studio에서 열기
   ./gradlew assembleDebug
   
   # 또는 Android Studio에서 Run 버튼 클릭
   ```

4. **권한 허용**
   
   앱 실행 시 카메라 권한 허용 필요

## 📁 API Documents

<details>
<summary>펼쳐 보기</summary>

### QR 스캔 API

```java
// POST /api/qr/scan
{
  "qrData": "홍길동/1990-01-15/북구장애인종합복지관",
  "deviceId": "android_device_001"
}

// Response (Success)
{
  "code": 1000,
  "success": true,
  "message": "출석 체크가 완료되었습니다.",
  "data": {
    "userInfo": {
      "name": "홍길동",
      "birthDate": "1990-01-15",
      "inRegistry": true
    },
    "welcomeMessage": "홍길동님\n반갑습니다"
  }
}

// Response (Failure)
{
  "code": 3000,
  "success": false,
  "message": "등록되지 않은 사용자입니다.",
  "data": null
}
```

### Response 구조 (BE API 명세서 기준)

| 필드 | 타입 | 설명 |
|------|------|------|
| code | Integer | 응답 코드 (1000: 성공, 3000+: 실패) |
| success | Boolean | 성공 여부 |
| message | String | 응답 메시지 |
| data | Object | 성공 시 사용자 정보 포함 |
| data.userInfo | Object | 사용자 정보 (name, birthDate, inRegistry) |
| data.welcomeMessage | String | 환영 메시지 |

</details>

## 👨‍💻 Contributors

| Developer | AI Assistant |
| --------- | ------------ |
| <img src="https://github.com/feralshining.png" width="100" /> | <img src="https://github.githubassets.com/images/modules/logos_page/GitHub-Mark.png" width="100" /> |
| [@feralshining](https://github.com/feralshining) | GitHub Copilot |

---
