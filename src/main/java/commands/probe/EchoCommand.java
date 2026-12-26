package commands.probe;

import java.util.List;

import commands.Command;
import commands.CommandResult;

public class EchoCommand implements Command {

    @Override
    public CommandResult execute(List<String> args, ClientContext clientContext) {
        StringBuilder toReturn = new StringBuilder();
        for (String arg : args) {
            int length = arg.length();
            toReturn.append(String.format("$%d\r\n%s\r\n", length, arg));
        }
        return new CommandResult.Immediate(toReturn.toString());
    }
    
}
