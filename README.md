# BGRC Attendance App - Frontend

Android 기반 QR 스캔 출석 체크 앱

## 📱 주요 기능

1. **QR 코드 스캔** - CameraX + ZXing을 사용한 실시간 QR 스캔
2. **서버 통신** - Retrofit을 통한 백엔드 API 연동
3. **TTS 음성 안내** - 환영 메시지 음성 출력
4. **결과 표시** - 급식 제공 승인/거부 화면

## 🏗️ 프로젝트 구조

```
app/src/main/java/com/bgrc/attendance/
├── MainActivity.java           # QR 스캔 화면
├── ResultActivity.java         # 결과 표시 화면
├── model/                      # 데이터 모델
│   ├── QrScanRequest.java
│   ├── QrScanResponse.java
│   └── UserInfo.java
└── network/                    # 네트워크 계층
    ├── ApiClient.java         # Retrofit 클라이언트
    └── ApiService.java        # API 인터페이스
```

## 🚀 실행 방법

### 1. 서버 URL 설정

앱 실행 후 "서버 설정" 버튼 클릭하여 백엔드 서버 주소 입력

```
예: http://192.168.0.10:8080
```

### 2. 권한 허용

- 카메라 권한 필요
- 인터넷 권한 자동 허용

### 3. QR 스캔

- 카메라로 QR 코드 스캔
- 자동으로 서버에 전송 및 결과 표시

## 📋 QR 코드 형식

```
홍길동/1990-01-01/북구장애인종합복지관
```

## 🔧 개발 환경

- Min SDK: 23 (Android 6.0)
- Target SDK: 34 (Android 14)
- Language: Java
- Build System: Gradle (Kotlin DSL)

## 📚 주요 라이브러리

- **CameraX**: 카메라 제어
- **ZXing**: QR 코드 스캔
- **Retrofit**: REST API 통신
- **Gson**: JSON 파싱
- **TextToSpeech**: 음성 안내

## 🔑 주요 기능 설명

### QR 스캔 처리

1. CameraX로 카메라 프리뷰 표시
2. ZXing으로 실시간 QR 코드 분석
3. 스캔 성공 시 백엔드로 데이터 전송
4. 중복 스캔 방지 (3초 대기)

### 서버 통신

```java
ApiClient.getApiService().scanQr(request)
```

### TTS 음성 안내

```java
tts.speak(name + "님 반갑습니다", ...)
```

## 📱 화면 구성

### MainActivity

- 카메라 프리뷰
- 스캔 상태 표시
- 서버 설정 버튼

### ResultActivity

- 사용자 이름 표시
- 환영 메시지
- 3초 후 자동 종료

## 🛠️ 커스터마이징

### 서버 URL 변경 (코드)

[ApiClient.java](app/src/main/java/com/bgrc/attendance/network/ApiClient.java)의 `BASE_URL` 수정

### 스캔 대기 시간 변경

[MainActivity.java](app/src/main/java/com/bgrc/attendance/MainActivity.java)의 `resetProcessing()` 메서드에서 `3000` 값 조정

## 🐛 트러블슈팅

### 카메라가 시작되지 않음

- 권한 확인
- AndroidManifest.xml에 CAMERA 권한 확인

### 서버 연결 실패

- 서버 URL 확인
- 같은 Wi-Fi 네트워크에 연결되어 있는지 확인
- 서버가 실행 중인지 확인

### QR 코드 인식 안 됨

- 조명 확인
- QR 코드 형식 확인
- 카메라 초점 확인

### TTS 안나옴

- TTS 설치 여부 확인
- TTS 한국어 지원 여부 확인
