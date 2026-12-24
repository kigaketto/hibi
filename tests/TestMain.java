import jp.kigaketto.hibi.LifeLogic;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

// 🧪 純粋ロジックのテスト
public class TestMain {
    private static int passed = 0;

    private static void check(String name, boolean condition) {
        if (!condition) {
            throw new AssertionError("FAILED: " + name);
        }
        passed++;
        System.out.println("ok - " + name);
    }

    public static void main(String[] args) {
        LocalDate today = LocalDate.of(2026, 12, 24);

        // 💡 日付の読み取りと残日数
        check("parse iso date", LifeLogic.parseDate("2026-12-24").equals(today));
        check("parse slash date", LifeLogic.parseDate("2026/12/25").equals(today.plusDays(1)));
        check("days until future", LifeLogic.daysUntil(today, today.plusDays(3)) == 3);
        check("days until past", LifeLogic.daysUntil(today, today.minusDays(2)) == -2);
        check("expiry today", LifeLogic.expiryStatus(0).contains("今日"));
        check("expiry tomorrow", LifeLogic.expiryStatus(1).contains("明日"));
        check("expiry expired", LifeLogic.expiryStatus(-2).contains("期限切れ"));

        // 💡 薬の残量計算
        LifeLogic.MedicineResult enough = LifeLogic.medicine(30, 3, today, today.plusDays(7));
        check("medicine full days", enough.fullDays == 10);
        check("medicine enough", enough.enough && enough.shortageAmount == 0);
        LifeLogic.MedicineResult shortage = LifeLogic.medicine(10, 3, today, today.plusDays(7));
        check("medicine shortage amount", shortage.shortageAmount == 11);
        check("medicine shortage date", shortage.shortageDate.equals(today.plusDays(3)));
        check("medicine report", LifeLogic.medicineReport(10, 3, today, today.plusDays(7))
                .contains("不足します"));
        boolean medicineError = false;
        try {
            LifeLogic.medicine(10, 0, today, today.plusDays(7));
        } catch (IllegalArgumentException e) {
            medicineError = true;
        }
        check("medicine zero per day rejected", medicineError);

        // 💡 レシート品目割り勘
        long[] totals = LifeLogic.splitAmounts(3,
                Arrays.asList(2400L, 1200L, 600L),
                Arrays.asList(new int[]{0, 1, 2}, new int[]{0, 1}, new int[]{0, 1, 2}));
        check("split totals", totals[0] == 1600 && totals[1] == 1600 && totals[2] == 1000);
        long[] remainder = LifeLogic.splitAmounts(3,
                List.of(1000L), List.of(new int[]{0, 1, 2}));
        check("split remainder", remainder[0] == 334 && remainder[1] == 333 && remainder[2] == 333);
        String report = LifeLogic.splitReport("あおい, そら, はる",
                "ピザ 2400 1,2,3\nビール 1200 1,2\nサラダ 600");
        check("split report total", report.contains("合計: 4,200円"));
        check("split report member", report.contains("あおい: 1,600円"));
        boolean splitError = false;
        try {
            LifeLogic.splitReport("あおい, そら", "ピザ 2400 1,3");
        } catch (IllegalArgumentException e) {
            splitError = true;
        }
        check("split out of range rejected", splitError);

        // 💡 洗濯表示早見
        check("laundry entries", LifeLogic.LAUNDRY.length >= 20);
        check("laundry guide", LifeLogic.laundryGuide(3).contains("手洗い"));

        // 💡 衝動買い冷却
        long registered = 1_000_000L;
        check("cooling not ready", !LifeLogic.coolingReady(
                registered, registered + LifeLogic.COOLING_MILLIS - 1));
        check("cooling ready", LifeLogic.coolingReady(
                registered, registered + LifeLogic.COOLING_MILLIS));
        check("cooling remaining text", LifeLogic.coolingRemaining(
                registered, registered).contains("72時間"));

        // 💡 残り時間表示
        check("remaining hours", LifeLogic.remainingText(
                registered + 90L * 60000L, registered).equals("あと1時間30分"));
        check("remaining expired", LifeLogic.remainingText(
                registered, registered).contains("過ぎています"));

        // 💡 忘れ物チェック
        check("unchecked count", LifeLogic.uncheckedCount(
                new boolean[]{true, false, false}) == 2);
        check("checklist warning", LifeLogic.checklistWarning(
                new boolean[]{true, false}).contains("未確認が1件"));
        check("checklist all done", LifeLogic.checklistWarning(
                new boolean[]{true, true}).contains("全部確認"));

        // 💡 イヤホン左右チェックのテスト音
        short[] left = LifeLogic.sineStereo(440, 0.1, 44100, 0);
        check("sine length", left.length == 8820);
        boolean leftHasSound = false;
        boolean rightSilent = true;
        for (int i = 0; i < left.length; i += 2) {
            if (left[i] != 0) {
                leftHasSound = true;
            }
            if (left[i + 1] != 0) {
                rightSilent = false;
            }
        }
        check("sine left only", leftHasSound && rightSilent);
        short[] both = LifeLogic.sineStereo(440, 0.1, 44100, 2);
        boolean bothSame = true;
        for (int i = 0; i < both.length; i += 2) {
            if (both[i] != both[i + 1]) {
                bothSame = false;
            }
        }
        check("sine both same", bothSame);

        // 💡 ブレーキ表示
        check("brake countdown", LifeLogic.brakeText(5).contains("あと5秒"));
        check("brake done", LifeLogic.brakeText(0).contains("10秒待ちました"));

        System.out.println("ALL TESTS PASSED: " + passed);
    }
}
