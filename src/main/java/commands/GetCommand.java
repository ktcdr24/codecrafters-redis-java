package commands;

import java.util.List;

import datastore.RedisDatastore;
import helper.RESPFormatter;

public class GetCommand implements Command {

    private final RedisDatastore datastore;

    public GetCommand(RedisDatastore datastore) {
        this.datastore = datastore;
    }

    @Override
    public CommandResult execute(List<String> args) {
        String value = datastore.getString(args.get(0));
        if (value == null) {
            // if not exists, return null bulk string - https://redis.io/docs/latest/develop/reference/protocol-spec/#null-bulk-strings
            return new CommandResult.Immediate(RESPFormatter.NULL_BULK_STRING);
        }
        return new CommandResult.Immediate(RESPFormatter.formatBulkString(value));
    }
    
}
