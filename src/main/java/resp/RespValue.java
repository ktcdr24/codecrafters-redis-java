package resp;

import static resp.RespFormatter.EMPTY_ARRAY;
import static resp.RespFormatter.NULL_ARRAY;
import static resp.RespFormatter.NULL_BULK_STRING;
import static resp.RespFormatter.NULL_SIMPLE_STRING;
import static resp.RespFormatter.TERMINATOR;

import java.util.List;

public sealed interface RespValue {

    String format();
    void formatTo(StringBuilder sb);

    record RespSimpleString(String value) implements RespValue {
        @Override
        public void formatTo(StringBuilder sb) {
            sb.append(format());
        }

        @Override
        public String format() {
            if (value == null) {
                return NULL_SIMPLE_STRING;
            }
            return String.format("+%s%s", value, TERMINATOR);
        }
    }
    
    record RespBulkString(String value) implements RespValue {
        @Override
        public void formatTo(StringBuilder sb) {
            sb.append(format());
        }

        @Override
        public String format() {
            if (value == null) {
                return NULL_BULK_STRING;
            }
            return String.format("$%d%s%s%s", value.length(), TERMINATOR, value, TERMINATOR);
        }
    }

    record RespSimpleError(String value) implements RespValue {
        @Override
        public void formatTo(StringBuilder sb) {
            sb.append(format());
        }

        @Override
        public String format() {
            return String.format("-%s%s", value, TERMINATOR);
        }
    }

    record RespNumber(long value) implements RespValue {
        @Override
        public void formatTo(StringBuilder sb) {
            sb.append(format());
        }

        @Override
        public String format() {
            return String.format(":%d%s", value, TERMINATOR);
        }
    }

    record RespArray(List<String> respFormattedValues) implements RespValue {
        @Override
        public void formatTo(StringBuilder sb) {
            sb.append(format());
        }

        @Override
        public String format() {
            if (respFormattedValues == null) {
                return NULL_ARRAY;
            }
            
            if (respFormattedValues.isEmpty()) {
                return EMPTY_ARRAY;
            }

            StringBuilder toReturn = new StringBuilder();

            int size = respFormattedValues.size();
            toReturn.append(String.format("*%d%s", size, TERMINATOR));
            for (String value : respFormattedValues) {
                toReturn.append(value);
            }

            return toReturn.toString();
        }
    }

}
