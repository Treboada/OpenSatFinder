#!/bin/sh
# Builds the tree that is published to the gh-pages branch: the landing page and, beside it,
# the F-Droid repository that `fdroid update` has just produced.
#
# Usage: site/build.sh <output-dir> <repo-dir> [fingerprint]
#
# The fingerprint is the SHA-256 of the key that signs the index - the one the F-Droid client
# shows when the repository is added. The workflow passes it from the keystore it just restored;
# a human previewing the page passes the same value by hand.
#
# The guards at the end are the point of this script. The page is ready only once the index and
# the APK are in the tree and no placeholder is left, so the force-push that follows can never
# replace a working repository with a half-built one.

set -eu

out=${1:?usage: site/build.sh <output-dir> <repo-dir> [fingerprint]}
repo=${2:?usage: site/build.sh <output-dir> <repo-dir> [fingerprint]}
fingerprint=${3:-${FINGERPRINT:-}}
repo_url=${REPO_URL:-https://treboada.github.io/OpenSatFinder/repo}

here=$(cd "$(dirname "$0")" && pwd)
root=$(dirname "$here")

# The output directory is wiped before it is filled: it must not be anything that matters.
case $out in
    / | . | .. | "$repo") echo "site/build.sh: refusing to wipe $out" >&2; exit 1 ;;
esac

if [ -z "$fingerprint" ]; then
    echo "site/build.sh: no fingerprint: pass it as the third argument or in FINGERPRINT" >&2
    exit 1
fi
# Keytool prints the digest with spaces; the client wants it without.
fingerprint=$(printf '%s' "$fingerprint" | tr -d ' ')
case $fingerprint in
    *[!0-9A-F:]*) echo "site/build.sh: '$fingerprint' is not a SHA-256 fingerprint" >&2; exit 1 ;;
esac

apk=$(find "$repo" -maxdepth 1 -name 'OpenSatFinder-*.apk' | sort -V | tail -1)
if [ -z "$apk" ]; then
    echo "site/build.sh: no OpenSatFinder-*.apk in $repo: nothing to announce" >&2
    exit 1
fi
version=$(basename "$apk" .apk)
version=${version#OpenSatFinder-}

images="$root/fastlane/metadata/android/en-US/images"
for picture in icon.png phoneScreenshots/1.png phoneScreenshots/3.png phoneScreenshots/5.png \
    phoneScreenshots/6.png phoneScreenshots/9.png; do
    test -f "$images/$picture" || { echo "site/build.sh: missing $images/$picture" >&2; exit 1; }
done
test -f "$here/assets/repo-qr.svg" || { echo "site/build.sh: missing the QR code" >&2; exit 1; }
test -f "$repo/index-v2.json" || { echo "site/build.sh: $repo carries no index-v2.json" >&2; exit 1; }

rm -rf "$out"
mkdir -p "$out/assets"
cp "$here/index.html" "$here/style.css" "$out/"
cp "$images/icon.png" "$out/assets/icon.png"
cp "$images/phoneScreenshots/1.png" "$out/assets/1.png"
cp "$images/phoneScreenshots/3.png" "$out/assets/3.png"
cp "$images/phoneScreenshots/5.png" "$out/assets/5.png"
cp "$images/phoneScreenshots/6.png" "$out/assets/6.png"
cp "$images/phoneScreenshots/9.png" "$out/assets/9.png"
cp "$here/assets/repo-qr.svg" "$out/assets/repo-qr.svg"
cp -R "$repo" "$out/repo"

sed -e "s|__VERSION__|$version|g" \
    -e "s|__FINGERPRINT__|$fingerprint|g" \
    -e "s|__REPO_URL__|$repo_url|g" \
    "$out/index.html" > "$out/index.html.tmp"
mv "$out/index.html.tmp" "$out/index.html"

# What makes the force-push safe: the page is whole, and the repository is in it.
test -s "$out/index.html"
test -f "$out/assets/icon.png"
test -f "$out/assets/repo-qr.svg"
test -f "$out/repo/index-v2.json"
test -n "$(find "$out/repo" -maxdepth 1 -name 'OpenSatFinder-*.apk' -print -quit)"
if grep -q '__[A-Z][A-Z_]*__' "$out/index.html"; then
    echo "site/build.sh: a placeholder was left in index.html" >&2
    exit 1
fi

printf 'site/build.sh: page for %s, fingerprint %s, repository %s\n' "$version" "$fingerprint" "$repo_url"
