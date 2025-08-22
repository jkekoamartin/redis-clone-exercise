import client.ClientHandler;
import client.ClientHandlerV1;
import keystore.ExpirableKeyStore;
import keystore.ExpirableKeyStoreV1;
import keystore.KeyStoreV1;

import java.io.IOException;
import java.net.ServerSocket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Redis server implementation that can be started and stopped programmatically.
 */
public class RedisServer {
    private final int port;
    private ServerSocket serverSocket;
    private ThreadPoolExecutor clientExecutor;
    private final AtomicBoolean running = new AtomicBoolean(false);
    private Thread serverThread;

    // Limit the number of concurrent client connections
    private static final int MAX_CLIENT_THREADS = 50;

    /**
     * Create a new Redis server on the specified port.
     *
     * @param port The port to listen on
     */
    public RedisServer(int port) {
        this.port = port;

        // Add a shutdown hook to ensure resources are released when the JVM exits
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            if (isRunning()) {
                System.out.println("JVM shutdown detected, stopping server from shutdown hook...");
                stop();
            }
        }));
    }

    /**
     * Start the server in a separate thread.
     *
     * @throws IOException If the server socket cannot be created
     */
    public void start() throws IOException {
        if (running.get()) {
            System.out.println("Server is already running");
            return;
        }

        System.out.println("Starting Redis server on port " + port);

        // Initialize resources

        // Create a bounded thread pool with a custom rejection handler
        clientExecutor = new ThreadPoolExecutor(
            5,                          // Core pool size
            MAX_CLIENT_THREADS,         // Maximum pool size
            10L, TimeUnit.SECONDS,      // Reduced keep alive time for idle threads
            new LinkedBlockingQueue<>(100), // Queue capacity
            new ThreadPoolExecutor.CallerRunsPolicy() { // Rejection policy
                @Override
                public void rejectedExecution(Runnable r, ThreadPoolExecutor executor) {
                    if (!executor.isShutdown()) {
                        System.out.println("Thread pool is full, connection rejected");
                        // Use the default CallerRunsPolicy behavior as fallback
                        super.rejectedExecution(r, executor);
                    } else {
                        System.out.println("Executor is shutdown, rejecting execution");
                    }
                }
            }
        );

        // Allow core threads to time out to help with shutdown
        clientExecutor.allowCoreThreadTimeOut(true);

        serverSocket = new ServerSocket(port);
        serverSocket.setReuseAddress(true);
        serverSocket.setSoTimeout(1000); // Set timeout to ensure accept() doesn't block indefinitely

        // Start the server thread
        running.set(true);
        serverThread = new Thread(() -> {
            try {
                System.out.println("Server is running and accepting connections");
                while (running.get() && !serverSocket.isClosed()) {
                    try {
                        ClientHandler clientHandler = new ClientHandlerV1();
                        clientExecutor.submit(() -> clientHandler.handle(serverSocket));
                    } catch (Exception e) {
                        if (running.get()) {
                            System.out.println("Error handling client: " + e.getMessage());
                        }
                    }

                    // Check for thread interruption
                    if (Thread.currentThread().isInterrupted()) {
                        System.out.println("Server thread interrupted, stopping...");
                        break;
                    }
                }
            } catch (Exception e) {
                if (running.get()) {
                    System.out.println("Error in server thread: " + e.getMessage());
                    e.printStackTrace();
                }
            }
            System.out.println("Server thread stopped");
        });

        serverThread.start();
    }

    /**
     * Stop the server gracefully.
     */
    public void stop() {
        if (!running.get()) {
            System.out.println("Server is not running");
            return;
        }

        System.out.println("Stopping Redis server...");
        running.set(false);

        // Close the server socket to stop accepting new connections
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
        } catch (IOException e) {
            System.out.println("Error closing server socket: " + e.getMessage());
        }

        // Shutdown the executors - first try to interrupt all running tasks
        if (clientExecutor != null && !clientExecutor.isShutdown()) {
            // Attempt to interrupt all running tasks
            clientExecutor.shutdownNow();
        }

        // Then do a proper shutdown with timeout
        shutdownExecutor(clientExecutor, "Client executor");

        // Interrupt the server thread to ensure it exits quickly
        if (serverThread != null && serverThread.isAlive()) {
            serverThread.interrupt();
        }

        // Wait for the server thread to finish
        try {
            if (serverThread != null) {
                serverThread.join(1000); // Wait up to 1 second
                if (serverThread.isAlive()) {
                    System.out.println("Server thread did not stop in time, forcing stop");
                    // Force stop is not recommended but might be necessary in some cases
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("Interrupted while waiting for server thread to stop");
        }

        System.out.println("Redis server stopped");
    }

    private void shutdownExecutor(ExecutorService executor, String name) {
        if (executor != null && !executor.isShutdown()) {
            // First try to shutdown gracefully
            executor.shutdown();
            try {
                // Wait a shorter time for termination
                if (!executor.awaitTermination(1, TimeUnit.SECONDS)) {
                    System.out.println(name + " did not terminate in time, forcing shutdown");
                    // Force shutdown
                    executor.shutdownNow();
                    // Wait a bit more for tasks to respond to being cancelled
                    if (!executor.awaitTermination(1, TimeUnit.SECONDS)) {
                        System.out.println(name + " did not terminate after forced shutdown");
                    }
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.out.println("Interrupted while shutting down " + name);
                executor.shutdownNow();
            }
        }
    }

    /**
     * Check if the server is running.
     *
     * @return true if the server is running, false otherwise
     */
    public boolean isRunning() {
        return running.get() && serverSocket != null && !serverSocket.isClosed();
    }
}
