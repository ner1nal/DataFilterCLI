package processing;

import config.AppConfig;
import model.StatisticMode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DataProcessorProcessTest {

    @TempDir
    Path tempDir;

    @Test
    void shouldProcessMultipleFilesAndWriteResults() throws IOException {
        Path file1 = tempDir.resolve("file1.txt");
        Path file2 = tempDir.resolve("file2.txt");

        Files.write(file1, List.of("10", "text"));
        Files.write(file2, List.of("2.5", "20"));

        AppConfig config = new AppConfig(
                false,
                StatisticMode.NONE,
                tempDir.toString(),
                "",
                List.of(file1.toString(), file2.toString())
        );

        DataProcessor processor = new DataProcessor();
        processor.process(config);

        List<String> integers =
                Files.readAllLines(tempDir.resolve("integers.txt"));
        List<String> floats =
                Files.readAllLines(tempDir.resolve("floats.txt"));
        List<String> strings =
                Files.readAllLines(tempDir.resolve("strings.txt"));

        assertEquals(List.of("10", "20"), integers);
        assertEquals(List.of("2.5"), floats);
        assertEquals(List.of("text"), strings);
    }

    @Test
    void shouldPrintStatisticsWhenModeEnabled() throws IOException {
        Path file = tempDir.resolve("file.txt");
        Files.write(file, List.of("10", "20", "text"));

        AppConfig config = new AppConfig(
                false,
                StatisticMode.SHORT,
                tempDir.toString(),
                "",
                List.of(file.toString())
        );

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(out));

        try {
            DataProcessor processor = new DataProcessor();
            processor.process(config);
        } finally {
            System.setOut(originalOut);
        }

        String output = out.toString();

        assertTrue(output.contains("Integer statistic"));
        assertTrue(output.contains("Count: 2"));
        assertTrue(output.contains("String statistic"));
        assertTrue(output.contains("Count: 1"));
    }

    @Test
    void shouldContinueProcessingWhenOneFileFails() throws IOException {
        Path valid = tempDir.resolve("valid.txt");
        Files.write(valid, List.of("5"));

        String missing = tempDir.resolve("missing.txt").toString();

        AppConfig config = new AppConfig(
                false,
                StatisticMode.NONE,
                tempDir.toString(),
                "",
                List.of(valid.toString(), missing)
        );

        DataProcessor processor = new DataProcessor();
        processor.process(config);

        List<String> integers =
                Files.readAllLines(tempDir.resolve("integers.txt"));

        assertEquals(List.of("5"), integers);
    }
}