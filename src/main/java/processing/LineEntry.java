package processing;

import model.DetectionResult;

public record LineEntry(DetectionResult result, String originalLine) {
}
