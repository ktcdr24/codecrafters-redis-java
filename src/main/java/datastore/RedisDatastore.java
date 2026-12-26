package datastore;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.NavigableMap;
import java.util.Optional;
import java.util.TreeMap;

import datastore.RedisValue.ListValue;
import datastore.RedisValue.NullValue;
import datastore.RedisValue.StreamEntry;
import datastore.RedisValue.StreamId;
import datastore.RedisValue.StreamValue;
import datastore.RedisValue.StringValue;

public class RedisDatastore {

    public static final RedisValue NULL_VALUE = new NullValue();

    public static final StreamId MIN_STREAM_ID = new StreamId(0, 0);

    record Entry(RedisValue value, long expiresAtMills) {}
    
    private final Map<String, Entry> datastore;
    private final Map<String, Long> keyToVersionMap;

    public RedisDatastore() {
        this.datastore = new HashMap<>();
        this.keyToVersionMap = new HashMap<>();
    }

    public long getKeyVersion(String key) {
        processExpired(key);
        return keyToVersionMap.getOrDefault(key, 0L);
    }

    public void setString(String key, String value, Optional<Long> expiryMills) {
        if (expiryMills.isPresent()) {
            this.datastore.put(key, new Entry(new StringValue(value), System.currentTimeMillis() + expiryMills.get()));
            keyChanged(key);
        } else {
            this.datastore.put(key, new Entry(new StringValue(value), 0L));
            keyChanged(key);
        }
    }

    public String getString(String key) {
        RedisValue value = get(key);

        return switch (value) {
            case NullValue _ -> null;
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
            keyChanged(key);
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
            keyChanged(key);
            return list.values().size();
        }

        throw new IllegalArgumentException("WRONGTYPE");
    }

    public List<String> getListInRange(String key, int startInc, int endInc) {
        RedisValue value = get(key);

        if (value == NULL_VALUE) {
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
        
        if (value == NULL_VALUE) {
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

        if (!removed.isEmpty()) {
            keyChanged(key);
        }

        if (listValue.values().isEmpty()) {
            datastore.remove(key);
        }
        return removed;
    }

    public int getSize(String key) {
        RedisValue value = get(key);
        return switch (value) {
            case NullValue _ -> 0;
            case StringValue _ -> throw new IllegalArgumentException("WRONGTYPE");
            case ListValue l -> l.values().size();
            case StreamValue _ -> throw new IllegalArgumentException("WRONGTYPE");
        };
    }

    public String addToStream(String key, StreamId streamId, StreamEntry streamEntry) {
        if (streamId.compareTo(MIN_STREAM_ID) <= 0) {
            throw new IllegalArgumentException("ERR The ID specified in XADD must be greater than 0-0");
        }
    
        processExpired(key);        
        Entry entry = datastore.computeIfAbsent(key, k -> new Entry(new StreamValue(new TreeMap<>()), 0));

        RedisValue value = entry.value();
        if (!(value instanceof StreamValue)) {
            throw new IllegalArgumentException("WRONGTYPE");
        }

        StreamValue streamValue = (StreamValue) value;
        NavigableMap<StreamId, StreamEntry> entries = streamValue.entries();
        if (!entries.isEmpty() && streamId.compareTo(entries.lastKey()) <= 0) {
            throw new IllegalArgumentException("ERR The ID specified in XADD is equal or smaller than the target stream top item");
        }

        streamValue.entries().put(streamId, streamEntry);
        keyChanged(key);
        return streamId.toString();
    }

    public StreamId getNextStreamId(String key, long timestamp) {
        RedisValue value = get(key);

        // key not in data store, return the first acceptable sequence.
        if (value instanceof NullValue) {
            return new StreamId(timestamp, timestamp == 0L ? 1L : 0L); // 0-0 is not accepted
        }

        if (!(value instanceof StreamValue)) {
            throw new IllegalArgumentException("WRONGTYPE");
        }

        StreamValue streamValue = (StreamValue) value;
        if (!streamValue.entries().isEmpty() && streamValue.entries().lastKey().timestamp() == timestamp) {
            return new StreamId(timestamp, streamValue.entries().lastKey().sequence() + 1);
        } else {
            return new StreamId(timestamp, timestamp == 0L ? 1L : 0L);
        }
    }

    public StreamId getLastStreamId(String key) {
        RedisValue value = get(key);

        // key not in data store, return the first acceptable sequence.
        if (value instanceof NullValue) {
            return MIN_STREAM_ID;
        }

        if (!(value instanceof StreamValue)) {
            throw new IllegalArgumentException("WRONGTYPE");
        }

        StreamValue streamValue = (StreamValue) value;
        if (!streamValue.entries().isEmpty()) {
            return streamValue.entries().lastKey();
        } else {
            return MIN_STREAM_ID;
        }
    }

    public List<Map.Entry<StreamId, StreamEntry>> getStreamInRange(String key, StreamId start, boolean startInc, StreamId end, boolean endInc) {
        if (start.compareTo(end) > 0) {
            return List.of();
        }

        RedisValue value = get(key);
        if (value instanceof NullValue) {
            return List.of();
        }

        if (!(value instanceof StreamValue)) {
            throw new IllegalArgumentException("WRONGTYPE");
        }

        StreamValue streamValue = (StreamValue) value;
        return streamValue.entries()
            .subMap(start, startInc, end, endInc)
            .entrySet()
            .stream()
            .map(Map.Entry::copyOf)
            .toList();
    }

    public long increment(String key) {
        String value = getString(key);
        long l = value == null ? 0L : Long.parseLong(value);
        long newValue = Math.incrementExact(l);

        long expiresAtMills = value == null ? 0L : datastore.get(key).expiresAtMills();
        setString(key, Long.toString(newValue), expiresAtMills == 0L ? Optional.empty() : Optional.of(expiresAtMills));
        return newValue;
    }

    public String getType(String key) {
        RedisValue value = get(key);
        return value.getType();
    }

    public boolean exists(String key) {
        return get(key) != NULL_VALUE;
    }

    private RedisValue get(String key) {
        processExpired(key);
        Entry entry = datastore.get(key);
        return entry == null ? NULL_VALUE : entry.value();
    }

    private void processExpired(String key) {
        Entry entry = datastore.get(key);
        if (entry == null) {
            return;
        }

        if (isExpired(entry.expiresAtMills())) {
            datastore.remove(key);
            keyChanged(key);
        }
    }

    private boolean isExpired(long expiresAtMills) {
        return expiresAtMills != 0L && System.currentTimeMillis() >= expiresAtMills;
    }

    private void keyChanged(String key) {
        long currentVersion = keyToVersionMap.computeIfAbsent(key, k -> 0L);
        long newVersion = Math.incrementExact(currentVersion);
        keyToVersionMap.put(key, newVersion);
    }

}
