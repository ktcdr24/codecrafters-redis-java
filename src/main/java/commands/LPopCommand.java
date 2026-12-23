package commands;

import java.util.List;

import datastore.RedisDatastore;
import helper.RESPFormatter;

public class LPopCommand implements Command {

    private final RedisDatastore datastore;

    public LPopCommand(RedisDatastore datastore) {
        this.datastore = datastore;
    }

    @Override
    public CommandResult execute(List<String> args) {
        String key = args.get(0);
    
        if (args.size() > 1) {
            int count = Integer.parseInt(args.get(1));
            List<String> poppedValues =  datastore.removeFirstN(key, count);
            return new CommandResult.Immediate(RESPFormatter.formatArray(poppedValues));
        }
        
        List<String> poppedValues = datastore.removeFirstN(key, 1);
        if (poppedValues == null || poppedValues.isEmpty()) {
            return new CommandResult.Immediate(RESPFormatter.formatBulkString(null));
        } else {
            return new CommandResult.Immediate(RESPFormatter.formatBulkString(poppedValues.get(0)));
        }
    }
    
}
