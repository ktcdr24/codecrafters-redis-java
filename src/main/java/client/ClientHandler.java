package client;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.SocketChannel;
import java.util.List;
import java.util.Locale;

import commands.CommandNotifier;
import commands.CommandRegistry;
import commands.CommandResult;
import datastore.RedisDatastore;
import helper.RESPParser;

public class ClientHandler {

    private final SocketChannel clientSocket;
    private final CommandRegistry commandRegistry;
    private final CommandNotifier notifier;
    private final RESPParser respParser = new RESPParser();

    public ClientHandler(SocketChannel clientSocket, CommandRegistry commandRegistry, CommandNotifier notifier) {
        this.clientSocket = clientSocket;
        this.commandRegistry = commandRegistry;
        this.notifier = notifier;
    }

    public void handleClient() {
        try {
            ByteBuffer buffer = ByteBuffer.allocate(1024);
            int bytesRead = clientSocket.read(buffer);
            
            if (bytesRead == -1) {
                notifier.unregister(clientSocket);
                clientSocket.close();
            } else if (bytesRead > 0) {
                buffer.flip();
                List<String> commandList = this.respParser.parse(buffer);
                String command = commandList.get(0);
                List<String> args = commandList.subList(1, commandList.size());
                CommandResult result = commandRegistry.get(command.toUpperCase(Locale.ROOT)).execute(args);
                
                switch (result) {
                    case CommandResult.Immediate immediate -> {
                        clientSocket.write(ByteBuffer.wrap(immediate.response().getBytes()));
                        notifier.executeAllPending();
                    }

                    case CommandResult.Deferred deferred -> {
                        notifier.register(clientSocket, deferred);
                    }
                }
                
            }
        } catch (IOException e) {
            System.out.println("IOException: " + e.getMessage());
        }
    }

}
