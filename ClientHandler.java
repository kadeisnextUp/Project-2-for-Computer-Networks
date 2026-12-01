/**
 * CS4065 Project 2 Bulletin Board (Shifan Rashid Ori Hernandez & Kaden Sawyer)
 * ClientHandler: reads requests from one client and sends replies on the same socket
 */
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public final class ClientHandler implements Runnable, ClientConnection {
    private final Socket socket;
    private final RequestProcessor processor;
    private BufferedWriter output;
    /** the name accepted by USER. or null before the client registers */
    private String username;

    public ClientHandler(Socket socket, RequestProcessor processor) {
        this.socket = socket;
        this.processor = processor;
    }

    /** this part reads one request per line untill the client sends EXIT or closes the connection. */
    @Override
    public void run() {
        try (Socket connection = socket) {
            BufferedReader input = new BufferedReader(new InputStreamReader(
                    connection.getInputStream(), StandardCharsets.UTF_8));
            output = new BufferedWriter(new OutputStreamWriter(
                    connection.getOutputStream(), StandardCharsets.UTF_8));
            String line;



            while ((line = input.readLine()) != null) {
                if (!processor.handle(this, line)) {
                    break;
                }
            }
        } catch (IOException failure) {
            System.err.println("Connection ended for " + socket.getRemoteSocketAddress()
                    + ": " + failure.getMessage());
        } finally {
            

            processor.disconnect(this); // remove the client from its groups and free its username even if the socket dropped.
        }
    }

    @Override
    public String getUsername() {
        return username;
    }

    @Override
    public void setUsername(String username) {
        this.username = username;
    }




    /** send one complete line at a time so a notification can't not interrupt a reply */
    @Override
    public synchronized void send(String line) {
        try {
            output.write(line);
            output.newLine();
            output.flush();

            
        } catch (IOException writeFailure) {
            
            try { // Closing the socket wakes up the handler if it is waiting for another request
                socket.close();
            } catch (IOException closeFailure) {
                System.err.println("Could not close client socket: " + closeFailure.getMessage());
            }
        }
    }
}
