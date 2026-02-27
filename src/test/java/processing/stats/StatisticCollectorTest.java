package processing.stats;

import model.DataType;
import model.DetectionResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.math.MathContext;

import static org.junit.jupiter.api.Assertions.*;

public class StatisticCollectorTest {
    private StatisticCollector collector;

    @BeforeEach
    void setUp() {
        collector = new StatisticCollector();
    }

    @Test
    public void shouldCalculateIntegerStatsForSingleValue() {
        DetectionResult result = new DetectionResult(DataType.INTEGER, 5);

        collector.update(result, String.valueOf(5));
        StatisticSnapshot snapshot = collector.getSnapshot();

        assertAll(
                () -> assertEquals(1, snapshot.intCount()),
                () -> assertEquals(5, snapshot.intMax()),
                () -> assertEquals(5, snapshot.intMin()),
                () -> assertEquals(5, snapshot.intSum()),
                () -> assertEquals(BigDecimal.valueOf(5), snapshot.intAvg())
        );
    }

    @Test
    public void shouldCalculateIntegerStatsForSeveralValues() {
        DetectionResult result1 = new DetectionResult(DataType.INTEGER, 5);
        DetectionResult result2 = new DetectionResult(DataType.INTEGER, 10);
        DetectionResult result3 = new DetectionResult(DataType.INTEGER, 20);

        collector.update(result1, null);
        collector.update(result2, null);
        collector.update(result3, null);

        StatisticSnapshot snapshot = collector.getSnapshot();

        assertAll(
                () -> assertEquals(3, snapshot.intCount()),
                () -> assertEquals(20, snapshot.intMax()),
                () -> assertEquals(5, snapshot.intMin()),
                () -> assertEquals(35, snapshot.intSum()),
                () -> assertEquals(
                        BigDecimal.valueOf(35)
                                .divide(BigDecimal.valueOf(3), MathContext.DECIMAL128)
                                .stripTrailingZeros(),
                        snapshot.intAvg()
        ));
    }

    @Test
    public void shouldCalculateIntegerStatsForNegativeValues() {
        DetectionResult result1 = new DetectionResult(DataType.INTEGER, 5);
        DetectionResult result2 = new DetectionResult(DataType.INTEGER, -10);
        DetectionResult result3 = new DetectionResult(DataType.INTEGER, 20);

        collector.update(result1, null);
        collector.update(result2, null);
        collector.update(result3, null);

        StatisticSnapshot snapshot = collector.getSnapshot();

        assertAll(
                () -> assertEquals(3, snapshot.intCount()),
                () -> assertEquals(20, snapshot.intMax()),
                () -> assertEquals(-10, snapshot.intMin()),
                () -> assertEquals(15, snapshot.intSum()),
                () -> assertEquals(BigDecimal.valueOf(5), snapshot.intAvg())
        );
    }

    @Test
    public void shouldIntegerAvgBeNullWhenCountZero() {
        StatisticSnapshot snapshot = collector.getSnapshot();

        assertNull(snapshot.intAvg());
    }

    @Test
    public void shouldCalculateFloatStatsForSingleValue() {
        DetectionResult result = new DetectionResult(DataType.FLOAT, 1.5);

        collector.update(result, String.valueOf(1.5));
        StatisticSnapshot snapshot = collector.getSnapshot();

        assertAll(
                () -> assertEquals(1, snapshot.floatCount()),
                () -> assertEquals(1.5, snapshot.floatMax(), 1e-9),
                () -> assertEquals(1.5, snapshot.floatMin(), 1e-9),
                () -> assertEquals(1.5, snapshot.floatSum(), 1e-9),
                () -> assertEquals(1.5, snapshot.floatAvg(), 1e-9)
        );
    }

    @Test
    public void shouldCalculateFloatStatsForSeveralValues() {
        DetectionResult result1 = new DetectionResult(DataType.FLOAT, 1.5);
        DetectionResult result2 = new DetectionResult(DataType.FLOAT, 17.8);
        DetectionResult result3 = new DetectionResult(DataType.FLOAT, 4.3);

        collector.update(result1, null);
        collector.update(result2, null);
        collector.update(result3, null);

        StatisticSnapshot snapshot = collector.getSnapshot();

        assertAll(
                () -> assertEquals(3, snapshot.floatCount()),
                () -> assertEquals(17.8, snapshot.floatMax(), 1e-9),
                () -> assertEquals(1.5, snapshot.floatMin(), 1e-9),
                () -> assertEquals(23.6, snapshot.floatSum(), 1e-9),
                () -> assertEquals(23.6 / 3, snapshot.floatAvg(), 1e-9)
        );
    }

    @Test
    public void shouldCalculateFloatStatsForNegativeValues() {
        DetectionResult result1 = new DetectionResult(DataType.FLOAT, 1.5);
        DetectionResult result2 = new DetectionResult(DataType.FLOAT, 17.8);
        DetectionResult result3 = new DetectionResult(DataType.FLOAT, -4.4);

        collector.update(result1, null);
        collector.update(result2, null);
        collector.update(result3, null);

        StatisticSnapshot snapshot = collector.getSnapshot();

        assertAll(
                () -> assertEquals(3, snapshot.floatCount()),
                () -> assertEquals(17.8, snapshot.floatMax(), 1e-9),
                () -> assertEquals(-4.4, snapshot.floatMin(), 1e-9),
                () -> assertEquals(14.9, snapshot.floatSum(), 1e-9),
                () -> assertEquals(14.9 / 3, snapshot.floatAvg(), 1e-9)
        );
    }

    @Test
    public void shouldFloatAvgBeZeroWhenCountZero() {
        StatisticSnapshot snapshot = collector.getSnapshot();

        assertEquals(0.0, snapshot.floatAvg(), 1e-9);
    }

    @Test
    public void shouldCalculateStringStatsForSingleValue() {
        String line = "string";
        DetectionResult result = new DetectionResult(DataType.STRING, null);

        collector.update(result, line);
        StatisticSnapshot snapshot = collector.getSnapshot();

        assertAll(
                () -> assertEquals(1, snapshot.stringCount()),
                () -> assertEquals(line.length(), snapshot.stringMaxLength()),
                () -> assertEquals(line.length(), snapshot.stringMinLength())
        );
    }

    @Test
    public void shouldCalculateStringStatsForSeveralValues() {
        String maxLengthLine = "12345678";
        String minLengthLine = "12";
        String midLengthLine = "12345";
        DetectionResult result = new DetectionResult(DataType.STRING, null);

        collector.update(result, maxLengthLine);
        collector.update(result, minLengthLine);
        collector.update(result, midLengthLine);
        StatisticSnapshot snapshot = collector.getSnapshot();

        assertAll(
                () -> assertEquals(3, snapshot.stringCount()),
                () -> assertEquals(maxLengthLine.length(), snapshot.stringMaxLength()),
                () -> assertEquals(minLengthLine.length(), snapshot.stringMinLength())
        );
    }

    @Test
    public void shouldStringStatsBeZeroWhenCountZero() {
        StatisticSnapshot snapshot = collector.getSnapshot();

        assertAll(
                () -> assertEquals(0, snapshot.stringCount()),
                () -> assertEquals(0, snapshot.stringMaxLength()),
                () -> assertEquals(0, snapshot.stringMinLength())
        );
    }
}

