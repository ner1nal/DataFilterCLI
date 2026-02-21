package io;

import config.AppConfig;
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


public class ResultWriter implements AutoCloseable {
    private BufferedWriter integerWriter;
    private BufferedWriter floatWriter;
    private BufferedWriter stringWriter;

    private final AppConfig config;

    public ResultWriter(AppConfig config) {
        this.config = config;
    }

    public void write(DetectionResult result, String originalLine) throws IOException {
        switch (result.type()) {
            case INTEGER -> {
                if (integerWriter == null) {
                    integerWriter = createWriter("integers.txt");
                }
                integerWriter.write(originalLine);
                integerWriter.newLine();
            }
            case FLOAT -> {
                if (floatWriter == null) {
                    floatWriter = createWriter("floats.txt");
                }
                floatWriter.write(originalLine);
                floatWriter.newLine();
            }
            case STRING -> {
                if (stringWriter == null) {
                    stringWriter = createWriter("strings.txt");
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
