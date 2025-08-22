package client;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayOutputStream;

/**
 * Test for the SET and GET commands.
 */
class SetGetCommandTest {

    @Test
    void testSetAndGetCommands() {
        CommandHandlerRESP commandHandler = new CommandHandlerRESP();
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

        // Test SET command
        String setCommand = "*3\r\n$3\r\nSET\r\n$5\r\nmykey\r\n$7\r\nmyvalue\r\n";
        commandHandler.handleCommand(setCommand, outputStream);

        String setResponse = outputStream.toString();
        System.out.println("[DEBUG_LOG] SET Response: " + setResponse);

        // Verify SET response is OK
        assertEquals("+OK\r\n", setResponse, "SET command should return +OK");

        // Reset output stream
        outputStream.reset();

        // Test GET command
        String getCommand = "*2\r\n$3\r\nGET\r\n$5\r\nmykey\r\n";
        commandHandler.handleCommand(getCommand, outputStream);

        String getResponse = outputStream.toString();
        System.out.println("[DEBUG_LOG] GET Response: " + getResponse);

        // Verify GET response contains the value
        assertEquals("$7\r\nmyvalue\r\n", getResponse, "GET command should return the value");
    }

    @Test
    void testGetNonExistentKey() {
        CommandHandlerRESP commandHandler = new CommandHandlerRESP();
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

        // Test GET command with non-existent key
        String getCommand = "*2\r\n$3\r\nGET\r\n$10\r\nnonexistent\r\n";
        commandHandler.handleCommand(getCommand, outputStream);

        String getResponse = outputStream.toString();
        System.out.println("[DEBUG_LOG] GET Non-existent Key Response: " + getResponse);

        // Verify GET response is null bulk string
        assertEquals("$-1\r\n", getResponse, "GET command with non-existent key should return null bulk string");
    }

    @Test
    void testSetOverwriteValue() {
        CommandHandlerRESP commandHandler = new CommandHandlerRESP();
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

        // Set initial value
        String setCommand1 = "*3\r\n$3\r\nSET\r\n$5\r\nmykey\r\n$7\r\nmyvalue\r\n";
        commandHandler.handleCommand(setCommand1, outputStream);
        outputStream.reset();

        // Set new value for the same key
        String setCommand2 = "*3\r\n$3\r\nSET\r\n$5\r\nmykey\r\n$8\r\nnewvalue\r\n";
        commandHandler.handleCommand(setCommand2, outputStream);

        String setResponse = outputStream.toString();
        System.out.println("[DEBUG_LOG] SET Overwrite Response: " + setResponse);

        // Verify SET response is OK
        assertEquals("+OK\r\n", setResponse, "SET command should return +OK");

        // Reset output stream
        outputStream.reset();

        // Get the new value
        String getCommand = "*2\r\n$3\r\nGET\r\n$5\r\nmykey\r\n";
        commandHandler.handleCommand(getCommand, outputStream);

        String getResponse = outputStream.toString();
        System.out.println("[DEBUG_LOG] GET After Overwrite Response: " + getResponse);

        // Verify GET response contains the new value
        assertEquals("$8\r\nnewvalue\r\n", getResponse, "GET command should return the new value");
    }

    @Test
    void testSetWithInvalidTTL() {
        CommandHandlerRESP commandHandler = new CommandHandlerRESP();
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

        // Test SET command with invalid TTL value
        String setCommand = "*5\r\n$3\r\nSET\r\n$5\r\nmykey\r\n$7\r\nmyvalue\r\n$2\r\npx\r\n$6\r\nasdfas\r\n";
        commandHandler.handleCommand(setCommand, outputStream);

        String setResponse = outputStream.toString();
        System.out.println("[DEBUG_LOG] SET Invalid TTL Response: " + setResponse);

        // Verify SET response is an error
        assertTrue(setResponse.startsWith("-"), "SET command with invalid TTL should return an error");
        assertTrue(setResponse.contains("invalid expire time"), "Error should mention invalid expire time");
    }

    @Test
    void testSetWithMissingTTLValue() {
        CommandHandlerRESP commandHandler = new CommandHandlerRESP();
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

        // Test SET command with missing TTL value
        String setCommand = "*4\r\n$3\r\nSET\r\n$5\r\nmykey\r\n$7\r\nmyvalue\r\n$2\r\npx\r\n";
        commandHandler.handleCommand(setCommand, outputStream);

        String setResponse = outputStream.toString();
        System.out.println("[DEBUG_LOG] SET Missing TTL Value Response: " + setResponse);

        // Verify SET response is an error
        assertTrue(setResponse.startsWith("-"), "SET command with missing TTL value should return an error");
        assertTrue(setResponse.contains("wrong number of arguments") || 
                  setResponse.contains("syntax error") || 
                  setResponse.contains("invalid expire time"), 
                  "Error should mention wrong arguments, syntax error, or invalid expire time");
    }
}
