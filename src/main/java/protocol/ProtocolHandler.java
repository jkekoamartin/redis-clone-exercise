package protocol;

import java.util.List;

public interface ProtocolHandler {
    /**
     * Decode a RESP message into a list of strings.
     * 
     * @param message The RESP message to decode
     * @return A list of strings extracted from the message
     */
    List<String> decode(String message);

    /**
     * Encode a string as a RESP message.
     * 
     * @param message The string to encode
     * @return The encoded RESP message
     */
    String encode(String message);

    /**
     * Parse a RESP message into a command and arguments.
     * 
     * @param message The RESP message to parse
     * @return A list where the first element is the command and the rest are arguments
     */
    List<String> parseCommand(String message);
}
