package commands.primitive;

import java.util.List;

import commands.Command;
import commands.CommandResult;
import datastore.RedisDatastore;
import resp.RespFormatter;

public class IncrCommand implements Command {

    private final RedisDatastore datastore;

    public IncrCommand(RedisDatastore datastore) {
        this.datastore = datastore;
    }

    @Override
    public CommandResult execute(List<String> args, ClientContext clientContext) {
        String key = args.get(0);
        try {
            long newValue = datastore.increment(key);
            return new CommandResult.Immediate(RespFormatter.formatLong(newValue));
        } catch (ArithmeticException | IllegalArgumentException e) {
            return new CommandResult.Immediate(RespFormatter.formatSimpleError("ERR value is not an integer or out of range"));
        }
    }
    
}
