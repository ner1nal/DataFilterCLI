package processing.stats;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.math.BigDecimal;

import static model.StatisticMode.*;
import static org.junit.jupiter.api.Assertions.*;

public class StatisticPrinterTest {
    private ByteArrayOutputStream out;
    private static final PrintStream originalOut = System.out;

    @BeforeEach
    void setUp() {
        out = new ByteArrayOutputStream();
        System.setOut(new PrintStream(out));
    }

    @AfterEach
    void tearDown() {
        System.setOut(originalOut);
    }

    @Test
    public void shouldNotPrintAnythingWhenModeNone() {
        StatisticSnapshot snapshot = snapshotEmpty();

        StatisticPrinter.print(snapshot, NONE);

        assertTrue(out.toString().isBlank());
    }

    @Test
    public void shouldPrintOnlyCountWhenModeShort() {
        StatisticSnapshot snapshot = snapshotFull();

        StatisticPrinter.print(snapshot, SHORT);
        String output = out.toString();

        assertAll(
                () -> assertTrue(output.contains("Integer statistic")),
                () -> assertTrue(output.contains("Count: 10")),
                () -> assertTrue(output.contains("Float statistic")),
                () -> assertTrue(output.contains("Count: 15")),
                () -> assertTrue(output.contains("String statistic")),
                () -> assertTrue(output.contains("Count: 5")),

                () -> assertFalse(output.contains("Max:")),
                () -> assertFalse(output.contains("Min:")),
                () -> assertFalse(output.contains("Sum:")),
                () -> assertFalse(output.contains("Average:"))
        );
    }

    @Test
    public void shouldPrintFullStatisticWhenModeFull() {
        StatisticSnapshot snapshot = snapshotFull();

        StatisticPrinter.print(snapshot, FULL);
        String output = out.toString();

        assertAll(
                () -> assertTrue(output.contains("Integer statistic")),
                () -> assertTrue(output.contains("Count: 10")),
                () -> assertTrue(output.contains("Max: 55")),
                () -> assertTrue(output.contains("Min: -35")),
                () -> assertTrue(output.contains("Sum: 80")),
                () -> assertTrue(output.contains("Average: 8")),

                () -> assertTrue(output.contains("Float statistic")),
                () -> assertTrue(output.contains("Count: 15")),
                () -> assertTrue(output.contains("Max:")),
                () -> assertTrue(output.contains("57")),
                () -> assertTrue(output.contains("Min:")),
                () -> assertTrue(output.contains("-14")),
                () -> assertTrue(output.contains("Sum:")),
                () -> assertTrue(output.contains("245")),
                () -> assertTrue(output.contains("Average:")),

                () -> assertTrue(output.contains("String statistic")),
                () -> assertTrue(output.contains("Count: 5")),
                () -> assertTrue(output.contains("Max length: 8")),
                () -> assertTrue(output.contains("Min length: 2"))
        );
    }

    @Test
    public void shouldNotPrintStatisticWhenCountIsZero() {
        StatisticSnapshot snapshot = snapshotEmpty();

        StatisticPrinter.print(snapshot, FULL);
        String output = out.toString();

        assertAll(
                () -> assertFalse(output.contains("Integer statistic")),
                () -> assertFalse(output.contains("Float statistic")),
                () -> assertFalse(output.contains("String statistic")),
                () -> assertFalse(output.contains("Count:")),
                () -> assertFalse(output.contains("Max:")),
                () -> assertFalse(output.contains("Min:")),
                () -> assertFalse(output.contains("Sum:")),
                () -> assertFalse(output.contains("Average:"))
        );
    }

    private StatisticSnapshot snapshotEmpty() {
        return new StatisticSnapshot(0, 0, 0, 0, null,
                0, 0, 0, 0, 0,
                0, 0, 0);
    }

    private StatisticSnapshot snapshotFull() {
        return new StatisticSnapshot(10, 55, -35, 80, BigDecimal.valueOf(8),
                15, 57.7, -14.6, 245.4, 245.4 / 15,
                5, 8, 2);
    }
}
