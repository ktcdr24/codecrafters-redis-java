package commands;

import java.util.List;

import datastore.RedisDatastore;
import resp.RespFormatter;

public class TypeCommand implements Command {

    private final RedisDatastore datastore;

    public TypeCommand(RedisDatastore datastore) {
        this.datastore = datastore;
    }

    @Override
    public CommandResult execute(List<String> args) {
        String key = args.get(0);

        return new CommandResult.Immediate(RespFormatter.formatSimpleString(datastore.getType(key)));
    }
    
}
