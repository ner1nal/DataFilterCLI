import java.util.List;

public class AppConfig {
    private final boolean append;
    private final StatisticsMode statisticsMode;
    private final String outputPath;
    private final String prefix;
    private final List<String> inputFiles;

    public AppConfig(boolean append, StatisticsMode statisticsMode, String outputPath,
                     String prefix, List<String> inputFiles) {
        this.append = append;
        this.statisticsMode = statisticsMode;
        this.outputPath = outputPath;
        this.prefix = prefix;
        this.inputFiles = List.copyOf(inputFiles);
    }

    public boolean isAppend() {
        return append;
    }

    public StatisticsMode getStatisticsMode() {
        return statisticsMode;
    }

    public String getOutputPath() {
        return outputPath;
    }

    public String getPrefix() {
        return prefix;
    }

    public List<String> getInputFiles() {
        return inputFiles;
    }
}
