package datastore;

import java.util.HashMap;
import java.util.Map;

public class SimpleCache {
    
    private final Map<String, String> cache;

    private static SimpleCache INSTANCE = null;

    public static final SimpleCache getInstance() {
        if (INSTANCE == null) {
            INSTANCE = new SimpleCache();
        }
        return INSTANCE;
    }

    private SimpleCache() {
        cache = new HashMap<>();
    }

    public void set(String key, String value) {
        cache.put(key, value);
    }

    public String get(String key) {
        return cache.get(key);
    }

    public boolean exists(String key) {
        return cache.containsKey(key);
    }

}
