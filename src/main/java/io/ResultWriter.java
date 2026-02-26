package io;

import config.AppConfig;
import lombok.RequiredArgsConstructor;
import processing.LineEntry;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import static java.nio.file.StandardOpenOption.*;


@RequiredArgsConstructor
public class ResultWriter implements AutoCloseable {
    private BufferedWriter integerWriter;
    private BufferedWriter floatWriter;
    private BufferedWriter stringWriter;

    private final static String INT_FILE_NAME = "integers.txt";
    private final static String FLOAT_FILE_NAME = "floats.txt";
    private final static String STRING_FILE_NAME = "strings.txt";

    private final AppConfig config;

    public void write(LineEntry entry) throws IOException {
        switch (entry.result().type()) {
            case INTEGER -> {
                if (integerWriter == null) {
                    integerWriter = createWriter(INT_FILE_NAME);
                }
                integerWriter.write(entry.originalLine());
                integerWriter.newLine();
            }
            case FLOAT -> {
                if (floatWriter == null) {
                    floatWriter = createWriter(FLOAT_FILE_NAME);
                }
                floatWriter.write(entry.originalLine());
                floatWriter.newLine();
            }
            case STRING -> {
                if (stringWriter == null) {
                    stringWriter = createWriter(STRING_FILE_NAME);
                }
                stringWriter.write(entry.originalLine());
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
