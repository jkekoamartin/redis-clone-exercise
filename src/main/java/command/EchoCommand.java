package command;

import protocol.ProtocolHandlerRESP;

import java.io.IOException;
import java.io.OutputStream;
import java.util.List;

/**
 * Implementation of the ECHO command.
 */
public class EchoCommand implements Command {
    private final ProtocolHandlerRESP protocolHandler;

    public EchoCommand() {
        this.protocolHandler = new ProtocolHandlerRESP();
    }

    @Override
    public void execute(List<String> args, OutputStream outputStream) throws IOException {
        if (args.isEmpty()) {
            // If no arguments, return an error
            outputStream.write(protocolHandler.encodeError("ERR wrong number of arguments for 'echo' command").getBytes());
        } else {
            // Echo the first argument
            String message = args.get(0);
            outputStream.write(protocolHandler.encodeBulkString(message).getBytes());
        }
        outputStream.flush();
    }
}