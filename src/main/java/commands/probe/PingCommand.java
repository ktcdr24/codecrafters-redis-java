package commands.probe;

import java.util.List;

import commands.Command;
import commands.CommandResult;
import resp.RespValue;

public class PingCommand implements Command {

    @Override
    public CommandResult execute(List<String> args, ClientContext clientContext) {
        return new CommandResult.Immediate(new RespValue.RespSimpleString("PONG").format());
    }
    
}
