package commands.transaction;

import java.util.List;

import commands.CommandResult;
import commands.TransactionCommand;
import resp.RespValue.RespSimpleString;

public class UnwatchCommand extends TransactionCommand {

    @Override
    public CommandResult execute(List<String> args, ClientContext clientContext) {
        clientContext.client().clearLocks();
        return new CommandResult.Immediate(new RespSimpleString("OK").format());
    }
    
}
