package common;

public final class ErrorMessages {
    private ErrorMessages() {
    }

    public static final String ARGUMENTS_ERROR = "Ошибка аргументов: %s";
    public static final String UNKNOWN_FLAG = "Указан неизвестный флаг: %s";
    public static final String ONLY_TXT_FILES_SUPPORTED = "Поддерживаются только .txt файлы";
    public static final String OUTPUT_PATH_MUST_BE_DIRECTORY = "Путь вывода должен быть директорией";
    public static final String DUPLICATE_FLAGS_USED = "Дублированный флаг %s";
    public static final String MUTUALLY_EXCLUSIVE_FLAGS = "Указаны взаимоисключающие флаги -s и -f";
    public static final String MISSING_INPUT_FILES = "Не указаны входные файлы";
    public static final String NO_VALUE_SPECIFIED_AFTER_FLAG = "Не указано значение после %s";
    public static final String INVALID_DETECTION_RESULT_STATE = "Недопустимое состояние DetectionResult";
    public static final String FILE_READ_ERROR = "Ошибка чтения файла: %s%n";
    public static final String OUTPUT_WRITE_ERROR = "Ошибка записи результата: %s";
    public static final String TASK_EXECUTION_ERROR = "Ошибка выполнения задачи: %s%n";
    public static final String EXECUTION_INTERRUPTED = "Выполнение прервано";
}
