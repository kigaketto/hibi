package jp.kigaketto.hibi;

import android.app.Activity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.time.LocalDate;

// 📌 薬の残量計算
public class MedicineActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        LinearLayout root = Ui.setup(this);
        Ui.title(root, "薬の残量計算", "残量と1日の服用量から、受診日まで足りるか計算します。");
        LinearLayout card = Ui.card(root);
        Ui.label(card, "今の残量（錠・包など）");
        EditText stock = Ui.numberInput(card, "例: 28");
        stock.setText(Store.getString(this, "medicine_stock", ""));
        Ui.label(card, "1日の服用量");
        EditText perDay = Ui.numberInput(card, "例: 3");
        perDay.setText(Store.getString(this, "medicine_per_day", ""));
        Ui.label(card, "次回受診日");
        EditText visit = Ui.input(card, "例: " + LocalDate.now().plusDays(14), false);
        visit.setText(Store.getString(this, "medicine_visit", ""));
        Button calc = Ui.button(card, "計算する", true);
        TextView output = Ui.output(card, "残量・1日の服用量・受診日を入れて計算してください。");
        calc.setOnClickListener(v -> {
            try {
                double stockValue = Double.parseDouble(stock.getText().toString().trim());
                double perDayValue = Double.parseDouble(perDay.getText().toString().trim());
                LocalDate visitDate = LifeLogic.parseDate(visit.getText().toString());
                Store.putString(this, "medicine_stock", stock.getText().toString().trim());
                Store.putString(this, "medicine_per_day", perDay.getText().toString().trim());
                Store.putString(this, "medicine_visit", visit.getText().toString().trim());
                output.setText(LifeLogic.medicineReport(
                        stockValue, perDayValue, LocalDate.now(), visitDate));
            } catch (NumberFormatException e) {
                output.setText("残量と1日の服用量は数字で入力してください。");
            } catch (IllegalArgumentException e) {
                output.setText(e.getMessage());
            }
        });
        Ui.muted(root, "計算は目安です。服用方法の変更や受診の判断は医師・薬剤師に相談してください。");
    }
}
