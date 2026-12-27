# 개인정보처리방침 — AmpForge

**발효일:** 2026년 12월 27일  
**개발자:** Northfield Software LTD (89 Queens Head Road, Birmingham, UK)  
**연락처:** `maanindersinghsidhu@gmail.com`  
**애플리케이션 ID:** `com.northfield.ampforge`

---

## 1. 로컬 우선 개인정보 보호 아키テク처

AmpForge는 NEC 2023 및 NEC 2026 도관 충전 및 피더 전압 강하 계산을 위한 **오프라인 우선(offline-first)** 전기 공학 컴패니언으로 설계되었습니다.

- **필수 계정 없음:** 모든 핵심 계산기, 사용자 정의 와이어 프리셋, CSV/테이크오프 내보내기, Room 데이터베이스 아카이브는 계정을 생성하지 않고 기기에서 로컬로 작동합니다.
- **행동 광고 및 추적기 없음:** AmpForge에는 광고 SDK, 타사 광고 네트워크, 크로스 앱 추적 기능이 전혀 포함되어 있지 않습니다.
- **민감한 런타임 권한 없음:** AmpForge는 위치, 연락처, 마이크, 통화 기록, 상시 백그라운드 센서를 요청하지 않습니다.

---

## 2. 선택적 기능 및 데이터 처리

### A. 선택적 크루 클라우드 동기화 (Google 로그인 및 Cloud Firestore)
**설정 및 크루 클라우드 동기화**를 통해 로그인하는 경우:
- 인증에는 **Google Credential Manager** 및 **Firebase Authentication**(테넌트 격리 Identity Platform 워크페이스 `ampforge-xeet9`)이 사용됩니다.
- 명시적으로 동기화된 도관 작업, 피더 배선, 프리셋은 Cloud Firestore(`ampforge` 데이터베이스) 내의 개인 사용자 경로에 저장됩니다.
- **앱 내 삭제:** 설정 내의 **클라우드 계정 & 동기화된 데이터 삭제**를 사용하여 언제든지 동기화된 클라우드 문서와 Firebase Auth 계정을 영구적으로 삭제할 수 있습니다. 기기의 로컬 Room 데이터베이스 파일은 앱을 제거하거나 앱 저장소를 지우지 않는 한 그대로 유지됩니다.

### B. 선택적 AI 패널 & 규격 추출기 (Firebase AI Logic)
**NEC 2026 추출 & 감사**를 탭하면:
- 명시적으로 첨부한 패널 일정 텍스트와 선택적 견적서 사진만 **Firebase AI Logic**(`gemini-2.5-flash`)으로 전송되어 와이어 게이지, 레이스웨이 크기, NEC 조정 노트를 파싱합니다.
- 오프라인이거나 프로비저닝되지 않은 경우, AmpForge는 네트워크 호출 없이 기기의 로컬 결정론적 파서로 즉시 대체됩니다.

### C. Google Play 결제
앱 내 구독(`ampforge_pro_monthly`, `ampforge_pro_yearly`) 및 평생 잠금 해제(`ampforge_pro_lifetime`)는 **Google Play**에서 독점적으로 처리됩니다. Northfield Software LTD는 결제 카드나 은행 계좌 정보를 수신하거나 저장하지 않습니다.

---

## 3. 데이터 보관 및 연락처

로컬 작업장 기록은 사용자의 제어 하에 기기에 보관됩니다. 클라우드 동기화 기록은 설정에서 삭제하거나 `maanindersinghsidhu@gmail.com`으로 문의하여 삭제할 때까지 유지됩니다.
