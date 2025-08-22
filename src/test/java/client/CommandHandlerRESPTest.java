package client;

import org.junit.jupiter.api.Test;
import protocol.ProtocolHandlerRESP;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;

import static org.junit.jupiter.api.Assertions.*;

class CommandHandlerRESPTest {

    @Test
    void handlePingCommand() {
        CommandHandlerRESP commandHandler = new CommandHandlerRESP();
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        
        // Test plain text PING command
        commandHandler.handleCommand("PING", outputStream);
        assertEquals("+PONG\r\n", outputStream.toString());
        
        // Reset output stream
        outputStream.reset();
        
        // Test RESP protocol PING command
        commandHandler.handleCommand("*1\r\n$4\r\nPING\r\n", outputStream);
        assertEquals("+PONG\r\n", outputStream.toString());
    }
    
    @Test
    void handleEchoCommand() {
        CommandHandlerRESP commandHandler = new CommandHandlerRESP();
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        
        // Test RESP protocol ECHO command
        commandHandler.handleCommand("*2\r\n$4\r\nECHO\r\n$5\r\nhello\r\n", outputStream);
        assertEquals("$5\r\nhello\r\n", outputStream.toString());
    }
    
    @Test
    void handleUnknownCommand() {
        CommandHandlerRESP commandHandler = new CommandHandlerRESP();
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        
        // Test unknown command
        commandHandler.handleCommand("*1\r\n$7\r\nUNKNOWN\r\n", outputStream);
        assertEquals("-ERR unknown command 'UNKNOWN'\r\n", outputStream.toString());
    }
}