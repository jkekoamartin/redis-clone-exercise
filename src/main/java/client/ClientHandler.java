package client;

import java.io.InputStream;
import java.io.OutputStream;
import java.net.ServerSocket;

public interface ClientHandler {

//    void handle(InputStream inputStream, OutputStream outputStream);
    void handle(ServerSocket serverSocket);
}
