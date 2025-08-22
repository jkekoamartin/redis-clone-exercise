package client;

import command.Command;
import command.CommandFactory;
import keystore.ExpirableKeyStore;
import keystore.ExpirableKeyStoreV1;
import keystore.KeyStore;
import keystore.KeyStoreV1;
import protocol.ProtocolHandler;
import protocol.ProtocolHandlerRESP;

import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;

public class CommandHandlerRESP implements CommandHandler {

    private final ProtocolHandler protocolHandler;
    private final ExpirableKeyStore<String, String> keyStore;
    private final CommandFactory commandFactory;

    public CommandHandlerRESP(ProtocolHandler protocolHandler, ExpirableKeyStore<String, String> keyStore) {
        this.protocolHandler = protocolHandler;
        this.keyStore = keyStore;
        this.commandFactory = new CommandFactory(keyStore);
    }

    public CommandHandlerRESP(ProtocolHandler protocolHandler) {
        this.protocolHandler = protocolHandler;
        this.keyStore = new ExpirableKeyStoreV1<>();
        this.commandFactory = new CommandFactory(keyStore);
    }

    public CommandHandlerRESP() {
        this.protocolHandler = new ProtocolHandlerRESP();
        this.keyStore = new ExpirableKeyStoreV1<>();
        this.commandFactory = new CommandFactory(keyStore);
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
     * Process the input command using the strategy pattern.
     */
    private void handle(String str, OutputStream outputStream) throws IOException {
        // Parse the command and arguments
        List<String> parts = protocolHandler.parseCommand(str);

        if (parts.isEmpty()) {
            return; // Nothing to do
        }

        // The first part is the command, the rest are arguments
        String commandName = parts.getFirst();
        List<String> args = parts.size() > 1 ? parts.subList(1, parts.size()) : new ArrayList<>();

        // Get the appropriate command handler
        Command command = commandFactory.getCommand(commandName);

        // Execute the command
        command.execute(args, outputStream);
    }

}
