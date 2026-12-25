package datastore;

import java.util.LinkedList;
import java.util.Map;
import java.util.NavigableMap;

public sealed interface RedisValue {

    record NullValue() implements RedisValue {

        @Override
        public String getType() {
            return "none";
        }

    }
    
    record StringValue(String value) implements RedisValue {

        @Override
        public String getType() {
            return "string";
        }

    }

    record ListValue(LinkedList<String> values) implements RedisValue {

        @Override
        public String getType() {
            return "list";
        }

    }

    record StreamId(long timestamp, long sequence) implements Comparable<StreamId> {
        public static StreamId parse(String id) {
            String[] parts = id.split("-");
            return new StreamId(Long.parseLong(parts[0]), Long.parseLong(parts[1]));
        }

        @Override
        public String toString() {
            return timestamp + "-" + sequence;
        }

        @Override
        public int compareTo(StreamId o) {
            int result = Long.compare(this.timestamp, o.timestamp);
            return result != 0 ?
                result : Long.compare(this.sequence, o.sequence);
        }
    }

    record StreamEntry(Map<String, String> kvMap) {} 

    record StreamValue(NavigableMap<StreamId, StreamEntry> entries) implements RedisValue {

        @Override
        public String getType() {
            return "stream";
        }
    
    }

    public String getType();

}
