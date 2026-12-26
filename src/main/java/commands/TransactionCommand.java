package commands;

import java.util.List;

public abstract class TransactionCommand implements Command {

    @Override
    public CommandResult execute(List<String> args) {
        throw new UnsupportedOperationException("Unimplemented method 'execute'");
    }

    @Override
    public abstract CommandResult execute(List<String> args, ClientContext clientContext);
    
}
