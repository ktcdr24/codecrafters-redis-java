package commands;

import java.util.List;

import datastore.RedisDatastore;
import helper.RESPFormatter;

public class LPushCommand implements Command {

    private final RedisDatastore datastore;

    public LPushCommand(RedisDatastore datastore) {
        this.datastore = datastore;
    }

    @Override
    public CommandResult execute(List<String> args) {
    String key = args.get(0);
    List<String> values = args.subList(1, args.size());
        int sizeAfterAdd = datastore.addAllFirst(key, values);
        return new CommandResult.Immediate(RESPFormatter.formatInt(sizeAfterAdd));
    }
    
}
