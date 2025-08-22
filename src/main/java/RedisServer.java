import client.ClientHandler;
import client.ClientHandlerV1;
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
    private ExecutorService evictionExecutor;
    private KeyStoreV1<String, String> keyStore;
    private KeyReaper keyStoreEvictorService;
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
        keyStore = new KeyStoreV1<>();
        keyStoreEvictorService = new KeyReaperImpl();
        evictionExecutor = Executors.newSingleThreadExecutor();

        // Create a bounded thread pool with a custom rejection handler
        clientExecutor = new ThreadPoolExecutor(
            5,                          // Core pool size
            MAX_CLIENT_THREADS,         // Maximum pool size
            60L, TimeUnit.SECONDS,      // Keep alive time for idle threads
            new LinkedBlockingQueue<>(100), // Queue capacity
            new ThreadPoolExecutor.CallerRunsPolicy() { // Rejection policy
                @Override
                public void rejectedExecution(Runnable r, ThreadPoolExecutor executor) {
                    if (!executor.isShutdown()) {
                        System.out.println("Thread pool is full, connection rejected");
                        // Use the default CallerRunsPolicy behavior as fallback
                        super.rejectedExecution(r, executor);
                    }
                }
            }
        );

        serverSocket = new ServerSocket(port);
        serverSocket.setReuseAddress(true);

        // Start the key eviction service
        evictionExecutor.execute(() -> {
            while (!Thread.currentThread().isInterrupted() && !serverSocket.isClosed()) {
                try {
                    Thread.sleep(1000);
//                    keyStoreEvictorService.evictExpiredKeys(keyStore);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    System.out.println("Key eviction service interrupted");
                    break;
                }
            }
            System.out.println("Key eviction service stopped");
        });

        // Start the server thread
        running.set(true);
        serverThread = new Thread(() -> {
            try {
                System.out.println("Server is running and accepting connections");
                while (running.get() && !serverSocket.isClosed()) {
                    ClientHandler clientHandler = new ClientHandlerV1();
                    clientExecutor.submit(() -> clientHandler.handle(serverSocket));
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

        // Shutdown the executors
        shutdownExecutor(clientExecutor, "Client executor");
        shutdownExecutor(evictionExecutor, "Eviction executor");

        // Wait for the server thread to finish
        try {
            if (serverThread != null) {
                serverThread.join(5000); // Wait up to 5 seconds
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("Interrupted while waiting for server thread to stop");
        }

        System.out.println("Redis server stopped");
    }

    private void shutdownExecutor(ExecutorService executor, String name) {
        if (executor != null && !executor.isShutdown()) {
            executor.shutdown();
            try {
                if (!executor.awaitTermination(5, TimeUnit.SECONDS)) {
                    System.out.println(name + " did not terminate in time, forcing shutdown");
                    executor.shutdownNow();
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
