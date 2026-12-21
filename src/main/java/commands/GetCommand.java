package commands;

import java.util.List;

import datastore.SimpleCache;

public class GetCommand implements Command {

    @Override
    public String execute(List<String> args) {
        if (!SimpleCache.getInstance().exists(args.get(0))) {
            // if not exists, return null bulk string - https://redis.io/docs/latest/develop/reference/protocol-spec/#null-bulk-strings
            return "$-1\r\n";
        }

        String value = SimpleCache.getInstance().get(args.get(0));
        String formattedBulkString = String.format("$%d\r\n%s\r\n", value.length(), value);
        return formattedBulkString;
    }
    
}
