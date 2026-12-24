package jp.kigaketto.hibi;

import android.app.Activity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

// 📌 賞味期限リスト（手入力・カメラOCR未対応）
public class ExpiryActivity extends Activity {
    private LinearLayout listCard;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        LinearLayout root = Ui.setup(this);
        Ui.title(root, "賞味期限リスト",
                "品名と期限日を登録すると、期限の近い順に残日数を表示します。");
        LinearLayout card = Ui.card(root);
        Ui.label(card, "品名");
        EditText name = Ui.input(card, "例: 牛乳", false);
        Ui.label(card, "期限日");
        EditText date = Ui.input(card, "例: " + LocalDate.now().plusDays(3), false);
        Button add = Ui.button(card, "追加する", true);
        Ui.muted(card, "カメラで日付を読み取るOCRには未対応です。手入力で登録してください。");
        listCard = Ui.card(root);
        add.setOnClickListener(v -> {
            try {
                String itemName = Store.sanitize(name.getText().toString());
                if (itemName.isEmpty()) {
                    Ui.toast(this, "品名を入力してください");
                    return;
                }
                LocalDate expiry = LifeLogic.parseDate(date.getText().toString());
                List<String[]> items = load();
                items.add(new String[]{itemName, expiry.toString()});
                save(items);
                name.setText("");
                date.setText("");
                render();
            } catch (IllegalArgumentException e) {
                Ui.toast(this, e.getMessage());
            }
        });
        render();
    }

    // 💡 保存済み一覧を読む（1行が「品名\t期限日」）
    private List<String[]> load() {
        List<String[]> items = new ArrayList<>();
        String raw = Store.getString(this, "expiry_items", "");
        for (String line : raw.split("\n")) {
            String[] parts = line.split("\t", 2);
            if (parts.length == 2 && !parts[0].isEmpty()) {
                items.add(parts);
            }
        }
        items.sort(Comparator.comparing(parts -> parts[1]));
        return items;
    }

    private void save(List<String[]> items) {
        StringBuilder sb = new StringBuilder();
        for (String[] parts : items) {
            if (sb.length() > 0) {
                sb.append("\n");
            }
            sb.append(parts[0]).append("\t").append(parts[1]);
        }
        Store.putString(this, "expiry_items", sb.toString());
    }

    // 💡 一覧を描き直す（期限順・残日数・削除ボタン付き）
    private void render() {
        listCard.removeAllViews();
        Ui.label(listCard, "登録済み（期限の近い順）");
        List<String[]> items = load();
        if (items.isEmpty()) {
            Ui.muted(listCard, "まだ何も登録されていません。");
            return;
        }
        LocalDate today = LocalDate.now();
        for (String[] parts : items) {
            long days = LifeLogic.daysUntil(today, LocalDate.parse(parts[1]));
            LinearLayout row = Ui.row(listCard);
            TextView label = Ui.text(row,
                    parts[0] + "　" + parts[1] + "\n" + LifeLogic.expiryStatus(days),
                    15, days < 0 ? Ui.DANGER : Ui.TEXT, false);
            label.setLayoutParams(new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            Button delete = Ui.rowButton(row, "削除", false);
            delete.setLayoutParams(new LinearLayout.LayoutParams(
                    Ui.dp(this, 84), LinearLayout.LayoutParams.WRAP_CONTENT));
            delete.setOnClickListener(v -> {
                List<String[]> current = load();
                current.removeIf(p -> p[0].equals(parts[0]) && p[1].equals(parts[1]));
                save(current);
                render();
            });
            Ui.spacer(listCard, 8);
        }
    }
}
