package processing.stats;

import java.math.BigDecimal;
import java.math.MathContext;

public record StatisticSnapshot(
        long intCount,
        long intMax,
        long intMin,
        long intSum,
        BigDecimal intAvg,

        long floatCount,
        double floatMax,
        double floatMin,
        double floatSum,
        double floatAvg,

        long stringCount,
        long stringMaxLength,
        long stringMinLength
) {
    public StatisticSnapshot merge(StatisticSnapshot other) {
        if (other == null) return this;

        long mergedIntCount = this.intCount + other.intCount;
        long mergedFloatCount = this.floatCount + other.floatCount;
        long mergedStringCount = this.stringCount + other.stringCount;

        long mergedIntMax = Math.max(this.intMax, other.intMax);

        long mergedIntMin = this.intCount == 0
                ? other.intMin
                : (other.intCount == 0 ? this.intMin : Math.min(this.intMin, other.intMin));

        long mergedIntSum = this.intSum + other.intSum;

        BigDecimal mergedIntAvg = null;
        if (mergedIntCount > 0) {
            mergedIntAvg = BigDecimal.valueOf(mergedIntSum)
                    .divide(BigDecimal.valueOf(mergedIntCount),
                            MathContext.DECIMAL128)
                    .stripTrailingZeros();
        }

        double mergedFloatMax = Math.max(this.floatMax, other.floatMax);

        double mergedFloatMin = this.floatCount == 0
                ? other.floatMin
                : (other.floatCount == 0 ? this.floatMin : Math.min(this.floatMin, other.floatMin));

        double mergedFloatSum = this.floatSum + other.floatSum;

        double mergedFloatAvg = 0;
        if (mergedFloatCount > 0) {
            mergedFloatAvg = mergedFloatSum / mergedFloatCount;
        }

        long mergedStringMax = Math.max(this.stringMaxLength, other.stringMaxLength);

        long mergedStringMin = this.stringCount == 0
                ? other.stringMinLength
                : (other.stringCount == 0 ? this.stringMinLength
                : Math.min(this.stringMinLength, other.stringMinLength));

        return new StatisticSnapshot(
                mergedIntCount,
                mergedIntMax,
                mergedIntMin,
                mergedIntSum,
                mergedIntAvg,
                mergedFloatCount,
                mergedFloatMax,
                mergedFloatMin,
                mergedFloatSum,
                mergedFloatAvg,
                mergedStringCount,
                mergedStringMax,
                mergedStringMin
        );
    }
}
