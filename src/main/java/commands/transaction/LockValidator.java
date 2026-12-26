package commands.transaction;

import java.util.HashMap;
import java.util.Map;

import datastore.RedisDatastore;

public class LockValidator {

    private final RedisDatastore datastore;
    private Map<String, Long> keyToLockedVersionMap = new HashMap<>();

    public LockValidator(RedisDatastore datastore) {
        this.datastore = datastore;
    }

    public void register(String key, Long version) {
        keyToLockedVersionMap.putIfAbsent(key, version);
    }

    public boolean validateLocks() {
        return keyToLockedVersionMap.entrySet().stream()
            .anyMatch(entry -> {
                long currentVersion = datastore.getKeyVersion(entry.getKey());
                return currentVersion != entry.getValue();
            });
    }

    public void clear() {
        keyToLockedVersionMap.clear();
    }
    
}
