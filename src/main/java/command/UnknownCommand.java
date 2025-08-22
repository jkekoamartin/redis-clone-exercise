package command;

import protocol.ProtocolHandlerRESP;

import java.io.IOException;
import java.io.OutputStream;
import java.util.List;

/**
 * Implementation for handling unknown commands.
 */
public class UnknownCommand implements Command {
    private final ProtocolHandlerRESP protocolHandler;
    private final String commandName;

    public UnknownCommand(String commandName) {
        this.protocolHandler = new ProtocolHandlerRESP();
        this.commandName = commandName;
    }

    @Override
    public void execute(List<String> args, OutputStream outputStream) throws IOException {
        // Return an error for unknown command
        String errorMessage = "ERR unknown command '" + commandName + "'";
        outputStream.write(protocolHandler.encodeError(errorMessage).getBytes());
        outputStream.flush();
    }
}