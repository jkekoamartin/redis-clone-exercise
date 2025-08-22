package command;

import keystore.ExpirableKeyStore;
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
    private final ExpirableKeyStore<String, String> keyStore;

    public SetCommand(ExpirableKeyStore<String, String> keyStore) {
        this.protocolHandler = new ProtocolHandlerRESP();
        this.keyStore = keyStore;
    }

    @Override
    public void execute(List<String> args, OutputStream outputStream) throws IOException {
        if (args.size() < 2) {
            // If not enough arguments, return an error
            outputStream.write(protocolHandler.encodeError("ERR wrong number of arguments for 'set' command").getBytes());
            outputStream.flush();
            return;
        }

        // SET command: SET key value [PX milliseconds]
        String key = args.get(0);
        String value = args.get(1);

        // Check for PX option (args index 2 is the 3rd argument)
        if (args.size() >= 3 && args.get(2).equalsIgnoreCase("px")) {
            // Check if TTL value is provided
            if (args.size() < 4) {
                outputStream.write(protocolHandler.encodeError("ERR syntax error").getBytes());
                outputStream.flush();
                return;
            }

            try {
                // Parse TTL value (args index 3 is the 4th argument)
                long ttl = Long.parseLong(args.get(3));
                keyStore.set(key, value, ttl);
            } catch (NumberFormatException e) {
                // Invalid TTL value
                outputStream.write(protocolHandler.encodeError("ERR invalid expire time in 'set' command").getBytes());
                outputStream.flush();
                return;
            }
        } else {
            // Standard SET without TTL
            keyStore.set(key, value);
        }

        outputStream.write(protocolHandler.encodeSimpleString("OK").getBytes());
        outputStream.flush();
    }
}
