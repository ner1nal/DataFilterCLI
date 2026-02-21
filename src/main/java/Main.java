import config.AppConfig;
import config.ArgumentsParser;
import processing.DataProcessor;

import java.io.IOException;

public class Main {
    public static void main(String[] args) {
        try {
            AppConfig config = ArgumentsParser.parse(args);
            DataProcessor processor = new DataProcessor();
            processor.process(config);
        } catch (IllegalArgumentException e) {
            System.err.println("Ошибка аргументов: " + e.getMessage());
            System.exit(1);
        } catch (IOException ex) {
            System.err.println(ex.getMessage());
            System.exit(1);
        }
    }
}
