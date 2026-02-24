package processing;

import java.math.BigDecimal;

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
}
