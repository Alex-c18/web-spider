package coursework.service;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
/** Извлекает url(...) и @import из CSS. */
public final class CssParserService {
    private static final Pattern URL = Pattern.compile("url\\(\\s*(['\"]?)(.*?)\\1\\s*\\)", Pattern.CASE_INSENSITIVE);
    private static final Pattern IMPORT = Pattern.compile("@import\\s+(['\"])(.*?)\\1", Pattern.CASE_INSENSITIVE);
    public List<String> extractLinks(byte[] bytes) {
        String css = new String(bytes, StandardCharsets.UTF_8);
        Set<String> links = new LinkedHashSet<>();
        Matcher m = URL.matcher(css);
        while (m.find()) if (!m.group(2).isBlank()) links.add(m.group(2).trim());
        m = IMPORT.matcher(css);
        while (m.find()) if (!m.group(2).isBlank()) links.add(m.group(2).trim());
        return new ArrayList<>(links);
    }
}
