package traansaction;

import java.util.ArrayDeque;
import java.util.Queue;

import commands.Command;

public class Transaction {
    
    private final Queue<Command> commandsQ = new ArrayDeque<>();

    public Transaction() {
    }

}
