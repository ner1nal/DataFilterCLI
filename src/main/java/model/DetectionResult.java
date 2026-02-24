package model;

import common.ErrorMessages;

public record DetectionResult(
        DataType type,
        Number value
) {
    public DetectionResult {
        switch (type) {
            case INTEGER, FLOAT -> {
                if (value == null) {
                    throw new IllegalArgumentException(ErrorMessages.INVALID_DETECTION_RESULT_STATE);
                }
            }
            case STRING -> {
                if (value != null ) {
                    throw new IllegalArgumentException(ErrorMessages.INVALID_DETECTION_RESULT_STATE);
                }
            }
            default -> throw new IllegalArgumentException(ErrorMessages.INVALID_DETECTION_RESULT_STATE);
        }
    }
}
