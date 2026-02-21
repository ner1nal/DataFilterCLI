package config;

import model.StatisticMode;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class ArgumentsParser {
    private final static Set<String> SUPPORTED_FLAGS = Set.of("-o", "-p", "-a", "-s", "-f");


    public static AppConfig parse(String[] args) {
        boolean append = false;
        StatisticMode statisticMode = StatisticMode.NONE;
        String outputPath = ".";
        String prefix = "";
        List<String> inputFiles = new ArrayList<>();

        int i = 0;
        while (i < args.length) {
            switch (args[i]) {
                case "-o" -> {
                    if (i + 1 >= args.length) {
                        throw new IllegalArgumentException("Не указан путь после -o");
                    } else {
                        Path output = Path.of(args[i + 1]);
                        if (Files.exists(output) && !Files.isDirectory(output)) {
                            throw new IllegalArgumentException("Путь вывода должен быть директорией");
                        }
                        if (args[i + 1].equals("-o") || !outputPath.equals(".")) {
                            throw new IllegalArgumentException("Дублированный флаг -o");
                        } else if (SUPPORTED_FLAGS.contains(args[i + 1])) {
                            throw new IllegalArgumentException("Не указан путь после -o");
                        } else {
                            outputPath = args[i + 1];
                            i++;
                        }
                    }
                }
                case "-p" -> {
                    if (i + 1 >= args.length) {
                        throw new IllegalArgumentException("Не указан префикс после -p");
                    } else {
                        if (args[i + 1].equals("-p") || !outputPath.equals(".")) {
                            throw new IllegalArgumentException("Дублированный флаг -p");
                        } else if (SUPPORTED_FLAGS.contains(args[i + 1])) {
                            throw new IllegalArgumentException("Не указан префикс после -p");
                        } else {
                            prefix = args[i + 1];
                            i++;
                        }
                    }
                }
                case "-a" -> {
                    if (append) {
                        throw new IllegalArgumentException("Дублированный флаг -a");
                    } else {
                        append = true;
                    }
                }
                case "-s" -> {
                    if (statisticMode == StatisticMode.SHORT) {
                        throw new IllegalArgumentException("Дублированный флаг -s");
                    } else if (statisticMode == StatisticMode.FULL) {
                        throw new IllegalArgumentException("Указаны взаимоисключающие флаги -s и -f");
                    } else {
                        statisticMode = StatisticMode.SHORT;
                    }
                }
                case "-f" -> {
                    if (statisticMode == StatisticMode.FULL) {
                        throw new IllegalArgumentException("Дублированный флаг -f");
                    } else if (statisticMode == StatisticMode.SHORT) {
                        throw new IllegalArgumentException("Указаны взаимоисключающие флаги -s и -f");
                    } else {
                        statisticMode = StatisticMode.FULL;
                    }
                }
                default -> {
                    if (args[i].startsWith("-")) {
                        throw new IllegalArgumentException("Указан неизвестный флаг: " + args[i]);
                    }
                    inputFiles.add(args[i]);
                }
            }
            i++;
        }

        if (inputFiles.isEmpty()) {
            throw new IllegalArgumentException("Не указаны входные файлы");
        }
        return new AppConfig(append, statisticMode, outputPath, prefix, inputFiles);
    }
}
