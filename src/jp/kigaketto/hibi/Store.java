package jp.kigaketto.hibi;

import android.content.Context;
import android.content.SharedPreferences;

// 📌 ローカル保存（SharedPreferences）の薄い包み
public final class Store {
    private static final String NAME = "kigaketto-hibi";

    private Store() {
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(NAME, Context.MODE_PRIVATE);
    }

    public static String getString(Context context, String key, String fallback) {
        return prefs(context).getString(key, fallback);
    }

    public static void putString(Context context, String key, String value) {
        prefs(context).edit().putString(key, value).apply();
    }

    public static long getLong(Context context, String key, long fallback) {
        return prefs(context).getLong(key, fallback);
    }

    public static void putLong(Context context, String key, long value) {
        prefs(context).edit().putLong(key, value).apply();
    }

    public static void remove(Context context, String key) {
        prefs(context).edit().remove(key).apply();
    }

    // 💡 区切り文字と衝突しないよう改行・タブを空白へ寄せる
    public static String sanitize(String value) {
        return value == null ? "" : value.replace('\t', ' ').replace('\n', ' ').trim();
    }
}
