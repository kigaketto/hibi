#!/usr/bin/env bash
# 📌 Gradleを使わず Android SDK の道具だけでAPKをビルドする
set -euo pipefail
cd "$(dirname "$0")"

SDK="${ANDROID_SDK:-${ANDROID_HOME:-$HOME/workspace/android-sdk}}"
if [ -z "${JAVA_HOME:-}" ] && [ -d "$SDK/jdk-17.0.21.1+2" ]; then
  export JAVA_HOME="$SDK/jdk-17.0.21.1+2"
fi
if [ -n "${JAVA_HOME:-}" ]; then
  export PATH="$JAVA_HOME/bin:$PATH"
fi
BT="$SDK/build-tools/34.0.0"
if [ ! -d "$BT" ]; then
  BT="$(ls -d "$SDK"/build-tools/*/ | sort -V | tail -1)"
fi
ANDROID_JAR="$SDK/platforms/android-34/android.jar"
if [ ! -f "$ANDROID_JAR" ]; then
  ANDROID_JAR="$(ls "$SDK"/platforms/*/android.jar | sort -V | tail -1)"
fi
# 🔐 署名鍵: 既定はデバッグ署名。正式鍵は環境変数で指定する（値はファイルに書かない）
# 💡 RELEASE_KEYSTORE / RELEASE_KEYSTORE_PASS / RELEASE_KEY_ALIAS / RELEASE_KEY_PASS
KEYSTORE="${RELEASE_KEYSTORE:-signing/debug.keystore}"
KEYSTORE_PASS="${RELEASE_KEYSTORE_PASS:-android}"
KEY_ALIAS="${RELEASE_KEY_ALIAS:-kigaketto-debug}"
KEY_PASS="${RELEASE_KEY_PASS:-$KEYSTORE_PASS}"
OUT="dist/kigaketto-hibi.apk"

mkdir -p dist signing build

# 🔐 署名鍵が無ければ作る（デバッグ署名・上書き更新用に固定）
if [ ! -f "$KEYSTORE" ]; then
  if [ "$KEYSTORE" = "signing/debug.keystore" ]; then
    keytool -genkeypair -keystore "$KEYSTORE" -storepass android -keypass android \
      -alias kigaketto-debug -keyalg RSA -keysize 2048 -validity 10000 \
      -dname "CN=Kigaketto Debug, O=Kigaketto, C=JP" >/dev/null
  else
    echo "鍵ストアが見つかりません: $KEYSTORE" >&2; exit 1
  fi
fi

# 🧪 純粋ロジックのテスト
echo "== logic tests =="
rm -rf build/test-classes && mkdir -p build/test-classes
javac -encoding UTF-8 -d build/test-classes \
  src/jp/kigaketto/hibi/LifeLogic.java \
  tests/TestMain.java
java -cp build/test-classes TestMain

# 📌 APKの組み立て
echo "== kigaketto-hibi =="
WORK="build/app"
rm -rf "$WORK" && mkdir -p "$WORK/classes" "$WORK/dex" "$WORK/gen"
"$BT/aapt2" compile --dir res -o "$WORK/res.zip"
"$BT/aapt2" link -o "$WORK/unsigned.apk" -I "$ANDROID_JAR" \
  --manifest AndroidManifest.xml "$WORK/res.zip" \
  --java "$WORK/gen" --min-sdk-version 26 --target-sdk-version 34
# shellcheck disable=SC2046
javac -encoding UTF-8 -source 11 -target 11 -classpath "$ANDROID_JAR" \
  -d "$WORK/classes" \
  $(find src "$WORK/gen" -name '*.java')
# shellcheck disable=SC2046
"$BT/d8" --lib "$ANDROID_JAR" --min-api 26 --output "$WORK/dex" \
  $(find "$WORK/classes" -name '*.class')
(cd "$WORK/dex" && zip -q "../unsigned.apk" classes.dex)
"$BT/zipalign" -f 4 "$WORK/unsigned.apk" "$WORK/aligned.apk"
"$BT/apksigner" sign --ks "$KEYSTORE" --ks-pass "pass:$KEYSTORE_PASS" \
  --key-pass "pass:$KEY_PASS" --ks-key-alias "$KEY_ALIAS" --out "$OUT" "$WORK/aligned.apk"
"$BT/apksigner" verify "$OUT"
"$BT/aapt2" dump badging "$OUT" | grep -E "^(package|sdkVersion|targetSdkVersion|application-label:)"
sha256sum "$OUT"
ls -lh "$OUT"
echo "ALL BUILT"
