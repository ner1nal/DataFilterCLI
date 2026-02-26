package processing.stats;

import model.StatisticMode;

public class StatisticPrinter {
    public static void print(StatisticSnapshot snapshot, StatisticMode mode) {
        if (mode != StatisticMode.NONE) {
            printInteger(snapshot, mode);
            printFloat(snapshot, mode);
            printString(snapshot, mode);
        }
    }

    private static void printInteger(StatisticSnapshot snapshot, StatisticMode mode) {
        if (snapshot.intCount() == 0) return;

        System.out.format("%nInteger statistic: %nCount: %s%n", snapshot.intCount());
        if (mode == StatisticMode.FULL) {
            System.out.format("Sum: %s %nMax: %s %nMin: %s %nAverage: %s%n%n",
                    snapshot.intSum(), snapshot.intMax(), snapshot.intMin(), snapshot.intAvg().toPlainString());
        }
    }

    private static void printFloat(StatisticSnapshot snapshot, StatisticMode mode) {
        if (snapshot.floatCount() == 0) return;

        System.out.format("%nFloat statistic: %nCount: %s%n", snapshot.floatCount());
        if (mode == StatisticMode.FULL) {
            System.out.format("Sum: %.10g %nMax: %.10g %nMin: %.10g %nAverage: %.10g%n%n",
                    snapshot.floatSum(), snapshot.floatMax(), snapshot.floatMin(), snapshot.floatAvg());
        }
    }

    private static void printString(StatisticSnapshot snapshot, StatisticMode mode) {
        if (snapshot.stringCount() == 0) return;

        System.out.format("%nString statistic: %nCount: %s%n", snapshot.stringCount());
        if (mode == StatisticMode.FULL) {
            System.out.format("Max length: %s %nMin length: %s%n%n",
                    snapshot.stringMaxLength(), snapshot.stringMinLength());
        }
    }
}
