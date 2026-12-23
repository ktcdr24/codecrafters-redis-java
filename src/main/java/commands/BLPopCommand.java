package commands;

import java.util.List;
import java.util.Optional;

import datastore.ListCache;
import helper.RESPFormatter;

public class BLPopCommand implements Command {
    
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
        String poppedValue = ListCache.getInstance().popFirst(key);

        if (poppedValue == null) {
            return Optional.empty();
        }

        return Optional.of(RESPFormatter.formatArray(List.of(key, poppedValue)));
    }
    
}
