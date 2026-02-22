package model;

public record DetectionResult(
        DataType type,
        Number value
) {
    public DetectionResult {
        switch (type) {
            case INTEGER, FLOAT -> {
                if (value == null) {
                    throw new IllegalArgumentException("Недопустимое состояние DetectionResult");
                }
            }
            case STRING -> {
                if (value != null ) {
                    throw new IllegalArgumentException("Недопустимое состояние DetectionResult");
                }
            }
            default -> throw new IllegalArgumentException("Недопустимое состояние DetectionResult");
        }
    }
}
