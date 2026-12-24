package jp.kigaketto.hibi;

import android.app.Activity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

// 📌 洗濯表示早見
public class LaundryActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        LinearLayout root = Ui.setup(this);
        Ui.title(root, "洗濯表示早見",
                "タグのアイコンに近い種別を選ぶと、洗い方を日本語で表示します。");
        LinearLayout outputCard = Ui.card(root);
        TextView output = Ui.output(outputCard, "下の一覧からアイコンの種別を選んでください。");
        LinearLayout card = Ui.card(root);
        for (int i = 0; i < LifeLogic.LAUNDRY.length; i++) {
            int index = i;
            Button button = Ui.button(card, LifeLogic.LAUNDRY[i][0], false);
            button.setOnClickListener(v -> output.setText(LifeLogic.laundryGuide(index)));
        }
        Ui.muted(root, "日本のJIS表示（2016年以降の国際規格準拠）を基準にした早見です。"
                + "迷う衣類はタグの表示と素材を優先してください。");
    }
}
