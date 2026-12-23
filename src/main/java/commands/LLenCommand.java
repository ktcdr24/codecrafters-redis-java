package commands;

import java.util.List;

import datastore.RedisDatastore;
import helper.RESPFormatter;

public class LLenCommand implements Command {

    private final RedisDatastore datastore;

    public LLenCommand(RedisDatastore datastore) {
        this.datastore = datastore;
    }

    @Override
    public CommandResult execute(List<String> args) {
        String key = args.get(0);
        int size = datastore.getSize(key);
        return new CommandResult.Immediate(RESPFormatter.formatInt(size));
    }
    
}
