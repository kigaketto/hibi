package jp.kigaketto.hibi;

import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

// 📌 全画面共通の見た目と部品
public final class Ui {
    public static final int BG = Color.rgb(15, 20, 32);
    public static final int SURFACE = Color.rgb(27, 35, 52);
    public static final int SURFACE_2 = Color.rgb(35, 46, 68);
    public static final int TEXT = Color.rgb(242, 244, 248);
    public static final int MUTED = Color.rgb(154, 167, 189);
    public static final int DANGER = Color.rgb(255, 107, 107);
    public static final int ACCENT = Color.rgb(74, 222, 128);

    private Ui() {
    }

    // 💡 画面の土台を作る
    public static LinearLayout setup(Activity activity) {
        Window window = activity.getWindow();
        window.setStatusBarColor(BG);
        window.setNavigationBarColor(BG);
        ScrollView scroll = new ScrollView(activity);
        scroll.setBackgroundColor(BG);
        scroll.setFillViewport(true);
        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(activity, 20);
        root.setPadding(pad, pad, pad, dp(activity, 36));
        scroll.addView(root, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        activity.setContentView(scroll);
        return root;
    }

    public static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    public static GradientDrawable rounded(int color, int radiusDp, Context context) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp(context, radiusDp));
        return drawable;
    }

    // 📌 見出し
    public static void title(LinearLayout parent, String text, String subtitle) {
        TextView dot = text(parent, "●", 13, ACCENT, true);
        dot.setPadding(0, 0, 0, dp(parent.getContext(), 2));
        TextView title = text(parent, text, 30, TEXT, true);
        title.setPadding(0, 0, 0, dp(parent.getContext(), 4));
        TextView sub = text(parent, subtitle, 14, MUTED, false);
        sub.setPadding(0, 0, 0, dp(parent.getContext(), 18));
    }

    public static TextView text(LinearLayout parent, String value, int sp, int color, boolean bold) {
        TextView view = new TextView(parent.getContext());
        view.setText(value);
        view.setTextSize(sp);
        view.setTextColor(color);
        view.setLineSpacing(0, 1.25f);
        if (bold) {
            view.setTypeface(Typeface.DEFAULT_BOLD);
        }
        parent.addView(view, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        return view;
    }

    public static TextView label(LinearLayout parent, String value) {
        TextView view = text(parent, value, 15, TEXT, true);
        view.setPadding(0, dp(parent.getContext(), 4), 0, dp(parent.getContext(), 8));
        return view;
    }

    public static TextView muted(LinearLayout parent, String value) {
        TextView view = text(parent, value, 13, MUTED, false);
        view.setPadding(0, 0, 0, dp(parent.getContext(), 8));
        return view;
    }

    // 📌 カード
    public static LinearLayout card(LinearLayout parent) {
        LinearLayout card = new LinearLayout(parent.getContext());
        card.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(parent.getContext(), 16);
        card.setPadding(pad, pad, pad, pad);
        card.setBackground(rounded(SURFACE, 18, parent.getContext()));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        params.bottomMargin = dp(parent.getContext(), 14);
        parent.addView(card, params);
        return card;
    }

    public static LinearLayout row(LinearLayout parent) {
        LinearLayout row = new LinearLayout(parent.getContext());
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        parent.addView(row, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        return row;
    }

    // 📌 ボタン
    public static Button button(LinearLayout parent, String value, boolean primary) {
        Button button = new Button(parent.getContext());
        button.setText(value);
        button.setTextSize(15);
        button.setAllCaps(false);
        button.setTypeface(Typeface.DEFAULT_BOLD);
        button.setTextColor(primary ? Color.rgb(10, 14, 22) : TEXT);
        button.setBackground(rounded(primary ? ACCENT : SURFACE_2, 14, parent.getContext()));
        button.setMinHeight(dp(parent.getContext(), 50));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        params.bottomMargin = dp(parent.getContext(), 10);
        parent.addView(button, params);
        return button;
    }

    // 💡 横並び用ボタン（重み付き）
    public static Button rowButton(LinearLayout row, String value, boolean primary) {
        Button button = new Button(row.getContext());
        button.setText(value);
        button.setTextSize(14);
        button.setAllCaps(false);
        button.setTypeface(Typeface.DEFAULT_BOLD);
        button.setTextColor(primary ? Color.rgb(10, 14, 22) : TEXT);
        button.setBackground(rounded(primary ? ACCENT : SURFACE_2, 12, row.getContext()));
        button.setMinHeight(dp(row.getContext(), 48));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        params.rightMargin = dp(row.getContext(), 8);
        row.addView(button, params);
        return button;
    }

    // 📌 入力欄
    public static EditText input(LinearLayout parent, String hint, boolean multiline) {
        EditText input = new EditText(parent.getContext());
        input.setHint(hint);
        input.setHintTextColor(MUTED);
        input.setTextColor(TEXT);
        input.setTextSize(16);
        int pad = dp(parent.getContext(), 14);
        input.setPadding(pad, pad, pad, pad);
        input.setBackground(rounded(SURFACE_2, 14, parent.getContext()));
        if (multiline) {
            input.setGravity(Gravity.TOP | Gravity.START);
            input.setMinLines(5);
            input.setInputType(InputType.TYPE_CLASS_TEXT
                    | InputType.TYPE_TEXT_FLAG_MULTI_LINE
                    | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        } else {
            input.setSingleLine(true);
            input.setInputType(InputType.TYPE_CLASS_TEXT
                    | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        }
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        params.bottomMargin = dp(parent.getContext(), 12);
        parent.addView(input, params);
        return input;
    }

    public static EditText numberInput(LinearLayout parent, String hint) {
        EditText input = input(parent, hint, false);
        input.setInputType(InputType.TYPE_CLASS_NUMBER
                | InputType.TYPE_NUMBER_FLAG_DECIMAL
                | InputType.TYPE_NUMBER_FLAG_SIGNED);
        return input;
    }

    // 💡 結果表示（選択・コピー可能）
    public static TextView output(LinearLayout parent, String initial) {
        TextView view = text(parent, initial, 15, TEXT, false);
        view.setTextIsSelectable(true);
        int pad = dp(parent.getContext(), 14);
        view.setPadding(pad, pad, pad, pad);
        view.setBackground(rounded(BG, 14, parent.getContext()));
        LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) view.getLayoutParams();
        params.bottomMargin = dp(parent.getContext(), 12);
        view.setLayoutParams(params);
        return view;
    }

    // 💡 チェックボックス行
    public static CheckBox checkBox(LinearLayout parent, String value, boolean checked) {
        CheckBox box = new CheckBox(parent.getContext());
        box.setText(value);
        box.setTextSize(16);
        box.setTextColor(TEXT);
        box.setChecked(checked);
        box.setMinHeight(dp(parent.getContext(), 48));
        parent.addView(box, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        return box;
    }

    public static void spacer(LinearLayout parent, int heightDp) {
        View view = new View(parent.getContext());
        parent.addView(view, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(parent.getContext(), heightDp)));
    }

    public static void toast(Context context, String message) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show();
    }
}
