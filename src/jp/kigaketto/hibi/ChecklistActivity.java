package jp.kigaketto.hibi;

import android.app.Activity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

// 📌 忘れ物出発チェック
public class ChecklistActivity extends Activity {
    private LinearLayout listCard;
    private TextView warning;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        LinearLayout root = Ui.setup(this);
        Ui.title(root, "忘れ物出発チェック",
                "持ち物を登録して、出発前に全部チェックできたか確認します。");
        LinearLayout card = Ui.card(root);
        Ui.label(card, "持ち物を追加");
        EditText item = Ui.input(card, "例: 財布", false);
        Button add = Ui.button(card, "追加する", true);
        warning = Ui.output(card, "");
        listCard = Ui.card(root);
        LinearLayout row = Ui.row(root);
        Button reset = Ui.rowButton(row, "チェックを全部外す", false);
        Button clearAll = Ui.rowButton(row, "一覧を空にする", false);
        add.setOnClickListener(v -> {
            String name = Store.sanitize(item.getText().toString());
            if (name.isEmpty()) {
                Ui.toast(this, "持ち物を入力してください");
                return;
            }
            List<String[]> items = load();
            items.add(new String[]{name, "0"});
            save(items);
            item.setText("");
            render();
        });
        reset.setOnClickListener(v -> {
            List<String[]> items = load();
            for (String[] parts : items) {
                parts[1] = "0";
            }
            save(items);
            render();
        });
        clearAll.setOnClickListener(v -> {
            save(new ArrayList<>());
            render();
        });
        Ui.muted(root, "場所や時刻による自動通知はしません。出発前に開いて確認する形です。");
        render();
    }

    // 💡 保存済み一覧を読む（1行が「持ち物\t確認済みなら1」）
    private List<String[]> load() {
        List<String[]> items = new ArrayList<>();
        String raw = Store.getString(this, "checklist_items", "");
        for (String line : raw.split("\n")) {
            String[] parts = line.split("\t", 2);
            if (parts.length == 2 && !parts[0].isEmpty()) {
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
            sb.append(parts[0]).append("\t").append(parts[1]);
        }
        Store.putString(this, "checklist_items", sb.toString());
    }

    // 💡 一覧と未確認警告を描き直す
    private void render() {
        listCard.removeAllViews();
        Ui.label(listCard, "持ち物");
        List<String[]> items = load();
        if (items.isEmpty()) {
            Ui.muted(listCard, "まだ何も登録されていません。");
        }
        boolean[] checked = new boolean[items.size()];
        for (int i = 0; i < items.size(); i++) {
            String[] parts = items.get(i);
            checked[i] = "1".equals(parts[1]);
            CheckBox box = Ui.checkBox(listCard, parts[0], checked[i]);
            box.setOnCheckedChangeListener((buttonView, isChecked) -> {
                List<String[]> current = load();
                for (String[] currentParts : current) {
                    if (currentParts[0].equals(parts[0])) {
                        currentParts[1] = isChecked ? "1" : "0";
                        break;
                    }
                }
                save(current);
                render();
            });
        }
        warning.setText(LifeLogic.checklistWarning(checked));
        warning.setTextColor(LifeLogic.uncheckedCount(checked) > 0 ? Ui.DANGER : Ui.TEXT);
    }
}
