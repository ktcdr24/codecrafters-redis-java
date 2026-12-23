package commands;

import java.util.List;

import datastore.ListCache;
import helper.RESPFormatter;

public class LRangeCommand implements Command {

    @Override
    public CommandResult execute(List<String> args) {
        String key = args.get(0);
        int startIndex = Integer.parseInt(args.get(1));
        int stopIndexInc = Integer.parseInt(args.get(2));

        List<String> values = ListCache.getInstance().getInRange(key, startIndex, stopIndexInc);
        return new CommandResult.Immediate(RESPFormatter.formatArray(values));
    }
    
}
