package commands.subscriptions;

import java.util.List;

import commands.Command;
import commands.CommandResult;

public abstract class SubscriptionCommand implements Command {
    
    @Override
    public CommandResult execute(List<String> args) {
        throw new UnsupportedOperationException("Unimplemented method 'execute'");
    }

    @Override
    public abstract CommandResult execute(List<String> args, ClientContext clientContext);
    
}
