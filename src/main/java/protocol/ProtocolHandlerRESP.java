package protocol;

import java.util.ArrayList;
import java.util.List;

public class ProtocolHandlerRESP implements ProtocolHandler {

    @Override
    public List<String> decode(String message) {
        // Replace escaped \r\n with actual CRLF for testing
        message = message.replace("\\r\\n", "\r\n");

        List<String> result = new ArrayList<>();

        // Check if it's an array
        if (message.startsWith("*")) {
            int i = 1;
            // Find the end of the array size number
            while (i < message.length() && message.charAt(i) != '\r') {
                i++;
            }

            // Parse array size
            int arraySize = Integer.parseInt(message.substring(1, i));
            i += 2; // Skip \r\n

            // Parse each bulk string in the array
            for (int j = 0; j < arraySize; j++) {
                // Check if it's a bulk string
                if (message.charAt(i) == '$') {
                    i++; // Skip $

                    // Find the end of the string length number
                    int lengthStart = i;
                    while (i < message.length() && message.charAt(i) != '\r') {
                        i++;
                    }

                    // Parse string length
                    int strLength = Integer.parseInt(message.substring(lengthStart, i));
                    i += 2; // Skip \r\n

                    // Extract the string
                    String value = message.substring(i, i + strLength);
                    result.add(value);

                    i += strLength + 2; // Skip string content and \r\n
                }
            }
        }

        return result;
    }

    @Override
    public List<String> parseCommand(String message) {
        // Replace escaped \r\n with actual CRLF for testing
        message = message.replace("\\r\\n", "\r\n");

        List<String> result = new ArrayList<>();

        // Handle simple text protocol (e.g., "PING")
        if (!message.startsWith("*")) {
            // Split by whitespace for simple commands
            String[] parts = message.split("\\s+");
            for (String part : parts) {
                result.add(part);
            }
            return result;
        }

        // Handle RESP protocol
        return decode(message);
    }

    @Override
    public String encode(String message) {
        // Format the message according to RESP protocol for bulk strings
        // Format: $<length>\r\n<content>\r\n
        return encodeBulkString(message);
    }

    /**
     * Encodes a simple string according to RESP protocol
     * Format: +<content>\r\n
     */
    public String encodeSimpleString(String message) {
        return "+" + message + "\r\n";
    }

    /**
     * Encodes an error according to RESP protocol
     * Format: -<content>\r\n
     */
    public String encodeError(String message) {
        return "-" + message + "\r\n";
    }

    /**
     * Encodes an integer according to RESP protocol
     * Format: :<number>\r\n
     */
    public String encodeInteger(long number) {
        return ":" + number + "\r\n";
    }

    /**
     * Encodes a bulk string according to RESP protocol
     * Format: $<length>\r\n<content>\r\n
     */
    public String encodeBulkString(String message) {
        return "$" + message.length() + "\r\n" + message + "\r\n";
    }

    /**
     * Encodes an array according to RESP protocol
     * Format: *<count>\r\n<elements...>
     */
    public String encodeArray(List<String> elements) {
        StringBuilder result = new StringBuilder();
        result.append("*").append(elements.size()).append("\r\n");

        for (String element : elements) {
            result.append(encodeBulkString(element));
        }

        return result.toString();
    }
}
