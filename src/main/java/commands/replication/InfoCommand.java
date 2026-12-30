package commands.replication;

import static resp.RespFormatter.TERMINATOR;

import java.util.List;

import commands.Command;
import commands.CommandResult;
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
                boolean primary = properties.instanceType() == RedisInstanceType.PRIMARY;
                infoOutput.append("# Replication").append(TERMINATOR);
                infoOutput.append("role:").append(primary ? "master" : "slave").append(TERMINATOR);
                if (primary) {
                    infoOutput.append("master_replid:").append(properties.primaryReplId()).append(TERMINATOR);
                    infoOutput.append("master_repl_offset:").append(properties.primaryReplicationOffset()).append(TERMINATOR);
                }
            }
        }
        return new CommandResult.Immediate(new RespValue.RespBulkString(infoOutput.toString()).format());
    }
    
}
