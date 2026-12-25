package commands;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import datastore.RedisDatastore;
import datastore.RedisValue.StreamEntry;
import datastore.RedisValue.StreamId;
import helper.RESPFormatter;

public class XAddCommand implements Command {

    public final RedisDatastore datastore;

    public XAddCommand(RedisDatastore datastore) {
        this.datastore = datastore;
    }

    @Override
    public CommandResult execute(List<String> args) {
        String key = args.get(0);
        StreamId streamId = StreamId.parse(args.get(1));
        Map<String, String> kvMap = new HashMap<>();
        for (int i=2; i<args.size(); i+=2) {
            kvMap.put(args.get(i), args.get(i+1));
        }
        StreamEntry streamEntry = new StreamEntry(kvMap);

        try {
            String response = datastore.addToStream(key, streamId, streamEntry);
            return new CommandResult.Immediate(RESPFormatter.formatBulkString(response));
        } catch (IllegalArgumentException e) {
            return new CommandResult.Immediate(RESPFormatter.formatSimpleError(e.getMessage()));
        }
    }
    
}
