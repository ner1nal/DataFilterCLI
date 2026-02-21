package model;

public record DetectionResult(
        DataType type,
        Long longValue,
        Double doubleValue
) {
    public DetectionResult {
        switch (type) {
            case INTEGER -> {
                if (longValue == null || doubleValue != null) {
                    throw new IllegalArgumentException("Недопустимое состояние DetectionResult");
                }
            }
            case FLOAT -> {
                if (doubleValue == null || longValue != null) {
                    throw new IllegalArgumentException("Недопустимое состояние DetectionResult");
                }
            }
            case STRING -> {
                if (longValue != null || doubleValue != null) {
                    throw new IllegalArgumentException("Недопустимое состояние DetectionResult");
                }
            }
            default -> throw new IllegalArgumentException("Недопустимое состояние DetectionResult");
        }
    }
}
