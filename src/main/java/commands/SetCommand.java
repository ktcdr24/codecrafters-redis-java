package commands;

import java.util.List;
import java.util.Optional;

import datastore.SimpleCache;

public class SetCommand implements Command {

    @Override
    public CommandResult execute(List<String> args) {
        String key = args.get(0);
        String vaString = args.get(1);

        Optional<Long> expiryMills = Optional.empty();
        int index = 2;
        while (index < args.size()) {
            if (args.get(index).equalsIgnoreCase("EX")) {
                expiryMills = Optional.of(Long.parseLong(args.get(index + 1)) * 1000);
            }
            if (args.get(index).equalsIgnoreCase("PX")) {
                expiryMills = Optional.of(Long.parseLong(args.get(index + 1)));
            }
            index = index + 2;
        }

        SimpleCache.getInstance().set(key, vaString, expiryMills);

        // SET command returns a simple string
        return new CommandResult.Immediate("+OK\r\n");
    }
    
}
