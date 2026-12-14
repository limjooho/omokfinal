# 3D 오목

팀 프로젝트로 개발 중인 JavaFX 기반 3D 오목의 시작 화면입니다.
상단 제목, 가운데 큰 모드 버튼 2개, 하단 전적 확인·종료 버튼을 배치했습니다.
창 크기 조절, 마우스 강조, 키보드 Tab/Space 조작을 지원합니다.

밝은 크림색 배경에 민트색 2인 대전 카드, 라벤더색 AI 대전 카드,
골드색 전적 버튼을 배치했습니다. 두 모드 카드에는 생성한 투명 PNG 이미지를 사용합니다.
`src/omokgame/menu.css`에서 색상, 여백, 호버 및 포커스 스타일을 변경할 수 있습니다.
이미지는 `src/omokgame/assets/gomoku-board.png`, `ai-robot.png`에 있으며
생성 프롬프트는 같은 폴더의 `PROMPTS.md`에 기록했습니다.
Maven이 CSS, 이미지, 효과음을 `target/classes`로 함께 복사합니다.

## 팀원이 내려받고 실행하기

Git과 JDK 25를 설치합니다. **JavaFX SDK와 Maven은 별도로 설치하지 않아도 됩니다.**
`pom.xml`이 JavaFX 27.0.1을 관리하고, Maven Wrapper가 필요한 Maven을 자동으로 받습니다.
첫 실행에는 Maven Central에 연결할 수 있는 인터넷 환경이 필요합니다.

현재 저장소는 Public이므로 누구나 clone할 수 있습니다.
팀원이 같은 저장소에 수정 내용을 올리려면 소유자가 Collaborator로 초대하고 팀원이 초대를 수락해야 합니다.

```powershell
git clone https://github.com/limjooho/omokgame.git
cd omokgame
```

JDK 25의 `java`와 `javac`가 PATH에 등록되어 있는지 확인합니다.
`JAVA_HOME`을 설정했다면 JDK 25의 설치 폴더를 가리켜야 합니다.

```powershell
java -version
javac -version
.\mvnw.cmd -v
```

Windows PowerShell에서는 프로젝트 폴더에서 실행합니다.

```powershell
.\mvnw.cmd javafx:run
```

컴파일과 리소스 복사만 확인하려면 다음 명령을 사용합니다.

```powershell
.\mvnw.cmd compile
```

