package coursework.server;
import coursework.common.Protocol;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;
/** Обработчик одного TCP-соединения. */
public final class ClientHandler implements Runnable {
    private final Socket socket;
    private final FileStorageService storage;
    public ClientHandler(Socket socket, FileStorageService storage) {
        this.socket = socket;
        this.storage = storage;
    }

    @Override public void run() {
        try (Socket client = socket;
             DataInputStream in = new DataInputStream(client.getInputStream());
             DataOutputStream out = new DataOutputStream(client.getOutputStream())) {
            String command = in.readUTF();
            switch (command) {
                case Protocol.GET -> handleGet(in, out);
                case Protocol.PUT -> handlePut(in, out);
                case Protocol.PING -> {
                    out.writeBoolean(true);
                    out.writeUTF("Сервер доступен.");
                    out.flush();
                }
                default -> sendError(out, "Неизвестная команда: " + command);
            }
        } catch (IOException ex) {
            System.err.println("Ошибка соединения: " + ex.getMessage());
        }
    }

    private void handleGet(DataInputStream in, DataOutputStream out) throws IOException {
        String path = in.readUTF();
        try {
            byte[] data = storage.readSourceFile(path);
            out.writeBoolean(true);
            out.writeLong(data.length);
            out.write(data);
            out.flush();
            System.out.println("Отправлен клиенту: " + path);
        } catch (IOException | IllegalArgumentException ex) {
            sendError(out, ex.getMessage());
        }
    }

    private void handlePut(DataInputStream in, DataOutputStream out) throws IOException {
        String path = in.readUTF();
        long length = in.readLong();
        if (length < 0 || length > Protocol.MAX_FILE_SIZE) {
            sendError(out, "Недопустимый размер файла.");
            return;
        }
        byte[] data = new byte[(int) length];
        in.readFully(data);
        try {
            storage.saveUploadedFile(path, data);
            out.writeBoolean(true);
            out.writeUTF("Файл сохранён.");
            out.flush();
            System.out.println("Сохранён: uploaded_pages/" + path);
        } catch (IOException | IllegalArgumentException ex) {
            sendError(out, ex.getMessage());
        }
    }

    private void sendError(DataOutputStream out, String message) throws IOException {
        out.writeBoolean(false);
        out.writeUTF(message == null ? "Неизвестная ошибка." : message);
        out.flush();
    }
}
