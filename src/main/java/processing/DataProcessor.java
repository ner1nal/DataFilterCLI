package processing;

import common.ErrorMessages;
import config.AppConfig;
import io.ResultWriter;
import model.DetectionResult;
import model.StatisticMode;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class DataProcessor {
    public void process(AppConfig config) throws IOException {
        StatisticCollector stats = new StatisticCollector();
        StatisticSnapshot snapshot;
        DetectionResult result;

        String line;

        try (ResultWriter writer = new ResultWriter(config)) {
            for (String fileName : config.inputFiles()) {
                BufferedReader reader;
                try {
                    reader = Files.newBufferedReader(Path.of(fileName));
                } catch (IOException e) {
                    System.err.printf(ErrorMessages.FILE_READ_ERROR, fileName);
                    continue;
                }

                try (reader) {
                    while ((line = reader.readLine()) != null) {
                        result = TypeDetector.detect(line);
                        stats.update(result, line);
                        writer.write(result, line);
                    }
                }
            }
            if (config.statisticMode() != StatisticMode.NONE) {
                snapshot = stats.getSnapshot();
                StatisticPrinter.print(snapshot, config.statisticMode());
            }
        } catch (IOException e) {
            throw new IOException(String.format(ErrorMessages.OUTPUT_WRITE_ERROR, e.getMessage()));
        }
    }
}
