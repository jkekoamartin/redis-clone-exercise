import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

public class Main {
    public static void main(String[] args) {
        // You can use print statements as follows for debugging, they'll be visible when running tests.
        System.out.println("Logs from your program will appear here!");

//      Uncomment this block to pass the first stage
        int port = 6379;

        try (final ServerSocket serverSocket = new ServerSocket(port)) {

            // Since the tester restarts your program quite often, setting SO_REUSEADDR
            // ensures that we don't run into 'Address already in use' errors
            serverSocket.setReuseAddress(true);
            // Wait for connection from client.

            try (ThreadPoolExecutor executor = (ThreadPoolExecutor) Executors.newCachedThreadPool()) {

                while (!serverSocket.isClosed()) {

                    executor.submit(() -> {

                        Socket clientSocket;

                        // we can wait on connections but need to timeout..
                        try {
                            clientSocket = serverSocket.accept();
                        } catch (IOException e) {
                            throw new RuntimeException(e);
                        }
                        OutputStream outputStream = null;
                        try {
                            outputStream = clientSocket.getOutputStream();
                        } catch (IOException e) {
                            throw new RuntimeException(e);
                        }

                        InputStream inputStream = null;
                        try {
                            inputStream = clientSocket.getInputStream();
                        } catch (IOException e) {
                            throw new RuntimeException(e);
                        }

                        // we need to read in comms from client. We're looking for a PING

                        BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(inputStream));

                        OutputStream finalOutputStream = outputStream;
                        bufferedReader.lines().forEach(str -> {
                                    if (str.equals("PING")) {
                                        try {
                                            finalOutputStream.write("+PONG\r\n".getBytes());
                                        } catch (IOException e) {
                                            throw new RuntimeException(e);
                                        }
                                    }
                                }
                        );
                    });

                }
            }


            // clean up if server shuts down

        } catch (IOException e) {
            System.out.println("IOException: " + e.getMessage());
        }
    }
}

