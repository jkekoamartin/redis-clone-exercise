package protocol;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ProtocolHandlerRESPTest {
    @Test
    void decodeHey() {
        ProtocolHandlerRESP protocolHandlerRESP = new ProtocolHandlerRESP();
        // Use a String parameter for decode()
        List<String> result = protocolHandlerRESP.decode("*2\\r\\n$4\\r\\nECHO\\r\\n$3\\r\\nhey\\r\\n");

        assertEquals(2, result.size());
        assertEquals("ECHO", result.get(0));
        assertEquals("hey", result.get(1));
        // Simple assertion to verify test runner works
        assertNotNull(result, "Result should not be null");
    }

    @Test
    void decodePear() {
        ProtocolHandlerRESP protocolHandlerRESP = new ProtocolHandlerRESP();
        // Use a String parameter for decode()
        List<String> result = protocolHandlerRESP.decode("*2\\r\\n$4\\r\\nECHO\\r\\n$4\\r\\npear\\r\\n");

        assertEquals(2, result.size());
        assertEquals("ECHO", result.get(0));
        assertEquals("pear", result.get(1));
        // Simple assertion to verify test runner works
        assertNotNull(result, "Result should not be null");
    }

    @Test
    void encode() {
        ProtocolHandlerRESP protocolHandlerRESP = new ProtocolHandlerRESP();
        // Call encode with a test string
        String expected = "$3\\r\\nhey\\r\\n";

        String actual = protocolHandlerRESP.encode("hey");
        // Simple assertion to verify test runner works
        assertEquals(expected, actual);
        assertNotNull(actual, "Result should not be null");
    }
}
