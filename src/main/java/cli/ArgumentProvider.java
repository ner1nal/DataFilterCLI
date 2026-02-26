package cli;

import common.ErrorMessages;
import config.AppConfig;
import model.StatisticMode;
import model.SupportedFlag;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class ArgumentProvider {

    private final static String TXT_FILE_EXTENSION = ".txt";
    private final static String FLAG_PREFIX = "-";

    public static AppConfig provide(String[] args) {
        boolean append = false;
        StatisticMode statisticMode = StatisticMode.NONE;
        String outputPath = ".";
        String prefix = "";
        List<String> inputFiles = new ArrayList<>();

        boolean outputPathSpecified = false;
        boolean prefixSpecified = false;

        int i = 0;
        while (i < args.length) {
            SupportedFlag flag = SupportedFlag.from(args[i]);

            if (flag == null) {
                if (args[i].startsWith(FLAG_PREFIX)) {
                    throw new IllegalArgumentException(String.format(ErrorMessages.UNKNOWN_FLAG, args[i]));
                }
                validateTxtFile(args[i]);
                inputFiles.add(args[i]);
                i++;
                continue;
            }

            switch (flag) {
                case OUTPUT_PATH -> {
                    if (outputPathSpecified) {
                        throw new IllegalArgumentException(
                                String.format(ErrorMessages.DUPLICATE_FLAGS_USED, SupportedFlag.OUTPUT_PATH.value()));
                    }

                    String next = requireValue(args, i, flag.value());

                    Path output = Path.of(next);
                    if (Files.exists(output) && !Files.isDirectory(output)) {
                        throw new IllegalArgumentException(ErrorMessages.OUTPUT_PATH_MUST_BE_DIRECTORY);
                    }

                    outputPath = next;
                    outputPathSpecified = true;
                    i++;
                }
                case PREFIX -> {
                    if (prefixSpecified) {
                        throw new IllegalArgumentException(
                                String.format(ErrorMessages.DUPLICATE_FLAGS_USED, SupportedFlag.PREFIX.value()));
                    }

                    prefix = requireValue(args, i, flag.value());
                    prefixSpecified = true;
                    i++;

                }
                case APPEND -> {
                    if (append) {
                        throw new IllegalArgumentException(
                                String.format(ErrorMessages.DUPLICATE_FLAGS_USED, SupportedFlag.APPEND.value()));
                    } else {
                        append = true;
                    }
                }
                case SHORT_STAT -> {
                    if (statisticMode == StatisticMode.SHORT) {
                        throw new IllegalArgumentException(
                                String.format(ErrorMessages.DUPLICATE_FLAGS_USED, SupportedFlag.SHORT_STAT.value()));
                    } else if (statisticMode == StatisticMode.FULL) {
                        throw new IllegalArgumentException(ErrorMessages.MUTUALLY_EXCLUSIVE_FLAGS);
                    } else {
                        statisticMode = StatisticMode.SHORT;
                    }
                }
                case FULL_STAT -> {
                    if (statisticMode == StatisticMode.FULL) {
                        throw new IllegalArgumentException(
                                String.format(ErrorMessages.DUPLICATE_FLAGS_USED, SupportedFlag.FULL_STAT.value()));
                    } else if (statisticMode == StatisticMode.SHORT) {
                        throw new IllegalArgumentException(ErrorMessages.MUTUALLY_EXCLUSIVE_FLAGS);
                    } else {
                        statisticMode = StatisticMode.FULL;
                    }
                }
                case EXPLICIT_FILE -> {
                    String next = requireValue(args, i, flag.value());
                    validateTxtFile(next);
                    inputFiles.add(next);
                    i++;
                }
            }
            i++;
        }

        if (inputFiles.isEmpty()) {
            throw new IllegalArgumentException(ErrorMessages.MISSING_INPUT_FILES);
        }
        return new AppConfig(append, statisticMode, outputPath, prefix, inputFiles);
    }

    private static void validateTxtFile(String filename) {
        Path path = Path.of(filename);
        String name = path.getFileName().toString();
        if (!name.toLowerCase().endsWith(TXT_FILE_EXTENSION)) {
            throw new IllegalArgumentException(ErrorMessages.ONLY_TXT_FILES_SUPPORTED);
        }
    }

    private static String requireValue(String[] args, int index, String flagName) {
        if (index + 1 >= args.length) {
            throw new IllegalArgumentException(String.format(ErrorMessages.NO_VALUE_SPECIFIED_AFTER_FLAG, flagName));
        }

        String next = args[index + 1];
        if (SupportedFlag.from(next) != null) {
            throw new IllegalArgumentException(String.format(ErrorMessages.NO_VALUE_SPECIFIED_AFTER_FLAG, flagName));
        }

        return next;
    }
}
