#!/usr/bin/env bash
# Publish a signed TKeyboard APK as a GitHub Release, without the gh CLI. See docs/release-signing.md.
#
#   scripts/publish-release.sh            publish the version in app/build.gradle.kts
#   scripts/publish-release.sh 0.8.2      publish a given version
#   scripts/publish-release.sh --check    only check that everything is ready; sends nothing
#
# Needs, before running:
#   - tag v<version> pushed to origin, pointing at the commit that was built
#   - outputs/tungnt-keyboard-<version>-release.apk and .sha256 from scripts/sign-release.sh
#   - docs/releases/v<version>.md with the release notes
#   - README.md linking to the new APK
# Token order: $GITHUB_TOKEN, then .signing/github-token (gitignored, mode 600).
# Use a fine-grained token for this repository only, with Contents: Read and write.
# The token is passed to curl through a 0600 temporary header file and is never printed.
set -euo pipefail

root="$(cd "$(dirname "$0")/.." && pwd)"
repo='thanhtungf21/android-keyboard'
check_only=false
version=''
for arg in "$@"; do
    case "$arg" in
        --check) check_only=true ;;
        [0-9]*.[0-9]*.[0-9]*) version="$arg" ;;
        *) echo "usage: $0 [--check] [version]" >&2; exit 2 ;;
    esac
done

fail() { echo "error: $*" >&2; exit 1; }
step() { echo "· $*"; }
command -v curl >/dev/null || fail "curl is required"
command -v python3 >/dev/null || fail "python3 is required"

if [ -z "$version" ]; then
    version="$(sed -n 's/^ *versionName = "\([0-9.]*\)".*/\1/p' "$root/app/build.gradle.kts" | head -1)"
fi
[[ "$version" =~ ^[0-9]+\.[0-9]+\.[0-9]+$ ]] || fail "could not read a numeric version"
tag="v$version"
name="tungnt-keyboard-$version-release.apk"
apk="$root/outputs/$name"
checksum="$apk.sha256"
notes="$root/docs/releases/$tag.md"
download="https://github.com/$repo/releases/download/$tag/$name"

# 1. Local files and README.
[ -f "$apk" ] || fail "missing $apk; run scripts/sign-release.sh"
[ -f "$checksum" ] || fail "missing $checksum"
[ -s "$notes" ] || fail "missing release notes $notes"
expected="$(cut -d' ' -f1 "$checksum")"
actual="$(sha256sum "$apk" | cut -d' ' -f1)"
[ "$expected" = "$actual" ] || fail "APK does not match $checksum"
grep -qF "$download" "$root/README.md" || fail "README.md does not link to $download"
step "APK $name, SHA-256 $actual"

# 2. The tag on origin must point at a commit with this version.
remote_commit="$(git -C "$root" ls-remote origin "refs/tags/$tag^{}" "refs/tags/$tag" | head -1 | cut -f1)"
[ -n "$remote_commit" ] || fail "tag $tag is not on origin; run git push origin $tag"
git -C "$root" cat-file -e "$remote_commit" 2>/dev/null || fail "tag $tag points at $remote_commit, which is not in this clone; run git fetch --tags"
git -C "$root" show "$remote_commit:app/build.gradle.kts" | grep -q "versionName = \"$version\"" \
    || fail "tag $tag does not point at a commit with versionName $version"
step "tag $tag on origin → ${remote_commit:0:7}"

if $check_only; then
    echo "Ready to publish $tag. Nothing was sent."
    exit 0
fi

# 3. Token, kept out of argv and the terminal.
token="${GITHUB_TOKEN:-}"
token_file="$root/.signing/github-token"
if [ -z "$token" ] && [ -f "$token_file" ]; then
    [ "$(stat -c %a "$token_file" 2>/dev/null || stat -f %Lp "$token_file")" = "600" ] || fail "$token_file must be mode 600 (chmod 600)"
    token="$(tr -d '[:space:]' < "$token_file")"
fi
[ -n "$token" ] || fail "no token: set GITHUB_TOKEN or create $token_file (see docs/release-signing.md)"

umask 077
work="$(mktemp -d)"
trap 'rm -rf "$work"' EXIT
headers="$work/headers"
printf 'Authorization: Bearer %s\nAccept: application/vnd.github+json\nX-GitHub-Api-Version: 2022-11-28\n' "$token" > "$headers"
unset token GITHUB_TOKEN

