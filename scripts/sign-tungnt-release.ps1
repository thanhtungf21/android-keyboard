param(
    [string]$SdkRoot = "$env:LOCALAPPDATA/Android/Sdk",
    [switch]$InitializeKey
)
$ErrorActionPreference = 'Stop'
$projectRoot = Split-Path $PSScriptRoot -Parent
$applicationId = 'dev.tungnt.keyboard'
$alias = 'tungnt-keyboard-release'
$signingRoot = Join-Path $projectRoot '.signing/tungnt-keyboard'
$keyPath = Join-Path $signingRoot 'tungnt-keyboard-release.p12'
$passwordPath = Join-Path $signingRoot 'password.dpapi'
$certificatePath = Join-Path $projectRoot 'docs/tungnt-release-certificate.json'
$releaseRoot = Join-Path $projectRoot 'app/build/outputs/apk/release'
$unsigned = Join-Path $releaseRoot 'app-release-unsigned.apk'
$buildTools = Join-Path $SdkRoot 'build-tools/36.0.0'
$signer = Join-Path $buildTools 'apksigner.bat'
$aapt = Join-Path $buildTools 'aapt2.exe'
$zipalign = Join-Path $buildTools 'zipalign.exe'

$metadata = Get-Content -LiteralPath (Join-Path $releaseRoot 'output-metadata.json') -Raw | ConvertFrom-Json
$version = $metadata.elements[0].versionName
if ($metadata.applicationId -ne $applicationId -or $version -notmatch '^\d+\.\d+\.\d+$') {
    throw 'Expected a tungnt-keyboard release build with a numeric version.'
}
$badging = & $aapt dump badging $unsigned
$expectedPackage = "package: name='$applicationId' versionCode='$($metadata.elements[0].versionCode)' versionName='$version'"
if ($LASTEXITCODE -ne 0 -or -not ($badging -like "$expectedPackage*") -or ($badging -match '^application-debuggable')) {
    throw 'APK must match the tungnt-keyboard release metadata and be non-debuggable.'
}

$registered = Test-Path -LiteralPath $certificatePath -PathType Leaf
$hasKey = Test-Path -LiteralPath $keyPath -PathType Leaf
if ($hasKey -ne (Test-Path -LiteralPath $passwordPath -PathType Leaf)) {
    throw 'Incomplete credentials. Restore the matching keystore and DPAPI file.'
}
if ($registered -and ($InitializeKey -or -not $hasKey)) {
    throw 'The certificate is already registered. Use its existing private key.'
}
if (-not $registered -and -not $InitializeKey) {
    throw 'First release only: run with -InitializeKey to register its certificate.'
}

New-Item -ItemType Directory -Force -Path $signingRoot | Out-Null
$currentSid = [System.Security.Principal.WindowsIdentity]::GetCurrent().User.Value
& icacls.exe $signingRoot /inheritance:r /grant:r "*${currentSid}:(OI)(CI)F" '*S-1-5-18:(OI)(CI)F' | Out-Null
if ($LASTEXITCODE -ne 0) { throw 'Cannot restrict signing directory permissions.' }

$outputRoot = Join-Path $projectRoot 'outputs'
New-Item -ItemType Directory -Path $outputRoot -Force | Out-Null
$fileName = "tungnt-keyboard-$version-release.apk"
$output = Join-Path $outputRoot $fileName
$temporaryApk = Join-Path $outputRoot ('.signing-' + [Guid]::NewGuid() + '.apk')
try {
    if (-not $hasKey) {
        $keytool = Join-Path $env:JAVA_HOME 'bin/keytool.exe'
        if (-not (Test-Path -LiteralPath $keytool -PathType Leaf)) { throw 'Set JAVA_HOME to a JDK.' }
        $randomBytes = New-Object byte[] 36
        $random = [Security.Cryptography.RandomNumberGenerator]::Create()
        try { $random.GetBytes($randomBytes) } finally { $random.Dispose() }
        $env:TUNGNT_KEYBOARD_SIGNING_PASSWORD = [Convert]::ToBase64String($randomBytes)
        $password = ConvertTo-SecureString $env:TUNGNT_KEYBOARD_SIGNING_PASSWORD -AsPlainText -Force
        & $keytool -genkeypair -keystore $keyPath -storetype PKCS12 -alias $alias -keyalg RSA -keysize 3072 -validity 10950 -dname 'CN=tungnt-keyboard Release, O=tungnt' -storepass:env TUNGNT_KEYBOARD_SIGNING_PASSWORD -keypass:env TUNGNT_KEYBOARD_SIGNING_PASSWORD -noprompt
        if ($LASTEXITCODE -ne 0) { throw 'Release key creation failed.' }
        $password | ConvertFrom-SecureString | Set-Content -LiteralPath $passwordPath -Encoding ascii
    } else {
        $password = (Get-Content -LiteralPath $passwordPath -Raw).Trim() | ConvertTo-SecureString
        $pointer = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($password)
        try { $env:TUNGNT_KEYBOARD_SIGNING_PASSWORD = [Runtime.InteropServices.Marshal]::PtrToStringBSTR($pointer) }
        finally { [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($pointer) }
    }

    & $signer sign --ks $keyPath --ks-key-alias $alias --ks-pass env:TUNGNT_KEYBOARD_SIGNING_PASSWORD --v4-signing-enabled false --out $temporaryApk $unsigned
    if ($LASTEXITCODE -ne 0) { throw 'APK signing failed.' }
    $verification = & $signer verify --verbose --print-certs $temporaryApk
    if ($LASTEXITCODE -ne 0) { throw 'APK signature verification failed.' }
    $digest = [regex]::Match(($verification -join "`n"), '(?m)^Signer #1 certificate SHA-256 digest: ([a-fA-F0-9]{64})\s*$')
    if (-not $digest.Success) { throw 'Could not read the signing certificate SHA-256.' }
    $sha256 = $digest.Groups[1].Value.ToLowerInvariant()
    & $zipalign -c -P 16 4 $temporaryApk
    if ($LASTEXITCODE -ne 0) { throw 'APK alignment verification failed.' }

    if ($registered) {
        $certificate = Get-Content -LiteralPath $certificatePath -Raw | ConvertFrom-Json
        if ($certificate.applicationId -ne $applicationId -or $certificate.sha256 -ne $sha256) {
            throw 'The signer does not match the registered tungnt-keyboard certificate.'
        }
    } else {
        [ordered]@{ applicationId = $applicationId; alias = $alias; sha256 = $sha256 } |
            ConvertTo-Json | Set-Content -LiteralPath $certificatePath -Encoding ascii
    }
    Move-Item -LiteralPath $temporaryApk -Destination $output -Force
    $apkHash = (Get-FileHash -LiteralPath $output -Algorithm SHA256).Hash.ToLowerInvariant()
    "$apkHash  $fileName" | Set-Content -LiteralPath "$output.sha256" -Encoding ascii
    Write-Output "Signed release: $output"
    Write-Output "Signing certificate SHA-256: $sha256"
} finally {
    $env:TUNGNT_KEYBOARD_SIGNING_PASSWORD = $null
    if ($password) { $password.Dispose() }
    if (Test-Path -LiteralPath $temporaryApk) { Remove-Item -LiteralPath $temporaryApk }
}
