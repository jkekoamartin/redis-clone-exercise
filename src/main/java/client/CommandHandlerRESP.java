package client;

import keystore.KeyStore;
import keystore.KeyStoreV1;
import protocol.ProtocolHandler;
import protocol.ProtocolHandlerRESP;

import java.io.IOException;
import java.io.OutputStream;

public class CommandHandlerRESP implements CommandHandler {

    private final ProtocolHandler protocolHandler;
    private final KeyStore<String, String> keyStore;

    public CommandHandlerRESP(ProtocolHandler protocolHandler) {
        this.protocolHandler = protocolHandler;
        this.keyStore = new KeyStoreV1<>();
    }

    public CommandHandlerRESP() {
        this.protocolHandler = new ProtocolHandlerRESP();
        this.keyStore = new KeyStoreV1<>();
    }

    @Override
    public void handleCommand(String str, OutputStream outputStream) {
        try {
            handle(str, outputStream);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Simplified parsing approach that splits the input by CRLF and processes the lines directly.
     * Returns true if the command was handled, false otherwise.
     */
    private void handle(String str, OutputStream outputStream) throws IOException {
        // Replace escaped \r\n with actual CRLF for testing
        str = str.replace("\\r\\n", "\r\n");

        // Split the input by CRLF
        String[] lines = str.split("\r\n");

        if (lines.length > 0) {
            // Check if it's a RESP array message
            if (lines[0].startsWith("*")) {
                // Get the command (should be the second bulk string content)
                String command = null;
                String argument = null;
                String secondArgument = null;

                for (int i = 1; i < lines.length; i++) {
                    if (lines[i].startsWith("$") && i + 1 < lines.length) {
                        if (command == null) {
                            command = lines[i + 1].toUpperCase();
                        } else if (argument == null) {
                            argument = lines[i + 1];
                        } else {
                            secondArgument = lines[i + 1];
                        }
                        i++; // Skip the content line
                    }

                }

                // Handle commands
                if ("PING".equals(command)) {
                    outputStream.write("+PONG\r\n".getBytes());
                    outputStream.flush();
                } else if ("ECHO".equals(command) && argument != null) {
                    // Format: $<length>\r\n<content>\r\n
                    String response = "$" + argument.length() + "\r\n" + argument + "\r\n";
                    outputStream.write(response.getBytes());
                    outputStream.flush();
                } else if ("SET".equals(command) && argument != null && secondArgument != null) {
                    // SET command: SET key value
                    keyStore.put(argument, secondArgument);
                    outputStream.write("+OK\r\n".getBytes());
                    outputStream.flush();
                } else if ("GET".equals(command) && argument != null) {
                    // GET command: GET key
                    String value = keyStore.get(argument);
                    if (value != null) {
                        // Format: $<length>\r\n<content>\r\n
                        String response = "$" + value.length() + "\r\n" + value + "\r\n";
                        outputStream.write(response.getBytes());
                    } else {
                        // Key not found, return null bulk string
                        outputStream.write("$-1\r\n".getBytes());
                    }
                    outputStream.flush();
                } else if (command != null) {
                    // Unknown command
                    String errorResponse = "-ERR unknown command '" + command + "'\r\n";
                    outputStream.write(errorResponse.getBytes());
                    outputStream.flush();
                }
            } else if ("PING".equals(lines[0])) {
                // Simple PING command
                outputStream.write("+PONG\r\n".getBytes());
                outputStream.flush();
            }
        }

    }

}
