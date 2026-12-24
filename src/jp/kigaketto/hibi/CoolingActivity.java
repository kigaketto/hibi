package jp.kigaketto.hibi;

import android.app.Activity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

// 📌 衝動買い冷却（72時間後に再確認）
public class CoolingActivity extends Activity {
    private LinearLayout listCard;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        LinearLayout root = Ui.setup(this);
        Ui.title(root, "衝動買い冷却",
                "欲しい物と理由を登録して72時間置き、経過後に本当に必要か再確認します。");
        LinearLayout card = Ui.card(root);
        Ui.label(card, "欲しい物");
        EditText item = Ui.input(card, "例: 新しいイヤホン", false);
        Ui.label(card, "欲しい理由・価格");
        EditText reason = Ui.input(card, "例: 今のが片耳不調。12,800円", false);
        Button add = Ui.button(card, "登録して冷却開始", true);
        listCard = Ui.card(root);
        add.setOnClickListener(v -> {
            String name = Store.sanitize(item.getText().toString());
            if (name.isEmpty()) {
                Ui.toast(this, "欲しい物を入力してください");
                return;
            }
            List<String[]> items = load();
            items.add(new String[]{name, Store.sanitize(reason.getText().toString()),
                    String.valueOf(System.currentTimeMillis())});
            save(items);
            item.setText("");
            reason.setText("");
            render();
        });
        Ui.muted(root, "通知は出しません。72時間後にこの画面を開くと再確認表示になります。");
        render();
    }

    // 💡 保存済み一覧を読む（1行が「物\t理由\t登録時刻」）
    private List<String[]> load() {
        List<String[]> items = new ArrayList<>();
        String raw = Store.getString(this, "cooling_items", "");
        for (String line : raw.split("\n")) {
            String[] parts = line.split("\t", 3);
            if (parts.length == 3 && !parts[0].isEmpty()) {
                items.add(parts);
            }
        }
        return items;
    }

    private void save(List<String[]> items) {
        StringBuilder sb = new StringBuilder();
        for (String[] parts : items) {
            if (sb.length() > 0) {
                sb.append("\n");
            }
            sb.append(parts[0]).append("\t").append(parts[1]).append("\t").append(parts[2]);
        }
        Store.putString(this, "cooling_items", sb.toString());
    }

    // 💡 一覧を描き直す（冷却中は残り時間、経過後は再確認表示）
    private void render() {
        listCard.removeAllViews();
        Ui.label(listCard, "冷却中の物");
        List<String[]> items = load();
        if (items.isEmpty()) {
            Ui.muted(listCard, "まだ何も登録されていません。");
            return;
        }
        long now = System.currentTimeMillis();
        for (String[] parts : items) {
            long registered = Long.parseLong(parts[2]);
            boolean ready = LifeLogic.coolingReady(registered, now);
            LinearLayout row = Ui.row(listCard);
            TextView label = Ui.text(row,
                    parts[0] + "\n理由: " + parts[1] + "\n"
                            + LifeLogic.coolingRemaining(registered, now),
                    15, ready ? Ui.ACCENT : Ui.TEXT, ready);
            label.setLayoutParams(new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            Button delete = Ui.rowButton(row, ready ? "判断済み" : "やめる", false);
            delete.setLayoutParams(new LinearLayout.LayoutParams(
                    Ui.dp(this, 104), LinearLayout.LayoutParams.WRAP_CONTENT));
            delete.setOnClickListener(v -> {
                List<String[]> current = load();
                current.removeIf(p -> p[0].equals(parts[0]) && p[2].equals(parts[2]));
                save(current);
                render();
            });
            Ui.spacer(listCard, 8);
        }
    }
}
