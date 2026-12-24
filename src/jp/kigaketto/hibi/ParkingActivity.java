package jp.kigaketto.hibi;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

// 📌 駐車メモ（場所・階・柱番号・制限時間タイマー）
public class ParkingActivity extends Activity {
    private final Handler handler = new Handler(Looper.getMainLooper());
    private TextView output;
    private Runnable ticker;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        LinearLayout root = Ui.setup(this);
        Ui.title(root, "駐車メモ", "停めた場所と制限時間を記録して、残り時間を表示します。");
        LinearLayout card = Ui.card(root);
        Ui.label(card, "場所メモ");
        EditText place = Ui.input(card, "例: ○○モール 南駐車場", false);
        place.setText(Store.getString(this, "parking_place", ""));
        Ui.label(card, "階");
        EditText floor = Ui.input(card, "例: 3F", false);
        floor.setText(Store.getString(this, "parking_floor", ""));
        Ui.label(card, "柱番号・区画番号");
        EditText pillar = Ui.input(card, "例: C-12", false);
        pillar.setText(Store.getString(this, "parking_pillar", ""));
        Ui.label(card, "制限時間（分）");
        EditText minutes = Ui.numberInput(card, "例: 120");
        minutes.setText(Store.getString(this, "parking_minutes", ""));
        Button start = Ui.button(card, "記録してタイマー開始", true);
        Button clear = Ui.button(card, "記録を消す", false);
        output = Ui.output(card, "まだ記録がありません。");
        start.setOnClickListener(v -> {
            try {
                long mins = Long.parseLong(minutes.getText().toString().trim());
                if (mins <= 0) {
                    Ui.toast(this, "制限時間は1分以上で入力してください");
                    return;
                }
                Store.putString(this, "parking_place", place.getText().toString().trim());
                Store.putString(this, "parking_floor", floor.getText().toString().trim());
                Store.putString(this, "parking_pillar", pillar.getText().toString().trim());
                Store.putString(this, "parking_minutes", minutes.getText().toString().trim());
                Store.putLong(this, "parking_end", System.currentTimeMillis() + mins * 60000L);
                refresh();
            } catch (NumberFormatException e) {
                Ui.toast(this, "制限時間は数字（分）で入力してください");
            }
        });
        clear.setOnClickListener(v -> {
            Store.remove(this, "parking_end");
            refresh();
        });
        Ui.muted(root, "通知は出しません。画面を開いたときに残り時間を確認する形です。");
        refresh();
    }

    // 💡 残り時間を1秒ごとに更新する
    private void refresh() {
        if (ticker != null) {
            handler.removeCallbacks(ticker);
        }
        ticker = new Runnable() {
            @Override
            public void run() {
                long end = Store.getLong(ParkingActivity.this, "parking_end", 0);
                if (end <= 0) {
                    output.setText("まだ記録がありません。");
                    return;
                }
                String place = Store.getString(ParkingActivity.this, "parking_place", "");
                String floor = Store.getString(ParkingActivity.this, "parking_floor", "");
                String pillar = Store.getString(ParkingActivity.this, "parking_pillar", "");
                String endText = DateTimeFormatter.ofPattern("HH:mm")
                        .withZone(ZoneId.systemDefault()).format(Instant.ofEpochMilli(end));
                output.setText("場所: " + place + "\n階: " + floor + "　柱・区画: " + pillar
                        + "\n制限時刻: " + endText + "（"
                        + LifeLogic.remainingText(end, System.currentTimeMillis()) + "）");
                if (end > System.currentTimeMillis()) {
                    handler.postDelayed(this, 1000);
                }
            }
        };
        handler.post(ticker);
    }

    @Override
    protected void onDestroy() {
        if (ticker != null) {
            handler.removeCallbacks(ticker);
        }
        super.onDestroy();
    }
}
