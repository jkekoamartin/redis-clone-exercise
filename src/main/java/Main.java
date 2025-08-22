
import java.io.*;

public class Main {
    public static void main(String[] args) {
        // You can use print statements as follows for debugging, they'll be visible when running tests.
        System.out.println("Logs from your program will appear here!");

        // Default Redis port
        int port = 6379;

        // Create and start the Redis server
        RedisServer server = new RedisServer(port);

        try {
            server.start();

            // Add shutdown hook to stop the server gracefully when the JVM exits
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                System.out.println("Shutdown hook triggered, stopping server...");
                server.stop();
            }));

            // Keep the main thread alive
            while (server.isRunning()) {
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        } catch (IOException e) {
            System.out.println("Failed to start server: " + e.getMessage());
        }
    }
}
