package commands;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Queue;

import client.ClientHandler;
import resp.RespFormatter;

public class CommandNotifier {

    record PendingCommand(ClientHandler client, CommandResult.Deferred deferred) {}
    record PendingCommandResult(PendingCommand command, String respFormattedString) {}


    private final List<PendingCommand> pendingCommands = new ArrayList<>();
    private final Queue<PendingCommandResult> resultsQ = new ArrayDeque<>();
    
    public void register(ClientHandler client, CommandResult.Deferred deferred) {
        pendingCommands.add(new PendingCommand(client, deferred));
    }

    public void unregister(ClientHandler client) {
        pendingCommands.removeIf(p -> p.client().equals(client));
        resultsQ.removeIf(r -> r.command().client().equals(client));
    }

    public void executeAllPending() {
        var iterator = pendingCommands.iterator();
        while (iterator.hasNext()) {
            PendingCommand command = iterator.next();
            if (processDeadline(command)) {
                iterator.remove();
                continue;
            }

            Optional<String> deferredResult = command.deferred().command().tryExecute();
            if (deferredResult.isPresent()) {
                resultsQ.offer(new PendingCommandResult(command, deferredResult.get()));
                iterator.remove();
            }
        }
    }

    public void processAllResults() {
        while (!resultsQ.isEmpty()) {
            PendingCommandResult result = resultsQ.poll();
            result.command().client().resume(result.respFormattedString());
        }
    }

    public void processTimeouts() {
        var iterator = pendingCommands.iterator();
        while(iterator.hasNext()) {
            if (processDeadline(iterator.next())) {
                iterator.remove();
            }
        }
    }

    private boolean processDeadline(PendingCommand pendingCommand) {
        if (System.currentTimeMillis() >= pendingCommand.deferred.deadlineMillis()) {
            resultsQ.offer(new PendingCommandResult(pendingCommand, RespFormatter.NULL_ARRAY));
            return true;
        }
        return false;
    }

}
