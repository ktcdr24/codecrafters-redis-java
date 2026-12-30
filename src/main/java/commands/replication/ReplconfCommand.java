package commands.replication;

import java.util.List;

import commands.Command;
import commands.CommandResult;
import resp.RespValue;

public class ReplconfCommand implements Command {

    @Override
    public CommandResult execute(List<String> args, ClientContext clientContext) {
        return new CommandResult.Immediate(new RespValue.RespSimpleString("OK").format());
    }
    
}
