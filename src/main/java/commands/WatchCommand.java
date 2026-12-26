package commands;

import java.util.List;

import resp.RespValue.RespSimpleError;
import resp.RespValue.RespSimpleString;

public class WatchCommand implements Command {

    @Override
    public CommandResult execute(List<String> args) {
       throw new UnsupportedOperationException("Unimplemented method 'execute'");
    }

    @Override
    public CommandResult execute(List<String> args, ClientContext context) {
        if (context.client().hasActiveTransaction()) {
            return new CommandResult.Immediate(new RespSimpleError("ERR WATCH inside MULTI is not allowed").format());
        }
        String key = args.get(0);
        return new CommandResult.Immediate(new RespSimpleString("OK").format());
    }
    
}
