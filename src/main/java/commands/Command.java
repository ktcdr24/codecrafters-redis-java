package commands;

import java.util.List;

import client.ClientHandler;

public interface Command {

    record ClientContext(ClientHandler client) {}
    
    CommandResult execute(List<String> args);

    default CommandResult execute(List<String> args, ClientContext clientContext) {
        return execute(args);
    }

}
