package commands.streams;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import commands.Command;
import commands.CommandResult;
import datastore.RedisDatastore;
import datastore.RedisValue.StreamEntry;
import datastore.RedisValue.StreamId;
import resp.RespFormatter;

public class XAddCommand implements Command {

    public final RedisDatastore datastore;

    public XAddCommand(RedisDatastore datastore) {
        this.datastore = datastore;
    }

    @Override
    public CommandResult execute(List<String> args, ClientContext clientContext) {
        try {
            validateArgs(args);
            String key = args.get(0);

            // Parse StreamId
            StreamId streamId = null;
            String[] parts = args.get(1).split("-");

            if (parts.length == 1 && parts[0].equalsIgnoreCase("*")) {
                // if streamId is *, use Unix time in milliseconds as timestamp 
                Long timestamp = System.currentTimeMillis();
                streamId = datastore.getNextStreamId(key, timestamp);
            } else if (parts.length == 2 && parts[1].equalsIgnoreCase("*")) {
                // generate next sequence number
                Long timestamp = Long.parseLong(parts[0]);
                streamId = datastore.getNextStreamId(key, timestamp);
            } else {
                streamId = new StreamId(Long.parseLong(parts[0]), Long.parseLong(parts[1]));
            }

            Map<String, String> kvMap = new HashMap<>();
            for (int i=2; i<args.size(); i+=2) {
                kvMap.put(args.get(i), args.get(i+1));
            }
            StreamEntry streamEntry = new StreamEntry(kvMap);

            String response = datastore.addToStream(key, streamId, streamEntry);
            return new CommandResult.Immediate(RespFormatter.formatBulkString(response));
        } catch (IllegalArgumentException e) {
            return new CommandResult.Immediate(RespFormatter.formatSimpleError(e.getMessage()));
        }
    }

    private void validateArgs(List<String> args) {
        if (args.size() < 4 || args.size() % 2 != 0) {
            throw new IllegalArgumentException("XADD requires atleast 4 params");
        }

        String streamId = args.get(1);
        if (!StreamId.STREAM_ID_REGEX_PATTERNS.stream().anyMatch(regex -> streamId.matches(regex))) {
            throw new IllegalArgumentException("XADD streamId param is not valid");
        }
    }
    
}
