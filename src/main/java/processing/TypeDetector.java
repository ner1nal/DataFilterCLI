package processing;

import model.DataType;
import model.DetectionResult;

public class TypeDetector {
    public static DetectionResult detect(String line) {
        if (line == null) {
            return new DetectionResult(DataType.STRING, null, null);
        }
        String trimmed = line.trim();
        if (trimmed.isEmpty()) {
            return new DetectionResult(DataType.STRING, null, null);
        }
        try {
            Long longValue = Long.parseLong(trimmed);
            return new DetectionResult(DataType.INTEGER, longValue, null);
        } catch (NumberFormatException e1) {
            try {
                double doubleValue = Double.parseDouble(trimmed);
                if (Double.isNaN(doubleValue) || Double.isInfinite(doubleValue)) {
                    return new DetectionResult(DataType.STRING, null, null);
                } else {
                    return new DetectionResult(DataType.FLOAT, null, doubleValue);
                }
            } catch (NumberFormatException e2) {
                return new DetectionResult(DataType.STRING, null, null);
            }
        }
    }
}
