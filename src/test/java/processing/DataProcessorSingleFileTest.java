package processing;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import processing.stats.StatisticSnapshot;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DataProcessorSingleFileTest {

    @TempDir
    Path tempDir;

    @Test
    void shouldProcessFileSuccessfully() throws IOException {
        Path file = tempDir.resolve("input.txt");
        Files.write(file, List.of(
                "10",
                "2.5",
                "text"
        ));

        DataProcessor processor = new DataProcessor();
        FileProcessingResult result = processor.processSingleFile(file.toString(), 3);

        assertAll(
                () -> assertFalse(result.failed()),
                () -> assertEquals(3, result.fileIndex()),
                () -> assertEquals(3, result.lines().size()),
                () -> assertNotNull(result.snapshot())
        );

        StatisticSnapshot snapshot = result.snapshot();

        assertAll(
                () -> assertEquals(1, snapshot.intCount()),
                () -> assertEquals(1, snapshot.floatCount()),
                () -> assertEquals(1, snapshot.stringCount())
        );
    }

    @Test
    void shouldReturnFailedWhenFileDoesNotExist() {
        DataProcessor processor = new DataProcessor();

        FileProcessingResult result =
                processor.processSingleFile("non_existing.txt", 1);

        assertAll(
                () -> assertTrue(result.failed()),
                () -> assertEquals(1, result.fileIndex()),
                () -> assertTrue(result.lines().isEmpty()),
                () -> assertNull(result.snapshot())
        );
    }

    @Test
    void shouldHandleEmptyFile() throws IOException {
        Path file = tempDir.resolve("empty.txt");
        Files.createFile(file);

        DataProcessor processor = new DataProcessor();
        FileProcessingResult result =
                processor.processSingleFile(file.toString(), 0);

        assertAll(
                () -> assertFalse(result.failed()),
                () -> assertTrue(result.lines().isEmpty()),
                () -> assertNotNull(result.snapshot())
        );

        StatisticSnapshot snapshot = result.snapshot();

        assertAll(
                () -> assertEquals(0, snapshot.intCount()),
                () -> assertEquals(0, snapshot.floatCount()),
                () -> assertEquals(0, snapshot.stringCount())
        );
    }
}