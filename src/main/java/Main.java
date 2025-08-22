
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
                try {
                    server.stop();
                    // Add a small delay to ensure all resources are released
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    System.out.println("Shutdown hook interrupted");
                }
            }));

            // Keep the main thread alive
            while (server.isRunning()) {
                try {
                    Thread.sleep(500); // Check more frequently

                    // Check if the main thread has been interrupted
                    if (Thread.currentThread().isInterrupted()) {
                        System.out.println("Main thread interrupted, stopping server...");
                        server.stop();
                        break;
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    System.out.println("Main thread sleep interrupted, stopping server...");
                    server.stop();
                    break;
                }
            }
        } catch (IOException e) {
            System.out.println("Failed to start server: " + e.getMessage());
        }
    }
}
