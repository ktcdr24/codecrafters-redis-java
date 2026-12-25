package commands;

import java.util.List;

import datastore.RedisDatastore;
import helper.RESPFormatter;

public class IncrCommand implements Command {

    private final RedisDatastore datastore;

    public IncrCommand(RedisDatastore datastore) {
        this.datastore = datastore;
    }

    @Override
    public CommandResult execute(List<String> args) {
        String key = args.get(0);
        try {
            long newValue = datastore.increment(key);
            return new CommandResult.Immediate(RESPFormatter.formatLong(newValue));
        } catch (ArithmeticException | IllegalArgumentException e) {
            return new CommandResult.Immediate(RESPFormatter.formatSimpleError("ERR value is not an integer or out of range"));
        }
    }
    
}
