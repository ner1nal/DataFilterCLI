package processing;

import model.DetectionResult;
import model.StatisticMode;

public class StatisticsCollector {
    private long intCount;
    private long intMax;
    private long intMin;
    private long intSum;

    private long floatCount;
    private double floatMax;
    private double floatMin;
    private double floatSum;

    private long stringCount;
    private int stringMaxLength;
    private int stringMinLength;

    public void update(DetectionResult result, String originalLine) {
        switch (result.type()) {
            case STRING -> {
                if (stringCount == 0) {
                    stringMaxLength = originalLine.length();
                    stringMinLength = originalLine.length();
                }
                stringCount++;
                stringMaxLength = Math.max(originalLine.length(), stringMaxLength);
                stringMinLength = Math.min(originalLine.length(), stringMinLength);
            }
            case INTEGER -> {
                long value = result.longValue();
                if (intCount == 0) {
                    intMax = value;
                    intMin = value;
                }
                intCount++;
                intSum += value;
                intMax = Math.max(value, intMax);
                intMin = Math.min(value, intMin);
            }
            case FLOAT -> {
                double value = result.doubleValue();
                if (floatCount == 0) {
                    floatMax = value;
                    floatMin = value;
                }
                floatCount++;
                floatSum += value;
                floatMax = Math.max(value, floatMax);
                floatMin = Math.min(value, floatMin);
            }
        }
    }

    public void print(StatisticMode mode) {
        switch (mode) {
            case SHORT -> {
                if (intCount > 0) {
                    System.out.println("Integer count: " + intCount);
                }
                if (floatCount > 0) {
                    System.out.println("Float count: " + floatCount);
                }
                if (stringCount > 0) {
                    System.out.println("String count: " + stringCount);
                }
            }
            case FULL -> {
                if (intCount > 0) {
                    System.out.format("%nInteger statistic: %nCount: %s %nSum: %s %nMax: %s %nMin: %s %nAverage: %.6g%n",
                            intCount, intSum, intMax, intMin, ((double) intSum / intCount));
                }
                if (floatCount > 0) {
                    System.out.format("%nFloat statistic: %nCount: %s %nSum: %.6g %nMax: %s %nMin: %s %nAverage: %.6g%n",
                            floatCount, floatSum, floatMax, floatMin, (floatSum / floatCount));
                }
                if (stringCount > 0) {
                    System.out.println("\nString statistic: \nCount: " + stringCount +
                            "\nMax length: " + stringMaxLength +
                            "\nMin length: " + stringMinLength +
                            "\n");
                }
            }
        }
    }
}
