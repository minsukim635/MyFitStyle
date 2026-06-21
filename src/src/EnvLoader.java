import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class EnvLoader {

    private static final String ENV_FILE_NAME = AppFiles.ENV_FILE;
    private static final Map<String, String> values = new HashMap<>();
    private static boolean loaded = false;

    private EnvLoader() {
    }

    public static String get(String key) {
        if (!loaded) {
            load();
        }

        String value = values.get(key);

        if (value == null || value.isBlank()) {
            throw new IllegalStateException(
                    ".env 파일에 " + key + " 값이 설정되지 않았습니다.");
        }

        return value;
    }

    private static void load() {
        Path envPath = Path.of(ENV_FILE_NAME);

        if (!Files.exists(envPath)) {
            throw new IllegalStateException(
                    "프로젝트 최상위 폴더에서 .env 파일을 찾을 수 없습니다.\n" +
                            "현재 실행 위치: " + Path.of("").toAbsolutePath());
        }

        try {
            List<String> lines = Files.readAllLines(
                    envPath,
                    StandardCharsets.UTF_8);

            for (String line : lines) {
                String trimmedLine = line.trim();

                if (trimmedLine.isEmpty() || trimmedLine.startsWith("#")) {
                    continue;
                }

                int equalsIndex = trimmedLine.indexOf('=');

                if (equalsIndex <= 0) {
                    continue;
                }

                String key = trimmedLine
                        .substring(0, equalsIndex)
                        .trim();

                String value = trimmedLine
                        .substring(equalsIndex + 1)
                        .trim();

                value = removeQuotes(value);

                values.put(key, value);
            }

            loaded = true;

        } catch (IOException e) {
            throw new IllegalStateException(
                    ".env 파일을 읽는 중 오류가 발생했습니다.",
                    e);
        }
    }

    private static String removeQuotes(String value) {
        if (value.length() >= 2) {
            boolean doubleQuoted = value.startsWith("\"") && value.endsWith("\"");

            boolean singleQuoted = value.startsWith("'") && value.endsWith("'");

            if (doubleQuoted || singleQuoted) {
                return value.substring(1, value.length() - 1);
            }
        }

        return value;
    }
}