param(
    [Parameter(Mandatory = $true)]
    [string]$JavaFxLib,
    [Parameter(Mandatory = $true)]
    [string]$JUnitConsoleJar
)
$ErrorActionPreference = 'Stop'
if (-not (Test-Path -LiteralPath $JUnitConsoleJar -PathType Leaf)) {
    throw 'JUnitConsoleJar에 JUnit Platform Console Standalone JAR 경로를 지정하세요.'
}
& (Join-Path $PSScriptRoot 'run.ps1') -JavaFxLib $JavaFxLib -CompileOnly
$outputRoot = Join-Path $PSScriptRoot 'bin'
$testOutput = Join-Path $PSScriptRoot 'test-bin'
New-Item -ItemType Directory -Force -Path $testOutput | Out-Null
$testSources = @(Get-ChildItem -LiteralPath (Join-Path $PSScriptRoot 'tests') -Recurse -Filter '*.java' | ForEach-Object { $_.FullName })
& javac -encoding UTF-8 --release 25 --class-path "$outputRoot;$JUnitConsoleJar" -d $testOutput $testSources
if ($LASTEXITCODE -ne 0) { throw '게임 규칙 검사 코드 컴파일에 실패했습니다.' }
& java -jar $JUnitConsoleJar execute --class-path "$outputRoot;$testOutput" --select-class beginner.OmokGameTest --disable-banner
if ($LASTEXITCODE -ne 0) { throw '게임 규칙 검사에 실패했습니다.' }
