package io;

import config.AppConfig;
import model.DataType;
import model.DetectionResult;
import model.StatisticMode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import processing.LineEntry;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ResultWriterTest {

    @TempDir
    Path tempDir;

    private AppConfig config(boolean append, String prefix, String outputPath) {
        return new AppConfig(
                append,
                StatisticMode.NONE,
                outputPath,
                prefix,
                List.of("file.txt")
        );
    }

    private LineEntry integerEntry(String value) {
        return new LineEntry(
                new DetectionResult(DataType.INTEGER, Long.parseLong(value)),
                value
        );
    }

    private LineEntry floatEntry(String value) {
        return new LineEntry(
                new DetectionResult(DataType.FLOAT, Double.parseDouble(value)),
                value
        );
    }

    private LineEntry stringEntry(String value) {
        return new LineEntry(
                new DetectionResult(DataType.STRING, null),
                value
        );
    }

    @Test
    void shouldCreateOnlyIntegerFileWhenOnlyIntegersWritten() throws IOException {
        AppConfig config = config(false, "", tempDir.toString());

        try (ResultWriter writer = new ResultWriter(config)) {
            writer.write(integerEntry("10"));
        }

        assertTrue(Files.exists(tempDir.resolve("integers.txt")));
        assertFalse(Files.exists(tempDir.resolve("floats.txt")));
        assertFalse(Files.exists(tempDir.resolve("strings.txt")));
    }

    @Test
    void shouldOverwriteFileWhenAppendFalse() throws IOException {
        Path file = tempDir.resolve("integers.txt");
        Files.writeString(file, "old");

        AppConfig config = config(false, "", tempDir.toString());

        try (ResultWriter writer = new ResultWriter(config)) {
            writer.write(integerEntry("100"));
        }

        String content = Files.readString(file);
        assertEquals("100" + System.lineSeparator(), content);
    }

    @Test
    void shouldAppendToFileWhenAppendTrue() throws IOException {
        Path file = tempDir.resolve("integers.txt");
        Files.writeString(file, "old" + System.lineSeparator());

        AppConfig config = config(true, "", tempDir.toString());

        try (ResultWriter writer = new ResultWriter(config)) {
            writer.write(integerEntry("200"));
        }

        List<String> lines = Files.readAllLines(file);
        assertEquals(List.of("old", "200"), lines);
    }

    @Test
    void shouldApplyPrefixToFileNames() throws IOException {
        AppConfig config = config(false, "pre_", tempDir.toString());

        try (ResultWriter writer = new ResultWriter(config)) {
            writer.write(floatEntry("1.5"));
        }

        assertTrue(Files.exists(tempDir.resolve("pre_floats.txt")));
    }

    @Test
    void shouldCreateNestedDirectoriesAutomatically() throws IOException {
        Path nested = tempDir.resolve("a/b/c");

        AppConfig config = config(false, "", nested.toString());

        try (ResultWriter writer = new ResultWriter(config)) {
            writer.write(stringEntry("text"));
        }

        assertTrue(Files.exists(nested.resolve("strings.txt")));
    }

    @Test
    void shouldNotCreateAnyFilesWhenNothingWritten() throws IOException {
        AppConfig config = config(false, "", tempDir.toString());

        try (ResultWriter writer = new ResultWriter(config)) {
        }

        try (var stream = Files.list(tempDir)) {
            assertEquals(0, stream.count());
        }
    }
}