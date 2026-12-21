package commands;

import java.util.List;

import datastore.ListCache;
import helper.RESPFormatter;

public class LPopCommand implements Command {

    @Override
    public String execute(List<String> args) {
        String key = args.get(0);
        String poppedValue = ListCache.getInstance().popFirst(key);
        return RESPFormatter.formatBulkString(poppedValue);
    }
    
}
