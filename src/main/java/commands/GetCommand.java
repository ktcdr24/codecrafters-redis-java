package commands;

import java.util.List;

import datastore.SimpleCache;

public class GetCommand implements Command {

    @Override
    public String execute(List<String> args) {
        String value = SimpleCache.getInstance().get(args.get(0));
        if (value == null) {
            // if not exists, return null bulk string - https://redis.io/docs/latest/develop/reference/protocol-spec/#null-bulk-strings
            return "$-1\r\n";
        }

        String formattedBulkString = String.format("$%d\r\n%s\r\n", value.length(), value);
        return formattedBulkString;
    }
    
}
