package client;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.SocketChannel;
import java.util.List;
import java.util.Locale;

import commands.CommandRegistry;
import helper.RESPParser;

public class ClientHandler {

    private final SocketChannel clientSocket;
    private final CommandRegistry commandRegistry;
    private final RESPParser respParser = new RESPParser();

    public ClientHandler(SocketChannel clientSocket, CommandRegistry commandRegistry) {
        this.clientSocket = clientSocket;
        this.commandRegistry = commandRegistry;
    }

    public void handleClient() {
        try {
            ByteBuffer buffer = ByteBuffer.allocate(1024);
            int bytesRead = clientSocket.read(buffer);
            
            if (bytesRead == -1) {
                clientSocket.close();
            } else if (bytesRead > 0) {
                buffer.flip();
                List<String> commandList = this.respParser.parse(buffer);
                String command = commandList.get(0);
                List<String> args = commandList.subList(1, commandList.size());
                String response = commandRegistry.get(command.toUpperCase(Locale.ROOT)).execute(args);
                
                clientSocket.write(ByteBuffer.wrap(response.getBytes()));
            }
        } catch (IOException e) {
            System.out.println("IOException: " + e.getMessage());
        }
    }

}
