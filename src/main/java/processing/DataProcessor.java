package processing;

import common.ErrorMessages;
import config.AppConfig;
import io.ResultWriter;
import model.DetectionResult;
import model.StatisticMode;
import processing.concurrent.FileTask;
import processing.stats.StatisticCollector;
import processing.stats.StatisticPrinter;
import processing.stats.StatisticSnapshot;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class DataProcessor {
    public void process(AppConfig config) throws IOException {
        ExecutorService executor = Executors.newFixedThreadPool(
                Math.min(config.inputFiles().size(),
                        Runtime.getRuntime().availableProcessors())
        );

        List<Future<FileProcessingResult>> futures = new ArrayList<>();

        try {
            for (int i = 0; i < config.inputFiles().size(); i++) {
                futures.add(executor.submit(new FileTask(this, config.inputFiles().get(i), i)));
            }

            List<FileProcessingResult> results = new ArrayList<>();

            for (Future<FileProcessingResult> future : futures) {
                try {
                    results.add(future.get());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new IOException(ErrorMessages.EXECUTION_INTERRUPTED, e);
                } catch (ExecutionException e) {
                    System.err.printf(ErrorMessages.TASK_EXECUTION_ERROR, e.getCause().getMessage());
                }
            }

            for (FileProcessingResult result : results) {
                System.out.println(result.fileIndex());
            }

            results.sort(Comparator.comparingInt(FileProcessingResult::fileIndex));

            StatisticSnapshot mergedSnapshot = null;

            try (ResultWriter writer = new ResultWriter(config)) {
                for (FileProcessingResult fileResult : results) {
                    if (fileResult.failed()) {
                        continue;
                    }

                    for (LineEntry entry : fileResult.lines()) {
                        writer.write(entry);
                    }

                    if (config.statisticMode() != StatisticMode.NONE) {
                        if (mergedSnapshot == null) {
                            mergedSnapshot = fileResult.snapshot();
                        } else {
                            mergedSnapshot = mergedSnapshot.merge(fileResult.snapshot());
                        }
                    }
                }

                if (config.statisticMode() != StatisticMode.NONE && mergedSnapshot != null) {
                    StatisticPrinter.print(mergedSnapshot, config.statisticMode());
                }
            } catch (IOException e) {
                throw new IOException(String.format(ErrorMessages.OUTPUT_WRITE_ERROR, e.getMessage()));
            }
        } finally {
            executor.shutdown();
        }
    }

    public FileProcessingResult processSingleFile(String fileName, int index) {
        StatisticCollector localStats = new StatisticCollector();
        List<LineEntry> entries = new ArrayList<>();

        BufferedReader reader;
        try {
            reader = Files.newBufferedReader(Path.of(fileName));
        } catch (IOException e) {
            System.err.printf(ErrorMessages.FILE_READ_ERROR, fileName);
            return new FileProcessingResult(index, List.of(), null, true);
        }

        try (reader) {
            String line;
            while ((line = reader.readLine()) != null) {
                DetectionResult result = TypeDetector.detect(line);
                localStats.update(result, line);
                entries.add(new LineEntry(result, line));
            }

            return new FileProcessingResult(index, entries, localStats.getSnapshot(), false);
        } catch (IOException e) {
            System.err.printf(ErrorMessages.FILE_READ_ERROR, fileName);
            return new FileProcessingResult(index, List.of(), null, true);
        }
    }
}
