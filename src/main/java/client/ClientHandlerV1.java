package client;

import keystore.ExpirableKeyStore;
import keystore.ExpirableKeyStoreV1;
import keystore.KeyStore;
import keystore.KeyStoreV1;
import protocol.ProtocolHandler;
import protocol.ProtocolHandlerRESP;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.List;

public class ClientHandlerV1 implements ClientHandler {


    @Override
    public void handle(ServerSocket serverSocket) {

        // we can wait on connections but need to timeout..
        Socket clientSocket = getClientSocket(serverSocket);
        OutputStream outputStream = getOutputStream(clientSocket);
        InputStream inputStream = getInputStream(clientSocket);

        ExpirableKeyStore<String, String> keyStore = new ExpirableKeyStoreV1<>();
        ProtocolHandler protocolHandler = new ProtocolHandlerRESP();
        // we need to read in comms from client
        CommandHandler commandHandler = new CommandHandlerRESP(protocolHandler, keyStore);

        try {
            // Read the entire message at once instead of line by line
            byte[] buffer = new byte[1024];
            int bytesRead;

            while ((bytesRead = inputStream.read(buffer)) != -1) {
                String command = new String(buffer, 0, bytesRead);
                System.out.println("Received: " + command);
                commandHandler.handleCommand(command, outputStream);
            }
        } catch (IOException e) {
            System.out.println("Error reading from client: " + e.getMessage());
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
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return clientSocket;
    }
}
