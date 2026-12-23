package commands;

import java.util.List;

import datastore.ListCache;
import helper.RESPFormatter;

public class LPopCommand implements Command {

    @Override
    public CommandResult execute(List<String> args) {
        String key = args.get(0);
    
        if (args.size() > 1) {
            int count = Integer.parseInt(args.get(1));
            List<String> poppedValues = ListCache.getInstance().popFirstN(key, count);
            return new CommandResult.Immediate(RESPFormatter.formatArray(poppedValues));
        }
        
        String poppedValue = ListCache.getInstance().popFirst(key);
        return new CommandResult.Immediate(RESPFormatter.formatBulkString(poppedValue));
    }
    
}
