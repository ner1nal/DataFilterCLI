package model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.*;


public class DetectionResultTest {
    @Test
    void shouldCreateIntegerResult() {
        DetectionResult result = new DetectionResult(DataType.INTEGER, 10);

        assertEquals(DataType.INTEGER, result.type());
        assertEquals(10L, result.value().longValue());
    }

    @Test
    void shouldCreateFloatResult() {
        DetectionResult result = new DetectionResult(DataType.FLOAT, 1.5);

        assertEquals(DataType.FLOAT, result.type());
        assertEquals(1.5, result.value().doubleValue(), 1e-9);
    }

    @Test
    void shouldCreateStringResult() {
        DetectionResult result = new DetectionResult(DataType.STRING, null);

        assertEquals(DataType.STRING, result.type());
        assertNull(result.value());
    }

    @ParameterizedTest
    @EnumSource(value = DataType.class, names = {"INTEGER", "FLOAT"})
    void shouldThrowWhenNumericTypeAndNullValue(DataType type) {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> new DetectionResult(type, null)
        );

        assertTrue(ex.getMessage().contains("Недопустимое состояние"));
    }

    @Test
    void shouldThrowWhenStringTypeAndValueNotNull() {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> new DetectionResult(DataType.STRING, 123)
        );

        assertTrue(ex.getMessage().contains("Недопустимое состояние"));
    }
}

