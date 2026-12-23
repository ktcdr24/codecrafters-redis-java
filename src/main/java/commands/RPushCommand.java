package commands;

import java.util.List;

import datastore.RedisDatastore;
import helper.RESPFormatter;

public class RPushCommand implements Command {

    private final RedisDatastore datastore;

    public RPushCommand(RedisDatastore datastore) {
        this.datastore = datastore;
    }

    @Override
    public CommandResult execute(List<String> args) {
        String key = args.get(0);
        List<String> values = args.subList(1, args.size());
        int sizeAfterAdd = datastore.addAllLast(key, values);
        return new CommandResult.Immediate(RESPFormatter.formatInt(sizeAfterAdd));
    }

}
