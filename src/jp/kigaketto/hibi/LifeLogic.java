package jp.kigaketto.hibi;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

// 📌 きがけっと ひびの純粋ロジック（Android非依存・テスト対象）
public final class LifeLogic {
    // 💡 衝動買い冷却の待ち時間（72時間）
    public static final long COOLING_MILLIS = 72L * 60L * 60L * 1000L;
    // 💡 スマホ開きすぎブレーキの待ち時間（10秒）
    public static final int BRAKE_SECONDS = 10;

    private LifeLogic() {
    }

    // 📌 日付の読み取り（2026-12-24 と 2026/12/24 の両対応）
    public static LocalDate parseDate(String text) {
        if (text == null) {
            throw new IllegalArgumentException("日付を入力してください");
        }
        String value = text.trim().replace('/', '-');
        try {
            return LocalDate.parse(value, DateTimeFormatter.ISO_LOCAL_DATE);
        } catch (RuntimeException e) {
            throw new IllegalArgumentException("日付は 2026-12-24 の形式で入力してください");
        }
    }

    // 💡 今日から見た残日数（過去なら負の数）
    public static long daysUntil(LocalDate today, LocalDate date) {
        return ChronoUnit.DAYS.between(today, date);
    }

    // 💡 残日数を日本語の状態表示にする
    public static String expiryStatus(long days) {
        if (days < 0) {
            return "期限切れ（" + (-days) + "日過ぎています）";
        }
        if (days == 0) {
            return "今日が期限です";
        }
        if (days == 1) {
            return "明日が期限です";
        }
        return "あと" + days + "日";
    }

    // 📌 薬の残量計算
    // 💡 戻り値は「まるごと服用できる日数・不足し始める日・受診日までの不足量」
    public static final class MedicineResult {
        public final long fullDays;
        public final LocalDate shortageDate;
        public final double requiredUntilVisit;
        public final double shortageAmount;
        public final boolean enough;

        MedicineResult(long fullDays, LocalDate shortageDate,
                       double requiredUntilVisit, double shortageAmount) {
            this.fullDays = fullDays;
            this.shortageDate = shortageDate;
            this.requiredUntilVisit = requiredUntilVisit;
            this.shortageAmount = shortageAmount;
            this.enough = shortageAmount <= 0;
        }
    }

    public static MedicineResult medicine(double stock, double perDay,
                                          LocalDate today, LocalDate visitDate) {
        if (stock < 0) {
            throw new IllegalArgumentException("残量は0以上で入力してください");
        }
        if (perDay <= 0) {
            throw new IllegalArgumentException("1日の服用量は0より大きく入力してください");
        }
        if (visitDate.isBefore(today)) {
            throw new IllegalArgumentException("次回受診日は今日以降の日付にしてください");
        }
        long fullDays = (long) Math.floor(stock / perDay);
        LocalDate shortageDate = today.plusDays(fullDays);
        long daysToVisit = ChronoUnit.DAYS.between(today, visitDate);
        double required = perDay * daysToVisit;
        double shortage = Math.max(0, required - stock);
        return new MedicineResult(fullDays, shortageDate, required, shortage);
    }

    // 💡 薬の計算結果を画面表示用の文章にする
    public static String medicineReport(double stock, double perDay,
                                        LocalDate today, LocalDate visitDate) {
        MedicineResult result = medicine(stock, perDay, today, visitDate);
        StringBuilder sb = new StringBuilder();
        sb.append("まるごと服用できる日数: ").append(result.fullDays).append("日分\n");
        sb.append("不足し始める日: ").append(result.shortageDate).append("\n");
        sb.append("受診日（").append(visitDate).append("）までに必要な量: ")
                .append(trimNumber(result.requiredUntilVisit)).append("\n");
        if (result.enough) {
            sb.append("受診日まで足ります。余りは約")
                    .append(trimNumber(stock - result.requiredUntilVisit)).append("です。");
        } else {
            sb.append("受診日までに約").append(trimNumber(result.shortageAmount))
                    .append("不足します。早めの受診や処方の相談を検討してください。");
        }
        return sb.toString();
    }

    // 💡 小数の末尾の不要なゼロを落とす
    public static String trimNumber(double value) {
        if (value == Math.rint(value)) {
            return String.valueOf((long) value);
        }
        return String.format(Locale.JAPAN, "%.2f", value).replaceAll("0+$", "").replaceAll("\\.$", "");
    }

    // 📌 レシート品目割り勘
    // 💡 品目ごとに負担者で割り、端数は負担者の先頭から1円ずつ配る
    public static long[] splitAmounts(int memberCount, List<Long> prices,
                                      List<int[]> sharersList) {
        if (memberCount <= 0) {
            throw new IllegalArgumentException("メンバーを1人以上入力してください");
        }
        long[] totals = new long[memberCount];
        for (int i = 0; i < prices.size(); i++) {
            long price = prices.get(i);
            int[] sharers = sharersList.get(i);
            if (price < 0) {
                throw new IllegalArgumentException("金額は0以上で入力してください");
            }
            if (sharers == null || sharers.length == 0) {
                throw new IllegalArgumentException("負担者がいない品目があります");
            }
            long base = price / sharers.length;
            long remainder = price % sharers.length;
            for (int j = 0; j < sharers.length; j++) {
                int member = sharers[j];
                if (member < 0 || member >= memberCount) {
                    throw new IllegalArgumentException("負担者の番号が範囲外です: " + (member + 1));
                }
                totals[member] += base + (j < remainder ? 1 : 0);
            }
        }
        return totals;
    }

