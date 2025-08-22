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
        try {
            // First try the simplified parsing approach
            if (handleSimplifiedParsing(str, outputStream)) {
                return;
            }

            // If simplified parsing didn't work, fall back to the original approach
            List<String> commandArr = protocolHandler.decode(str);

            if (!commandArr.isEmpty()) {
                handle(outputStream, commandArr);
            } else if (str.equals("PING")) {
                // Handle plain text PING command for backward compatibility
                String response = ((ProtocolHandlerRESP) protocolHandler).encodeSimpleString("PONG");
                outputStream.write(response.getBytes());
                outputStream.flush(); // Ensure the response is sent to the client
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Simplified parsing approach that splits the input by CRLF and processes the lines directly.
     * Returns true if the command was handled, false otherwise.
     */
    private boolean handleSimplifiedParsing(String str, OutputStream outputStream) throws IOException {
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

                for (int i = 1; i < lines.length; i++) {
                    if (lines[i].startsWith("$")) {
                        // Next line contains the content
                        if (i + 1 < lines.length) {
                            if (command == null) {
                                command = lines[i + 1].toUpperCase();
                            } else {
                                argument = lines[i + 1];
                            }
                            i++; // Skip the content line
                        }
                    }
                }

                // Handle commands
                if ("PING".equals(command)) {
                    outputStream.write("+PONG\r\n".getBytes());
                    outputStream.flush();
                    return true;
                } else if ("ECHO".equals(command) && argument != null) {
                    // Format: $<length>\r\n<content>\r\n
                    String response = "$" + argument.length() + "\r\n" + argument + "\r\n";
                    outputStream.write(response.getBytes());
                    outputStream.flush();
                    return true;
                } else if (command != null) {
                    // Unknown command
                    String errorResponse = "-ERR unknown command '" + command + "'\r\n";
                    outputStream.write(errorResponse.getBytes());
                    outputStream.flush();
                    return true;
                }
            } else if ("PING".equals(lines[0])) {
                // Simple PING command
                outputStream.write("+PONG\r\n".getBytes());
                outputStream.flush();
                return true;
            }
        }

        return false;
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
