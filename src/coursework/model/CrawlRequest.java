package coursework.model;
import coursework.common.PathUtils;
/** Параметры одного задания на обход. */
public final class CrawlRequest {
    private final String host;
    private final int port;
    private final String startPath;
    public CrawlRequest(String host, int port, String startPath) {
        if (host == null || host.isBlank()) throw new IllegalArgumentException("Укажите адрес сервера.");
        if (port < 1 || port > 65535) throw new IllegalArgumentException("Порт должен быть от 1 до 65535.");
        this.host = host.trim();
        this.port = port;
        this.startPath = PathUtils.normalizeRelativePath(startPath);
    }
    public String getHost() { return host; }
    public int getPort() { return port; }
    public String getStartPath() { return startPath; }
}
