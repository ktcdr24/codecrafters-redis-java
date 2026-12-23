package commands;

import java.util.List;

import datastore.RedisDatastore;
import helper.RESPFormatter;

public class TypeCommand implements Command {

    private final RedisDatastore datastore;

    public TypeCommand(RedisDatastore datastore) {
        this.datastore = datastore;
    }

    @Override
    public CommandResult execute(List<String> args) {
        String key = args.get(0);

        return new CommandResult.Immediate(RESPFormatter.formatSimpleString(datastore.getType(key)));
    }
    
}
