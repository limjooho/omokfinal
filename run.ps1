param(
    [string]$JavaFxLib, # 예전 실행 명령도 받을 수 있게 남겨 두며 SDK 경로는 사용하지 않는다.
    [switch]$CompileOnly # 창을 열지 않고 컴파일만 할 때 사용한다.
)
$ErrorActionPreference = 'Stop' # 명령에 실패하면 다음 작업을 진행하지 않는다.
if ($JavaFxLib) { # 예전 방식의 SDK 경로를 전달했다면 안내한다.
    Write-Host 'JavaFX는 Maven이 자동으로 받습니다. JavaFxLib 경로는 이제 필요 없습니다.'
}
$wrapper = Join-Path $PSScriptRoot 'mvnw.cmd' # 프로젝트에 포함한 Maven 실행 파일이다.
$pom = Join-Path $PSScriptRoot 'pom.xml' # 두 IDE가 함께 사용하는 빌드 설정이다.
$goal = 'javafx:run' # 기본으로 게임 창을 실행한다.
if ($CompileOnly) { # 컴파일만 요청했다면 실행 단계를 바꾼다.
    $goal = 'compile' # 자바 소스와 리소스만 준비한다.
}
& $wrapper -f $pom $goal # SDK 설치 경로 없이 Maven으로 실행한다.
if ($LASTEXITCODE -ne 0) { # 실행 결과에 오류가 있는지 확인한다.
    throw 'Maven 실행에 실패했습니다. 위 오류 문구와 JDK 25 설정을 확인해 주세요.'
}
