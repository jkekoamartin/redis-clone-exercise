package command;

import keystore.KeyStore;
import protocol.ProtocolHandlerRESP;

import java.io.IOException;
import java.io.OutputStream;
import java.util.List;

/**
 * Implementation of the GET command.
 */
public class GetCommand implements Command {
    private final ProtocolHandlerRESP protocolHandler;
    private final KeyStore<String, String> keyStore;

    public GetCommand(KeyStore<String, String> keyStore) {
        this.protocolHandler = new ProtocolHandlerRESP();
        this.keyStore = keyStore;
    }

    @Override
    public void execute(List<String> args, OutputStream outputStream) throws IOException {
        if (args.isEmpty()) {
            // If no arguments, return an error
            outputStream.write(protocolHandler.encodeError("ERR wrong number of arguments for 'get' command").getBytes());
        } else {
            // GET command: GET key
            String key = args.get(0);
            String value = keyStore.get(key);
            
            if (value != null) {
                // Key found, return the value as a bulk string
                outputStream.write(protocolHandler.encodeBulkString(value).getBytes());
            } else {
                // Key not found, return null bulk string
                outputStream.write("$-1\r\n".getBytes());
            }
        }
        outputStream.flush();
    }
}