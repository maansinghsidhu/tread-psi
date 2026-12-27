# 개인정보 처리방침 — TreadPsi

**시행일:** 2026년 12월 27일  
**개발자:** Northfield Software LTD (Maani Singh)  
**등록 주소:** 89 Queens Head Road, Birmingham, United Kingdom  
**문의 이메일:** maanindersinghsidhu@gmail.com  
**패키지 ID:** `com.northfield.treadpsi`

## 1. 핵심 오프라인 우선 개인정보 보호 약속
TreadPsi는 타이어 공기압 계산기, 기어인치 케이던스 매트릭스, 핫멜트 체인 왁스 주행계에 대해 100% 오프라인으로 작동하도록 설계되었습니다.
- **광고 및 서드파티 분석 SDK 없음:** TreadPsi에는 광고 SDK, 행동 추적기 또는 텔레메트리 비콘이 포함되어 있지 않습니다.
- **민감한 런타임 권한 없음:** TreadPsi는 위치, 연락처, 마이크, 카메라 또는 광범위한 저장소 권한을 요청하지 않습니다. 선택적 Pro AI 타이어 측벽 스캐너를 위해 사진을 가져올 때, TreadPsi는 권한이 필요 없는 Android 사진 선택기를 사용하므로 사용자가 선택한 단 하나의 이미지에만 액세스 권한이 부여됩니다.

## 2. 기기에 로컬로 저장되는 데이터
자전거 프로필, 라이더/자전거 체중, 림 및 타이어 지오메트리, 구동계 톱니 수, 체인 왁스 기록 및 설정은 기기 내 Room SQLite 데이터베이스와 Jetpack DataStore에 로컬로 저장됩니다. CSV 또는 JSON 백업으로 데이터를 내보내거나 앱 내에서 언제든지 자전거와 기록을 삭제할 수 있습니다.

## 3. 선택적 Pro 서비스
선택적 TreadPsi Pro 기능을 사용하는 경우:
- **Google Play Billing:** 구독 및 평구 구매는 Google Play에서 직접 처리합니다. TreadPsi는 결제 카드 번호를 보거나 저장하지 않습니다.
- **AI 타이어 측벽 및 구동계 스캐너 (Pro):** 선택한 사진은 활성 자전거 프로필에 타이어 및 구동계 사양을 추출할 목적으로만 Firebase AI Logic(`gemini-2.5-flash`)으로 직접 전송됩니다.
- **선택적 클라우드 동기화 (Pro):** 설정에서 Google Credential Manager로 자발적으로 로그인하는 경우, 차고 프로필과 왁스 기록은 전송 중 암호화되어 인증된 사용자 ID(`/users/{uid}/...`) 전용으로 격리된 Cloud Firestore 데이터베이스(`fleet-03-maani` / `tread-psi`)에 저장됩니다. 언제든지 로그아웃하거나 동기화를 중지할 수 있습니다.

## 4. 데이터 삭제 및 지원
클라우드에 동기화된 기록의 삭제를 요청하거나 개인정보 관련 문의가 있는 경우 **maanindersinghsidhu@gmail.com**으로 연락하거나 Northfield Software LTD, 89 Queens Head Road, Birmingham, UK로 우편을 보내주세요.
