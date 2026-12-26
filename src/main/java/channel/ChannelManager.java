package channel;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import client.ClientHandler;

public class ChannelManager {

    private final Map<String, Set<ClientHandler>> subscriptionsByChannelNameMap = new HashMap<>();

    public int addSubscription(String channelName, ClientHandler client) {
        subscriptionsByChannelNameMap.computeIfAbsent(channelName, key -> new HashSet<>()).add(client);
        return subscriptionsByChannelNameMap.get(channelName).size();
    }
    
}
