package commands;

import java.util.List;

import datastore.RedisDatastore;
import helper.RESPFormatter;

public class LRangeCommand implements Command {

    private final RedisDatastore datastore;

    public LRangeCommand(RedisDatastore datastore) {
        this.datastore = datastore;
    }

    @Override
    public CommandResult execute(List<String> args) {
        String key = args.get(0);
        int startIndex = Integer.parseInt(args.get(1));
        int stopIndexInc = Integer.parseInt(args.get(2));

        List<String> values = datastore.getListInRange(key, startIndex, stopIndexInc);
        return new CommandResult.Immediate(RESPFormatter.formatArray(values));
    }
    
}
