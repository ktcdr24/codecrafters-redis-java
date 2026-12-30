package commands;

import java.util.List;

import redis.RedisInstanceProperties;
import redis.RedisInstanceType;
import resp.RespValue;

public class InfoCommand implements Command {

    private final RedisInstanceProperties properties;

    public InfoCommand(RedisInstanceProperties properties) {
        this.properties = properties;
    }

    @Override
    public CommandResult execute(List<String> args, ClientContext clientContext) {
        StringBuilder infoOutput = new StringBuilder();
        for (String section : args) {
            if (section.equalsIgnoreCase("REPLICATION")) {
                infoOutput.append("# Replication");
                infoOutput.append("role:").append(properties.instanceType() == RedisInstanceType.PRIMARY ? "master" : "slave");
                infoOutput.append("master_replid:").append(properties.primaryReplId());
                infoOutput.append("master_repl_offset:").append(properties.primaryReplicationOffset());
            }
        }
        return new CommandResult.Immediate(new RespValue.RespBulkString(infoOutput.toString()).format());
    }
    
}