    // 💡 入力文から割り勘を計算して精算文を作る
    // 💡 品目の書式は「品名 金額 負担者番号（省略時は全員）」を1行ずつ
    public static String splitReport(String membersCsv, String itemsText) {
        List<String> members = new ArrayList<>();
        for (String part : membersCsv.split("[,、]")) {
            String name = part.trim();
            if (!name.isEmpty()) {
                members.add(name);
            }
        }
        if (members.isEmpty()) {
            throw new IllegalArgumentException("メンバーをカンマ区切りで入力してください");
        }
        List<Long> prices = new ArrayList<>();
        List<int[]> sharersList = new ArrayList<>();
        List<String> itemLines = new ArrayList<>();
        for (String rawLine : itemsText.split("\n")) {
            String line = rawLine.trim();
            if (line.isEmpty()) {
                continue;
            }
            String[] tokens = line.split("\\s+");
            if (tokens.length < 2) {
                throw new IllegalArgumentException("品目は「品名 金額 負担者番号」の形で入力してください: " + line);
            }
            long price;
            try {
                price = Long.parseLong(tokens[1].replace(",", "").replace("円", ""));
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("金額が読み取れません: " + line);
            }
            int[] sharers;
            if (tokens.length >= 3) {
                String[] nums = tokens[2].split("[,、]");
                sharers = new int[nums.length];
                for (int i = 0; i < nums.length; i++) {
                    try {
                        sharers[i] = Integer.parseInt(nums[i].trim()) - 1;
                    } catch (NumberFormatException e) {
                        throw new IllegalArgumentException("負担者番号が読み取れません: " + line);
                    }
                }
            } else {
                sharers = new int[members.size()];
                for (int i = 0; i < members.size(); i++) {
                    sharers[i] = i;
                }
            }
            prices.add(price);
            sharersList.add(sharers);
            itemLines.add(line);
        }
        if (prices.isEmpty()) {
            throw new IllegalArgumentException("品目を1行以上入力してください");
        }
        long[] totals = splitAmounts(members.size(), prices, sharersList);
        long grandTotal = 0;
        for (long price : prices) {
            grandTotal += price;
        }
        StringBuilder sb = new StringBuilder();
        sb.append("合計: ").append(String.format(Locale.JAPAN, "%,d", grandTotal)).append("円\n");
        for (int i = 0; i < members.size(); i++) {
            sb.append(i + 1).append(". ").append(members.get(i)).append(": ")
                    .append(String.format(Locale.JAPAN, "%,d", totals[i])).append("円\n");
        }
        return sb.toString().trim();
    }

    // 📌 洗濯表示早見のデータ
    public static final String[][] LAUNDRY = {
            {"洗濯機・通常（数字は液温の上限）",
                    "洗濯機で洗えます。数字は洗濯液の上限温度（℃）です。"},
            {"洗濯機・弱い（下線1本）",
                    "弱い洗濯処理。洗濯機の弱水流・ソフトコースで、洗濯ネット推奨です。"},
            {"洗濯機・非常に弱い（下線2本）",
                    "非常に弱い洗濯処理。デリケートコースで洗濯ネットに入れてください。"},
            {"手洗い（手のマーク）",
                    "液温40℃を限度に手洗いのみ。押し洗いで、ねじって絞らないでください。"},
            {"洗濯禁止（×印）",
                    "家庭で洗えません。クリーニング店へ相談してください。"},
            {"漂白・塩素系と酸素系どちらも可（△）",
                    "塩素系・酸素系どちらの漂白剤も使えます。"},
            {"漂白・酸素系のみ可（△に斜線）",
                    "酸素系漂白剤だけ使えます。塩素系は使わないでください。"},
            {"漂白禁止（△に×）",
                    "漂白剤は使えません。"},
            {"タンブル乾燥・高温（○に点2つ）",
                    "タンブル乾燥できます。排気温度の上限は80℃です。"},
            {"タンブル乾燥・低温（○に点1つ）",
                    "タンブル乾燥できます。排気温度の上限は60℃です。"},
            {"タンブル乾燥禁止（○に×）",
                    "乾燥機は使えません。自然乾燥してください。"},
            {"つり干し（四角に縦線）",
                    "洗濯物を干して自然乾燥させます。"},
            {"日陰でつり干し（四角に縦線と斜線）",
                    "日陰で干してください。直射日光で色あせ・変色の恐れがあります。"},
            {"ぬれつり干し（四角に縦線2本）",
                    "脱水せず、ぬれたまま干してください。しわ防止のためです。"},
            {"平干し（四角に横線）",
                    "平らに広げて干してください。ニットなど型崩れしやすい衣類向けです。"},
            {"アイロン・高温（点3つ）",
                    "底面温度200℃を限度にアイロンがけできます。"},
            {"アイロン・中温（点2つ）",
                    "底面温度150℃を限度にアイロンがけできます。"},
            {"アイロン・低温（点1つ）",
                    "底面温度110℃を限度に、スチームなしでアイロンがけしてください。"},
            {"アイロン禁止（アイロンに×）",
                    "アイロンがけはできません。"},
            {"ドライクリーニング可（○に文字）",
                    "ドライクリーニングできます。文字は使える溶剤の種類です。"},
            {"ウェットクリーニング可（○にW）",
                    "ウェットクリーニング（専門店の水洗い）ができます。"},
            {"クリーニング禁止（○に×）",
                    "ドライ・ウェットともクリーニングできません。"},
    };

