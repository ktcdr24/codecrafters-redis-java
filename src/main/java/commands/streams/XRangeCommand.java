package commands.streams;

import java.util.List;
import java.util.Map;

import commands.Command;
import commands.CommandResult;
import datastore.RedisDatastore;
import datastore.RedisValue.StreamEntry;
import datastore.RedisValue.StreamId;
import resp.RespFormatter;

public class XRangeCommand implements Command {

    private final RedisDatastore datastore;

    public XRangeCommand(RedisDatastore datastore) {
        this.datastore = datastore;
    }

    @Override
    public CommandResult execute(List<String> args, ClientContext clientContext) {
        String key = args.get(0);

        String startIncString = args.get(1);        
        StreamId startInc = startIncString.equalsIgnoreCase("-") ? 
            new StreamId(0L, 0L) : 
            parse(startIncString, 0L);

        String endIncString = args.get(2);
        StreamId endInc = endIncString.equalsIgnoreCase("+") ? 
            new StreamId(Long.MAX_VALUE, Long.MAX_VALUE) : 
            parse(endIncString, Long.MAX_VALUE);

        List<Map.Entry<StreamId, StreamEntry>> itemsInRange =  datastore.getStreamInRange(key, startInc, true, endInc, true);
        return new CommandResult.Immediate(RespFormatter.formatStreamArray(itemsInRange));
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
