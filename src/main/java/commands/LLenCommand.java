package commands;

import java.util.List;

import datastore.ListCache;
import helper.RESPFormatter;

public class LLenCommand implements Command {

    @Override
    public String execute(List<String> args) {
        String key = args.get(0);
        int size = ListCache.getInstance().size(key);
        return RESPFormatter.formatInt(size);
    }
    
}
