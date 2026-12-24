package jp.kigaketto.hibi;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

// 📌 スマホ開きすぎブレーキ（10秒待機タイマー）
public class BrakeActivity extends Activity {
    private final Handler handler = new Handler(Looper.getMainLooper());
    private Runnable ticker;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        LinearLayout root = Ui.setup(this);
        Ui.title(root, "スマホ開きすぎブレーキ",
                "開きたいアプリと理由を入れて、10秒だけ待ってから判断します。");
        LinearLayout card = Ui.card(root);
        Ui.label(card, "開きたいアプリ名");
        EditText app = Ui.input(card, "例: X", false);
        Ui.label(card, "開く理由");
        EditText reason = Ui.input(card, "例: 連絡の確認だけ", false);
        Button start = Ui.button(card, "10秒待つ", true);
        TextView output = Ui.output(card, "アプリ名と理由を入れてください。");
        start.setOnClickListener(v -> {
            String appName = app.getText().toString().trim();
            String reasonText = reason.getText().toString().trim();
            if (appName.isEmpty() || reasonText.isEmpty()) {
                Ui.toast(this, "アプリ名と理由を入力してください");
                return;
            }
            start.setEnabled(false);
            long endAt = System.currentTimeMillis() + LifeLogic.BRAKE_SECONDS * 1000L;
            if (ticker != null) {
                handler.removeCallbacks(ticker);
            }
            ticker = new Runnable() {
                @Override
                public void run() {
                    long remainingMillis = endAt - System.currentTimeMillis();
                    int remaining = (int) Math.ceil(remainingMillis / 1000.0);
                    output.setText(appName + "を開く理由: " + reasonText + "\n"
                            + LifeLogic.brakeText(Math.max(0, remaining)));
                    if (remainingMillis > 0) {
                        handler.postDelayed(this, 200);
                    } else {
                        start.setEnabled(true);
                    }
                }
            };
            handler.post(ticker);
        });
        Ui.muted(root, "このアプリは他のアプリの起動を拦截できません。"
                + "開く前に自分でここへ寄るための、10秒の間を作る道具です。");
    }

    @Override
    protected void onDestroy() {
        if (ticker != null) {
            handler.removeCallbacks(ticker);
        }
        super.onDestroy();
    }
}
