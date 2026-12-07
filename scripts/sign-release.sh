#!/usr/bin/env bash
# Sign the TKeyboard release APK on Linux/macOS. See docs/release-signing.md.
#
#   scripts/sign-release.sh             sign app-release-unsigned.apk with the registered key
#   scripts/sign-release.sh --init-key  create the key once and register its certificate
#
# Password order: $TKEYBOARD_SIGNING_PASSWORD, then .signing/tkeyboard/password, then a prompt.
# The key and password live only in .signing/ (gitignored) and in the owner's password manager.
set -euo pipefail

init_key=false
case "${1:-}" in
    "") ;;
    --init-key) init_key=true ;;
    *) echo "usage: $0 [--init-key]" >&2; exit 2 ;;
esac

root="$(cd "$(dirname "$0")/.." && pwd)"
application_id='dev.tungnt.keyboard'
alias='tkeyboard-release'
signing="$root/.signing/tkeyboard"
key="$signing/release.p12"
password_file="$signing/password"
certificate="$root/docs/tungnt-release-certificate.json"
release="$root/app/build/outputs/apk/release"
unsigned="$release/app-release-unsigned.apk"
sdk="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-$HOME/Android/Sdk}}"
tools="$sdk/build-tools/36.0.0"
keytool="${JAVA_HOME:+$JAVA_HOME/bin/}keytool"

fail() { echo "error: $*" >&2; exit 1; }
for tool in "$tools/apksigner" "$tools/aapt2" "$tools/zipalign"; do [ -x "$tool" ] || fail "missing $tool (set ANDROID_HOME)"; done
command -v "$keytool" >/dev/null || fail "keytool not found (set JAVA_HOME to a JDK)"
command -v python3 >/dev/null || fail "python3 is required to read JSON"

json() { python3 -I -c 'import json,sys; d=json.load(open(sys.argv[1])); print(eval(sys.argv[2], {}, {"d": d}))' "$@"; }

# The unsigned APK must be the non-debuggable release build described by Gradle's metadata.
metadata="$release/output-metadata.json"
[ -f "$metadata" ] && [ -f "$unsigned" ] || fail "run ./gradlew :app:assembleRelease first"
version="$(json "$metadata" 'd["elements"][0]["versionName"]')"
version_code="$(json "$metadata" 'd["elements"][0]["versionCode"]')"
[ "$(json "$metadata" 'd["applicationId"]')" = "$application_id" ] || fail "unexpected applicationId in $metadata"
[[ "$version" =~ ^[0-9]+\.[0-9]+\.[0-9]+$ ]] || fail "version $version is not numeric"
badging="$("$tools/aapt2" dump badging "$unsigned")"
grep -q "^package: name='$application_id' versionCode='$version_code' versionName='$version'" <<<"$badging" || fail "APK does not match release metadata"
! grep -q '^application-debuggable' <<<"$badging" || fail "APK is debuggable"

registered=false
if [ -f "$certificate" ] && [ "$(json "$certificate" 'd.get("alias","")')" = "$alias" ]; then registered=true; fi
if $registered && $init_key; then fail "a key is already registered; restore it from backup instead of creating one"; fi
if ! $registered && ! $init_key; then fail "no certificate registered for $alias; run with --init-key once"; fi
if $registered && [ ! -f "$key" ]; then fail "missing $key; restore release.p12 from the password manager (docs/release-signing.md)"; fi

umask 077
mkdir -p "$signing"
chmod 700 "$signing"

if $init_key; then
    [ ! -e "$key" ] || fail "$key exists but is not registered; move it away first"
    command -v openssl >/dev/null || fail "openssl is required to generate the password"
    # The password goes straight to a 0600 file and is never printed.
    [ -f "$password_file" ] || openssl rand -base64 36 | tr -d '\n' > "$password_file"
    "$keytool" -genkeypair -keystore "$key" -storetype PKCS12 -alias "$alias" -keyalg RSA -keysize 4096 \
        -validity 10950 -dname 'CN=TKeyboard Release, O=tungnt' \
        -storepass:file "$password_file" -keypass:file "$password_file" -noprompt
fi

if [ -n "${TKEYBOARD_SIGNING_PASSWORD:-}" ]; then
    :
elif [ -f "$password_file" ]; then
    TKEYBOARD_SIGNING_PASSWORD="$(cat "$password_file")"
elif [ -t 0 ]; then
    read -r -s -p "Signing password: " TKEYBOARD_SIGNING_PASSWORD; echo >&2
else
    fail "no signing password: set TKEYBOARD_SIGNING_PASSWORD or restore $password_file"
fi
export TKEYBOARD_SIGNING_PASSWORD

mkdir -p "$root/outputs"
name="tungnt-keyboard-$version-release.apk"
output="$root/outputs/$name"
temporary="$(mktemp "$root/outputs/.signing-XXXXXX.apk")"
trap 'rm -f "$temporary"; unset TKEYBOARD_SIGNING_PASSWORD' EXIT

"$tools/apksigner" sign --ks "$key" --ks-key-alias "$alias" --ks-pass env:TKEYBOARD_SIGNING_PASSWORD \
    --v4-signing-enabled false --out "$temporary" "$unsigned"
verification="$("$tools/apksigner" verify --verbose --print-certs "$temporary")"
sha256="$(sed -n 's/^Signer #1 certificate SHA-256 digest: \([0-9a-fA-F]\{64\}\)$/\1/p' <<<"$verification" | tr 'A-F' 'a-f')"
[ -n "$sha256" ] || fail "could not read the signing certificate SHA-256"
"$tools/zipalign" -c -P 16 4 "$temporary" || fail "APK is not 16 KiB aligned"

if $registered; then
    [ "$(json "$certificate" 'd["sha256"]')" = "$sha256" ] || fail "signer does not match the registered certificate"
else
    # Register the new key; earlier keys stay listed so the history of signers is public.
    python3 -I - "$certificate" "$application_id" "$alias" "$sha256" "$version" <<'EOF'
import json, os, sys
path, app, alias, sha, version = sys.argv[1:]
old = json.load(open(path)) if os.path.exists(path) else None
previous = []
if old:
    previous = old.get("previous", [])
    if old.get("sha256"):
        previous.insert(0, {k: old[k] for k in ("alias", "sha256", "since", "until") if k in old} | {"until": old.get("until", "before " + version)})
data = {"applicationId": app, "alias": alias, "sha256": sha, "since": version, "previous": previous}
with open(path, "w") as f:
    json.dump(data, f, indent=4, ensure_ascii=True)
    f.write("\n")
EOF
fi

mv "$temporary" "$output"
chmod 644 "$output"
( cd "$root/outputs" && sha256sum "$name" > "$name.sha256" && chmod 644 "$name.sha256" )
echo "Signed release: $output"
echo "Signing certificate SHA-256: $sha256"
if $init_key; then
    echo
    echo "NEW KEY CREATED. Before publishing, store BOTH files in your password manager:"
    echo "  $key"
    echo "  $password_file"
fi
