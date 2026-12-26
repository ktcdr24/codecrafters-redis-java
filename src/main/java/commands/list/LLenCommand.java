package commands.list;

import java.util.List;

import commands.Command;
import commands.CommandResult;
import datastore.RedisDatastore;
import resp.RespFormatter;

public class LLenCommand implements Command {

    private final RedisDatastore datastore;

    public LLenCommand(RedisDatastore datastore) {
        this.datastore = datastore;
    }

    @Override
    public CommandResult execute(List<String> args, ClientContext clientContext) {
        String key = args.get(0);
        int size = datastore.getSize(key);
        return new CommandResult.Immediate(RespFormatter.formatInt(size));
    }
    
}