# Prints the HTTP status; the body goes to $work/body.
api() { curl -sS -o "$work/body" -w '%{http_code}' -H @"$headers" "$@"; }
field() { python3 -I -c 'import json,sys; v=json.load(open(sys.argv[1])); print(eval(sys.argv[2], {}, {"v": v}))' "$work/body" "$1"; }

# 4. Create the release, or reuse the one already made for this tag.
status="$(api "https://api.github.com/repos/$repo/releases/tags/$tag")"
if [ "$status" = 200 ]; then
    release_id="$(field 'v["id"]')"
    step "release $tag already exists (id $release_id); adding missing files"
elif [ "$status" = 404 ]; then
    python3 -I -c 'import json,sys; json.dump({"tag_name":sys.argv[1],"name":"TKeyboard "+sys.argv[2],"body":open(sys.argv[3],encoding="utf-8").read(),"make_latest":"true"}, open(sys.argv[4],"w"))' \
        "$tag" "$version" "$notes" "$work/request.json"
    status="$(api -X POST "https://api.github.com/repos/$repo/releases" --data-binary @"$work/request.json")"
    [ "$status" = 201 ] || fail "creating the release returned HTTP $status: $(field 'v.get("message","")' 2>/dev/null)"
    release_id="$(field 'v["id"]')"
    step "created release $tag (id $release_id)"
else
    [ "$status" = 401 ] && fail "GitHub rejected the token (HTTP 401); it may be expired"
    fail "looking up the release returned HTTP $status"
fi

# 5. Upload the APK and its checksum unless they are already attached.
status="$(api "https://api.github.com/repos/$repo/releases/$release_id/assets?per_page=100")"
[ "$status" = 200 ] || fail "listing assets returned HTTP $status"
existing="$(field '"\n".join(a["name"] for a in v)')"
upload() {
    local file="$1" type="$2" asset
    asset="$(basename "$file")"
    if grep -qxF "$asset" <<<"$existing"; then step "$asset already attached"; return; fi
    status="$(api -X POST -H "Content-Type: $type" --data-binary @"$file" \
        "https://uploads.github.com/repos/$repo/releases/$release_id/assets?name=$asset")"
    [ "$status" = 201 ] || fail "uploading $asset returned HTTP $status"
    step "uploaded $asset"
}
upload "$apk" application/vnd.android.package-archive
upload "$checksum" text/plain

# 6. Check what users will download without pulling the whole APK back (GitHub's CDN can be very slow from VN).
#    GitHub computes a SHA-256 digest for each asset; compare it, then fetch one byte to prove the README link resolves.
#    FULL_DOWNLOAD=1, or an asset without a digest, falls back to downloading and hashing the APK.
status="$(api "https://api.github.com/repos/$repo/releases/$release_id/assets?per_page=100")"
[ "$status" = 200 ] || fail "listing assets returned HTTP $status"
apk_name="$(basename "$apk")"
remote="$(python3 -I -c 'import json,sys
for a in json.load(open(sys.argv[1])):
    if a["name"]==sys.argv[2]: print(a["state"], a["size"], a.get("digest") or "-")' "$work/body" "$apk_name")"
read -r remote_state remote_size remote_digest <<<"$remote"
[ "$remote_state" = uploaded ] || fail "$apk_name on GitHub is not fully uploaded (state ${remote_state:-missing})"
[ "$remote_size" = "$(stat -c %s "$apk")" ] || fail "$apk_name on GitHub has size $remote_size, local APK differs"
if [ "${FULL_DOWNLOAD:-0}" = 1 ] || [ "$remote_digest" = - ]; then
    curl -fsSL -o "$work/download.apk" "$download" || fail "download link $download does not work yet"
    [ "$(sha256sum "$work/download.apk" | cut -d' ' -f1)" = "$actual" ] || fail "downloaded APK does not match the local SHA-256"
    how="downloaded APK matches the local SHA-256"
else
    [ "$remote_digest" = "sha256:$actual" ] || fail "GitHub digest $remote_digest does not match the local SHA-256"
    curl -fsSL -r 0-0 -o /dev/null "$download" || fail "download link $download does not work yet"
    how="GitHub digest matches the local SHA-256"
fi
latest="$(curl -fsS -H @"$headers" "https://api.github.com/repos/$repo/releases/latest" | python3 -I -c 'import json,sys; print(json.load(sys.stdin)["tag_name"])')"
step "README link works; $how; latest release is $latest"
[ "$latest" = "$tag" ] || echo "warning: latest release is $latest, not $tag" >&2
echo "Published https://github.com/$repo/releases/tag/$tag"
