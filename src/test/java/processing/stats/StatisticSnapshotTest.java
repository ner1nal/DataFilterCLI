package processing.stats;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.math.MathContext;

import static org.junit.jupiter.api.Assertions.*;

class StatisticSnapshotTest {
    private StatisticSnapshot empty() {
        return new StatisticSnapshot(
                0, 0, 0, 0, null,
                0, 0, 0, 0, 0,
                0, 0, 0
        );
    }

    private StatisticSnapshot snapshot1() {
        return new StatisticSnapshot(
                2, 10, 5, 15, BigDecimal.valueOf(7.5),
                2, 4.0, 1.0, 5.0, 2.5,
                2, 8, 3
        );
    }

    private StatisticSnapshot snapshot2() {
        return new StatisticSnapshot(
                3, 20, -2, 25, BigDecimal.valueOf(25).divide(BigDecimal.valueOf(3),
                        MathContext.DECIMAL128).stripTrailingZeros(),
                1, 7.0, 7.0, 7.0, 7.0,
                1, 10, 10
        );
    }

    @Test
    void shouldMergeTwoNonEmptySnapshots() {
        StatisticSnapshot merged = snapshot1().merge(snapshot2());

        assertAll(
                () -> assertEquals(5, merged.intCount()),
                () -> assertEquals(20, merged.intMax()),
                () -> assertEquals(-2, merged.intMin()),
                () -> assertEquals(40, merged.intSum()),
                () -> assertEquals(
                        BigDecimal.valueOf(40)
                                .divide(BigDecimal.valueOf(5), MathContext.DECIMAL128)
                                .stripTrailingZeros(),
                        merged.intAvg()
                ),

                () -> assertEquals(3, merged.floatCount()),
                () -> assertEquals(7.0, merged.floatMax()),
                () -> assertEquals(1.0, merged.floatMin()),
                () -> assertEquals(12.0, merged.floatSum(), 1e-9),
                () -> assertEquals(12.0 / 3, merged.floatAvg(), 1e-9),

                () -> assertEquals(3, merged.stringCount()),
                () -> assertEquals(10, merged.stringMaxLength()),
                () -> assertEquals(3, merged.stringMinLength())
        );
    }

    @Test
    void shouldReturnSameSnapshotWhenMergingWithNull() {
        StatisticSnapshot s1 = snapshot1();

        StatisticSnapshot merged = s1.merge(null);

        assertEquals(s1, merged);
    }

    @Test
    void shouldMergeEmptyWithNonEmpty() {
        StatisticSnapshot merged = empty().merge(snapshot1());

        assertEquals(snapshot1().intCount(), merged.intCount());
        assertEquals(snapshot1().floatCount(), merged.floatCount());
        assertEquals(snapshot1().stringCount(), merged.stringCount());
    }

    @Test
    void shouldMergeNonEmptyWithEmpty() {
        StatisticSnapshot merged = snapshot1().merge(empty());

        assertEquals(snapshot1().intCount(), merged.intCount());
        assertEquals(snapshot1().floatCount(), merged.floatCount());
        assertEquals(snapshot1().stringCount(), merged.stringCount());
    }

    @Test
    void shouldKeepIntAvgNullWhenBothCountsZero() {
        StatisticSnapshot merged = empty().merge(empty());

        assertNull(merged.intAvg());
    }

    @Test
    void shouldRecalculateAverageCorrectly() {
        StatisticSnapshot s1 = new StatisticSnapshot(
                1, 10, 10, 10, BigDecimal.TEN,
                0, 0, 0, 0, 0,
                0, 0, 0
        );

        StatisticSnapshot s2 = new StatisticSnapshot(
                1, 20, 20, 20, BigDecimal.valueOf(20),
                0, 0, 0, 0, 0,
                0, 0, 0
        );

        StatisticSnapshot merged = s1.merge(s2);

        assertEquals(2, merged.intCount());
        assertEquals(BigDecimal.valueOf(15), merged.intAvg());
    }
}