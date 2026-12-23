package commands;

import java.util.List;
import java.util.Optional;

import datastore.RedisDatastore;
import helper.RESPFormatter;

public class BLPopCommand implements Command {
    
    private final RedisDatastore datastore;

    public BLPopCommand(RedisDatastore datastore) {
        this.datastore = datastore;
    }
    
    @Override
    public CommandResult execute(List<String> args) {
        String key = args.get(0);
        double timeoutSec = Double.parseDouble(args.get(1));

        Optional<String> response = executeLPop(key);
        if (response.isPresent()) {
            return new CommandResult.Immediate(response.get());
        }

        long deadlineMillis = timeoutSec == 0.0d ? Long.MAX_VALUE : System.currentTimeMillis() + (long) (timeoutSec * 1000);
        return new CommandResult.Deferred(List.of(key), deadlineMillis, () -> executeLPop(key));
    }

    public Optional<String> executeLPop(String key) {
        List<String> poppedValues = datastore.removeFirstN(key, 1);

        if (poppedValues == null || poppedValues.isEmpty()) {
            return Optional.empty();
        }

        return Optional.of(RESPFormatter.formatArray(List.of(key, poppedValues.get(0))));
    }
    
}
