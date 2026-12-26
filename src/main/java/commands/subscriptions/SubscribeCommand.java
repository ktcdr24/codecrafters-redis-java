package commands.subscriptions;

import java.util.ArrayList;
import java.util.List;

import commands.CommandResult;
import resp.RespValue.RespArray;
import resp.RespValue.RespBulkString;
import resp.RespValue.RespNumber;

public class SubscribeCommand extends SubscriptionCommand {

    @Override
    public CommandResult execute(List<String> args, ClientContext clientContext) {
        String channelName = args.get(0);

        int subscriptionCount = clientContext.client().addSubscription(channelName);
        clientContext.client().enterSubscribeMode();

        List<String> commandResultItems = new ArrayList<>();
        commandResultItems.add(new RespBulkString("subscribe").format());
        commandResultItems.add(new RespBulkString(channelName).format());
        commandResultItems.add(new RespNumber(subscriptionCount).format());
        return new CommandResult.Immediate(new RespArray(commandResultItems).format());
    }
    
}
