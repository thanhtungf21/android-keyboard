param([string]$Adb = 'adb', [Parameter(Mandatory=$true)][string]$Serial)
$ErrorActionPreference = 'Stop'
$projectDir = Split-Path -Parent $PSScriptRoot
$testApk = Join-Path $projectDir 'app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk'
if (-not (Test-Path -LiteralPath $testApk)) { throw 'Build :app:assembleDebugAndroidTest trước.' }
$targetPath = & $Adb -s $Serial shell pm path dev.tungnt.keyboard
if (-not ($targetPath -match 'package:')) { throw 'Install the tungnt-keyboard debug APK first.' }
& $Adb -s $Serial install -r -t $testApk
if ($LASTEXITCODE -ne 0) { throw 'Could not install the test APK.' }
$result = & $Adb -s $Serial shell am instrument -w dev.tungnt.keyboard.test/androidx.test.runner.AndroidJUnitRunner
$result | Write-Output
if ($LASTEXITCODE -ne 0 -or ($result -match 'FAILURES!!!|INSTRUMENTATION_FAILED|Process crashed')) { throw 'Kiểm thử thiết bị thất bại; xem output.' }
# Intentionally do not uninstall either package. UTP connectedDebugAndroidTest cleans up the target app on install failure.
