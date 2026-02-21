package processing;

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
        StatisticsCollector stats = new StatisticsCollector();
        DetectionResult result;

        String line;

        try (ResultWriter writer = new ResultWriter(config)) {
            for (String fileName : config.inputFiles()) {
                BufferedReader reader;
                try {
                    reader = Files.newBufferedReader(Path.of(fileName));
                } catch (IOException e) {
                    System.err.println("Ошибка чтения файла: " + fileName);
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
                stats.print(config.statisticMode());
            }
        } catch (IOException e) {
            throw new IOException("Ошибка записи результата: " + e.getMessage(), e);
        }
    }
}
