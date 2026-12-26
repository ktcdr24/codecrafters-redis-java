package commands.list;

import java.util.List;

import commands.Command;
import commands.CommandResult;
import datastore.RedisDatastore;
import resp.RespFormatter;

public class RPushCommand implements Command {

    private final RedisDatastore datastore;

    public RPushCommand(RedisDatastore datastore) {
        this.datastore = datastore;
    }

    @Override
    public CommandResult execute(List<String> args, ClientContext clientContext) {
        String key = args.get(0);
        List<String> values = args.subList(1, args.size());
        int sizeAfterAdd = datastore.addAllLast(key, values);
        return new CommandResult.Immediate(RespFormatter.formatInt(sizeAfterAdd));
    }

}
