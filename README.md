# REELPUMTA (Android)

인스타그램 릴스 시청 시간을 기록하고 친구들과 비교할 수 있는 **안드로이드 앱**입니다. Jetpack Compose로 UI를 구성했고, Room을 사용해 로컬 SQLite DB에 사용자와 시청 기록을 저장합니다.

## 주요 기능
- 사용자 추가 및 시청 기록(분 단위, 메모) 입력
- 시청 기록 기반 리더보드
- 최근 시청 기록 목록

## 빌드/실행 방법
1. Android Studio(추천) 또는 Android SDK가 설치된 환경에서 저장소를 엽니다.
2. `settings.gradle.kts`가 있는 루트를 프로젝트로 인식하도록 엽니다.
3. Gradle Sync 후 `app` 모듈을 선택해 에뮬레이터/실기기에서 실행하거나 APK를 빌드합니다.
   - 터미널에서 APK 빌드: `./gradlew assembleDebug`

## 기술 스택
- Kotlin, Jetpack Compose(Material 3)
- Room(SQLite), ViewModel

## 기존 백엔드 예시
초기 버전의 FastAPI 예제 코드(`app/main.py` 등)는 참고용으로 남겨두었습니다. 안드로이드 앱은 별도 서버 없이 로컬에 데이터를 저장합니다.
