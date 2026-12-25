package commands;

import java.util.List;
import java.util.Map;

import datastore.RedisDatastore;
import datastore.RedisValue.StreamEntry;
import datastore.RedisValue.StreamId;
import helper.RESPFormatter;

public class XReadCommand implements Command {

    private final RedisDatastore datastore;

    public XReadCommand(RedisDatastore datastore) {
        this.datastore = datastore;
    }

    @Override
    public CommandResult execute(List<String> args) {
        String redisValue = args.get(0);
        if (redisValue.equalsIgnoreCase("STREAMS")) {
            List<String> streamsArgs = args.subList(1, args.size());
            int streamArgsSize = streamsArgs.size();
            if (streamArgsSize < 2 || streamArgsSize % 2 != 0) {
                return new CommandResult.Immediate(RESPFormatter.formatSimpleError("WRONGARGS"));
            }

            StringBuilder toReturn = new StringBuilder();
            toReturn.append(String.format("*%d%s", streamArgsSize/2, RESPFormatter.TERMINATOR));
            for (int i=0; i<streamArgsSize/2; i++) {
                String key = streamsArgs.get(i);
                StreamId startExc = parse(streamsArgs.get(i+ streamArgsSize/2), 0L);
                StreamId end = new StreamId(Long.MAX_VALUE, Long.MAX_VALUE);
                List<Map.Entry<StreamId, StreamEntry>> items = datastore.getStreamInRange(key, startExc, false, end, true);
                
                toReturn.append(String.format("*%d%s", 2, RESPFormatter.TERMINATOR));
                toReturn.append(RESPFormatter.formatBulkString(key));
                toReturn.append(RESPFormatter.formatStreamArray(items));
            }
            
            return new CommandResult.Immediate(toReturn.toString());
        }
        return null;
    }
    
    private StreamId parse(String arg, long defaultSeqNumber) {
        String[] parts = arg.split("-");
        if (parts.length == 1) {
            return new StreamId(Long.parseLong(parts[0]), defaultSeqNumber);
        } else {
            return new StreamId(Long.parseLong(parts[0]), Long.parseLong(parts[1]));
        }
    }

}
