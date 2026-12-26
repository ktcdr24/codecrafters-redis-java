package commands.transaction;

import java.util.List;

import commands.CommandResult;
import commands.TransactionCommand;
import resp.RespValue.RespSimpleError;
import resp.RespValue.RespSimpleString;

public class DiscardCommand extends TransactionCommand {

    @Override
    public CommandResult execute(List<String> args, ClientContext context) {
        if (!context.client().hasActiveTransaction()) {
            return new CommandResult.Immediate(new RespSimpleError("ERR DISCARD without MULTI").format());
        }

        context.client().discardTransaction();
        return new CommandResult.Immediate(new RespSimpleString("OK").format());
    }
    
}
