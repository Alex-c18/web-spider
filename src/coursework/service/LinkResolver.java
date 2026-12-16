package coursework.service;
import coursework.common.PathUtils;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Optional;
/** Преобразует относительную ссылку в безопасный путь внутри корня сайта. */
public final class LinkResolver {
    public Optional<String> resolve(String currentPath, String raw) {
        if (raw == null || raw.isBlank()) return Optional.empty();
        String value = raw.trim().replace("&amp;", "&");
        String lower = value.toLowerCase();
        if (lower.startsWith("data:") || lower.startsWith("javascript:") || lower.startsWith("mailto:")
                || lower.startsWith("tel:") || lower.startsWith("blob:") || value.startsWith("#"))
            return Optional.empty();
        try {
            URI link = new URI(value.replace(" ", "%20"));
            if (link.isAbsolute() || link.getRawAuthority() != null
                    || link.getRawPath() == null || link.getRawPath().isBlank()) return Optional.empty();
            URI base = new URI(null, null, "/" + currentPath, null);
            URI resolved = base.resolve(link).normalize();
            String path = resolved.getPath();
            if (path == null || !path.startsWith("/")) return Optional.empty();
            return Optional.of(PathUtils.normalizeRelativePath(path.substring(1)));
        } catch (URISyntaxException | IllegalArgumentException ex) {
            return Optional.empty();
        }
    }
}
