package commands.transaction;

import java.util.List;

import commands.CommandResult;
import commands.TransactionCommand;
import datastore.RedisDatastore;
import resp.RespValue.RespSimpleError;
import resp.RespValue.RespSimpleString;

public class WatchCommand extends TransactionCommand {

    private final RedisDatastore datastore;

    public WatchCommand(RedisDatastore datastore) {
        this.datastore = datastore;
    }

    @Override
    public CommandResult execute(List<String> args, ClientContext context) {
        if (context.client().hasActiveTransaction()) {
            return new CommandResult.Immediate(new RespSimpleError("ERR WATCH inside MULTI is not allowed").format());
        }
        args.stream().forEach(key -> {
            long currentVersion = datastore.getKeyVersion(key);
            context.client().registerLock(key, currentVersion);
        });
        
        return new CommandResult.Immediate(new RespSimpleString("OK").format());
    }
    
}
