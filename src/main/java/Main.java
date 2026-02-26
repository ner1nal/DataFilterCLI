import cli.ArgumentProvider;
import common.ErrorMessages;
import config.AppConfig;
import processing.DataProcessor;

import java.io.IOException;

public class Main {
    public static void main(String[] args) {
        try {
            AppConfig config = ArgumentProvider.provide(args);
            DataProcessor processor = new DataProcessor();
            processor.process(config);
            System.out.println("Работа программы завершена");
        } catch (IllegalArgumentException e) {
            System.err.printf(ErrorMessages.ARGUMENTS_ERROR, e.getMessage());
            System.exit(1);
        } catch (IOException ex) {
            System.err.println(ex.getMessage());
            System.exit(1);
        }
    }
}
