package processing;

import model.DataType;
import model.DetectionResult;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;


public class TypeDetectorTest {
    @ParameterizedTest
    @CsvSource({
            "123, 123",
            "   123   , 123",
            "+42, 42",
            "-7, -7"
    })
    void shouldDetectInteger(String input, long expected) {
        DetectionResult result = TypeDetector.detect(input);

        assertEquals(DataType.INTEGER, result.type());
        assertEquals(expected, result.value().longValue());
    }

    @ParameterizedTest
    @CsvSource({
            "12.3, 12.3",
            "1.3e2, 130.0",
            ".5, 0.5",
            "5., 5.0",
            "-0.001, -0.001"
    })
    void shouldDetectFloat(String input, double expected) {
        DetectionResult result = TypeDetector.detect(input);

        assertEquals(DataType.FLOAT, result.type());
        assertEquals(expected, result.value().doubleValue(), 1e-9);
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"something", "     "})
    void shouldReturnStringForNonNumericValues(String input) {
        DetectionResult result = TypeDetector.detect(input);

        assertEquals(DataType.STRING, result.type());
        assertNull(result.value());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "92233720368547758070",
            "1e309"
    })
     void shouldReturnStringWhenOverflow(String input) {
        DetectionResult result = TypeDetector.detect(input);

        assertEquals(DataType.STRING, result.type());
        assertNull(result.value());
    }
}
