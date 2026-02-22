package io;

import config.AppConfig;
import lombok.RequiredArgsConstructor;
import model.DetectionResult;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import static java.nio.file.StandardOpenOption.CREATE;
import static java.nio.file.StandardOpenOption.APPEND;
import static java.nio.file.StandardOpenOption.WRITE;
import static java.nio.file.StandardOpenOption.TRUNCATE_EXISTING;


@RequiredArgsConstructor
public class ResultWriter implements AutoCloseable {
    private BufferedWriter integerWriter;
    private BufferedWriter floatWriter;
    private BufferedWriter stringWriter;

    private final static String INT_FILE_NAME = "integers.txt";
    private final static String FLOAT_FILE_NAME = "floats.txt";
    private final static String STRING_FILE_NAME = "strings.txt";

    private final AppConfig config;

    public void write(DetectionResult result, String originalLine) throws IOException {
        switch (result.type()) {
            case INTEGER -> {
                if (integerWriter == null) {
                    integerWriter = createWriter(INT_FILE_NAME);
                }
                integerWriter.write(originalLine);
                integerWriter.newLine();
            }
            case FLOAT -> {
                if (floatWriter == null) {
                    floatWriter = createWriter(FLOAT_FILE_NAME);
                }
                floatWriter.write(originalLine);
                floatWriter.newLine();
            }
            case STRING -> {
                if (stringWriter == null) {
                    stringWriter = createWriter(STRING_FILE_NAME);
                }
                stringWriter.write(originalLine);
                stringWriter.newLine();
            }
        }
    }

    private BufferedWriter createWriter(String filename) throws IOException {
        Path path = Paths.get(config.outputPath(), config.prefix() + filename);
        Path parent = path.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        if (config.append()) {
            return Files.newBufferedWriter(path, CREATE, APPEND);
        } else {
            return Files.newBufferedWriter(path, CREATE, TRUNCATE_EXISTING, WRITE);
        }
    }

    @Override
    public void close() throws IOException {
        if (integerWriter != null) {
            integerWriter.close();
        }
        if (floatWriter != null) {
            floatWriter.close();
        }
        if (stringWriter != null) {
            stringWriter.close();
        }
    }
}
