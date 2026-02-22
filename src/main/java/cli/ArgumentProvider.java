package cli;

import config.AppConfig;
import model.StatisticMode;
import model.SupportedFlag;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class ArgumentProvider {

    public static AppConfig provide(String[] args) {
        boolean append = false;
        StatisticMode statisticMode = StatisticMode.NONE;
        String outputPath = ".";
        String prefix = "";
        List<String> inputFiles = new ArrayList<>();

        int i = 0;
        while (i < args.length) {
            SupportedFlag flag = SupportedFlag.from(args[i]);
            if (flag == null) {
                if (args[i].startsWith("-")) {
                    throw new IllegalArgumentException("Указан неизвестный флаг: " + args[i]);
                }

                Path path = Path.of(args[i]);
                String name = path.getFileName().toString();
                if (!name.toLowerCase().endsWith(".txt")) {
                    throw new IllegalArgumentException("Поддерживаются только .txt файлы");
                }

                inputFiles.add(args[i]);
                i++;
                continue;
            }

            switch (flag) {
                case OUTPUT_PATH -> {
                    String next = requireValue(args, i, flag.value());

                    Path output = Path.of(next);
                    if (Files.exists(output) && !Files.isDirectory(output)) {
                        throw new IllegalArgumentException("Путь вывода должен быть директорией");
                    }

                    if (!outputPath.equals(".")) {
                        throw new IllegalArgumentException("Дублированный флаг -o");
                    }

                    outputPath = next;
                    i++;

                }
                case PREFIX -> {
                    String next = requireValue(args, i, flag.value());

                    if (!prefix.isEmpty()) {
                        throw new IllegalArgumentException("Дублированный флаг -p");
                    }

                    prefix = next;
                    i++;

                }
                case APPEND -> {
                    if (append) {
                        throw new IllegalArgumentException("Дублированный флаг -a");
                    } else {
                        append = true;
                    }
                }
                case SHORT_STAT -> {
                    if (statisticMode == StatisticMode.SHORT) {
                        throw new IllegalArgumentException("Дублированный флаг -s");
                    } else if (statisticMode == StatisticMode.FULL) {
                        throw new IllegalArgumentException("Указаны взаимоисключающие флаги -s и -f");
                    } else {
                        statisticMode = StatisticMode.SHORT;
                    }
                }
                case FULL_STAT -> {
                    if (statisticMode == StatisticMode.FULL) {
                        throw new IllegalArgumentException("Дублированный флаг -f");
                    } else if (statisticMode == StatisticMode.SHORT) {
                        throw new IllegalArgumentException("Указаны взаимоисключающие флаги -s и -f");
                    } else {
                        statisticMode = StatisticMode.FULL;
                    }
                }
            }
            i++;
        }

        if (inputFiles.isEmpty()) {
            throw new IllegalArgumentException("Не указаны входные файлы");
        }
        return new AppConfig(append, statisticMode, outputPath, prefix, inputFiles);
    }

    private static String requireValue(String[] args, int index, String flagName) {
        if (index + 1 >= args.length) {
            throw new IllegalArgumentException("Не указано значение после " + flagName);
        }

        String next = args[index + 1];
        if (SupportedFlag.from(next) != null) {
            throw new IllegalArgumentException("Не указано значение после " + flagName);
        }

        return next;
    }
}
