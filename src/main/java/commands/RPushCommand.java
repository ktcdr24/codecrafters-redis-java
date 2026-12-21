package commands;

import java.util.List;

import datastore.ListCache;
import helper.RESPFormatter;

public class RPushCommand implements Command {

    @Override
    public String execute(List<String> args) {
        String key = args.get(0);
        String value = args.get(1);
        int sizeAfterAdd = ListCache.getInstance().add(key, value);
        
        return RESPFormatter.formatInt(sizeAfterAdd);
    }

}
