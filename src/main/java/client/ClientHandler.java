package client;

import keystore.KeyStore;

import java.io.InputStream;
import java.io.OutputStream;
import java.net.ServerSocket;

public interface ClientHandler {

    void handle(ServerSocket serverSocket);
}
