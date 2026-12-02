#!/usr/bin/env bash
set -euo pipefail
set +x
umask 077
input="$1"
output="$2"
pin_file="$3"
tools_dir="$ANDROID_HOME/build-tools/$4"
if [[ -z "${SHARESAVE_KEYSTORE_B64:-}" || -z "${SHARESAVE_KEYSTORE_PASSWORD:-}" ]]; then
  echo "::error::Register the existing shared signing key and password in GitHub Actions Secrets."
  exit 1
fi
key=$(mktemp "$RUNNER_TEMP/shared-signing.XXXXXXXX")
trap 'rm -f "$key"' EXIT
printf '%s' "$SHARESAVE_KEYSTORE_B64" | base64 --decode > "$key"
test -s "$key"
unset SHARESAVE_KEYSTORE_B64
expected=$(tr -d '[:space:]' < "$pin_file" | tr '[:upper:]' '[:lower:]')
[[ "$expected" =~ ^[0-9a-f]{64}$ ]]
key_fingerprint=$(keytool -exportcert -storetype PKCS12 -keystore "$key" -storepass:env SHARESAVE_KEYSTORE_PASSWORD -alias sharesave | sha256sum | cut -d ' ' -f1)
if [[ "$key_fingerprint" != "$expected" ]]; then
  echo "::error::Signing key does not match the pinned shared certificate."
  exit 1
fi
test -s "$input"
"$tools_dir/apksigner" sign --ks "$key" --ks-type PKCS12 --ks-key-alias sharesave --ks-pass env:SHARESAVE_KEYSTORE_PASSWORD --key-pass env:SHARESAVE_KEYSTORE_PASSWORD --out "$output" "$input"
certs=$("$tools_dir/apksigner" verify --verbose --print-certs "$output")
actual=$(printf '%s\n' "$certs" | sed -n 's/^Signer #[0-9][0-9]* certificate SHA-256 digest: //p' | tr '[:upper:]' '[:lower:]')
if [[ "$actual" != "$expected" ]]; then
  echo "::error::APK certificate verification failed."
  exit 1
fi
badging=$("$tools_dir/aapt" dump badging "$output")
if grep -q '^application-debuggable' <<< "$badging"; then
  echo "::error::Release APK is debuggable."
  exit 1
fi
printf '%s\n' "$badging" | sed -n '/^package:/p'
echo "Verified shared signing certificate SHA-256: $actual"
