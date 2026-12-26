package commands;

import java.util.List;

import resp.RespValue.RespSimpleString;

public class WatchCommand implements Command {

    @Override
    public CommandResult execute(List<String> args) {
        String key = args.get(0);
        
        return new CommandResult.Immediate(new RespSimpleString("OK").format());
    }
    
}
