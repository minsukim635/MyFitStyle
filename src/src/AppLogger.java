import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public final class AppLogger {
    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private AppLogger() {
    }

    public static void info(String message) {
        log("INFO", message, null);
    }

    public static void warn(String message) {
        log("WARN", message, null);
    }

    public static void error(String message) {
        log("ERROR", message, null);
    }

    public static void error(String message, Throwable throwable) {
        log("ERROR", message, throwable);
    }

    private static void log(String level, String message, Throwable throwable) {
        String safeMessage = message == null ? "" : message;
        String output = String.format(
                "[%s] [%s] %s",
                LocalDateTime.now().format(FORMATTER),
                level,
                safeMessage);

        if ("ERROR".equals(level)) {
            System.err.println(output);
        } else {
            System.out.println(output);
        }

        if (throwable != null) {
            throwable.printStackTrace(System.err);
        }
    }
}
