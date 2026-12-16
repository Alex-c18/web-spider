package coursework.service;
import coursework.common.Protocol;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;
/** Низкоуровневый TCP-клиент. Одна операция — одно соединение. */
public final class NetworkClient {
    private final String host;
    private final int port;
    public NetworkClient(String host, int port) { this.host = host; this.port = port; }

    public byte[] download(String path) throws IOException {
        try (Socket socket = open();
             DataOutputStream out = new DataOutputStream(socket.getOutputStream());
             DataInputStream in = new DataInputStream(socket.getInputStream())) {
            out.writeUTF(Protocol.GET);
            out.writeUTF(path);
            out.flush();
            if (!in.readBoolean()) throw new IOException(in.readUTF());
            long length = in.readLong();
            if (length < 0 || length > Protocol.MAX_FILE_SIZE)
                throw new IOException("Недопустимый размер файла: " + length);
            byte[] data = new byte[(int) length];
            in.readFully(data);
            return data;
        }
    }

    public void upload(String path, byte[] data) throws IOException {
        if (data.length > Protocol.MAX_FILE_SIZE) throw new IOException("Файл больше 10 МБ.");
        try (Socket socket = open();
             DataOutputStream out = new DataOutputStream(socket.getOutputStream());
             DataInputStream in = new DataInputStream(socket.getInputStream())) {
            out.writeUTF(Protocol.PUT);
            out.writeUTF(path);
            out.writeLong(data.length);
            out.write(data);
            out.flush();
            boolean ok = in.readBoolean();
            String message = in.readUTF();
            if (!ok) throw new IOException(message);
        }
    }

    public void ping() throws IOException {
        try (Socket socket = open();
             DataOutputStream out = new DataOutputStream(socket.getOutputStream());
             DataInputStream in = new DataInputStream(socket.getInputStream())) {
            out.writeUTF(Protocol.PING);
            out.flush();
            boolean ok = in.readBoolean();
            String message = in.readUTF();
            if (!ok) throw new IOException(message);
        }
    }

    private Socket open() throws IOException {
        Socket socket = new Socket();
        socket.connect(new InetSocketAddress(host, port), Protocol.CONNECT_TIMEOUT_MS);
        socket.setSoTimeout(Protocol.SOCKET_TIMEOUT_MS);
        socket.setTcpNoDelay(true);
        return socket;
    }
}
