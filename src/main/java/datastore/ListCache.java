package datastore;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

public class ListCache {
    
    record ListValueCache(LinkedList<String> values) {}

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

    public int size(String key) {
        ListValueCache cacheValue = cache.get(key);
        if (cacheValue == null) {
            return 0;
        }
        return cacheValue.values().size();
    }

    public int appendAll(String key, List<String> values) {
        ListValueCache cacheValue = cache.computeIfAbsent(key, k -> new ListValueCache(new LinkedList<>()));
        cacheValue.values().addAll(values);
        return cacheValue.values().size();
    }

    public int prependAll(String key, List<String> values) {
        ListValueCache cacheValue = cache.computeIfAbsent(key, k -> new ListValueCache(new LinkedList<>()));
        for (String value : values) {
            cacheValue.values().addFirst(value);
        }
        return cacheValue.values().size();
    }

    public String popFirst(String key) {
        ListValueCache cacheValue = cache.get(key);
        if (cacheValue == null) {
            return null;
        }

        String value = cacheValue.values().pollFirst();
        if (cacheValue.values().isEmpty()) {
            cache.remove(key);
        }
        return value;
    }

    /**
     * Get items in range [start, end]
     * negative numbers are offset from the end. -1 --> last element of the list, -2 --> second last element, etc.
     */
    public List<String> getInRange(String key, int startInc, int endInc) {
        ListValueCache cacheValue = cache.get(key);

        if (cacheValue == null) {
            return List.of();
        }

        int size = cacheValue.values().size();
        int startIncNormalized = startInc >= 0 ? startInc : Math.max(size + startInc, 0);
        int endIncNormalized = endInc >= 0 ? endInc : Math.max(size + endInc, 0);

        if (startIncNormalized >= size || startIncNormalized > endIncNormalized) {
            return List.of();
        }

        int endExclusive = Math.min(endIncNormalized, size - 1) + 1;
        return cacheValue.values().subList(startIncNormalized, endExclusive);
    }

}
