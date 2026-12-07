# Sign the TKeyboard release APK on Windows. Same key, layout and checks as scripts/sign-release.sh.
# Password order: $env:TKEYBOARD_SIGNING_PASSWORD, then .signing/tkeyboard/password, then a prompt.
# The key and password live only in .signing/ (gitignored) and in the owner's password manager.
param(
    [string]$SdkRoot = "$env:LOCALAPPDATA/Android/Sdk",
    [switch]$InitializeKey
)
$ErrorActionPreference = 'Stop'
$projectRoot = Split-Path $PSScriptRoot -Parent
$applicationId = 'dev.tungnt.keyboard'
$alias = 'tkeyboard-release'
$signingRoot = Join-Path $projectRoot '.signing/tkeyboard'
$keyPath = Join-Path $signingRoot 'release.p12'
$passwordPath = Join-Path $signingRoot 'password'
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

$certificate = if (Test-Path -LiteralPath $certificatePath -PathType Leaf) { Get-Content -LiteralPath $certificatePath -Raw | ConvertFrom-Json } else { $null }
$registered = $certificate -and $certificate.alias -eq $alias
$hasKey = Test-Path -LiteralPath $keyPath -PathType Leaf
if ($registered -and $InitializeKey) { throw 'A key is already registered. Restore it from backup instead of creating one.' }
if (-not $registered -and -not $InitializeKey) { throw "No certificate registered for $alias. Run with -InitializeKey once." }
if ($registered -and -not $hasKey) { throw "Missing $keyPath. Restore release.p12 from the password manager (docs/release-signing.md)." }

New-Item -ItemType Directory -Force -Path $signingRoot | Out-Null
$currentSid = [System.Security.Principal.WindowsIdentity]::GetCurrent().User.Value
& icacls.exe $signingRoot /inheritance:r /grant:r "*${currentSid}:(OI)(CI)F" '*S-1-5-18:(OI)(CI)F' | Out-Null
if ($LASTEXITCODE -ne 0) { throw 'Cannot restrict signing directory permissions.' }

$outputRoot = Join-Path $projectRoot 'outputs'
New-Item -ItemType Directory -Path $outputRoot -Force | Out-Null
$fileName = "tungnt-keyboard-$version-release.apk"
$output = Join-Path $outputRoot $fileName
$temporaryApk = Join-Path $outputRoot ('.signing-' + [Guid]::NewGuid() + '.apk')
$hadPassword = [bool]$env:TKEYBOARD_SIGNING_PASSWORD
try {
    if ($InitializeKey) {
        if ($hasKey) { throw "$keyPath exists but is not registered. Move it away first." }
        $keytool = Join-Path $env:JAVA_HOME 'bin/keytool.exe'
        if (-not (Test-Path -LiteralPath $keytool -PathType Leaf)) { throw 'Set JAVA_HOME to a JDK.' }
        if (-not (Test-Path -LiteralPath $passwordPath -PathType Leaf)) {
            # The password goes straight to a file only this user can read and is never printed.
            $randomBytes = New-Object byte[] 36
            $random = [Security.Cryptography.RandomNumberGenerator]::Create()
            try { $random.GetBytes($randomBytes) } finally { $random.Dispose() }
            [IO.File]::WriteAllText($passwordPath, [Convert]::ToBase64String($randomBytes))
        }
        & $keytool -genkeypair -keystore $keyPath -storetype PKCS12 -alias $alias -keyalg RSA -keysize 4096 -validity 10950 -dname 'CN=TKeyboard Release, O=tungnt' -storepass:file $passwordPath -keypass:file $passwordPath -noprompt
        if ($LASTEXITCODE -ne 0) { throw 'Release key creation failed.' }
    }
    if (-not $hadPassword) {
        if (Test-Path -LiteralPath $passwordPath -PathType Leaf) {
            $env:TKEYBOARD_SIGNING_PASSWORD = (Get-Content -LiteralPath $passwordPath -Raw).Trim()
        } else {
            $secure = Read-Host 'Signing password' -AsSecureString
            $pointer = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($secure)
            try { $env:TKEYBOARD_SIGNING_PASSWORD = [Runtime.InteropServices.Marshal]::PtrToStringBSTR($pointer) }
            finally { [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($pointer); $secure.Dispose() }
        }
    }

    & $signer sign --ks $keyPath --ks-key-alias $alias --ks-pass env:TKEYBOARD_SIGNING_PASSWORD --v4-signing-enabled false --out $temporaryApk $unsigned
    if ($LASTEXITCODE -ne 0) { throw 'APK signing failed.' }
    $verification = & $signer verify --verbose --print-certs $temporaryApk
    if ($LASTEXITCODE -ne 0) { throw 'APK signature verification failed.' }
    $digest = [regex]::Match(($verification -join "`n"), '(?m)^Signer #1 certificate SHA-256 digest: ([a-fA-F0-9]{64})\s*$')
    if (-not $digest.Success) { throw 'Could not read the signing certificate SHA-256.' }
    $sha256 = $digest.Groups[1].Value.ToLowerInvariant()
    & $zipalign -c -P 16 4 $temporaryApk
    if ($LASTEXITCODE -ne 0) { throw 'APK alignment verification failed.' }

    if ($registered) {
        if ($certificate.applicationId -ne $applicationId -or $certificate.sha256 -ne $sha256) {
            throw 'The signer does not match the registered tungnt-keyboard certificate.'
        }
    } else {
        # Register the new key; earlier keys stay listed so the history of signers is public.
        $previous = @()
        if ($certificate) {
            if ($certificate.sha256) { $previous += [ordered]@{ alias = $certificate.alias; sha256 = $certificate.sha256; until = "before $version" } }
            if ($certificate.previous) { $previous += $certificate.previous }
        }
        [ordered]@{ applicationId = $applicationId; alias = $alias; sha256 = $sha256; since = $version; previous = $previous } |
            ConvertTo-Json -Depth 4 | Set-Content -LiteralPath $certificatePath -Encoding ascii
    }
    Move-Item -LiteralPath $temporaryApk -Destination $output -Force
    $apkHash = (Get-FileHash -LiteralPath $output -Algorithm SHA256).Hash.ToLowerInvariant()
    "$apkHash  $fileName" | Set-Content -LiteralPath "$output.sha256" -Encoding ascii
    Write-Output "Signed release: $output"
    Write-Output "Signing certificate SHA-256: $sha256"
    if ($InitializeKey) {
        Write-Output ''
        Write-Output 'NEW KEY CREATED. Before publishing, store BOTH files in your password manager:'
        Write-Output "  $keyPath"
        Write-Output "  $passwordPath"
    }
} finally {
    if (-not $hadPassword) { $env:TKEYBOARD_SIGNING_PASSWORD = $null }
    if (Test-Path -LiteralPath $temporaryApk) { Remove-Item -LiteralPath $temporaryApk }
}
