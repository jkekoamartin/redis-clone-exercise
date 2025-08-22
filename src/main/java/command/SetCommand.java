package command;

import keystore.KeyStore;
import protocol.ProtocolHandlerRESP;

import java.io.IOException;
import java.io.OutputStream;
import java.util.List;

/**
 * Implementation of the SET command.
 */
public class SetCommand implements Command {
    private final ProtocolHandlerRESP protocolHandler;
    private final KeyStore<String, String> keyStore;

    public SetCommand(KeyStore<String, String> keyStore) {
        this.protocolHandler = new ProtocolHandlerRESP();
        this.keyStore = keyStore;
    }

    @Override
    public void execute(List<String> args, OutputStream outputStream) throws IOException {
        if (args.size() < 2) {
            // If not enough arguments, return an error
            outputStream.write(protocolHandler.encodeError("ERR wrong number of arguments for 'set' command").getBytes());
        } else {
            // SET command: SET key value
            String key = args.get(0);
            String value = args.get(1);
            keyStore.put(key, value);
            outputStream.write(protocolHandler.encodeSimpleString("OK").getBytes());
        }
        outputStream.flush();
    }
}