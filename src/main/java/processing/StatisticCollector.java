package processing;

import model.DetectionResult;
import model.StatisticMode;

import java.math.BigDecimal;
import java.math.MathContext;

public class StatisticCollector {
    private long intCount;
    private long intMax;
    private long intMin;
    private long intSum;

    private long floatCount;
    private double floatMax;
    private double floatMin;
    private double floatSum;

    private long stringCount;
    private long stringMaxLength;
    private long stringMinLength;

    public void update(DetectionResult result, String originalLine) {
        switch (result.type()) {
            case STRING -> {
                if (stringCount == 0) {
                    stringMaxLength = originalLine.length();
                    stringMinLength = originalLine.length();
                } else {
                    stringMaxLength = Math.max(originalLine.length(), stringMaxLength);
                    stringMinLength = Math.min(originalLine.length(), stringMinLength);
                }
                stringCount++;
            }
            case INTEGER -> {
                long value = result.value().longValue();
                if (intCount == 0) {
                    intMax = value;
                    intMin = value;
                    intSum = value;
                } else {
                    intSum += value;
                    intMax = Math.max(value, intMax);
                    intMin = Math.min(value, intMin);
                }
                intCount++;
            }
            case FLOAT -> {
                double value = result.value().doubleValue();
                if (floatCount == 0) {
                    floatMax = value;
                    floatMin = value;
                    floatSum = value;
                } else {
                    floatSum += value;
                    floatMax = Math.max(value, floatMax);
                    floatMin = Math.min(value, floatMin);
                }
                floatCount++;
            }
        }
    }

    public void print(StatisticMode mode) {
        if (mode != StatisticMode.NONE) {
            printInteger(mode);
            printFloat(mode);
            printString(mode);
        }
    }

    private void printInteger(StatisticMode mode) {
        if (intCount == 0) return;

        System.out.format("%nInteger statistic: %nCount: %s", intCount);
        if (mode == StatisticMode.FULL) {
            System.out.format("%nSum: %s %nMax: %s %nMin: %s %nAverage: %s%n",
                    intSum, intMax, intMin, getIntAvg());
        }
    }

    private String getIntAvg() {
        BigDecimal avg = BigDecimal.valueOf(intSum).divide(BigDecimal.valueOf(intCount), MathContext.DECIMAL128);
        return avg.stripTrailingZeros().toPlainString();
    }

    private void printFloat(StatisticMode mode) {
        if (floatCount == 0) return;

        System.out.format("%nFloat statistic: %nCount: %s", floatCount);
         if (mode == StatisticMode.FULL) {
            System.out.format("%nSum: %.10g %nMax: %.10g %nMin: %.10g %nAverage: %.10g%n",
                    floatSum, floatMax, floatMin, (floatSum / floatCount));
        }
    }

    private void printString(StatisticMode mode) {
        if (stringCount == 0) return;

        System.out.format("%nString statistic: %nCount: %s", stringCount);
        if (mode == StatisticMode.FULL) {
            System.out.format("%nMax length: %s %nMin length: %s", stringMaxLength, stringMinLength);
        }
    }
}