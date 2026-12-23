package commands;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.SocketChannel;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import helper.RESPFormatter;

public class CommandNotifier {

    record PendingCommand(SocketChannel clientSocket, DeferredCommand command, long deadlineMillis) {}

    private final Map<String, List<PendingCommand>> pendingCommandsMap = new HashMap<>();
    
    public void register(SocketChannel clientSocket, CommandResult.Deferred deferred) {
        List<String> keys = deferred.keys();
        for (String key : keys) {
            PendingCommand pendingCommand = new PendingCommand(clientSocket, deferred.command(), deferred.deadlineMillis());
            this.pendingCommandsMap.computeIfAbsent(key, k -> new ArrayList<>()).add(pendingCommand);
        }
    }

    public void unregister(SocketChannel clientSocket) {
        for (var pendingCommands : pendingCommandsMap.values()) {
            pendingCommands.removeIf(p -> p.clientSocket().equals(clientSocket));
        }
        
        pendingCommandsMap.values().removeIf(List::isEmpty);
    }

    public void executeAllPending() {
        for (String key : this.pendingCommandsMap.keySet()) {
            List<PendingCommand> toRemove = new ArrayList<>();
            
            for (PendingCommand pendingCommand : pendingCommandsMap.get(key)) {
                if (processDeadline(pendingCommand)) {
                    toRemove.add(pendingCommand);
                    continue;
                }
                
                Optional<String> deferredResult = pendingCommand.command().tryExecute();
                if (deferredResult.isPresent()) {
                    write(pendingCommand, deferredResult.get());
                    toRemove.add(pendingCommand);
                }
            }

            pendingCommandsMap.get(key).removeAll(toRemove);
        }
    }

    public void processTimeouts() {
        for (var pendingCommands : pendingCommandsMap.values()) {
            pendingCommands.removeIf(p -> processDeadline(p));
        }
        pendingCommandsMap.values().removeIf(List::isEmpty);
    }

    private boolean processDeadline(PendingCommand pendingCommand) {
        if (isDeadlineExpired(pendingCommand.deadlineMillis())) {
            write(pendingCommand, RESPFormatter.NULL_ARRAY);
            return true;
        }
        return false;
    }

    private boolean isDeadlineExpired(long deadlineMillis) {
        return System.currentTimeMillis() >= deadlineMillis;
    }

    private void write(PendingCommand pendingCommand, String contentToWrite) {
        try {
            pendingCommand.clientSocket().write(ByteBuffer.wrap(contentToWrite.getBytes()));
        }  catch (IOException e) {
            System.out.println("IOException: " + e.getMessage());
        }
    }

}
