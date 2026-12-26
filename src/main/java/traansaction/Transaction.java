package traansaction;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;

import commands.Command;
import commands.CommandResult;

public class Transaction  {

    record QueuedCommand(Command command, List<String> commandArgs) {}
    
    private final Queue<QueuedCommand> commandsQ = new ArrayDeque<>();

    public Transaction() {
    }

    public void add(Command command, List<String> commandArgs) {
        commandsQ.offer(new QueuedCommand(command, commandArgs));
    }

    public List<CommandResult> execute() {
        List<CommandResult> results = new ArrayList<>();
        while (!commandsQ.isEmpty()) {
            QueuedCommand queuedCommand = commandsQ.poll();
            results.add(queuedCommand.command().execute(queuedCommand.commandArgs()));
        }
        return results;
    }

}
