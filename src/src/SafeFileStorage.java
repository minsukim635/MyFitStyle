import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.Properties;

/**
 * 저장 파일이 쓰기 도중 손상되지 않도록 임시 파일과 백업 파일을 이용한다.
 */
public final class SafeFileStorage {
    private static final String TEMP_SUFFIX = ".tmp";
    private static final String BACKUP_SUFFIX = ".bak";

    private SafeFileStorage() {
    }

    @FunctionalInterface
    public interface WriterAction {
        void write(BufferedWriter writer) throws IOException;
    }

    public static void writeTextAtomically(String fileName, WriterAction action) throws IOException {
        Path target = Path.of(fileName).toAbsolutePath();
        Path parent = target.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }

        Path temp = Path.of(target.toString() + TEMP_SUFFIX);
        Path backup = Path.of(target.toString() + BACKUP_SUFFIX);

        try {
            try (BufferedWriter writer = Files.newBufferedWriter(
                    temp,
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING,
                    StandardOpenOption.WRITE)) {
                action.write(writer);
            }

            replaceTarget(target, temp, backup);
        } finally {
            Files.deleteIfExists(temp);
        }
    }

    public static void writePropertiesAtomically(
            String fileName,
            Properties properties,
            String comment) throws IOException {

        Path target = Path.of(fileName).toAbsolutePath();
        Path parent = target.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }

        Path temp = Path.of(target.toString() + TEMP_SUFFIX);
        Path backup = Path.of(target.toString() + BACKUP_SUFFIX);

        try {
            try (OutputStream output = Files.newOutputStream(
                    temp,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING,
                    StandardOpenOption.WRITE)) {
                properties.store(output, comment);
            }

            replaceTarget(target, temp, backup);
        } finally {
            Files.deleteIfExists(temp);
        }
    }

    public static File findReadableFile(String fileName) {
        File primary = new File(fileName);
        if (primary.isFile()) {
            return primary;
        }

        File backup = new File(fileName + BACKUP_SUFFIX);
        if (backup.isFile()) {
            AppLogger.info("기본 저장 파일이 없어 백업 파일을 사용합니다: " + backup.getName());
            return backup;
        }

        return primary;
    }

    public static File getBackupFile(String fileName) {
        return new File(fileName + BACKUP_SUFFIX);
    }

    private static void replaceTarget(Path target, Path temp, Path backup) throws IOException {
        if (Files.exists(target)) {
            Files.copy(target, backup, StandardCopyOption.REPLACE_EXISTING);
        }

        try {
            Files.move(
                    temp,
                    target,
                    StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
        }
    }
}
