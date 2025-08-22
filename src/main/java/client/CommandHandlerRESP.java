package client;

import protocol.ProtocolHandler;
import protocol.ProtocolHandlerRESP;

import java.io.IOException;
import java.io.OutputStream;
import java.util.List;

public class CommandHandlerRESP implements CommandHandler {

    private final ProtocolHandler protocolHandler;

    public CommandHandlerRESP(ProtocolHandler protocolHandler) {
        this.protocolHandler = protocolHandler;
    }

    public CommandHandlerRESP() {
        protocolHandler = new ProtocolHandlerRESP();
    }

    @Override
    public void handleCommand(String str, OutputStream outputStream) {
        if (str.equals("PING")) {
            try {
                outputStream.write("+PONG\r\n".getBytes());
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        } else {
            // Try to decode as RESP protocol message
            List<String> commandArr = protocolHandler.decode(str);

            if (!commandArr.isEmpty()) {
                handle(outputStream, commandArr);
            }
        }
    }

    private void handle(OutputStream outputStream, List<String> commandArr) {
        if (commandArr.get(0).equals("ECHO")) {
            try {
                // Get the message to echo (second argument)
                if (commandArr.size() > 1) {
                    String response = protocolHandler.encode(commandArr.get(1));
                    // Replace escaped \r\n with actual CRLF for sending to client
                    response = response.replace("\\r\\n", "\r\n");
                    outputStream.write(response.getBytes());
                }
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        } else {
            throw new IllegalStateException("Unexpected value: " + commandArr.get(0));
        }
    }
}
