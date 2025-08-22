package client;

import java.io.OutputStream;

public interface CommandHandler {
    void handleCommand(String command, OutputStream outputStream);
}
