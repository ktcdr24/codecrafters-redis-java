package channel;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

import client.ClientHandler;

public class ChannelManager {

    private final Map<String, Set<ClientHandler>> subscriptionsByChannelNameMap = new HashMap<>();

    public int registerSubscription(String channelName, ClientHandler client) {
        subscriptionsByChannelNameMap.computeIfAbsent(channelName, key -> new HashSet<>()).add(client);
        return subscriptionsByChannelNameMap.get(channelName).size();
    }

    public int unregisterSubscription(String channelName, ClientHandler client) {
        subscriptionsByChannelNameMap.computeIfPresent(channelName, (key, subs) -> {
            subs.remove(client);
            return subs.isEmpty() ? null : subs;
        });
        return subscriptionsByChannelNameMap.getOrDefault(channelName, Set.of()).size();
    }

    public void unregister(ClientHandler client) {
        Iterator<Map.Entry<String, Set<ClientHandler>>> i = subscriptionsByChannelNameMap.entrySet().iterator();
        while (i.hasNext()) {
            Map.Entry<String, Set<ClientHandler>> entry = i.next();
            entry.getValue().remove(client);
            if (entry.getValue().isEmpty()) {
                i.remove();
            }
        }
    }

    public int publish(String channelName, String message) {
        Set<ClientHandler> clients = subscriptionsByChannelNameMap.get(channelName);
        if (clients == null) {
            return 0;
        }

        clients.stream().forEach(client -> client.deliverMessage(channelName, message));
        return clients.size();
    }
    
}
