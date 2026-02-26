package processing.stats;

import model.DetectionResult;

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

    public StatisticSnapshot getSnapshot() {
        BigDecimal intAvg = null;
        if (intCount > 0) {
            intAvg = BigDecimal.valueOf(intSum).divide(BigDecimal.valueOf(intCount), MathContext.DECIMAL128)
                    .stripTrailingZeros();
        }

        double floatAvg = 0;
        if (floatCount > 0) {
            floatAvg = floatSum / floatCount;
        }

        return new StatisticSnapshot(intCount, intMax, intMin, intSum, intAvg,
                floatCount, floatMax, floatMin, floatSum, floatAvg,
                stringCount, stringMaxLength, stringMinLength);
    }
}