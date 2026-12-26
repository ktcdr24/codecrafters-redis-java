package commands.primitive;

import java.util.List;

import commands.Command;
import commands.CommandResult;
import datastore.RedisDatastore;
import resp.RespValue.RespBulkString;

public class GetCommand implements Command {

    private final RedisDatastore datastore;

    public GetCommand(RedisDatastore datastore) {
        this.datastore = datastore;
    }

    @Override
    public CommandResult execute(List<String> args, ClientContext clientContext) {
        String value = datastore.getString(args.get(0));
        return new CommandResult.Immediate(new RespBulkString(value).format());
    }
    
}
