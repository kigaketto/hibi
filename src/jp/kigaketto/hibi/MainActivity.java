package jp.kigaketto.hibi;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;

// 📌 きがけっと ひびの入口（10の道具へのメニュー）
public class MainActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        LinearLayout root = Ui.setup(this);
        Ui.title(root, "きがけっと ひび",
                "気が利く道具を、ポケットに。生活の小さな困りごとを10の道具にまとめました。"
                        + "オフライン・広告なし・アカウントなし。");
        LinearLayout card = Ui.card(root);
        menuButton(card, "💊 薬の残量計算", MedicineActivity.class);
        menuButton(card, "🥛 賞味期限リスト", ExpiryActivity.class);
        menuButton(card, "🧾 レシート品目割り勘", SplitActivity.class);
        menuButton(card, "👕 洗濯表示早見", LaundryActivity.class);
        menuButton(card, "🚗 駐車メモ", ParkingActivity.class);
        menuButton(card, "📦 宅配受取メモ", DeliveryActivity.class);
        menuButton(card, "🛒 衝動買い冷却", CoolingActivity.class);
        menuButton(card, "📱 スマホ開きすぎブレーキ", BrakeActivity.class);
        menuButton(card, "🎧 イヤホン左右チェック", EarphoneActivity.class);
        menuButton(card, "🎒 忘れ物出発チェック", ChecklistActivity.class);
        Ui.muted(root, "データはこの端末の中だけに保存されます。通信は一切しません。");
    }

    // 💡 メニューボタンを1つ足す
    private void menuButton(LinearLayout card, String label, Class<?> target) {
        Button button = Ui.button(card, label, false);
        button.setTextSize(17);
        button.setMinHeight(Ui.dp(this, 58));
        button.setOnClickListener(v -> startActivity(new Intent(this, target)));
    }
}
