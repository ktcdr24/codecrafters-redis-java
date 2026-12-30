package commands;

import java.util.List;

import resp.RespValue;

public class ReplconfCommand implements Command {

    @Override
    public CommandResult execute(List<String> args, ClientContext clientContext) {
        return new CommandResult.Immediate(new RespValue.RespSimpleString("OK").format());
    }
    
}
