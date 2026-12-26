package commands.transaction;

import java.util.List;

import commands.CommandResult;
import commands.TransactionCommand;
import resp.RespValue.RespSimpleError;
import resp.RespValue.RespSimpleString;

public class MultiCommand extends TransactionCommand {

    @Override
    public CommandResult execute(List<String> args, ClientContext context) {
        if (context.client().hasActiveTransaction()) {
            return new CommandResult.Immediate(new RespSimpleError("ERR Transaction already started").format());    
        }

        context.client().beginTransaction();
        return new CommandResult.Immediate(new RespSimpleString("OK").format());
    }

}
