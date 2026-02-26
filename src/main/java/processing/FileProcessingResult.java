package processing;

import processing.stats.StatisticSnapshot;

import java.util.List;

public record FileProcessingResult(
        int fileIndex,
        List<LineEntry> lines,
        StatisticSnapshot snapshot,
        boolean failed
) {
}
