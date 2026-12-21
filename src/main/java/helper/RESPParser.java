package helper;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * RESP is a Redis protocol for communication - https://redis.io/docs/latest/develop/reference/protocol-spec/#arrays
 * RESPParser
 */
public class RESPParser {
    
    public RESPParser() {
    }

    public List<String> parse(ByteBuffer input) {
        String line = readLine(input);

        // Every RESP starts with array
        if (line.isEmpty() || line.charAt(0) != '*') {
            throw new IllegalArgumentException("Expoected '*' at the begining of RESP input, got " + line.charAt(0));
        }
        
        return parseArray(input, Integer.parseInt(line.substring(1)));
    }

    private String readLine(ByteBuffer byteBuffer) {
        StringBuilder line = new StringBuilder();

        while (byteBuffer.hasRemaining()) {
            byte b = byteBuffer.get();

            if (b == '\r' && byteBuffer.hasRemaining()) {
                byte n = byteBuffer.get();
                if (n == '\n') {
                    return line.toString();
                }
                throw new IllegalArgumentException("Expected LF: \r is followed by " + n + ", Expected \n");
            }
            line.append((char) b);
        }

        throw new IllegalArgumentException("Expected LF at the end of input");
    }

    private List<String> parseArray(ByteBuffer byteBuffer, int arrayLength) {
        List<String> toReturn = new ArrayList<>();
        
        for (int i=0; i<arrayLength; i++) {
            toReturn.add(parseBulkString(byteBuffer));
        }
        
        return toReturn;
    }

    private String parseBulkString(ByteBuffer byteBuffer) {
        String stringHeaderLine = readLine(byteBuffer);
        Character first = stringHeaderLine.charAt(0);
        if (first != '$') {
            throw new IllegalArgumentException("Expected $ at begining of string, got " + first);
        }
        int expectedStringLength = Integer.parseInt(stringHeaderLine.substring(1));

        byte[] data = new byte[expectedStringLength];
        byteBuffer.get(data);

        if (byteBuffer.get() != '\r' || byteBuffer.get() != '\n') {
            throw new IllegalArgumentException("Expected CRLF");
        }

        return new String(data, StandardCharsets.UTF_8);
    }

}
