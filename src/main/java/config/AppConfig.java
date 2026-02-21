package config;

import model.StatisticMode;

import java.util.List;

public record AppConfig(
        boolean append,
        StatisticMode statisticMode,
        String outputPath,
        String prefix,
        List<String> inputFiles) {
    public AppConfig {
        inputFiles = List.copyOf(inputFiles);
    }
}
