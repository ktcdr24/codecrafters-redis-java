package client;

import java.util.HashSet;
import java.util.Set;

public class ClientSubscriptions {
    
    private final Set<String> subscribedChannels = new HashSet<>();

    public int subscribe(String channelName) {
        subscribedChannels.add(channelName);
        return subscribedChannels.size();
    }

    public int unsubscribe(String channelName) {
        subscribedChannels.remove(channelName);
        return subscribedChannels.size();
    }

}
