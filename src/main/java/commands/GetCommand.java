package commands;

import java.util.List;

import datastore.SimpleCache;
import helper.RESPFormatter;

public class GetCommand implements Command {

    @Override
    public String execute(List<String> args) {
        String value = SimpleCache.getInstance().get(args.get(0));
        if (value == null) {
            // if not exists, return null bulk string - https://redis.io/docs/latest/develop/reference/protocol-spec/#null-bulk-strings
            return RESPFormatter.NULL_BULK_STRING;
        }
        return RESPFormatter.formatBulkString(value);
    }
    
}
