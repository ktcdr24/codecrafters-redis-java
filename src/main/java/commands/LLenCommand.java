package commands;

import java.util.List;

import datastore.ListCache;
import helper.RESPFormatter;

public class LLenCommand implements Command {

    @Override
    public CommandResult execute(List<String> args) {
        String key = args.get(0);
        int size = ListCache.getInstance().size(key);
        return new CommandResult.Immediate(RESPFormatter.formatInt(size));
    }
    
}
