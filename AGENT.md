# HoopMind 프로젝트 에이전트 활동 보고서
- **개발자:** 인공지능학과 김윤우 (학번: 20222339)
- **사용 AI 에이전트:** Google Antigravity (Gemini 3.1 Pro 기반)

## 1. 프롬프트 및 에이전트 활용 기록
- **UI 레이아웃 설계 요청:** Jetpack Compose(Material 3)를 활용하여 경기 기록(MatchRecordScreen), 경기 이력(MatchHistoryScreen), AI 슛폼 코칭(AiCoachScreen) 총 3개 화면의 완성도 높은 뼈대 코드 생성 유도.
- **아키텍처 및 DB 세팅:** 로컬 오프라인 데이터 보존을 위해 Room Database 구조(Entity, DAO, Database 인스턴스) 정의 및 자동 생성.
- **AI API 플레이스홀더 구성:** 외부 핵심 인프라인 Hugging Face Whisper API(음성 인식) 및 구글 Gemini API 연동을 위한 상수를 `ApiPlaceholders` 객체에 완벽하게 바인딩 완료.

## 2. 해결된 주요 개발 이슈
- 실제 물리 스마트폰(아이폰 사용 유저) 연결 환경의 제약 문제를 극복하기 위해, 안드로이드 스튜디오 내부에 가상 에뮬레이터(API 34, Pixel 7) 환경을 즉각 구축하여 하드웨어 제약 없이 컴포즈 UI 가동 및 앱 빌드 테스트에 성공함.