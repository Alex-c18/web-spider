package coursework.common;
import java.nio.file.Path;
/** Проверка относительных путей против path traversal. */
public final class PathUtils {
    private PathUtils() {}
    public static String normalizeRelativePath(String value) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException("Путь не должен быть пустым.");
        String s = value.trim().replace('\\', '/');
        if (s.startsWith("/") || s.matches("^[A-Za-z]:.*") || s.indexOf('\0') >= 0 || s.contains(":"))
            throw new IllegalArgumentException("Разрешены только относительные пути.");
        Path p = Path.of(s).normalize();
        if (p.isAbsolute() || p.startsWith("..") || p.toString().isBlank() || p.toString().equals("."))
            throw new IllegalArgumentException("Недопустимый путь: " + value);
        return p.toString().replace('\\', '/');
    }
}