macOS / Linux에서는 `./mvnw javafx:run`, 컴파일만 할 때는 `./mvnw compile`을 사용합니다.
JavaFX 네이티브 라이브러리는 Maven이 운영체제에 맞게 받습니다.
기존 PowerShell 실행 파일도 사용할 수 있습니다.

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\run.ps1
powershell -NoProfile -ExecutionPolicy Bypass -File .\run.ps1 -CompileOnly
```

### IntelliJ IDEA

1. `omokgame` 폴더 또는 최상위 `pom.xml`을 엽니다.
2. Project SDK와 Maven Runner의 JRE를 JDK 25로 지정합니다.
3. Maven 프로젝트로 인식하지 않았다면 `pom.xml`을 오른쪽 클릭해 **Add as Maven Project**를 선택합니다.
4. Maven 창에서 **Reload All Maven Projects**를 실행하고 의존성 다운로드를 기다립니다.
5. Maven의 `Plugins → javafx → javafx:run` 또는 위의 터미널 명령으로 실행합니다.

이전에 수동으로 연결한 JavaFX SDK 대신 Maven Dependencies를 사용합니다.
소스 폴더, 모듈 경로, 리소스 경로는 `pom.xml`에서 공통으로 설정하므로 수동으로 지정할 필요가 없습니다.

### VS Code

1. **Extension Pack for Java**를 설치합니다. 폴더를 열면 권장 확장으로도 표시됩니다.
2. `src`만 열지 말고 **`pom.xml`이 들어 있는 `omokgame` 폴더 전체**를 엽니다.
3. `Java: Configure Java Runtime`에서 프로젝트에 JDK 25가 사용되는지 확인합니다.
4. Java / Maven 프로젝트 가져오기와 의존성 다운로드가 끝날 때까지 기다립니다.
5. `F5`를 누르고 **오목 게임 (Maven)**을 선택하거나, 터미널에서 `.\mvnw.cmd javafx:run`을 실행합니다.

`Ctrl+Shift+B`는 Maven 컴파일을 실행합니다. `Terminal → Run Task → omok: run`으로도 실행할 수 있습니다.
JavaFX JAR을 Add Library로 하나씩 넣거나 `--module-path`에 SDK 절대 경로를 적을 필요가 없습니다.

### 기존 clone에서 업데이트할 때

현재 작업을 본인 브랜치에 커밋한 뒤 `main`에서 `git pull --ff-only`를 실행합니다.
새 `pom.xml`을 Maven 프로젝트로 다시 가져오면 됩니다.

예전에 만든 `.vscode/settings.json`에 `java.project.referencedLibraries`, `java.project.sourcePaths`,
`java.project.outputPath` 같은 수동 설정이 있다면 해당 항목을 제거합니다. 다른 개인 설정은 유지해도 됩니다.
오류 표시가 남으면 `Java: Clean Java Language Server Workspace`로 프로젝트를 다시 읽습니다.

직접 만든 `.vscode/launch.json`이나 `tasks.json` 때문에 pull이 중단되면 그 파일을 프로젝트 밖에 백업한 뒤 다시 pull합니다.
내려받은 실행 설정에는 개인 SDK 경로가 들어 있지 않습니다.

오류를 확인할 때는 `.\mvnw.cmd -v`의 Java version / Java home이 JDK 25인지 먼저 확인합니다.
`JAVA_HOME` 변경 후에는 IDE와 터미널을 다시 열어야 적용됩니다.

메인 클래스는 `omokgame.omok`, 모듈 이름은 `omokgame`입니다.
Java 소스는 기존 `src/omokgame`, 리소스는 `src/omokgame/assets`와 `menu.css` 위치를 유지합니다.

팀원들은 **내려받기 → 기능별 브랜치 → 수정 → Commit → Push → Pull Request → Merge** 순서로 작업합니다.
실제 명령어와 충돌 해결 방법은 [팀원 협업 안내](CONTRIBUTING.md)에 정리했습니다.
완성한 코드는 Pull Request로 `main`에 합치고, 다른 팀원들은 `main`에서 `git pull --ff-only`로 받습니다.

## 구현 범위

- `src/omokgame/omok.java`: 레이아웃, 버튼 스타일과 이벤트.
- `src/module-info.java`: JavaFX 모듈 설정.
- 시작 시 돌 착수 인트로, 보통/어려움 난이도 선택창, 효과음, 볼륨/음소거 및 다크 모드를 제공합니다.
- 실제 3D 게임과 AI는 아직 구현 전입니다. `game3DstartButton()`과 `AIGamestartButton()`에 게임 화면을 연결하면 됩니다.
- 전적 확인은 저장 기능을 연결하기 전의 빈 상태 안내입니다.
- 종료 버튼과 창 닫기는 확인 후 프로그램을 종료합니다.

## 효과음 사용

`SoundManager.PlaySoundEffect()`에 `SoundEffect` 종류를 전달해 재생합니다.
메인 화면과 안내창에는 짧은 클릭음을 연결했습니다.
인트로에서는 0.5초에 하강 소리, 돌이 바둑판에 닿는 1.1초에 착수음을 재생합니다.
인트로가 끝나거나 건너뛰면 남은 인트로 소리를 멈추고 메뉴 전환음을 재생합니다.
난이도 카드에는 전용 선택음만 사용하며, 취소 버튼과 Esc, X에는 취소음을 연결했습니다.

```java
SoundManager.PlaySoundEffect(SoundEffect.BUTTON_CLICK); // 버튼 클릭
SoundManager.PlaySoundEffect(SoundEffect.INTRO_PLACE);  // 인트로 착수
SoundManager.PlaySoundEffect(SoundEffect.STONE_PLACE);  // 게임 중 정상 착수 후 호출
SoundManager.PlaySoundEffect(SoundEffect.VICTORY);      // 사용자 승리 확정 후 호출
SoundManager.PlaySoundEffect(SoundEffect.DEFEAT);       // 사용자 패배 확정 후 호출
SoundManager.PlaySoundEffect(SoundEffect.INTRO_SWISH); // 인트로에서 돌이 내려오기 시작할 때
SoundManager.PlaySoundEffect(SoundEffect.MENU_OPEN); // 메뉴가 나타날 때
SoundManager.PlaySoundEffect(SoundEffect.SELECT_NORMAL); // 보통 난이도 선택
SoundManager.PlaySoundEffect(SoundEffect.SELECT_HARD); // 어려움 난이도 선택
SoundManager.PlaySoundEffect(SoundEffect.CANCEL); // 선택 취소
```

게임 화면과 승패 판정은 아직 구현 전이므로 STONE_PLACE, VICTORY, DEFEAT는 호출 준비만 되어 있습니다.
효과음 열 개는 외부 녹음이나 다운로드 없이 직접 합성한 스테레오 WAV 파일이며 `src/omokgame/assets/sounds/`에 있습니다.
돌 소리는 충격음과 여러 나무판 공명음을 겹쳤고, 짧은 좌우 잔향을 더했습니다.
승리는 밝게 올라가는 화음과 멜로디, 패배는 낮아지는 단조 멜로디로 구분했습니다.
보통 선택음은 밝은 두 음, 어려움 선택음은 낮은 충격음과 단조 화음으로 구분했습니다.
같은 이름의 WAV 파일로 교체하면 소리를 바꿀 수 있습니다.
효과음은 처음 재생할 때 읽어 두고 다음부터 재사용합니다.
볼륨은 `SoundManager.java`의 `volume` 값에서 조절하며 0은 무음, 1은 최대입니다.
일반 효과음은 0.65, 인트로 착수는 0.8, 바람은 0.35, 메뉴 전환은 0.5, 취소는 0.45로 설정했습니다.
사운드 파일이 없거나 재생에 실패하면 콘솔에 원인을 출력하고 게임은 계속 실행합니다.
`pom.xml`의 `javafx-media` 의존성이 재생 기능을 가져오며 Maven은 WAV도 출력 폴더에 복사합니다.

## 환경설정

인트로가 끝난 뒤 메인 화면 왼쪽 아래의 작은 톱니바퀴 버튼으로 설정창을 엽니다.

- 효과음 볼륨: 0~100%로 즉시 조절하며, 각 효과음의 기본 크기에 곱해서 적용합니다.
- 소리 미리 듣기: 현재 볼륨으로 게임 착수음을 재생합니다.
- 음소거: 재생 중인 소리를 멈추고 모든 효과음을 끕니다. 해제하면 이전 볼륨을 사용합니다.
- 다크 모드: 메인 화면, 인트로 배경, 난이도 선택창, 설정창과 안내창을 어둡게 표시합니다.

설정은 즉시 적용되며 닫기, Esc 또는 X로 설정창을 닫으면 실행 폴더의
`omok-settings.properties`에 저장됩니다. 다음 실행 때 같은 폴더에 있는 설정을 읽습니다.
`SettingsDialog.java`는 설정창, `GameSettings.java`는 설정 저장,
`ThemeManager.java`는 화면 모드를 담당합니다.
