package commands;

import java.util.List;

public interface Command {
    
    public CommandResult execute(List<String> args);

}
