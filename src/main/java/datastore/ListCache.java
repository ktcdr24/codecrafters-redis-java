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
        return addAll(key, List.of(value));
    }

    public int addAll(String key, List<String> values) {
        ListValueCache cacheValue = cache.computeIfAbsent(key, k -> new ListValueCache(new ArrayList<>()));
        cacheValue.values().addAll(values);
        return cacheValue.values().size();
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
