# 팀원 코드 통합 안내

가져온 저장소: https://github.com/gyeongminn85-Del/beginner-omok

기준 커밋: `85d68e1`. 원래 작성자의 `beginner` 패키지와 파일 이름을 유지했습니다.
독립 프로젝트의 소스를 현재 메뉴에 연결한 통합입니다. 시작 클래스는 기존 `omokgame.omok`입니다.
현재 프로젝트의 SDK 실행 방식을 유지하며 팀원 저장소의 `pom.xml`과 별도 `Main.java`는 가져오지 않았습니다.

## 착수 효과 업데이트

추가 저장소: https://github.com/yhy04307/OmokProjectMain

기준 커밋: `9d406a2` (`Add stone placement effects and sound`).
`BoardView.java`에 납작한 돌, 돌이 맞닿는 층 간격, 표면 광택과 조명,
착지 시 크기 변화와 먼지 효과, 같은 모양의 착수 미리보기를 반영했습니다.
착수음 파일은 현재 `assets/sounds/place.wav`와 SHA-256이 같아 기존 파일을 사용합니다.
소리는 `SoundManager`로 재생해 현재 음량과 음소거 설정을 적용하고, 착지 순간에 한 번 재생합니다.
창 닫기나 새 게임을 누르면 낙하와 먼지 효과를 함께 멈춥니다.

현재 메뉴 연결, 다크 모드, 전적 저장, 결과 창과 돌 자체를 금색으로 바꾸는 `highlightWinningLine(...)`을 유지했습니다.
이 저장소의 `OmokApp.java`는 기존 공통 코드에 전적 기능이 추가되기 전 버전이어서 덮어쓰지 않았습니다.

## 실행과 코드 위치

- `src/omokgame/omok.java`: `game3DstartButton()`에서 `OmokApp.open(window)`, `openHistoryButton()`에서 `RecodeWindow.open(window)`를 호출합니다.
- `src/beginner/OmokApp.java`: 게임 창, 상태 표시, 버튼과 타이머, 결과 저장을 담당합니다.
- `src/beginner/BoardView.java`: 3D 보드, 돌 낙하, 회전과 확대를 담당합니다.
- `src/beginner/OmokGame.java`, `Move.java`: 돌 쌓기, 차례, 파이 룰, 승리 판정과 되돌리기 규칙입니다.
- `src/beginner/RecodeWindow.java`: 1P 기준 승패를 보여 주는 전적 화면입니다.
- `src/beginner/DatabaseConnection.java`, `MatchRecordRepository.java`, `MatchRecord.java`: MySQL 연결과 전적 저장·조회입니다.

기존 인트로, 난이도 선택, 환경설정과 메뉴를 유지했습니다.
게임과 전적 창은 메뉴 위에 열리며, 닫으면 메뉴로 돌아옵니다.
게임 창을 닫을 때 타이머와 애니메이션을 정리합니다.
버튼 클릭, 돌 착지, 승리에 기존 효과음과 음량·음소거 설정을 연결했습니다.
2인 대전에는 승리음을 재생하며, AI 승패 기능은 아직 구현하지 않았습니다.

## 전적 저장 준비

MySQL이 없어도 3D 게임은 실행할 수 있습니다. 다만 전적 저장과 조회에는 다음 준비가 필요합니다.
DB 연결에 실패하면 전적 창과 게임 종료 시 안내가 표시됩니다. 로컬 파일 저장은 구현하지 않았습니다.

1. 로컬 MySQL 서버에서 아래 SQL을 실행해 DB와 테이블을 만듭니다. 계정에는 이 DB의 조회·저장 권한이 필요합니다.
2. MySQL Connector/J의 JDBC 드라이버 JAR를 프로젝트의 `lib` 폴더에 넣습니다.
3. 실행할 환경에 `OMOK_DB_USER`와 `OMOK_DB_PASSWORD`를 설정합니다.

```sql
CREATE DATABASE IF NOT EXISTS omok_history CHARACTER SET utf8mb4;
USE omok_history;
CREATE TABLE IF NOT EXISTS match_records (
    match_id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    played_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    winner_player INT NOT NULL,
    winner_color ENUM('BLACK', 'WHITE') NULL,
    duration_seconds INT NOT NULL,
    move_count INT NOT NULL
);
```

`DatabaseConnection.java`의 접속 주소는 `jdbc:mysql://localhost:3306/omok_history`입니다.
각 PC의 localhost를 사용하므로 팀원의 PC 사이에 전적이 자동으로 공유되지는 않습니다.
비밀번호나 개인 DB 설정은 Git에 올리지 않습니다.

PowerShell에서 다음처럼 설정한 뒤 같은 터미널에서 실행합니다.

```powershell
$env:OMOK_DB_USER = '본인_DB_계정'
$env:OMOK_DB_PASSWORD = '본인_DB_비밀번호'
.\run.ps1 -JavaFxLib 'C:\javafx-sdk-27.0.1\lib'
```

`run.ps1`은 `lib`의 JAR를 실행 클래스 경로에 포함합니다.
IntelliJ에서 실행할 경우 JDBC 드라이버도 라이브러리에 추가하고 Run Configuration에 같은 환경 변수를 넣습니다.

## 게임 규칙 검사

팀원의 JUnit 검사 코드는 `tests/beginner/OmokGameTest.java`에 있습니다.
일반 실행 소스인 `src`와 분리해 JUnit이 없어도 게임을 컴파일할 수 있습니다.
JUnit Platform Console Standalone 1.10.2 JAR를 준비하면 다음처럼 검사할 수 있습니다.

```powershell
.\test.ps1 -JavaFxLib 'C:\javafx-sdk-27.0.1\lib' -JUnitConsoleJar 'C:\tools\junit-platform-console-standalone-1.10.2.jar'
```

모든 13개 승리 방향, 파이 룰, 높이 제한, 되돌리기·다시 실행과 초기화를 검사합니다.
