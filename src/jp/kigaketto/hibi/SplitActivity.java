package jp.kigaketto.hibi;

import android.app.Activity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

// 📌 レシート品目割り勘
public class SplitActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        LinearLayout root = Ui.setup(this);
        Ui.title(root, "レシート品目割り勘",
                "品目ごとに負担者を割り当てて、1人あたりの精算額を出します。");
        LinearLayout card = Ui.card(root);
        Ui.label(card, "メンバー（カンマ区切り）");
        EditText members = Ui.input(card, "例: あおい, そら, はる", false);
        members.setText(Store.getString(this, "split_members", ""));
        Ui.label(card, "品目（1行に1品目）");
        Ui.muted(card, "書式は「品名 金額 負担者番号」です。負担者番号を省略すると全員で割ります。\n"
                + "例:\nピザ 2400 1,2,3\nビール 1200 1,2\nサラダ 600");
        EditText items = Ui.input(card, "ピザ 2400 1,2,3", true);
        items.setText(Store.getString(this, "split_items", ""));
        Button calc = Ui.button(card, "精算する", true);
        TextView output = Ui.output(card, "メンバーと品目を入れて精算してください。");
        calc.setOnClickListener(v -> {
            try {
                Store.putString(this, "split_members", members.getText().toString());
                Store.putString(this, "split_items", items.getText().toString());
                output.setText(LifeLogic.splitReport(
                        members.getText().toString(), items.getText().toString()));
            } catch (IllegalArgumentException e) {
                output.setText(e.getMessage());
            }
        });
        Ui.muted(root, "端数は負担者の先頭から1円ずつ配ります。合計はレシートの合計と一致します。");
    }
}
