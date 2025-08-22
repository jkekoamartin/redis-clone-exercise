package client;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;

/**
 * Test for the ECHO command with "pineapple", simulating the exact scenario from the issue description.
 */
class EchoCommandPineappleTest {

    @Test
    void testEchoPineapple() {
        CommandHandlerRESP commandHandler = new CommandHandlerRESP();
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        
        // Test RESP protocol ECHO command with "pineapple" - exactly as in the issue description
        String command = "*2\r\n$4\r\nECHO\r\n$9\r\npineapple\r\n";
        commandHandler.handleCommand(command, outputStream);
        
        String response = outputStream.toString();
        System.out.println("[DEBUG_LOG] Response: " + response);
        
        // Verify the response is not empty
        assertFalse(response.isEmpty(), "Response should not be empty");
        
        // Verify the response starts with a valid RESP2 type indicator
        assertTrue(
            response.startsWith("$") || 
            response.startsWith("+") || 
            response.startsWith("-") || 
            response.startsWith(":") || 
            response.startsWith("*"),
            "Response should start with a valid RESP2 type indicator"
        );
        
        // Verify the response contains "pineapple"
        assertTrue(response.contains("pineapple"), "Response should contain 'pineapple'");
        
        // Verify the specific expected format for a bulk string
        assertEquals("$9\r\npineapple\r\n", response, "Response should be a bulk string with 'pineapple'");
    }
    
    @Test
    void testEchoWithEscapedNewlines() {
        CommandHandlerRESP commandHandler = new CommandHandlerRESP();
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        
        // Test RESP protocol ECHO command with escaped newlines
        String command = "*2\\r\\n$4\\r\\nECHO\\r\\n$9\\r\\npineapple\\r\\n";
        commandHandler.handleCommand(command, outputStream);
        
        String response = outputStream.toString();
        System.out.println("[DEBUG_LOG] Response with escaped newlines: " + response);
        
        // Verify the response is not empty
        assertFalse(response.isEmpty(), "Response should not be empty");
        
        // Verify the response starts with a valid RESP2 type indicator
        assertTrue(
            response.startsWith("$") || 
            response.startsWith("+") || 
            response.startsWith("-") || 
            response.startsWith(":") || 
            response.startsWith("*"),
            "Response should start with a valid RESP2 type indicator"
        );
        
        // Verify the specific expected format for a bulk string
        assertEquals("$9\r\npineapple\r\n", response, "Response should be a bulk string with 'pineapple'");
    }
}