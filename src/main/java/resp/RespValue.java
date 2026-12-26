package resp;

import static resp.RespFormatter.NULL_BULK_STRING;
import static resp.RespFormatter.NULL_SIMPLE_STRING;
import static resp.RespFormatter.TERMINATOR;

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

}
