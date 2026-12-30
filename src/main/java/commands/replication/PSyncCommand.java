package commands.replication;

import java.util.List;

import commands.Command;
import commands.CommandResult;
import redis.RedisInstanceProperties;
import resp.RespValue;

public class PSyncCommand implements Command {

    private final RedisInstanceProperties properties;

    public PSyncCommand(RedisInstanceProperties properties) {
        this.properties = properties;
    }

    @Override
    public CommandResult execute(List<String> args, ClientContext clientContext) {
        String result = String.format("FULLRESYNC %s %d", properties.primaryReplId(), properties.primaryReplicationOffset());
        return new CommandResult.Immediate(new RespValue.RespSimpleString(result).format());
    }

}