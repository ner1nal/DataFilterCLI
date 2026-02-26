package model;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public enum SupportedFlag {
    OUTPUT_PATH("-o"),
    PREFIX("-p"),
    APPEND("-a"),
    SHORT_STAT("-s"),
    FULL_STAT("-f"),
    EXPLICIT_FILE("--");

    private final String value;

    public String value() {
        return value;
    }

    public static SupportedFlag from(String arg) {
        for (SupportedFlag flag : values()) {
            if (flag.value.equals(arg)) {
                return flag;
            }
        }
        return null;
    }
}
