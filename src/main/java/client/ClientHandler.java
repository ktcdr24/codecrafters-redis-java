package client;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.SocketChannel;
import java.util.List;
import java.util.Locale;

import commands.Command.ClientContext;
import commands.Command;
import commands.CommandNotifier;
import commands.CommandRegistry;
import commands.CommandResult;
import resp.RespParser;
import traansaction.Transaction;

public class ClientHandler {

    private final SocketChannel clientSocket;
    private final CommandRegistry commandRegistry;
    private final CommandNotifier notifier;
    private final RespParser respParser = new RespParser();
    private final ByteBuffer input = ByteBuffer.allocate(1024);
    private Transaction transaction = null;

    public ClientHandler(SocketChannel clientSocket, CommandRegistry commandRegistry, CommandNotifier notifier) {
        this.clientSocket = clientSocket;
        this.commandRegistry = commandRegistry;
        this.notifier = notifier;
    }

    public void handleClient() {
        try {
            int bytesRead = clientSocket.read(input);
            if (bytesRead == -1) {
                close();
            } else if (bytesRead > 0) {
                processCommands();
            }
        } catch (IOException e) {
            System.out.println("IOException: " + e.getMessage());
            close();
        }
    }

    public void resume(String response) {
        try {
            sendResponse(response);
        } catch (IOException e) {
            close();
        }
    }

    public void beginTransaction() {
        transaction = new Transaction();
    }

    public boolean hasActiveTransaction() {
        return transaction != null;
    }

    private void processCommands() {
        input.flip();
        try {
            List<String> commandList = this.respParser.parse(input);
            String command = commandList.get(0);
            List<String> args = commandList.subList(1, commandList.size());
            Command.ClientContext context = new ClientContext(this);
            CommandResult result = commandRegistry.get(command.toUpperCase(Locale.ROOT)).execute(args, context);
            
            switch (result) {
                case CommandResult.Immediate immediate -> {
                    sendResponse(immediate.response());
                    notifier.executeAllPending();
                }

                case CommandResult.Deferred deferred -> {
                    notifier.register(this, deferred);
                }
            }
        } catch (IOException e) {
            System.out.println("IOException: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.out.println("IllegalArgumentException: " + e.getMessage());
        } finally {
            input.compact();
        }
    }

    private void sendResponse(String response) throws IOException {
        clientSocket.write(ByteBuffer.wrap(response.getBytes()));
    }

    private void close() {
        notifier.unregister(this);
        try {
            clientSocket.close();
        } catch (IOException e) {
            System.out.println("IOException: " + e.getMessage());
        }
    }

}
