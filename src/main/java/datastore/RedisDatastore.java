package datastore;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.stream.Stream;

import datastore.RedisValue.ListValue;
import datastore.RedisValue.StreamEntry;
import datastore.RedisValue.StreamId;
import datastore.RedisValue.StreamValue;
import datastore.RedisValue.StringValue;

public class RedisDatastore {

    record Entry(RedisValue value, long expiresAtMills) {}
    
    private final Map<String, Entry> datastore;

    public RedisDatastore() {
        this.datastore = new HashMap<>();
    }

    public void setString(String key, String value, Optional<Long> expiryMills) {
        if (expiryMills.isPresent()) {
            this.datastore.put(key, new Entry(new StringValue(value), System.currentTimeMillis() + expiryMills.get()));
        } else {
            this.datastore.put(key, new Entry(new StringValue(value), 0L));
        }
    }

    public String getString(String key) {
        RedisValue value = get(key);

        return switch (value) {
            case null -> null;
            case StringValue s -> s.value();
            case ListValue _ -> throw new IllegalArgumentException("WRONGTYPE");
            case StreamValue _ -> throw new IllegalArgumentException("WRONGTYPE");
        };
    }

    public int addAllFirst(String key, List<String> values) {
        processExpired(key);
        Entry entry = datastore.computeIfAbsent(key, k -> new Entry(new ListValue(new LinkedList<>()), 0));

        if (entry.value() instanceof ListValue list) {
            for (String value : values) {
                list.values().addFirst(value);
            }
            return list.values().size();
        }

        throw new IllegalArgumentException("WRONGTYPE");
    }

    public int addAllLast(String key, List<String> values) {
        processExpired(key);
        Entry entry = datastore.computeIfAbsent(key, k -> new Entry(new ListValue(new LinkedList<>()), 0));

        if (entry.value() instanceof ListValue) {
            ListValue list = (ListValue) entry.value(); 
            list.values().addAll(values);
            return list.values().size();
        }

        throw new IllegalArgumentException("WRONGTYPE");
    }

    public List<String> getInRange(String key, int startInc, int endInc) {
        RedisValue value = get(key);

        if (value == null) {
            return List.of();
        }

        if (!(value instanceof ListValue)) {
            throw new IllegalArgumentException("WRONGTYPE");
        }

        ListValue list = (ListValue) value;
        int size = list.values().size();
        int startIncNormalized = startInc >= 0 ? startInc : Math.max(size + startInc, 0);
        int endIncNormalized = endInc >= 0 ? endInc : Math.max(size + endInc, 0);

        if (startIncNormalized >= size || startIncNormalized > endIncNormalized) {
            return List.of();
        }

        int endExclusive = Math.min(endIncNormalized, size - 1) + 1;
        return list.values().subList(startIncNormalized, endExclusive);
    }

    public List<String> removeFirstN(String key, int n) {
        RedisValue value = get(key);
        
        if (value == null) {
            return null;
        }

        if (!(value instanceof ListValue)) {
            throw new IllegalArgumentException("WRONGTYPE");
        }

        ListValue listValue = (ListValue) value;
        int remaining = n;
        List<String> removed = new ArrayList<>();
        while (remaining > 0 && !listValue.values().isEmpty()) {
            removed.add(listValue.values().pollFirst());
            remaining--;
        }

        if (listValue.values().isEmpty()) {
            datastore.remove(key);
        }
        return removed;
    }

    public int getSize(String key) {
        RedisValue value = get(key);
        return switch (value) {
            case null -> 0;
            case StringValue _ -> throw new IllegalArgumentException("WRONGTYPE");
            case ListValue l -> l.values().size();
            case StreamValue _ -> throw new IllegalArgumentException("WRONGTYPE");
        };
    }

    public String addToStream(String key, StreamId streamId, StreamEntry streamEntry) {
        processExpired(key);
        Entry entry = datastore.computeIfAbsent(key, k -> new Entry(new StreamValue(new TreeMap<>()), 0));

        RedisValue value = entry.value();
        if (!(value instanceof StreamValue)) {
            throw new IllegalArgumentException("WRONGTYPE");
        }

        StreamValue streamValue = (StreamValue) value;
        streamValue.entries().put(streamId, streamEntry);
        return streamId.toString();
    }

    public String getType(String key) {
        RedisValue value = get(key);
        return switch (value) {
            case null -> "none";
            case StringValue _ -> "string";
            case ListValue _ -> "list";
            case StreamValue _ -> "stream";
        };
    }

    public boolean exists(String key) {
        return get(key) != null;
    }

    private RedisValue get(String key) {
        processExpired(key);
        Entry entry = datastore.get(key);
        return entry == null ? null : entry.value();
    }

    private void processExpired(String key) {
        Entry entry = datastore.get(key);
        if (entry == null) {
            return;
        }

        if (isExpired(entry.expiresAtMills())) {
            datastore.remove(key);
        }
    }

    private boolean isExpired(long expiresAtMills) {
        return expiresAtMills != 0L && System.currentTimeMillis() >= expiresAtMills;
    }

}
