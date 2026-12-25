package helper;

import java.util.List;

public class RESPFormatter {

    public static final String TERMINATOR = "\r\n";

    public static final String NULL_SIMPLE_STRING = "+" + TERMINATOR;

    public static final String NULL_BULK_STRING = "$-1" + TERMINATOR;

    public static final String NULL_ARRAY = "*-1" + TERMINATOR;

    public static final String EMPTY_ARRAY = "*0" + TERMINATOR;
    
    public static String formatInt(int value) {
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

    public static String formatSimpleError(String errorString) {
        return String.format("-%s%s", errorString, TERMINATOR);
    }
    
}
