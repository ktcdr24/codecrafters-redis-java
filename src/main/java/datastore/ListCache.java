package datastore;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ListCache {
    
    record ListValueCache(List<String> values) {}

    private final Map<String, ListValueCache> cache;

    private static ListCache INSTANCE;

    public static ListCache getInstance() {
        if (INSTANCE == null) {
            INSTANCE = new ListCache();
        }
        return INSTANCE;
    }

    private ListCache() {
        this.cache = new HashMap<>();
    }

    /**
     * Add value and returns size of list after value is added
     */
    public int add(String key, String value) {
        ListValueCache cacheValue = cache.computeIfAbsent(key, k -> new ListValueCache(new ArrayList<>()));
        cacheValue.values().add(value);
        return cacheValue.values().size();
    }

}
