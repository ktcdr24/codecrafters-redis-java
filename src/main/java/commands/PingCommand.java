package commands;

import java.util.List;

public class PingCommand implements Command {

    @Override
    public CommandResult execute(List<String> args) {
        return new CommandResult.Immediate("+PONG\r\n");
    }
    
}
