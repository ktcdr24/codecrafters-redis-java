package client;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.SocketChannel;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import channel.ChannelManager;
import commands.Command;
import commands.Command.ClientContext;
import commands.CommandNotifier;
import commands.CommandRegistry;
import commands.CommandResult;
import commands.transaction.LockValidator;
import commands.transaction.TransactionAbortedException;
import commands.transaction.TransactionCommand;
import datastore.RedisDatastore;
import resp.RespParser;
import resp.RespValue;
import resp.RespValue.RespSimpleError;
import resp.RespValue.RespSimpleString;
import traansaction.Transaction;

public class ClientHandler {

    private static final Set<String> SUBSCRIBE_MODE_ALLOWED_COMMANDS = Set.of(
        "SUBSCRIBE", 
        "UNSUBSCRIBE",
        "PSUBSCRIBE",
        "PUNSUBSCRIBE",
        "PING",
        "QUIT"
    );

    private final SocketChannel clientSocket;
    private final CommandRegistry commandRegistry;
    private final CommandNotifier notifier;
    private final LockValidator lockValidator;
    private final ChannelManager channelManager;
    private final RespParser respParser = new RespParser();
    private final ByteBuffer input = ByteBuffer.allocate(1024);
    private Transaction transaction = null;
    private ClientSubscriptions clientSubscriptions = new ClientSubscriptions();
    private boolean inSubscribeMode = false;

    public ClientHandler(SocketChannel clientSocket, CommandRegistry commandRegistry, CommandNotifier notifier, 
        RedisDatastore datastore, ChannelManager channelManager) {
        this.clientSocket = clientSocket;
        this.commandRegistry = commandRegistry;
        this.notifier = notifier;
        this.lockValidator = new LockValidator(datastore);
        this.channelManager = channelManager;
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

    //---- Transaction related functions
    public void registerLock(String key, Long version) {
        lockValidator.register(key, version);
    }

    public void clearLocks() {
        lockValidator.clear();
    }

    public void beginTransaction() {
        transaction = new Transaction();
    }

    public void discardTransaction() {
        transaction = null;
        lockValidator.clear();
    }

    public boolean hasActiveTransaction() {
        return transaction != null;
    }

    public List<CommandResult> executeTransaction() throws TransactionAbortedException {
        Transaction current = transaction;
        transaction = null;

        boolean isLockValid = !lockValidator.validateLocks();
        lockValidator.clear();

        if (!isLockValid) {
            throw new TransactionAbortedException();
        }

        List<CommandResult> results = current.execute();
        notifier.executeAllPending();
        return results;
    }
    //----

    //---- Subscription related functions 
    public int addSubscription(String channelName) {
        channelManager.registerSubscription(channelName, this);
        return clientSubscriptions.subscribe(channelName);
    }

    public int removeSubscription(String channelName) {
        channelManager.unregisterSubscription(channelName, this);
        int remaining = clientSubscriptions.unsubscribe(channelName);
        if (remaining == 0) {
            exitSubscribeMode();
        }
        return remaining;
    }

    public boolean inSubscribeMode() {
        return this.inSubscribeMode;
    }

    public void enterSubscribeMode() {
        this.inSubscribeMode = true;
    }

    public void exitSubscribeMode() {
        this.inSubscribeMode = false;
    }

    public int publish(String channelName, String message) {
        return this.channelManager.publish(channelName, message);
    }

    public void deliverMessage(String channelName, String message) {
        List<String> values = new ArrayList<>();
        values.add(new RespValue.RespBulkString("message").format());
        values.add(new RespValue.RespBulkString(channelName).format());
        values.add(new RespValue.RespBulkString(message).format());
        resume(new RespValue.RespArray(values).format());
    }
    //----

    private void processCommands() {
        input.flip();
        try {
            List<String> commandList = this.respParser.parse(input);
            String commandName = commandList.get(0).toUpperCase(Locale.ROOT);

            // TODO move it to command instanceof checks after implementing all commands.
            if (inSubscribeMode && !SUBSCRIBE_MODE_ALLOWED_COMMANDS.contains(commandName)) {
                sendResponse(new RespSimpleError(String.format(
                    "ERR Can't execute '%s': only (P|S)SUBSCRIBE / (P|S)UNSUBSCRIBE / PING / QUIT / RESET are allowed in this context", commandName
                )).format());
                return;
            }

            Command command = commandRegistry.get(commandName);
            List<String> commandArgs = commandList.subList(1, commandList.size());
            // check command exists
            if (command == null) {
                sendResponse(new RespSimpleError("ERR Unknown command").format());
                return;
            }

            Command.ClientContext context = new ClientContext(this);

            // Transaciton based commands should always be executed, regardless of transaction
            if (hasActiveTransaction() && !(command instanceof TransactionCommand)) {
                transaction.add(command, commandArgs, context);
                sendResponse(new RespSimpleString("QUEUED").format());
                return;
            }

            CommandResult result = command.execute(commandArgs, context);
            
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
        channelManager.unregister(this);
        try {
            clientSocket.close();
        } catch (IOException e) {
            System.out.println("IOException: " + e.getMessage());
        }
    }

}
