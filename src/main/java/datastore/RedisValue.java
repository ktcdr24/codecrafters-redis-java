package datastore;

import java.util.LinkedList;

public sealed interface RedisValue {
    
    record StringValue(String value) implements RedisValue {}

    record ListValue(LinkedList<String> values) implements RedisValue {}

}
