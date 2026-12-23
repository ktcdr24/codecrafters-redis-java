package commands;

import java.util.List;

import datastore.ListCache;
import helper.RESPFormatter;

public class RPushCommand implements Command {

    @Override
    public CommandResult execute(List<String> args) {
        String key = args.get(0);
        List<String> values = args.subList(1, args.size());
        int sizeAfterAdd = ListCache.getInstance().appendAll(key, values);
        return new CommandResult.Immediate(RESPFormatter.formatInt(sizeAfterAdd));
    }

}
