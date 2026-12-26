package commands;

import java.util.List;

import resp.RespValue.RespSimpleError;
import resp.RespValue.RespSimpleString;

public class MultiCommand implements Command {

    @Override
    public CommandResult execute(List<String> args) {
        throw new UnsupportedOperationException("Unimplemented method 'execute'");
    }

    @Override
    public CommandResult execute(List<String> args, ClientContext context) {
        if (context.client().hasActiveTransaction()) {
            return new CommandResult.Immediate(new RespSimpleError("ERR Transaction already started").format());    
        }

        context.client().beginTransaction();
        return new CommandResult.Immediate(new RespSimpleString("OK").format());
    }

}
