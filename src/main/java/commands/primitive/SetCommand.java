package commands.primitive;

import java.util.List;
import java.util.Optional;

import commands.Command;
import commands.CommandResult;
import datastore.RedisDatastore;
import resp.RespValue.RespSimpleString;

public class SetCommand implements Command {

    private final RedisDatastore datastore;

    public SetCommand(RedisDatastore datastore) {
        this.datastore = datastore;
    }

    @Override
    public CommandResult execute(List<String> args, ClientContext clientContext) {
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

        datastore.setString(key, vaString, expiryMills);

        // SET command returns a simple string
        return new CommandResult.Immediate(new RespSimpleString("OK").format());
    }
    
}
