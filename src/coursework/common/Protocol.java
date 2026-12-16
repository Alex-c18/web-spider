package coursework.common;
public final class Protocol {
    public static final String GET = "GET";
    public static final String PUT = "PUT";
    public static final String PING = "PING";
    public static final int MAX_FILE_SIZE = 10 * 1024 * 1024;
    public static final int SOCKET_TIMEOUT_MS = 15_000;
    public static final int CONNECT_TIMEOUT_MS = 5_000;
    private Protocol() {}
}
