package processing;

import model.DataType;
import model.DetectionResult;

import java.util.regex.Pattern;

public class TypeDetector {
    private static final Pattern INTEGER_PATTERN =
            Pattern.compile("^[+-]?\\d+$");
    private static final Pattern FLOAT_PATTERN =
            Pattern.compile("^[+-]?(\\d+\\.\\d*|\\.\\d+|\\d+)([eE][+-]?\\d+)?$");

    public static DetectionResult detect(String line) {
        if (line == null || line.isBlank()) {
            return new DetectionResult(DataType.STRING, null);
        }

        String trimmed = line.trim();
        try {
            if (INTEGER_PATTERN.matcher(trimmed).matches()) {
                long value = Long.parseLong(trimmed);
                return new DetectionResult(DataType.INTEGER, value);
            }
            if (FLOAT_PATTERN.matcher(trimmed).matches()) {
                double value = Double.parseDouble(trimmed);
                if (!Double.isInfinite(value)) {
                    return new DetectionResult(DataType.FLOAT, value);
                }
            }
        } catch (NumberFormatException e) {
            return new DetectionResult(DataType.STRING, null);
        }

        return new DetectionResult(DataType.STRING, null);
    }
}
