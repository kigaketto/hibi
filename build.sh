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
  BT="$(ls -d "$SDK"/build-tools/*/ 2>/dev/null | sort -V | tail -1 || true)"
fi
if [ -z "${BT:-}" ] || [ ! -d "$BT" ]; then
  echo "Android SDK build-toolsが見つかりません（ANDROID_HOME/ANDROID_SDKを確認してください）" >&2; exit 1
fi
ANDROID_JAR="$SDK/platforms/android-34/android.jar"
if [ ! -f "$ANDROID_JAR" ]; then
  ANDROID_JAR="$(ls "$SDK"/platforms/*/android.jar 2>/dev/null | sort -V | tail -1 || true)"
fi
if [ -z "${ANDROID_JAR:-}" ] || [ ! -f "$ANDROID_JAR" ]; then
  echo "android.jarが見つかりません（platforms;android-34を確認してください）" >&2; exit 1
fi
# 🔐 署名鍵: ローカル既定はデバッグ署名。配布は正式鍵を環境変数で指定する（値はファイルに書かない）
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
java -cp build/test-classes TestMain | tee build/test-output.log
TEST_COUNT="$(sed -n 's/^ALL TESTS PASSED: \([0-9][0-9]*\)$/\1/p' build/test-output.log | tail -1)"
if [ -z "$TEST_COUNT" ] || [ "$TEST_COUNT" -eq 0 ]; then
  echo "テストが0件です（素通り防止）" >&2; exit 1
fi
echo "テスト件数: $TEST_COUNT"

# 📌 APKの組み立て
echo "== kigaketto-hibi =="
WORK="build/app"
rm -rf "$WORK" && mkdir -p "$WORK/classes" "$WORK/dex" "$WORK/gen"
"$BT/aapt2" compile --dir res -o "$WORK/res.zip"
"$BT/aapt2" link -o "$WORK/unsigned.apk" -I "$ANDROID_JAR" \
  --manifest AndroidManifest.xml "$WORK/res.zip" \
  --java "$WORK/gen" --min-sdk-version 26 --target-sdk-version 34
mapfile -t JAVA_SOURCES < <(find src "$WORK/gen" -name '*.java' | sort)
if [ "${#JAVA_SOURCES[@]}" -eq 0 ]; then
  echo "Javaソースが見つかりません" >&2; exit 1
fi
javac -encoding UTF-8 -source 11 -target 11 -classpath "$ANDROID_JAR" \
  -d "$WORK/classes" "${JAVA_SOURCES[@]}"
mapfile -t CLASS_FILES < <(find "$WORK/classes" -name '*.class' | sort)
if [ "${#CLASS_FILES[@]}" -eq 0 ]; then
  echo "classファイルが生成されていません" >&2; exit 1
fi
"$BT/d8" --lib "$ANDROID_JAR" --min-api 26 --output "$WORK/dex" "${CLASS_FILES[@]}"
if [ ! -s "$WORK/dex/classes.dex" ]; then
  echo "classes.dexが生成されていません" >&2; exit 1
fi
(cd "$WORK/dex" && zip -q "../unsigned.apk" classes.dex)
"$BT/zipalign" -f 4 "$WORK/unsigned.apk" "$WORK/aligned.apk"
"$BT/apksigner" sign --ks "$KEYSTORE" --ks-pass "pass:$KEYSTORE_PASS" \
  --key-pass "pass:$KEY_PASS" --ks-key-alias "$KEY_ALIAS" --out "$OUT" "$WORK/aligned.apk"
"$BT/apksigner" verify "$OUT"
if [ ! -s "$OUT" ]; then
  echo "APKが生成されていません: $OUT" >&2; exit 1
fi
"$BT/aapt2" dump badging "$OUT" | grep -E "^(package|sdkVersion|targetSdkVersion|application-label:)"
sha256sum "$OUT"
ls -lh "$OUT"
echo "ALL BUILT"
