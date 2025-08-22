package client;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;

public class ClientHandlerV1 implements ClientHandler {


    @Override
    public void handle(ServerSocket serverSocket) {

        // we can wait on connections but need to timeout..
        Socket clientSocket = getClientSocket(serverSocket);
        OutputStream outputStream = getOutputStream(clientSocket);
        InputStream inputStream = getInputStream(clientSocket);

        // we need to read in comms from client. We're looking for a PING
        BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(inputStream));

        bufferedReader.lines().forEach(str -> {
                    if (str.equals("PING")) {
                        try {
                            outputStream.write("+PONG\r\n".getBytes());
                        } catch (IOException e) {
                            throw new RuntimeException(e);
                        }
                    }
                }
        );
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
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return clientSocket;
    }
}
