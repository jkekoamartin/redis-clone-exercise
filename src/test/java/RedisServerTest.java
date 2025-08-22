import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.PrintStream;
import java.net.Socket;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test for Redis server startup and shutdown.
 */
public class RedisServerTest {
    private RedisServer server;
    private final ByteArrayOutputStream outContent = new ByteArrayOutputStream();
    private final PrintStream originalOut = System.out;
    private static final int PORT = 16379; // Use a different port than the default to avoid conflicts

    @BeforeEach
    public void setUp() {
        // Redirect System.out to capture logs
        System.setOut(new PrintStream(outContent));
        server = new RedisServer(PORT);
    }

    @AfterEach
    public void tearDown() {
        // Stop the server if it's still running
        if (server != null && server.isRunning()) {
            server.stop();
        }
        // Restore original System.out
        System.setOut(originalOut);
    }

    @Test
    public void testServerStartupAndShutdown() throws IOException, InterruptedException {
        // Start the server
        server.start();
        
        // Wait a bit for the server to start
        TimeUnit.SECONDS.sleep(1);
        
        // Verify the server is running
        assertTrue(server.isRunning(), "Server should be running");
        
        // Verify startup logs
        String logs = outContent.toString();
        System.setOut(originalOut); // Temporarily restore original out to print debug info
        System.out.println("[DEBUG_LOG] Startup logs: " + logs);
        System.setOut(new PrintStream(outContent)); // Redirect again
        
        assertTrue(logs.contains("Starting Redis server"), "Startup log should be present");
        assertTrue(logs.contains("Server is running and accepting connections"), "Running log should be present");
        
        // Connect to the server and send a PING command
        try (Socket socket = new Socket("localhost", PORT)) {
            OutputStream out = socket.getOutputStream();
            InputStream in = socket.getInputStream();
            
            // Send PING command in RESP format
            out.write("*1\r\n$4\r\nPING\r\n".getBytes());
            out.flush();
            
            // Read response
            byte[] buffer = new byte[1024];
            int bytesRead = in.read(buffer);
            String response = new String(buffer, 0, bytesRead);
            
            System.setOut(originalOut); // Temporarily restore original out to print debug info
            System.out.println("[DEBUG_LOG] PING response: " + response);
            System.setOut(new PrintStream(outContent)); // Redirect again
            
            assertEquals("+PONG\r\n", response, "Server should respond to PING with PONG");
        }
        
        // Stop the server
        server.stop();
        
        // Wait a bit for the server to stop
        TimeUnit.SECONDS.sleep(1);
        
        // Verify the server is stopped
        assertFalse(server.isRunning(), "Server should be stopped");
        
        // Verify shutdown logs
        logs = outContent.toString();
        System.setOut(originalOut); // Restore original out to print debug info
        System.out.println("[DEBUG_LOG] Complete logs: " + logs);
        
        assertTrue(logs.contains("Stopping Redis server"), "Shutdown log should be present");
        assertTrue(logs.contains("Redis server stopped"), "Stopped log should be present");
    }
}