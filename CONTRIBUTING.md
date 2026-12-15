# 팀원 협업 안내

이 문서는 `omokfinal`을 내려받아 열고, 각자 수정한 코드를 하나로 합치는 방법입니다.
`main`은 팀원들이 함께 사용하는 완성본이고, 브랜치는 기능을 개발하는 별도의 작업 공간입니다.

## 1. 팀원 초대하기 — 저장소 소유자

저장소: https://github.com/limjooho/omokfinal

1. 소유자 계정으로 저장소의 Settings를 엽니다.
2. Collaborators → Add people에서 팀원의 GitHub 아이디를 검색해 초대합니다.
3. 팀원은 본인 GitHub 계정으로 로그인한 뒤 이메일 또는 GitHub 알림의 초대를 수락합니다.

Public은 누구나 코드를 읽고 내려받을 수 있다는 뜻입니다.
같은 저장소에 브랜치를 올리려면 Collaborator 권한이 필요합니다.
초대가 끝났는데 Push가 거부되면 Git에 로그인한 계정이 초대받은 계정인지 확인합니다.

## 2. 처음 내려받고 열기 — 각 팀원

Git, JDK 25, 본인의 운영체제와 CPU에 맞는 JavaFX SDK 27.0.1을 설치합니다.
프로젝트를 보관할 폴더에서 PowerShell을 열고 다음을 실행합니다.

```powershell
git clone https://github.com/limjooho/omokfinal.git
cd omokfinal
```

IntelliJ의 Open으로 내려받은 `omokfinal` 폴더를 엽니다.
Project SDK는 JDK 25, `src` 폴더는 Sources Root로 지정합니다.
JavaFX 연결과 실행 방법은 [README의 실행 안내](README.md#팀원이-내려받고-실행하기)를 따릅니다.
각자의 JavaFX 설치 경로를 사용하고 다른 팀원의 경로를 그대로 복사하지 않습니다.

## 3. 작업을 시작할 때 — 기능별 브랜치 만들기

수정 중인 내용이 없는 상태에서 최신 `main`을 받고 새 브랜치를 만듭니다.
아래 `feature/board-jooho`는 예시이므로 담당 기능과 본인 이름으로 바꿉니다.

```powershell
git switch main
git pull --ff-only
git switch -c feature/board-jooho
```

예를 들어 게임판은 `feature/board-jooho`, 전적은 `feature/history-minsu`,
AI는 `feature/ai-jiyun`처럼 팀원마다 다른 브랜치를 사용합니다.
가능하면 각자 담당할 파일과 메소드를 미리 정하면 같은 파일의 충돌을 줄일 수 있습니다.

기존 브랜치에서 하던 작업을 이어갈 때는 새로 만들지 않고 `git switch 브랜치이름`으로 이동합니다.
아직 커밋하지 않은 내용이 있으면 먼저 현재 브랜치에서 정리하고 커밋합니다.

## 4. 수정한 코드 확인하고 올리기

IntelliJ에서 코드를 수정하고 실행해 동작을 확인합니다.
PowerShell에서는 아래 명령으로 컴파일을 확인할 수 있습니다.
경로는 본인의 JavaFX SDK `lib` 폴더로 바꿉니다.

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\run.ps1 -JavaFxLib 'C:\javafx-sdk-27.0.1\lib' -CompileOnly
git status
git diff
```

수정한 소스와 리소스를 커밋하고 본인 브랜치에 올립니다.
`git add src`는 `src` 안의 변경 사항 전체를 포함하므로 `git status`와 `git diff --cached`로 확인합니다.
특정 파일만 포함하려면 `git add src/omokgame/파일이름.java`처럼 실제 파일 경로를 지정합니다.

```powershell
git add src
git diff --cached
git commit -m "3D 게임판 착수 기능 추가"
git push -u origin HEAD
```

문서나 실행 스크립트도 바꿨다면 `git add README.md` 또는 `git add run.ps1`로 함께 포함합니다.
`bin`, `.idea`, `*.iml`, 개인 설정 파일은 `.gitignore`에 따라 제외됩니다.

## 5. Pull Request로 합치기

1. GitHub 저장소의 Pull requests → New pull request를 엽니다.
2. base는 `main`, compare는 본인의 작업 브랜치를 선택합니다.
3. 변경 내용과 실행 확인 방법을 적고 Create pull request를 누릅니다.
4. 다른 팀원이 Files changed에서 변경 코드를 확인합니다.
5. 확인이 끝나면 Merge pull request → Confirm merge로 `main`에 합칩니다.

팀원 권한으로 PR 생성과 병합이 가능하며, 저장소 규칙이 추가되어 있다면 그 규칙을 따릅니다.
PR을 만들면 저장소에 준비된 설명 양식이 자동으로 표시됩니다.

## 6. 합쳐진 코드를 내 컴퓨터에도 받기

현재 작업 브랜치의 변경 사항을 커밋한 뒤 실행합니다.

```powershell
git switch main
git pull --ff-only
```

이제 내 컴퓨터의 `main`에도 합쳐진 코드가 들어옵니다.
다음 기능은 다시 3번 순서로 새로운 브랜치를 만들어 작업합니다.

## 7. 같은 파일을 수정해서 충돌이 났을 때

내 작업 브랜치에서 먼저 변경 사항을 커밋한 뒤 최신 `main`을 가져와 합칩니다.

```powershell
git fetch origin
git merge origin/main
```

충돌한 파일은 IntelliJ의 충돌 해결 화면에서 두 팀원의 변경 내용을 비교해 남길 코드를 정합니다.
직접 수정한다면 `<<<<<<<`, `=======`, `>>>>>>>` 표시를 정리하고 필요한 코드를 합쳐 저장합니다.
충돌이 난 부분은 해당 파일을 수정한 팀원과 함께 확인합니다.

해결한 파일을 `git add`로 추가한 뒤 다음을 실행합니다.

```powershell
git status
git commit -m "main 변경 사항 병합 및 충돌 해결"
git push
```

다시 컴파일하고 실행해 본 뒤 PR을 확인합니다.
`--ff-only`에서 실패하면 작업 내역이 갈라졌다는 뜻이므로 현재 브랜치와 커밋을 확인하고 팀원과 함께 병합합니다.
