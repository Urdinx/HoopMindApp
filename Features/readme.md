# HoopMind 핵심 기능 명세서 (Features)

1. 경기 실시간 스탯 기록 및 저장 기능 (MatchRecordScreen)
    - 득점, 리바운드, 어시스트 등의 데이터를 증감 버튼을 통해 직관적으로 조작하고 Room DB에 로컬 저장합니다.
    - 음성 인식(STT) 처리를 위한 마이크 레이아웃을 제공합니다.

2. 과거 경기 이력 및 AI 리포트 조회 (MatchHistoryScreen)
    - 저장된 모든 경기 데이터를 LazyColumn 카드로 시각화합니다.
    - 각 경기 카드 클릭 시 구글 Gemini AI가 생성한 맞춤형 코칭 리포트를 확인할 수 있습니다.

3. AI 슛폼 및 비전 분석 시뮬레이션 (AiCoachScreen)
    - CameraX 프리뷰 UI 위에 가상의 뼈대(Skeleton) 오버레이 라인을 드로우하여 직관적인 분석 화면을 제공합니다.
    - 수집된 영상 기반의 Gemini 비전 피드백 결과를 출력합니다.