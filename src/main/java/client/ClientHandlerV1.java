package client;

import keystore.ExpirableKeyStore;
import keystore.ExpirableKeyStoreV1;
import protocol.ProtocolHandler;
import protocol.ProtocolHandlerRESP;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;

public class ClientHandlerV1 implements ClientHandler {


    @Override
    public void handle(ServerSocket serverSocket) {
        Socket clientSocket = null;
        OutputStream outputStream = null;
        InputStream inputStream = null;

        try {
            // Check if the current thread is interrupted before accepting a connection
            if (Thread.currentThread().isInterrupted()) {
                // Don't log thread interruption as it's expected during shutdown
                return;
            }

            // we can wait on connections but need to timeout..
            try {
                // Set accept timeout to ensure we don't block indefinitely
                serverSocket.setSoTimeout(1000); // 1 second timeout
                clientSocket = getClientSocket(serverSocket);

                // Check if we got a valid client socket
                if (clientSocket == null) {
                    // Don't log null client sockets as they are expected due to timeouts
                    // This prevents log spam during normal operation
                    return;
                }
            } catch (IOException e) {
                // Check if we're shutting down
                if (Thread.currentThread().isInterrupted()) {
                    // Quietly exit if we're shutting down
                    return;
                }
                throw e;
            }

            try {
                outputStream = getOutputStream(clientSocket);
                inputStream = getInputStream(clientSocket);
            } catch (Exception e) {
                // Close the client socket if we failed to get streams
                closeQuietly(clientSocket);
                throw e;
            }

            ExpirableKeyStore<String, String> keyStore = new ExpirableKeyStoreV1<>();
            ProtocolHandler protocolHandler = new ProtocolHandlerRESP();
            // we need to read in comms from client
            CommandHandler commandHandler = new CommandHandlerRESP(protocolHandler, keyStore);

            // Read the entire message at once instead of line by line
            byte[] buffer = new byte[1024];
            int bytesRead;

            // Set socket timeout to ensure we don't block indefinitely on read
            if (clientSocket != null) {
                clientSocket.setSoTimeout(1000); // 1 second timeout
            }

            while ((bytesRead = inputStream.read(buffer)) != -1) {
                String command = new String(buffer, 0, bytesRead);
                // Only log commands in debug environments or when specifically needed
                // System.out.println("Received: " + command);
                commandHandler.handleCommand(command, outputStream);

                // Check if the current thread is interrupted
                if (Thread.currentThread().isInterrupted()) {
                    // Don't log thread interruption as it's expected during shutdown
                    break;
                }
            }
        } catch (IOException e) {
            // Only log errors if they're not due to socket being closed or interrupted
            if (!Thread.currentThread().isInterrupted() && 
                e.getMessage() != null && 
                !e.getMessage().contains("Socket is closed") &&
                !e.getMessage().contains("socket closed") &&
                !e.getMessage().contains("Connection reset") &&
                !e.getMessage().contains("Broken pipe")) {
                System.out.println("Error reading from client: " + e.getMessage());
            }
        } finally {
            // Close resources in finally block to ensure they're closed even if an exception occurs
            closeQuietly(inputStream);
            closeQuietly(outputStream);
            closeQuietly(clientSocket);
        }
    }

    private static InputStream getInputStream(Socket clientSocket) {
        InputStream inputStream;
        try {
            inputStream = clientSocket.getInputStream();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return inputStream;
    }

    private static OutputStream getOutputStream(Socket clientSocket) {
        OutputStream outputStream;
        try {
            outputStream = clientSocket.getOutputStream();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return outputStream;
    }

    private static Socket getClientSocket(ServerSocket serverSocket) {
        Socket clientSocket;
        try {
            clientSocket = serverSocket.accept();
            // Set socket options for quicker shutdown
            clientSocket.setKeepAlive(false);
            clientSocket.setSoLinger(true, 0); // Close socket immediately on close()
        } catch (java.net.SocketTimeoutException e) {
            // This is expected due to the timeout we set on the server socket
            // Just return null to indicate no connection was accepted
            // Don't log socket timeouts as they are normal and expected
            // This prevents log spam during normal operation
            return null;
        } catch (IOException e) {
            // Check if the thread is interrupted before throwing an exception
            if (Thread.currentThread().isInterrupted()) {
                // Quietly return null if we're shutting down
                return null;
            }
            throw new RuntimeException(e);
        }
        return clientSocket;
    }

    /**
     * Closes a Closeable resource without throwing exceptions.
     * 
     * @param closeable The resource to close
     */
    private void closeQuietly(Closeable closeable) {
        if (closeable != null) {
            try {
                closeable.close();
            } catch (IOException e) {
                // Don't log errors when closing resources during shutdown or if socket is already closed
                // This prevents log spam during normal operation
            }
        }
    }

    /**
     * Closes a Socket without throwing exceptions.
     * 
     * @param socket The socket to close
     */
    private void closeQuietly(Socket socket) {
        if (socket != null) {
            try {
                socket.close();
            } catch (IOException e) {
                // Don't log errors when closing sockets during shutdown or if socket is already closed
                // This prevents log spam during normal operation
            }
        }
    }
}
