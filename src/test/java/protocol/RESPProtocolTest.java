package protocol;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

/**
 * Comprehensive test for RESP protocol decoding according to the specification.
 * https://redis.io/docs/reference/protocol-spec/
 */
class RESPProtocolTest {

    @Test
    void testDecodeRESPArray() {
        ProtocolHandlerRESP handler = new ProtocolHandlerRESP();
        
        // Test decoding a RESP array with two bulk strings (ECHO command)
        String input = "*2\r\n$4\r\nECHO\r\n$5\r\nmango\r\n";
        List<String> result = handler.decode(input);
        
        assertEquals(2, result.size());
        assertEquals("ECHO", result.get(0));
        assertEquals("mango", result.get(1));
        
        // Test with escaped \r\n (as might be received in tests)
        input = "*2\\r\\n$4\\r\\nECHO\\r\\n$5\\r\\nmango\\r\\n";
        result = handler.decode(input);
        
        assertEquals(2, result.size());
        assertEquals("ECHO", result.get(0));
        assertEquals("mango", result.get(1));
    }
    
    @Test
    void testEncodeBulkString() {
        ProtocolHandlerRESP handler = new ProtocolHandlerRESP();
        
        // Test encoding a bulk string
        String expected = "$5\r\nmango\r\n";
        String actual = handler.encode("mango");
        
        assertEquals(expected, actual);
        
        // Verify the first character is '$' (bulk string indicator)
        assertTrue(actual.startsWith("$"), "Response should start with '$'");
    }
    
    @Test
    void testEncodeSimpleString() {
        ProtocolHandlerRESP handler = new ProtocolHandlerRESP();
        
        // Test encoding a simple string
        String expected = "+PONG\r\n";
        String actual = handler.encodeSimpleString("PONG");
        
        assertEquals(expected, actual);
        
        // Verify the first character is '+' (simple string indicator)
        assertTrue(actual.startsWith("+"), "Response should start with '+'");
    }
    
    @Test
    void testEncodeError() {
        ProtocolHandlerRESP handler = new ProtocolHandlerRESP();
        
        // Test encoding an error
        String expected = "-Error message\r\n";
        String actual = handler.encodeError("Error message");
        
        assertEquals(expected, actual);
        
        // Verify the first character is '-' (error indicator)
        assertTrue(actual.startsWith("-"), "Response should start with '-'");
    }
    
    @Test
    void testEncodeInteger() {
        ProtocolHandlerRESP handler = new ProtocolHandlerRESP();
        
        // Test encoding an integer
        String expected = ":42\r\n";
        String actual = handler.encodeInteger(42);
        
        assertEquals(expected, actual);
        
        // Verify the first character is ':' (integer indicator)
        assertTrue(actual.startsWith(":"), "Response should start with ':'");
    }
    
    @Test
    void testEncodeArray() {
        ProtocolHandlerRESP handler = new ProtocolHandlerRESP();
        
        // Test encoding an array
        List<String> elements = List.of("ECHO", "mango");
        String expected = "*2\r\n$4\r\nECHO\r\n$5\r\nmango\r\n";
        String actual = handler.encodeArray(elements);
        
        assertEquals(expected, actual);
        
        // Verify the first character is '*' (array indicator)
        assertTrue(actual.startsWith("*"), "Response should start with '*'");
    }
}