    // 💡 洗濯表示の説明を返す
    public static String laundryGuide(int index) {
        if (index < 0 || index >= LAUNDRY.length) {
            throw new IllegalArgumentException("洗濯表示の種別が範囲外です");
        }
        return LAUNDRY[index][0] + "\n\n" + LAUNDRY[index][1];
    }

    // 📌 衝動買い冷却
    // 💡 登録から72時間経過したかどうか
    public static boolean coolingReady(long registeredMillis, long nowMillis) {
        return nowMillis - registeredMillis >= COOLING_MILLIS;
    }

    // 💡 冷却の残り時間を日本語にする
    public static String coolingRemaining(long registeredMillis, long nowMillis) {
        long remaining = COOLING_MILLIS - (nowMillis - registeredMillis);
        if (remaining <= 0) {
            return "72時間経過しました。本当に必要か再確認してください";
        }
        long hours = remaining / (60L * 60L * 1000L);
        long minutes = (remaining % (60L * 60L * 1000L)) / (60L * 1000L);
        return "あと約" + hours + "時間" + minutes + "分";
    }

    // 📌 駐車・宅配などの残り時間
    // 💡 終了時刻までの残りを「あと○時間○分」形式にする
    public static String remainingText(long endMillis, long nowMillis) {
        long remaining = endMillis - nowMillis;
        if (remaining <= 0) {
            return "制限時間を過ぎています";
        }
        long totalMinutes = (remaining + 59999L) / 60000L;
        long hours = totalMinutes / 60L;
        long minutes = totalMinutes % 60L;
        if (hours > 0) {
            return "あと" + hours + "時間" + minutes + "分";
        }
        return "あと" + minutes + "分";
    }

    // 📌 忘れ物チェック
    // 💡 未確認の件数を数える
    public static int uncheckedCount(boolean[] checked) {
        int count = 0;
        for (boolean value : checked) {
            if (!value) {
                count++;
            }
        }
        return count;
    }

    // 💡 未確認があるときの警告文
    public static String checklistWarning(boolean[] checked) {
        int unchecked = uncheckedCount(checked);
        if (checked.length == 0) {
            return "持ち物が登録されていません";
        }
        if (unchecked == 0) {
            return "全部確認しました。出発できます";
        }
        return "未確認が" + unchecked + "件あります。忘れ物に注意してください";
    }

    // 📌 イヤホン左右チェック用のテスト音
    // 💡 ステレオ16bit PCMを生成する。channelは0=左のみ、1=右のみ、2=両耳
    public static short[] sineStereo(int frequencyHz, double seconds,
                                     int sampleRate, int channel) {
        if (frequencyHz <= 0 || seconds <= 0 || sampleRate <= 0) {
            throw new IllegalArgumentException("周波数・長さ・サンプリング周波数は正の値にしてください");
        }
        if (channel < 0 || channel > 2) {
            throw new IllegalArgumentException("チャンネル指定が範囲外です");
        }
        int frames = (int) Math.round(seconds * sampleRate);
        short[] samples = new short[frames * 2];
        double amplitude = 0.5 * Short.MAX_VALUE;
        for (int i = 0; i < frames; i++) {
            // 💡 開始・終了のクリック音を避けるため短くフェードする
            double fade = Math.min(1.0, Math.min(i, frames - 1 - i) / (sampleRate * 0.02));
            double value = Math.sin(2 * Math.PI * frequencyHz * i / sampleRate) * amplitude * fade;
            short sample = (short) Math.round(value);
            if (channel == 0 || channel == 2) {
                samples[i * 2] = sample;
            }
            if (channel == 1 || channel == 2) {
                samples[i * 2 + 1] = sample;
            }
        }
        return samples;
    }

    // 💡 ブレーキの残り秒数を表示文にする
    public static String brakeText(int remainingSeconds) {
        if (remainingSeconds <= 0) {
            return "10秒待ちました。本当に今開く必要がありますか？";
        }
        return "あと" + remainingSeconds + "秒、理由を思い出してください";
    }
}
