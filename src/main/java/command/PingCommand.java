package command;

import protocol.ProtocolHandlerRESP;

import java.io.IOException;
import java.io.OutputStream;
import java.util.List;

/**
 * Implementation of the PING command.
 */
public class PingCommand implements Command {
    private final ProtocolHandlerRESP protocolHandler;

    public PingCommand() {
        this.protocolHandler = new ProtocolHandlerRESP();
    }

    @Override
    public void execute(List<String> args, OutputStream outputStream) throws IOException {
        // PING command always returns PONG
        outputStream.write(protocolHandler.encodeSimpleString("PONG").getBytes());
        outputStream.flush();
    }
}