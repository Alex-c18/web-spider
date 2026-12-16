package coursework.server;
import coursework.common.PathUtils;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
/** Читает исходные файлы и безопасно сохраняет принятые ресурсы. */
public final class FileStorageService {
    private final Path sourceRoot;
    private final Path uploadRoot;

    public FileStorageService(Path source, Path uploads) throws IOException {
        Files.createDirectories(source);
        Files.createDirectories(uploads);
        sourceRoot = source.toRealPath();
        uploadRoot = uploads.toRealPath();
    }

    public byte[] readSourceFile(String relative) throws IOException {
        String safe = PathUtils.normalizeRelativePath(relative);
        Path candidate = sourceRoot.resolve(safe).normalize();
        if (!candidate.startsWith(sourceRoot) || !Files.exists(candidate))
            throw new IOException("Файл не найден: " + safe);
        Path real = candidate.toRealPath();
        if (!real.startsWith(sourceRoot) || !Files.isRegularFile(real))
            throw new IOException("Недопустимый файл: " + safe);
        if (Files.size(real) > 10L * 1024 * 1024)
            throw new IOException("Файл превышает ограничение 10 МБ.");
        return Files.readAllBytes(real);
    }

    public void saveUploadedFile(String relative, byte[] data) throws IOException {
        String safe = PathUtils.normalizeRelativePath(relative);
        Path target = uploadRoot.resolve(safe).normalize();
        if (!target.startsWith(uploadRoot)) throw new IOException("Выход за пределы хранилища.");
        Path parent = target.getParent();
        if (parent == null) throw new IOException("Некорректный путь.");
        Files.createDirectories(parent);
        Path realParent = parent.toRealPath();
        if (!realParent.startsWith(uploadRoot)) throw new IOException("Недопустимая директория.");
        if (Files.isSymbolicLink(target)) throw new IOException("Символические ссылки запрещены.");

        Path temp = Files.createTempFile(realParent, ".upload-", ".tmp");
        try {
            Files.write(temp, data);
            try {
                Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (IOException ex) {
                Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temp);
        }
    }
}
