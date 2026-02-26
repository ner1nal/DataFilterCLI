package cli;

import config.AppConfig;
import model.StatisticMode;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ArgumentProviderTest {
    @Nested
    class ValidArguments {
        @TempDir
        Path tempDir;

        @Test
        public void shouldReturnDefaultConfigWhenOnlyInputFileProvided() {
            String file = "file.txt";
            String[] args = {file};

            AppConfig config = ArgumentProvider.provide(args);

            assertAll(
                    () -> assertEquals(".", config.outputPath()),
                    () -> assertEquals("", config.prefix()),
                    () -> assertFalse(config.append()),
                    () -> assertEquals(StatisticMode.NONE, config.statisticMode()),
                    () -> assertEquals(List.of(file), config.inputFiles())
            );
        }

        @Test
        public void shouldAddFileToConfigWhenExplicitFileFlagAndFileProvided() {
            String file = "file.txt";
            String[] args = {"--", file};

            AppConfig config = ArgumentProvider.provide(args);

            assertEquals(List.of(file), config.inputFiles());
        }

        @Test
        void shouldTreatDashPrefixedNameAsFileAfterExplicitFlag() {
            String[] args = {"--", "-file.txt"};

            AppConfig config = ArgumentProvider.provide(args);

            assertEquals(List.of("-file.txt"), config.inputFiles());
        }

        @Test
        void shouldEnableAppendMode() {
            String[] args = {"-a", "file.txt"};

            AppConfig config = ArgumentProvider.provide(args);

            assertTrue(config.append());
        }

        @Test
        void shouldSetShortStatisticMode() {
            String[] args = {"-s", "file.txt"};

            AppConfig config = ArgumentProvider.provide(args);

            assertEquals(StatisticMode.SHORT, config.statisticMode());
        }

        @Test
        void shouldSetFullStatisticMode() {
            String[] args = {"-f", "file.txt"};

            AppConfig config = ArgumentProvider.provide(args);

            assertEquals(StatisticMode.FULL, config.statisticMode());
        }


        @Test
        void shouldSetPrefix() {
            String[] args = {"-p", "pre_", "file.txt"};

            AppConfig config = ArgumentProvider.provide(args);

            assertEquals("pre_", config.prefix());
        }

        @Test
        void shouldAcceptNonExistingDirectoryAsOutputPath() {
            Path newDir = tempDir.resolve("newDir");

            String[] args = {"-o", newDir.toString(), "file.txt"};

            AppConfig config = ArgumentProvider.provide(args);

            assertEquals(newDir.toString(), config.outputPath());
        }

        @Test
        void shouldParseAllFlagsTogether() {
            String[] args = {"-a", "-s", "-p", "pre_", "-o", "out", "file.txt"};

            AppConfig config = ArgumentProvider.provide(args);

            assertAll(
                    () -> assertTrue(config.append()),
                    () -> assertEquals(StatisticMode.SHORT, config.statisticMode()),
                    () -> assertEquals("pre_", config.prefix()),
                    () -> assertEquals("out", config.outputPath()),
                    () -> assertEquals(List.of("file.txt"), config.inputFiles())
            );
        }
    }

    @Nested
    class InvalidArguments {
        @TempDir
        Path tempDir;

        @ParameterizedTest
        @ValueSource(strings = {"-o", "-p", "--"})
        public void shouldThrowWhenNoValueAfterFlag(String flag) {
            String[] args = {flag};

            IllegalArgumentException ex = assertThrows(
                    IllegalArgumentException.class,
                    () -> ArgumentProvider.provide(args)
            );

            assertTrue(ex.getMessage().contains("Не указано значение после"));
        }

        @ParameterizedTest
        @ValueSource(strings = {"-o", "-p"})
        public void shouldThrowWhenValueIsAnotherFlag(String flag) {
            String anotherFlag = "-s";
            String[] args = {flag, anotherFlag};

            IllegalArgumentException ex = assertThrows(
                    IllegalArgumentException.class,
                    () -> ArgumentProvider.provide(args)
            );

            assertTrue(ex.getMessage().contains("Не указано значение после"));
        }

        @Test
        public void shouldThrowWhenNotTxtFile() {
            String file1 = "file1.csv";
            String file2 = "file2";
            String[] args1 = {file1};
            String[] args2 = {file2};

            IllegalArgumentException ex1;
            IllegalArgumentException ex2;
            ex1 = assertThrows(IllegalArgumentException.class, () -> ArgumentProvider.provide(args1));
            ex2 = assertThrows(IllegalArgumentException.class, () -> ArgumentProvider.provide(args2));

            assertAll(
                    () -> assertTrue(ex1.getMessage().contains("только .txt")),
                    () -> assertTrue(ex2.getMessage().contains("только .txt"))
            );
        }

        @Test
        void shouldThrowWhenDashPrefixedFileWithoutExplicitFlag() {
            String[] args = {"-file.txt"};

            assertThrows(
                    IllegalArgumentException.class,
                    () -> ArgumentProvider.provide(args)
            );
        }

        @Test
        public void shouldThrowWhenUnknownFlag() {
            IllegalArgumentException ex =
                    assertThrows(IllegalArgumentException.class,
                            () -> ArgumentProvider.provide(new String[]{"-unknwn"}));

            assertTrue(ex.getMessage().contains("неизвестный флаг"));
        }

        @ParameterizedTest
        @ValueSource(strings = {"-o", "-p"})
        void shouldThrowWhenDuplicateFlagWithValue(String flag) {
            String[] args = {flag, "value", flag, "value2"};

            IllegalArgumentException ex = assertThrows(
                    IllegalArgumentException.class,
                    () -> ArgumentProvider.provide(args)
            );

            assertTrue(ex.getMessage().contains("Дублированный"));
        }

        @ParameterizedTest
        @ValueSource(strings = {"-a", "-s", "-f"})
        void shouldThrowWhenDuplicateFlagWithoutValue(String flag) {
            String[] args = {flag, flag, "file.txt"};

            IllegalArgumentException ex = assertThrows(
                    IllegalArgumentException.class,
                    () -> ArgumentProvider.provide(args)
            );

            assertTrue(ex.getMessage().contains("Дублированный"));
        }

        @Test
        public void shouldThrowWhenMutuallyExclusiveFlagsProvidedInOrder() {
            String[] args = {"-s", "-f", "file.txt"};

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> ArgumentProvider.provide(args));
            assertTrue(ex.getMessage().contains("взаимоисключающие"));
        }

        @Test
        public void shouldThrowWhenMutuallyExclusiveFlagsProvidedInReverseOrder() {
            String[] args = {"-f", "-s", "file.txt"};

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> ArgumentProvider.provide(args));
            assertTrue(ex.getMessage().contains("взаимоисключающие"));
        }

        @Test
        public void shouldThrowWhenOutputPathIsFile() throws IOException {
            Path file = Files.createFile(tempDir.resolve("test.txt"));

            String[] args = {"-o", file.toString(), "file.txt"};

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> ArgumentProvider.provide(args));
            assertTrue(ex.getMessage().contains("должен быть директорией"));
        }

        @Test
        public void shouldThrowWhenNoInputFiles() {
            String[] args = {"-s", "-a"};

            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> ArgumentProvider.provide(args));

            assertTrue(ex.getMessage().contains("Не указаны входные файлы"));
        }

        @Test
        void shouldThrowWhenArgsArrayIsEmpty() {
            IllegalArgumentException ex = assertThrows(
                    IllegalArgumentException.class,
                    () -> ArgumentProvider.provide(new String[]{})
            );

            assertTrue(ex.getMessage().contains("Не указаны входные файлы"));
        }
    }
}
