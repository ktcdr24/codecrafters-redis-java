package datastore;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class SimpleCache {
    
    private static SimpleCache INSTANCE = null;

    record CacheValue(String value, long expiresAtMills) {}

    private final Map<String, CacheValue> cache;

    public static final SimpleCache getInstance() {
        if (INSTANCE == null) {
            INSTANCE = new SimpleCache();
        }
        return INSTANCE;
    }

    private SimpleCache() {
        cache = new HashMap<>();
    }

    public void set(String key, String value, Optional<Long> expiryMills) {
        if (expiryMills.isPresent()) {
            cache.put(key, new CacheValue(value, System.currentTimeMillis() + expiryMills.get()));
        } else {
            cache.put(key, new CacheValue(value, 0L));
        }
    }

    public String get(String key) {
        CacheValue value = cache.get(key);
        if (value == null) {
            return null;
        }

        if (value.expiresAtMills != 0L && value.expiresAtMills <= System.currentTimeMillis()) {
            // value expired, return null
            cache.remove(key);
            return null;
        }

        return value.value();
    }

    public boolean exists(String key) {
        return get(key) != null;
    }

}
