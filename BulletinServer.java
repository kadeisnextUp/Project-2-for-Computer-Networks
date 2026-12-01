/**
 * CS4065 Project 2 - Bulletin Board (Shifan Rashid, Ori Hernandez, and Kaden Sawyer)
 * BulletinServer:listens for clients and startss 1 ClientHandler thread per connection
 */
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public final class BulletinServer {
    private static final int DEFAULT_PORT = 5000;

    /** uses port 5000 untill and unless a different port is given on the command line */
    public static void main(String[] args) {
        int port = DEFAULT_PORT;
        try {
            if (args.length == 1) {
                port = Integer.parseInt(args[0]);
            }
            if (args.length > 1 || port < 1024 || port > 65535) {
                throw new IllegalArgumentException();
            }
        } catch (IllegalArgumentException invalidPort) {
            System.err.println("Usage: java BulletinServer [port from 1024 to 65535]");
            System.exit(1);
            return;
        }

        // All our handlers share the same boards and the same set of usernames in use
        RequestProcessor processor = new RequestProcessor(new BoardRegistry());
        try (ServerSocket server = new ServerSocket(port)) {
            System.out.println("Bulletin board listening on port " + port);
            while (true) {
                Socket socket = server.accept();
                ClientHandler handler = new ClientHandler(socket, processor);
                // The handlerreads this client's requests while the server accepts the next client.
                new Thread(handler, "client-" + socket.getRemoteSocketAddress()).start();
            }
        } catch (IOException failure) {
            System.err.println("Server error on port " + port + ": " + failure.getMessage());
            System.exit(1);
        }
    }
}
