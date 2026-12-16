package coursework.server;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.nio.file.Path;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
/** Многопоточный TCP-сервер. */
public final class Server {
    private final int port;
    private final FileStorageService storage;
    private final ExecutorService pool = Executors.newFixedThreadPool(20);
    private volatile boolean running;
    private ServerSocket serverSocket;

    public Server(int port, FileStorageService storage) {
        this.port = port;
        this.storage = storage;
    }

    public void start() throws IOException {
        serverSocket = new ServerSocket(port, 50);
        running = true;
        System.out.println("Сервер запущен. Порт: " + port);
        System.out.println("Исходные страницы: server_pages");
        System.out.println("Загруженные файлы: uploaded_pages");
        try {
            while (running) {
                try {
                    Socket client = serverSocket.accept();
                    System.out.println("Подключился клиент: " + client.getRemoteSocketAddress());
                    pool.execute(new ClientHandler(client, storage));
                } catch (SocketException ex) {
                    if (running) throw ex;
                }
            }
        } finally {
            stop();
        }
    }

    public void stop() {
        running = false;
        if (serverSocket != null && !serverSocket.isClosed()) {
            try { serverSocket.close(); } catch (IOException ignored) {}
        }
        pool.shutdown();
    }

    public static void main(String[] args) throws IOException {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 8080;
        FileStorageService storage = new FileStorageService(
                Path.of("server_pages"), Path.of("uploaded_pages"));
        Server server = new Server(port, storage);
        Runtime.getRuntime().addShutdownHook(new Thread(server::stop));
        server.start();
    }
}
