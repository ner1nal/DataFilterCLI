package processing.concurrent;

import processing.DataProcessor;
import processing.FileProcessingResult;

import java.util.concurrent.Callable;

public record FileTask(DataProcessor processor, String fileName, int index) implements Callable<FileProcessingResult> {

    @Override
    public FileProcessingResult call() {
        return processor.processSingleFile(fileName, index);
    }
}
