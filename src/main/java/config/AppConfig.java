package config;

import model.StatisticsMode;

import java.util.List;

public record AppConfig(boolean append, StatisticsMode statisticsMode, String outputPath,
                        String prefix, List<String> inputFiles) {
    public AppConfig {
        inputFiles = List.copyOf(inputFiles);
    }
}
