package commands.probe;

import java.util.ArrayList;
import java.util.List;

import commands.Command;
import commands.CommandResult;
import resp.RespValue;

public class PingCommand implements Command {

    @Override
    public CommandResult execute(List<String> args, ClientContext clientContext) {
        if (clientContext.client().inSubscribeMode()) {
            List<String> values = new ArrayList<>();
            values.add(new RespValue.RespBulkString("pong").format());
            values.add(new RespValue.RespBulkString("").format());
            return new CommandResult.Immediate(new RespValue.RespArray(values).format());    
        }

        return new CommandResult.Immediate(new RespValue.RespSimpleString("PONG").format());
    }
    
}
