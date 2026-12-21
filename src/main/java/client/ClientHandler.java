package client;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.SocketChannel;

public class ClientHandler {

    private final SocketChannel clientSocket;

    public ClientHandler(SocketChannel clientSocket) {
        this.clientSocket = clientSocket;
    }

    public void handleClient() {
        try {
            ByteBuffer buffer = ByteBuffer.allocate(1024);
            int bytesRead = clientSocket.read(buffer);
            
            if (bytesRead == -1) {
                clientSocket.close();
            } else if (bytesRead > 0) {
                clientSocket.write(ByteBuffer.wrap("+PONG\r\n".getBytes()));
            }
        } catch (IOException e) {
            System.out.println("IOException: " + e.getMessage());
        }
    }

}
