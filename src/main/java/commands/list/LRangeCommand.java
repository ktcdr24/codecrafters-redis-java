package commands.list;

import java.util.List;

import commands.Command;
import commands.CommandResult;
import datastore.RedisDatastore;
import resp.RespFormatter;

public class LRangeCommand implements Command {

    private final RedisDatastore datastore;

    public LRangeCommand(RedisDatastore datastore) {
        this.datastore = datastore;
    }

    @Override
    public CommandResult execute(List<String> args, ClientContext clientContext) {
        String key = args.get(0);
        int startIndex = Integer.parseInt(args.get(1));
        int stopIndexInc = Integer.parseInt(args.get(2));

        List<String> values = datastore.getListInRange(key, startIndex, stopIndexInc);
        return new CommandResult.Immediate(RespFormatter.formatArray(values));
    }
    
}
