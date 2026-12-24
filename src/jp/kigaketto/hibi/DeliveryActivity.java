package jp.kigaketto.hibi;

import android.app.Activity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.time.LocalDate;

// 📌 宅配受取メモ（ローカルのみに保存）
public class DeliveryActivity extends Activity {
    private TextView output;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        LinearLayout root = Ui.setup(this);
        Ui.title(root, "宅配受取メモ",
                "宅配ボックスの番号と暗証番号を、受取期限付きでこの端末だけに保存します。");
        LinearLayout card = Ui.card(root);
        Ui.label(card, "受取期限日");
        EditText deadline = Ui.input(card, "例: " + LocalDate.now().plusDays(2), false);
        deadline.setText(Store.getString(this, "delivery_deadline", ""));
        Ui.label(card, "ボックス番号");
        EditText box = Ui.input(card, "例: 12番", false);
        box.setText(Store.getString(this, "delivery_box", ""));
        Ui.label(card, "暗証番号");
        EditText code = Ui.input(card, "例: 1234", false);
        code.setText(Store.getString(this, "delivery_code", ""));
        Button save = Ui.button(card, "保存する", true);
        Button clear = Ui.button(card, "受け取ったので消す", false);
        output = Ui.output(card, "");
        save.setOnClickListener(v -> {
            try {
                LocalDate date = LifeLogic.parseDate(deadline.getText().toString());
                Store.putString(this, "delivery_deadline", date.toString());
                Store.putString(this, "delivery_box", box.getText().toString().trim());
                Store.putString(this, "delivery_code", code.getText().toString().trim());
                refresh();
                Ui.toast(this, "保存しました");
            } catch (IllegalArgumentException e) {
                Ui.toast(this, e.getMessage());
            }
        });
        clear.setOnClickListener(v -> {
            Store.remove(this, "delivery_deadline");
            Store.remove(this, "delivery_box");
            Store.remove(this, "delivery_code");
            deadline.setText("");
            box.setText("");
            code.setText("");
            refresh();
        });
        Ui.muted(root, "暗証番号は暗号化せず端末内のアプリ専用領域に保存します。"
                + "通信や外部送信はしませんが、受け取ったらすぐ消してください。");
        refresh();
    }

    // 💡 保存済みメモと期限までの残日数を表示する
    private void refresh() {
        String deadline = Store.getString(this, "delivery_deadline", "");
        if (deadline.isEmpty()) {
            output.setText("保存された受取メモはありません。");
            return;
        }
        long days = LifeLogic.daysUntil(LocalDate.now(), LocalDate.parse(deadline));
        output.setText("受取期限: " + deadline + "（" + LifeLogic.expiryStatus(days) + "）\n"
                + "ボックス番号: " + Store.getString(this, "delivery_box", "") + "\n"
                + "暗証番号: " + Store.getString(this, "delivery_code", ""));
    }
}
