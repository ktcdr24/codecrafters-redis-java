package commands.subscriptions;

import java.util.List;

import commands.CommandResult;
import resp.RespValue;

public class PublishCommand extends SubscriptionCommand {

    @Override
    public CommandResult execute(List<String> args, ClientContext clientContext) {
        String channelName = args.get(0);
        String message = args.get(1);

        int clientSubscribedToChanne = clientContext.client().publish(channelName, message);
        return new CommandResult.Immediate(new RespValue.RespNumber(clientSubscribedToChanne).format());
    }
    
}
