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
        // Try to decode as RESP protocol message
        List<String> commandArr = protocolHandler.decode(str);

        if (!commandArr.isEmpty()) {
            handle(outputStream, commandArr);
        } else if (str.equals("PING")) {
            // Handle plain text PING command for backward compatibility
            try {
                String response = ((ProtocolHandlerRESP) protocolHandler).encodeSimpleString("PONG");
                outputStream.write(response.getBytes());
                outputStream.flush(); // Ensure the response is sent to the client
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }

    private void handle(OutputStream outputStream, List<String> commandArr) {
        String command = commandArr.get(0).toUpperCase();

        try {
            switch (command) {
                case "PING":
                    // PING command returns a simple string "PONG"
                    String pingResponse = ((ProtocolHandlerRESP) protocolHandler).encodeSimpleString("PONG");
                    outputStream.write(pingResponse.getBytes());
                    outputStream.flush(); // Ensure the response is sent to the client
                    break;

                case "ECHO":
                    // ECHO command returns the message as a bulk string
                    if (commandArr.size() > 1) {
                        String echoResponse = protocolHandler.encode(commandArr.get(1));
                        outputStream.write(echoResponse.getBytes());
                        outputStream.flush(); // Ensure the response is sent to the client
                    }
                    break;

                default:
                    // Unknown command returns an error
                    String errorResponse = ((ProtocolHandlerRESP) protocolHandler).encodeError("ERR unknown command '" + command + "'");
                    outputStream.write(errorResponse.getBytes());
                    outputStream.flush(); // Ensure the response is sent to the client
                    break;
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
