package helper;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import datastore.RedisValue.StreamEntry;
import datastore.RedisValue.StreamId;

public class RESPFormatter {

    public static final String TERMINATOR = "\r\n";

    public static final String NULL_SIMPLE_STRING = "+" + TERMINATOR;

    public static final String NULL_BULK_STRING = "$-1" + TERMINATOR;

    public static final String NULL_ARRAY = "*-1" + TERMINATOR;

    public static final String EMPTY_ARRAY = "*0" + TERMINATOR;
    
    public static String formatInt(int value) {
        return String.format(":%d%s", value, TERMINATOR);
    }

    public static String formatLong(long value) {
        return String.format(":%d%s", value, TERMINATOR);
    }

    public static String formatSimpleString(String value) {
        if (value == null) {
            return NULL_SIMPLE_STRING;
        }
        return String.format("+%s%s", value, TERMINATOR);
    }

    public static String formatBulkString(String value) {
        if (value == null) {
            return NULL_BULK_STRING;
        }
        return String.format("$%d%s%s%s", value.length(), TERMINATOR, value, TERMINATOR);
    }

    public static String formatArray(List<String> values) {
        if (values == null) {
            return NULL_ARRAY;
        }
        
        if (values.isEmpty()) {
            return EMPTY_ARRAY;
        }

        StringBuilder toReturn = new StringBuilder();

        int size = values.size();
        toReturn.append(String.format("*%d%s", size, TERMINATOR));
        for (String value : values) {
            toReturn.append(formatBulkString(value));
        }

        return toReturn.toString();
    }

    public static String formatStreamArray(List<Map.Entry<StreamId, StreamEntry>> values) {
        if (values == null) {
            return NULL_ARRAY;
        }
        
        if (values.isEmpty()) {
            return EMPTY_ARRAY;
        }

        StringBuilder toReturn = new StringBuilder();

        toReturn.append(String.format("*%d%s",  values.size(), TERMINATOR));
        for (Map.Entry<StreamId, StreamEntry> entry : values) {
            List<String> itemsinKvMap = new ArrayList<>();
            for (Map.Entry<String, String> kvMapEntry : entry.getValue().kvMap().entrySet()) {
                itemsinKvMap.add(kvMapEntry.getKey());
                itemsinKvMap.add(kvMapEntry.getValue());
            }
            
            toReturn.append(String.format("*2%s", TERMINATOR));
            toReturn.append(formatBulkString(entry.getKey().toString()));
            toReturn.append(formatArray(itemsinKvMap));
        }

        return toReturn.toString();
    }

    public static String formatSimpleError(String errorString) {
        return String.format("-%s%s", errorString, TERMINATOR);
    }
    
}
